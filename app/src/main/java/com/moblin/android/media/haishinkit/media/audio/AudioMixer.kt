package com.moblin.android.media.haishinkit.media.audio

import android.media.MediaFormat
import com.moblin.android.platform.log.Log
import com.moblin.android.media.MediaSample
import com.moblin.android.platform.audio.makePcmFormat
import com.moblin.android.platform.avfoundation.AVAudioPCMBuffer
import com.moblin.android.platform.avfoundation.frameLength
import com.moblin.android.platform.avfoundation.int16ChannelData
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private const val minimumLatency: Long = 2400L

data class AudioMixerSourceSettings(
    val id: String,
    val cameraId: UUID?,
    val gain: Float,
    val delay: Double,
)

data class AudioMixerOutputFormat(
    var sampleRate: Double = 48000.0,
    var numberOfChannels: Int = 2,
)

data class AudioMixerSettings(
    val sources: List<AudioMixerSourceSettings>,
    val channelsMap: Map<Int, Int>,
    val outputFormat: AudioMixerOutputFormat,
    val isMonitoring: Boolean,
)

data class AudioMixerStatus(
    var inputs: MutableMap<String, AudioMixerInputStatus> = mutableMapOf(),
    var outputPeak: Float = 0f,
)

private class AudioMixerSourceChannel(val inputChannel: Int) {
    val samples: FloatArray = makeAudioMixerSamples(count = audioMixerFramesPerBlock)
    val previous: FloatArray = makeAudioMixerSamples(count = audioMixerFadeFrames)
}

