package com.moblin.android.various.model

import com.moblin.android.localized
import com.moblin.android.media.MediaSample
import com.moblin.android.media.mobcamstream.MobcamIngestClient
import com.moblin.android.media.mobcamstream.MobcamIngestClientDelegate
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.settings.SettingsMobcamClientStream
import com.moblin.android.various.utils.isMac
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun Model.supportedMobcamStreams(): List<SettingsMobcamClientStream> {
    if (!isMac()) {
        return emptyList()
    }
    return database.mobcamClient.streams.toList()
}

fun Model.updateMobcamVideoSources() {
    videoSources.mobcam.value = supportedMobcamStreams().map { stream ->
        Camera(id = stream.id.uuidString, name = stream.camera())
    }
}

fun Model.updateMobcamVideoSourcesAndMics() {
    updateMobcamVideoSources()
    updateMobcamMics()
}

fun Model.getMobcamStream(id: UUID): SettingsMobcamClientStream? {
    return database.mobcamClient.streams.firstOrNull { stream ->
        stream.id == id
    }
}

fun Model.getMobcamStream(idString: String): SettingsMobcamClientStream? {
    return database.mobcamClient.streams.firstOrNull { stream ->
        idString == stream.id.uuidString
    }
}

fun Model.reloadMobcamClient() {
    stopMobcamClient()
    for (stream in supportedMobcamStreams()) {
        if (!stream.enabled) {
            continue
        }
        val client = MobcamIngestClient(
            cameraId = stream.id,
            serial = stream.serial,
            port = stream.port.toUShort(),
            latency = stream.latencySeconds(),
            softwareDecoding = database.ingestsSoftwareVideoDecoding,
            colorRange = this.stream.value.colorRange,
            delegate = MobcamIngestClientDelegateImpl(this),
        )
        client.start()
        ingests.mobcam.add(client)
    }
}

fun Model.stopMobcamClient() {
    for (client in ingests.mobcam) {
        client.stop()
    }
    ingests.mobcam.clear()
}

private fun Model.mobcamClientConnectedInternal(cameraId: UUID, serial: String, deviceName: String) {
    val stream = getMobcamStream(id = cameraId) ?: return
    database.mobcamClient.rememberDevice(serial = serial, name = deviceName)
    val camera = stream.camera()
    makeToast(title = localized("$camera connected"))
    media.addBufferedVideo(cameraId = cameraId, name = camera, latency = stream.latencySeconds())
    media.addBufferedAudio(cameraId = cameraId, name = camera, latency = stream.latencySeconds())
}

private fun Model.mobcamClientDisconnectedInternal(cameraId: UUID) {
    media.removeBufferedVideo(cameraId = cameraId)
    media.removeBufferedAudio(cameraId = cameraId)
    val stream = getMobcamStream(id = cameraId) ?: return
    makeToast(title = localized("${stream.camera()} disconnected"))
}

fun Model.mobcamIngestClientConnected(cameraId: UUID, serial: String, deviceName: String) {
    CoroutineScope(Dispatchers.Main.immediate).launch {
        this@mobcamIngestClientConnected.mobcamClientConnectedInternal(cameraId, serial, deviceName)
    }
}

fun Model.mobcamIngestClientDisconnected(cameraId: UUID) {
    CoroutineScope(Dispatchers.Main.immediate).launch {
        this@mobcamIngestClientDisconnected.mobcamClientDisconnectedInternal(cameraId)
    }
}

fun Model.mobcamIngestClientOnVideoBuffer(cameraId: UUID, sampleBuffer: MediaSample) {
    media.appendBufferedVideoSampleBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
}

fun Model.mobcamIngestClientOnAudioBuffer(cameraId: UUID, sampleBuffer: MediaSample) {
    media.appendBufferedAudioSampleBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
}

private class MobcamIngestClientDelegateImpl(private val model: Model) : MobcamIngestClientDelegate {
    override fun mobcamIngestClientConnected(cameraId: UUID, serial: String, deviceName: String) {
        model.mobcamIngestClientConnected(cameraId = cameraId, serial = serial, deviceName = deviceName)
    }

    override fun mobcamIngestClientDisconnected(cameraId: UUID) {
        model.mobcamIngestClientDisconnected(cameraId = cameraId)
    }

    override fun mobcamIngestClientOnVideoBuffer(cameraId: UUID, sampleBuffer: MediaSample) {
        model.mobcamIngestClientOnVideoBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
    }

    override fun mobcamIngestClientOnAudioBuffer(cameraId: UUID, sampleBuffer: MediaSample) {
        model.mobcamIngestClientOnAudioBuffer(cameraId = cameraId, sampleBuffer = sampleBuffer)
    }
}
