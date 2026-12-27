package com.moblin.android.media.mobcamstream

import android.media.MediaFormat
import com.moblin.android.platform.log.Log
import com.moblin.android.media.MediaSample
import com.moblin.android.media.haishinkit.codec.video.VideoDecoder
import com.moblin.android.media.haishinkit.codec.video.VideoDecoderDelegate
import com.moblin.android.media.haishinkit.mpeg.MpegTsAudioConfig
import com.moblin.android.media.haishinkit.mpeg.avc.MpegTsVideoConfigAvc
import com.moblin.android.media.haishinkit.mpeg.hevc.MpegTsVideoConfigHevc
import com.moblin.android.media.haishinkit.util.BitrateStats
import com.moblin.android.media.haishinkit.util.BitrateStatsInstant
import com.moblin.android.media.kCMTimeInvalidUs
import com.moblin.android.platform.audio.hasAudioEncoder
import com.moblin.android.platform.audio.isOpusSampleRateSupported
import com.moblin.android.platform.audio.makePcmFormat
import com.moblin.android.platform.avfoundation.AVAudioCompressedBuffer
import com.moblin.android.platform.avfoundation.AVAudioConverter
import com.moblin.android.platform.avfoundation.AVAudioPCMBuffer
import com.moblin.android.platform.network.NWConnection
import com.moblin.android.platform.videotoolbox.kVTParameterErr
import com.moblin.android.platform.videotoolbox.noErr
import com.moblin.android.various.SimpleTimer
import com.moblin.android.various.settings.SettingsStreamColorRange
import java.util.UUID
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.moblin.android.various.utils.currentPresentationTimeStamp

private val mobcamIngestClientQueue: CoroutineDispatcher =
    Executors.newSingleThreadExecutor().asCoroutineDispatcher()

interface MobcamIngestClientDelegate {
    fun mobcamIngestClientConnected(cameraId: UUID, serial: String, deviceName: String)
    fun mobcamIngestClientDisconnected(cameraId: UUID)
    fun mobcamIngestClientOnVideoBuffer(cameraId: UUID, sampleBuffer: MediaSample)
    fun mobcamIngestClientOnAudioBuffer(cameraId: UUID, sampleBuffer: MediaSample)
}

private open class MobcamIngestAudioDecoder private constructor(
    private val compressedBuffer: MediaSample,
    private val pcmBuffer: MediaSample,
    private val converter: AVAudioConverter,
    private val maximumPacketSize: Int,
) {
    companion object {
        private const val TAG = "MobcamIngestAudioDecoder"

        fun create(config: MobcamStreamAudioConfig): MobcamIngestAudioDecoder? {
            val compressedFormat: MediaFormat = when (config.codec) {
                MobcamStreamAudioCodec.aac -> {
                    val aacConfig = MpegTsAudioConfig.fromData(config.configurationRecord) ?: return null
                    aacConfig.audioStreamBasicDescription()
                }
                MobcamStreamAudioCodec.opus -> {
                    val rate = config.sampleRate.toInt()
                    val format = MediaFormat.createAudioFormat(
                        MediaFormat.MIMETYPE_AUDIO_OPUS,
                        rate,
                        config.channels.toInt(),
                    )
                    if (!isOpusSampleRateSupported(rate) || !hasAudioEncoder(format)) {
                        return null
                    }
                    format
                }
            }
            val pcmFormat = makePcmFormat(
                compressedFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE),
                compressedFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT),
            )
            val pcmBuffer = AVAudioPCMBuffer(pcmFormat = pcmFormat, frameCapacity = 1024) ?: return null
            val converter = AVAudioConverter.create(from = compressedFormat, to = pcmFormat) ?: return null
            val maximumPacketSize = 4096 * compressedFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            val compressedBuffer = AVAudioCompressedBuffer(
                format = compressedFormat,
                packetCapacity = 1,
                maximumPacketSize = maximumPacketSize,
            )
            return MobcamIngestAudioDecoder(compressedBuffer, pcmBuffer, converter, maximumPacketSize)
        }
    }

    open fun decode(unit: ByteArray, presentationTimeStamp: Long): MediaSample? {
        val length = unit.size
        if (length <= 0 || length > maximumPacketSize) {
            return null
        }
        compressedBuffer.data = unit
        val error = converter.convert(to = pcmBuffer) { compressedBuffer.data }
        if (error != null) {
            Log.i(TAG, "mobcam-ingest-client: Audio decode error: $error")
            return null
        }
        return pcmBuffer.replacePresentationTimeStamp(presentationTimeStamp)
    }
}