class AudioMixerSource(
    settings: AudioMixerSourceSettings,
    private val channelsMap: Map<Int, Int>,
    private val startIndex: Long,
    private val sampleRate: Double,
) {
    val id: String = settings.id
    val cameraId: UUID? = settings.cameraId
    var delay: Long = 0L
        private set
    var isRemoved: Boolean = false
        private set
    private var gain: Float = 0f
    private var currentGain: Float = 0f
    private var currentDelay: Long = 0L
    private var numberOfInputChannels: Int = -1
    private var channels: MutableList<AudioMixerSourceChannel> = mutableListOf()
    private var isSilent: Boolean = true

    init {
        update(settings)
        currentDelay = delay
    }

    val isIdle: Boolean
        get() = (isRemoved || gain == 0f) && currentGain == 0f

    fun isSame(settings: AudioMixerSourceSettings, channelsMap: Map<Int, Int>): Boolean {
        return !isRemoved &&
            id == settings.id &&
            cameraId == settings.cameraId &&
            this.channelsMap == channelsMap
    }

    fun update(settings: AudioMixerSourceSettings) {
        gain = settings.gain
        val delayValue = settings.delay * sampleRate
        delay = if (delayValue >= 0.0) {
            floor(delayValue + 0.5).toLong()
        } else {
            ceil(delayValue - 0.5).toLong()
        }
    }

    fun remove() {
        isRemoved = true
    }

    fun reset() {
        isSilent = true
    }

    fun render(input: AudioMixerInput, blockStart: Long, outputs: List<FloatArray>) {
        val startGain = currentGain
        val previousDelay = currentDelay
        currentGain = if (isRemoved) 0f else gain
        if (startGain == 0f && currentGain == 0f) {
            isSilent = true
            return
        }
        if (input.numberOfChannels != numberOfInputChannels) {
            configure(input.numberOfChannels)
        }
        val lookahead = audioMixerFramesPerBlock + audioMixerFadeFrames
        var blockDelay = delay
        if (!isSilent && input.writeIndex - (blockStart - blockDelay) < lookahead.toLong()) {
            blockDelay = previousDelay
        }
        currentDelay = blockDelay
        val index = blockStart - blockDelay
        val end = min(max(input.writeIndex - index, 0L), lookahead.toLong()).toInt()
        if (end < lookahead) {
            input.startMeasuringLatency()
        }
        val isOverwritten = index < input.oldestIndex
        if (isOverwritten && !isSilent) {
            Log.d(TAG, "audio-mixer: Source $id input overwritten")
            isSilent = true
        }
        if (isSilent) {
            if (end != lookahead || isOverwritten || index < startIndex) {
                return
            }
            read(input, index)
            if (startGain != 0f) {
                fadeIn()
            }
            isSilent = false
        } else {
            read(input, index)
            if (previousDelay != blockDelay) {
                seek(input, blockStart - previousDelay)
            }
            if (end < lookahead) {
                Log.d(TAG, "audio-mixer: Source $id stalled")
                fadeOut(min(end, audioMixerFramesPerBlock))
                isSilent = true
            }
        }
        send(outputs, startGain, currentGain)
    }

    private fun configure(numberOfInputChannels: Int) {
        this.numberOfInputChannels = numberOfInputChannels
        val left = pickChannel(0, numberOfInputChannels)
        val right = pickChannel(1, numberOfInputChannels)
        channels = (if (left == right) listOf(left) else listOf(left, right))
            .map { AudioMixerSourceChannel(it) }
            .toMutableList()
        isSilent = true
    }

    private fun pickChannel(outputChannel: Int, numberOfInputChannels: Int): Int {
        val inputChannel = channelsMap[outputChannel]
        return if (inputChannel != null && inputChannel < numberOfInputChannels) {
            inputChannel
        } else {
            min(outputChannel, numberOfInputChannels - 1)
        }
    }

    private fun read(input: AudioMixerInput, index: Long) {
        for (channel in channels) {
            input.read(channel = channel.inputChannel, at = index, count = audioMixerFramesPerBlock, into = channel.samples)
        }
    }

    private fun seek(input: AudioMixerInput, previousIndex: Long) {
        for (channel in channels) {
            input.read(channel = channel.inputChannel, at = previousIndex, count = audioMixerFadeFrames, into = channel.previous)
            crossfadeAudioMixerSamples(from = channel.previous, to = channel.samples, output = channel.previous)
            channel.previous.copyInto(channel.samples, 0, 0, audioMixerFadeFrames)
        }
    }

    private fun fadeIn() {
        for (channel in channels) {
            fadeInAudioMixerSamples(channel.samples)
        }
    }

    private fun fadeOut(end: Int) {
        for (channel in channels) {
            fadeOutBlock(channel.samples, end)
        }
    }

    private fun fadeOutBlock(samples: FloatArray, end: Int) {
        if (end < audioMixerFadeFrames) {
            samples.fill(0f)
            return
        }
        val fadeStart = end - audioMixerFadeFrames
        fadeOutAudioMixerSamples(samples, offset = fadeStart)
        for (i in end until audioMixerFramesPerBlock) {
            samples[i] = 0f
        }
    }

    private fun send(outputs: List<FloatArray>, startGain: Float, endGain: Float) {
        if (outputs.size == 1) {
            val scale = 1f / channels.size.toFloat()
            for (channel in channels) {
                send(channel.samples, outputs[0], scale * startGain, scale * endGain)
            }
        } else {
            for ((index, output) in outputs.withIndex()) {
                send(channels[min(index, channels.size - 1)].samples, output, startGain, endGain)
            }
        }
    }

    private fun send(samples: FloatArray, output: FloatArray, startGain: Float, endGain: Float) {
        var gain = startGain
        val step = (endGain - startGain) / audioMixerFramesPerBlock.toFloat()
        for (i in 0 until audioMixerFramesPerBlock) {
            output[i] += samples[i] * gain
            gain += step
        }
    }

    private companion object {
        const val TAG = "AudioMixerSource"
    }
}

interface AudioMixerDelegate {
    fun audioMixerGetBufferedSampleBuffer(cameraId: UUID, before: Long): MediaSample?
}

data class AudioMixerBlock(
    val presentationTimeStamp: Long,
    val buffer: MediaSample,
)

class AudioMixer(format: AudioMixerOutputFormat = AudioMixerOutputFormat()) {
    val sampleRate: Double = format.sampleRate
    var sources: MutableList<AudioMixerSource> = mutableListOf()
        private set
    var builtinInput: AudioMixerInput? = null
        private set
    var bufferedInputs: MutableMap<UUID, AudioMixerBufferedInput> = mutableMapOf()
        private set
    var latency: Long = minimumLatency
        private set
    private var earliestDelay: Long = 0L
    private var earliestBuiltinDelay: Long = 0L
    private var numberOfBuiltinWaits: Int = 0
    private var buffer: MediaSample = makeBlockBuffer(sampleRate, format.numberOfChannels)
    private var outputs: MutableList<FloatArray> = makeOutputs(buffer)
    private var masterGain: Float = 1f
    private var isMasterMuted: Boolean = false
    private var currentMasterGain: Float = 1f
    private var nextBlockStart: Long? = null
    private var outputPeak: Float = 0f
    var isMonitoring: Boolean = false
        private set
    var delegate: AudioMixerDelegate? = null

    fun update(settings: AudioMixerSettings) {
        setNumberOfChannels(settings.outputFormat.numberOfChannels)
        if (settings.isMonitoring != isMonitoring) {
            isMonitoring = settings.isMonitoring
            takeStatus()
        }
        setSources(settings.sources, settings.channelsMap)
        updateInputs()
        appendHeldSampleBuffers()
    }

    fun setMasterGain(gain: Float) {
        masterGain = gain
    }

    fun setMasterMuted(muted: Boolean) {
        isMasterMuted = muted
    }

    fun appendBuiltin(sampleBuffer: MediaSample, presentationTimeStamp: Long, delay: Double = 0.0) {
        numberOfBuiltinWaits = 0
        val delayUs = (delay * 1_000_000.0).roundToLong()
        builtinInput?.append(sampleBuffer, presentationTimeStamp + delayUs, isMonitoring)
    }

    fun measureLatency(now: () -> Long) {
        val builtin = builtinInput
        if (builtin == null || !builtin.isMeasuringLatency) {
            return
        }
        if (builtin.measureLatency(now())) {
            updateLatency()
        }
    }

    fun takeStatus(): AudioMixerStatus {
        val builtinStatus = builtinInput?.takeStatus()
        val bufferedStatuses = bufferedInputs.mapNotNull { (cameraId, buffered) ->
            val status = buffered.input.takeStatus()
            if (status != null) cameraId to status else null
        }.toMap()
        var status = AudioMixerStatus(outputPeak = outputPeak)
        for (source in sources) {
            if (source.isRemoved) continue
            val cameraId = source.cameraId
            if (cameraId != null) {
                val value = bufferedStatuses[cameraId]
                if (value != null) {
                    status.inputs[source.id] = value
                }
            } else {
                val value = builtinStatus
                if (value != null) {
                    status.inputs[source.id] = value
                }
            }
        }
        outputPeak = 0f
        return status
    }

    fun renderNextBlock(now: Long): AudioMixerBlock? {
        var block: AudioMixerBlock? = null
        renderBlock(now, 0L) { block = it }
        return block
    }

    fun renderBlocks(now: Long, onBlock: (AudioMixerBlock) -> Unit) {
        val frames = audioMixerFramesPerBlock.toLong()
        if (!renderBlock(now, -frames / 2, onBlock)) {
            return
        }
        while (renderBlock(now, frames, onBlock)) {
        }
    }

    private fun setNumberOfChannels(numberOfChannels: Int) {
        if (numberOfChannels == outputs.size) {
            return
        }
        buffer = makeBlockBuffer(sampleRate, numberOfChannels)
        outputs = makeOutputs(buffer)
    }