open class MobcamIngestClient(
    private val cameraId: UUID,
    private val serial: String,
    private val port: UShort,
    private val latency: Double,
    private val softwareDecoding: Boolean,
    private val colorRange: SettingsStreamColorRange,
    private val delegate: MobcamIngestClientDelegate?,
) : VideoDecoderDelegate {
    private var started = false
    private var usbmux: UsbmuxClient? = null
    private var connection: NWConnection? = null
    private var reader = MobcamStreamMessageReader()
    private var connectedSerial: String? = null
    private var isConnected = false
    private val reconnectTimer = SimpleTimer(queue = mobcamIngestClientQueue)
    private var bitrateStats = BitrateStats()
    private var videoDecoder: VideoDecoder? = null
    private var videoFormatDescription: MediaFormat? = null
    private var audioDecoder: MobcamIngestAudioDecoder? = null
    private var basePresentationTimeStamp: Double? = null
    private var firstReceivedPresentationTimeStamp: ULong = 0uL

    open fun start() {
        Log.d(TAG, "mobcam-ingest-client: Start")
        CoroutineScope(mobcamIngestClientQueue).launch {
            started = true
            startInternal()
        }
    }

    open fun stop() {
        Log.d(TAG, "mobcam-ingest-client: Stop")
        CoroutineScope(mobcamIngestClientQueue).launch {
            started = false
            stopInternal()
        }
    }

    open fun updateStats(): BitrateStatsInstant {
        return runBlocking(mobcamIngestClientQueue) {
            bitrateStats.update()
        }
    }

    private fun startInternal() {
        if (!started) {
            return
        }
        stopInternal()
        val usbmux = UsbmuxClient(queue = mobcamIngestClientQueue)
        this.usbmux = usbmux
        usbmux.start(
            onReady = { listDevices(usbmux) },
            onFailed = { reconnectSoon(usbmux) },
        )
    }

    private fun stopInternal() {
        reconnectTimer.stop()
        usbmux?.cancel()
        usbmux = null
        connection?.stateUpdateHandler = null
        connection?.cancel()
        connection = null
        reader = MobcamStreamMessageReader()
        connectedSerial = null
        videoDecoder?.stopRunning()
        videoDecoder = null
        videoFormatDescription = null
        audioDecoder = null
        basePresentationTimeStamp = null
        if (isConnected) {
            isConnected = false
            delegate?.mobcamIngestClientDisconnected(cameraId = cameraId)
        }
    }

    private fun reconnectSoon(usbmux: UsbmuxClient?) {
        if (usbmux !== this.usbmux) {
            return
        }
        reconnectSoon()
    }

    private fun reconnectSoon() {
        stopInternal()
        reconnectTimer.startSingleShot(timeout = 3.0) {
            startInternal()
        }
    }

    private fun listDevices(usbmux: UsbmuxClient) {
        if (usbmux !== this.usbmux) {
            return
        }
        usbmux.request(createUsbmuxRequest(messageType = "ListDevices")) { reply ->
            handleListDevicesReply(usbmux, reply)
        }
    }

    private fun handleListDevicesReply(usbmux: UsbmuxClient, reply: Map<String, Any>) {
        if (usbmux !== this.usbmux) {
            return
        }
        usbmux.cancel()
        val device = parseUsbmuxDeviceList(reply).firstOrNull {
            serial.isEmpty() || it.serial == serial
        }
        if (device == null) {
            reconnectSoon()
            return
        }
        val connectUsbmux = UsbmuxClient(queue = mobcamIngestClientQueue)
        this.usbmux = connectUsbmux
        connectUsbmux.start(
            onReady = { connectToDevice(connectUsbmux, device) },
            onFailed = { reconnectSoon(connectUsbmux) },
        )
    }

    private fun connectToDevice(usbmux: UsbmuxClient, device: UsbmuxDevice) {
        if (usbmux !== this.usbmux) {
            return
        }
        usbmux.request(
            createUsbmuxConnectRequest(
                deviceId = device.deviceId,
                port = port,
            ),
        ) { reply ->
            handleConnectReply(usbmux, device, reply)
        }
    }

    private fun handleConnectReply(usbmux: UsbmuxClient, device: UsbmuxDevice, reply: Map<String, Any>) {
        if (usbmux !== this.usbmux) {
            return
        }
        if (!isUsbmuxReplySuccess(reply)) {
            reconnectSoon()
            return
        }
        this.usbmux = null
        val connection = usbmux.takeConnection()
        this.connection = connection
        connectedSerial = device.serial
        connection.stateUpdateHandler = { state ->
            when (state) {
                is NWConnection.State.waiting, is NWConnection.State.failed -> reconnectSoon(connection)
                else -> Unit
            }
        }
        connection.send(
            content = packMobcamStreamHostHello(),
            completion = NWConnection.SendCompletion.idempotent,
        )
        receive(connection)
    }

    private fun reconnectSoon(connection: NWConnection) {
        if (connection !== this.connection) {
            return
        }
        reconnectSoon()
    }

    private fun receive(connection: NWConnection) {
        connection.receive(minimumIncompleteLength = 1, maximumLength = 65536) process@{ data, _, isComplete, error ->
            if (connection !== this.connection) {
                return@process
            }
            if (data != null && data.isNotEmpty()) {
                bitrateStats.add(data.size)
                reader.append(data)
                try {
                    while (true) {
                        val message = reader.read() ?: break
                        val (type, payload) = message
                        handleMessage(type, payload)
                    }
                } catch (e: Exception) {
                    Log.i(TAG, "mobcam-ingest-client: Error: $e")
                    reconnectSoon()
                    return@process
                }
            }
            if (isComplete || error != null) {
                reconnectSoon()
                return@process
            }
            receive(connection)
        }
    }

    private fun handleMessage(type: MobcamStreamMessageType, payload: ByteArray) {
        when (type) {
            MobcamStreamMessageType.hostHello -> {}
            MobcamStreamMessageType.deviceHello -> handleDeviceHello(payload)
            MobcamStreamMessageType.videoConfig -> handleVideoConfig(payload)
            MobcamStreamMessageType.videoFrame -> handleVideoFrame(payload)
            MobcamStreamMessageType.audioConfig -> handleAudioConfig(payload)
            MobcamStreamMessageType.audioFrame -> handleAudioFrame(payload)
        }
    }

    private fun handleDeviceHello(payload: ByteArray) {
        val info = unpackMobcamStreamDeviceHello(payload)
        Log.i(TAG, "mobcam-ingest-client: Connected to ${info.name} (Moblin ${info.version})")
        if (isConnected) {
            return
        }
        val connectedSerial = connectedSerial ?: return
        isConnected = true
        delegate?.mobcamIngestClientConnected(
            cameraId = cameraId,
            serial = connectedSerial,
            deviceName = info.name,
        )
    }

    private fun handleVideoConfig(payload: ByteArray) {
        val config = unpackMobcamStreamVideoConfig(payload)
        val formatDescription: MediaFormat = when (config.codec) {
            MobcamStreamVideoCodec.h264 -> {
                val description = MpegTsVideoConfigAvc(config.configurationRecord).makeFormatDescription()
                if (description == null) {
                    throw Exception("Video format description error $kVTParameterErr")
                }
                description
            }
            MobcamStreamVideoCodec.hevc -> {
                val out = arrayOfNulls<MediaFormat>(1)
                val status = MpegTsVideoConfigHevc(config.configurationRecord).makeFormatDescription(out)
                val description = out[0]
                if (status != noErr || description == null) {
                    throw Exception("Video format description error $status")
                }
                description
            }
        }
        videoDecoder?.stopRunning()
        val videoDecoder = VideoDecoder(
            name = "mobcam-ingest-client",
            lockQueue = CoroutineScope(mobcamIngestClientQueue),
            softwareDecoding = softwareDecoding,
            colorRange = colorRange,
        )
        videoDecoder.delegate = this
        videoDecoder.startRunning(formatDescription = formatDescription)
        this.videoDecoder = videoDecoder
        videoFormatDescription = formatDescription
    }

    private fun handleVideoFrame(payload: ByteArray) {
        val frame = unpackMobcamStreamVideoFrame(payload)
        if (!isConnected) {
            return
        }
        val videoDecoder = videoDecoder ?: return
        val videoFormatDescription = videoFormatDescription ?: return
        val sampleBuffer = MediaSample(
            data = frame.units,
            presentationTimeUs = makePresentationTimeStamp(frame.presentationTimeStamp),
            isKeyFrame = frame.isSync,
            format = videoFormatDescription,
            durationUs = kCMTimeInvalidUs,
            decodeTimeStampUs = kCMTimeInvalidUs,
        )
        videoDecoder.decodeSampleBuffer(sampleBuffer)
    }

    private fun handleAudioConfig(payload: ByteArray) {
        val config = unpackMobcamStreamAudioConfig(payload)
        audioDecoder = MobcamIngestAudioDecoder.create(config)
        if (audioDecoder == null) {
            Log.i(TAG, "mobcam-ingest-client: Failed to create audio decoder")
        }
    }

    private fun handleAudioFrame(payload: ByteArray) {
        val frame = unpackMobcamStreamAudioFrame(payload)
        if (!isConnected) {
            return
        }
        val audioDecoder = audioDecoder ?: return
        val presentationTimeStamp = makePresentationTimeStamp(frame.presentationTimeStamp)
        val sampleBuffer = audioDecoder.decode(
            unit = frame.unit,
            presentationTimeStamp = presentationTimeStamp,
        ) ?: return
        delegate?.mobcamIngestClientOnAudioBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
    }

    private fun makePresentationTimeStamp(receivedPresentationTimeStamp: ULong): Long {
        if (basePresentationTimeStamp == null) {
            basePresentationTimeStamp = currentPresentationTimeStamp() / 1_000_000.0 + latency
            firstReceivedPresentationTimeStamp = receivedPresentationTimeStamp
        }
        val delta = (receivedPresentationTimeStamp - firstReceivedPresentationTimeStamp).toLong()
        return ((basePresentationTimeStamp!! + delta / 1_000_000.0) * 1_000_000).toLong()
    }

    override fun videoDecoderOutputSampleBuffer(codec: VideoDecoder, sampleBuffer: MediaSample) {
        delegate?.mobcamIngestClientOnVideoBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
    }

    companion object {
        private const val TAG = "MobcamIngestClient"
    }
}