    private fun setSources(settings: List<AudioMixerSourceSettings>, channelsMap: Map<Int, Int>) {
        for (source in sources) {
            if (!settings.any { source.isSame(it, channelsMap) }) {
                source.remove()
            }
        }
        for (setting in settings) {
            val existing = sources.firstOrNull { it.isSame(setting, channelsMap) }
            if (existing != null) {
                existing.update(setting)
            } else {
                val startIndex = makeStartIndex(setting.cameraId)
                sources.add(
                    AudioMixerSource(
                        settings = setting,
                        channelsMap = channelsMap,
                        startIndex = startIndex,
                        sampleRate = sampleRate,
                    )
                )
            }
        }
    }

    private fun renderBlock(now: Long, minimumLag: Long, onBlock: (AudioMixerBlock) -> Unit): Boolean {
        val frames = audioMixerFramesPerBlock.toLong()
        val due = makeAudioMixerIndex(now, sampleRate) - latency - frames
        var blockStart = nextBlockStart ?: due
        if (due - blockStart < minimumLag) {
            return false
        }
        val isBuiltinWritten = this.isBuiltinWritten(blockStart)
        if (!isBuiltinWritten && shouldWaitForBuiltin()) {
            return false
        }
        if (due - blockStart > sampleRate.toLong() && !isBuiltinWritten) {
            Log.i(TAG, "audio-mixer: Skipping ${due - blockStart} frames")
            blockStart = due
            for (source in sources) {
                source.reset()
            }
        }
        render(blockStart)
        nextBlockStart = blockStart + frames
        onBlock(
            AudioMixerBlock(
                presentationTimeStamp = blockStart * 1_000_000L / sampleRate.toInt().toLong(),
                buffer = buffer,
            )
        )
        return true
    }

    private fun render(blockStart: Long) {
        appendBufferedSampleBuffers(blockStart)
        for (output in outputs) {
            output.fill(0f)
        }
        for (source in sources) {
            val input = input(source.cameraId)
            if (input != null) {
                source.render(input, blockStart, outputs)
            }
        }
        val endGain = if (isMasterMuted) 0f else masterGain
        val step = (endGain - currentMasterGain) / audioMixerFramesPerBlock.toFloat()
        for (output in outputs) {
            var gain = currentMasterGain
            var s = step
            for (i in 0 until audioMixerFramesPerBlock) {
                output[i] *= gain
                output[i] = output[i].coerceIn(-1f, 1f)
                gain += s
            }
            if (isMonitoring) {
                outputPeak = max(outputPeak, calcAudioMixerPeak(samples = output, count = audioMixerFramesPerBlock))
            }
        }
        currentMasterGain = endGain
        if (sources.any { it.isRemoved }) {
            sources.removeAll { it.isRemoved }
            updateInputs()
        }
        writeOutputsToBuffer()
    }

    private fun isBuiltinWritten(blockStart: Long): Boolean {
        val builtin = builtinInput ?: return false
        val lookahead = (audioMixerFramesPerBlock + audioMixerFadeFrames).toLong()
        return builtin.writeIndex >= blockStart + lookahead - earliestBuiltinDelay
    }

    private fun shouldWaitForBuiltin(): Boolean {
        if (builtinInput == null || numberOfBuiltinWaits >= 10) {
            return false
        }
        numberOfBuiltinWaits += 1
        return true
    }

    private fun appendBufferedSampleBuffers(blockStart: Long) {
        val delegate = this.delegate ?: return
        val lookahead = (audioMixerFramesPerBlock + audioMixerFadeFrames).toLong()
        val converterDelay = audioMixerFadeFrames.toLong()
        val end = (blockStart + lookahead + converterDelay - earliestDelay) * 1_000_000L / sampleRate.toInt().toLong()
        for ((cameraId, input) in bufferedInputs) {
            val isUsed = isBufferedInputUsed(cameraId)
            while (true) {
                val sampleBuffer = delegate.audioMixerGetBufferedSampleBuffer(cameraId = cameraId, before = end) ?: break
                if (isUsed) {
                    input.append(sampleBuffer, isMonitoring)
                } else {
                    input.hold(sampleBuffer, calcHoldDuration(cameraId))
                }
            }
        }
    }

    private fun writeOutputsToBuffer() {
        val channelData = buffer.int16ChannelData
        val channels = outputs.size
        if (channelData.size == 1) {
            val shorts = channelData[0]
            for (i in 0 until audioMixerFramesPerBlock) {
                for (c in 0 until channels) {
                    val value = (outputs[c][i] * 32768f).roundToInt().coerceIn(-32768, 32767)
                    shorts.put(i * channels + c, value.toShort())
                }
            }
        } else {
            for (c in 0 until channels) {
                val shorts = channelData[min(c, channelData.size - 1)]
                for (i in 0 until audioMixerFramesPerBlock) {
                    val value = (outputs[c][i] * 32768f).roundToInt().coerceIn(-32768, 32767)
                    shorts.put(i, value.toShort())
                }
            }
        }
    }

    private fun makeStartIndex(cameraId: UUID?): Long {
        val blockStart = nextBlockStart
        val input = input(cameraId)
        if (blockStart == null || input == null) {
            return Long.MIN_VALUE
        }
        return sources
            .filter { it.isRemoved && it.cameraId == cameraId }
            .map { blockStart - it.delay }
            .maxOrNull() ?: input.writeIndex
    }

    private fun input(cameraId: UUID?): AudioMixerInput? {
        return if (cameraId != null) {
            bufferedInputs[cameraId]?.input
        } else {
            builtinInput
        }
    }

    private fun isBufferedInputUsed(cameraId: UUID): Boolean {
        return isMonitoring || sources.any { it.cameraId == cameraId && !it.isIdle }
    }

    private fun calcHoldDuration(cameraId: UUID): Double {
        val delay = sources.filter { it.cameraId == cameraId }.map { it.delay }.maxOrNull() ?: 0L
        return (latency + max(delay, 0L) + 3L * audioMixerFramesPerBlock.toLong()).toDouble() / sampleRate
    }

    private fun appendHeldSampleBuffers() {
        for ((cameraId, input) in bufferedInputs) {
            if (isBufferedInputUsed(cameraId)) {
                input.appendHeld(isMonitoring)
            }
        }
    }

    private fun updateInputs() {
        if (sources.none { it.cameraId == null }) {
            builtinInput = null
        } else if (builtinInput == null) {
            builtinInput = AudioMixerInput(isBuiltin = true, sampleRate = sampleRate)
        }
        bufferedInputs = bufferedInputs.filterKeys { cameraId ->
            sources.any { it.cameraId == cameraId }
        }.toMutableMap()
        for (cameraId in sources.map { it.cameraId }) {
            if (cameraId != null && bufferedInputs[cameraId] == null) {
                bufferedInputs[cameraId] = AudioMixerBufferedInput(sampleRate = sampleRate)
            }
        }
        updateLatency()
    }

    private fun updateLatency() {
        earliestDelay = min(sources.map { it.delay }.minOrNull() ?: 0L, 0L)
        earliestBuiltinDelay = sources.filter { it.cameraId == null }.map { it.delay }.minOrNull() ?: 0L
        latency = max(builtinInput?.requiredLatency ?: 0L, minimumLatency) - earliestDelay
    }

    private companion object {
        const val TAG = "AudioMixer"
    }
}

private fun makeBlockBuffer(sampleRate: Double, numberOfChannels: Int): MediaSample {
    val format = makePcmFormat(sampleRate = sampleRate.toInt(), channels = numberOfChannels)
    val buffer = AVAudioPCMBuffer(pcmFormat = format, frameCapacity = audioMixerFramesPerBlock)!!
    buffer.frameLength = audioMixerFramesPerBlock
    return buffer
}

private fun makeOutputs(buffer: MediaSample): MutableList<FloatArray> {
    val format = buffer.format
    val channels = if (format != null && format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
        format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
    } else {
        2
    }
    return MutableList(channels) { makeAudioMixerSamples(count = audioMixerFramesPerBlock) }
}
