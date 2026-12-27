package com.moblin.android.various.model

import com.moblin.android.localized
import com.moblin.android.media.MediaSample
import com.moblin.android.media.haishinkit.media.MacScreenCaptureContent
import com.moblin.android.media.haishinkit.media.MacScreenCaptureTarget
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsScreenCapture
import com.moblin.android.various.utils.isMac
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val mainScope = CoroutineScope(Dispatchers.Main)

private const val screenRecordingLatency = 0.1

enum class SampleBufferType {
    video,
    audioApp,
    audioMic,
}

interface SampleBufferReceiverDelegate {
    fun senderConnected()

    fun senderDisconnected()

    fun handleSampleBuffer(type: SampleBufferType, sampleBuffer: MediaSample)
}

fun Model.isScreenCaptureCamera(cameraId: CameraId): Boolean {
    return cameraId == defaultScreenCaptureCameraId.toString()
}

fun Model.isNoneCamera(cameraId: CameraId): Boolean {
    return cameraId == noneCameraId.toString()
}

fun Model.getScreenCapture(id: UUID): SettingsScreenCapture? {
    return database.screenCaptures.captures.firstOrNull { it.id == id }
}

fun Model.getScreenCapture(idString: String): SettingsScreenCapture? {
    return database.screenCaptures.captures.firstOrNull { it.id.toString() == idString }
}

fun Model.updateScreenCaptureVideoSources() {
    if (!isMac()) {
        return
    }
    videoSources.screenCapture.value = database.screenCaptures.captures.map {
        Camera(id = it.id.toString(), name = it.camera())
    }
    updateScreenCaptureMics()
    updateMacScreenCaptureMics()
}

fun Model.screenCaptureSettingsUpdated(id: UUID) {
}

fun Model.isScreenCaptureActive(id: UUID): Boolean {
    return id == defaultScreenCaptureCameraId || activeBufferedVideoIds.contains(id)
}

suspend fun Model.listScreenCaptureContent(): MacScreenCaptureContent {
    return MacScreenCaptureContent()
}

fun Model.sceneMacScreenCaptures(scene: SettingsScene, resolver: SceneResolver): List<MacScreenCaptureTarget> {
    return emptyList()
}

fun Model.updateMacScreenCaptureMics() {
}

private fun Model.handleScreenCaptureStarted(latency: Double) {
    makeToast(title = localized("Screen capture started"))
    media.addBufferedVideo(
        cameraId = defaultScreenCaptureCameraId,
        name = screenCaptureCameraName,
        latency = latency,
    )
    media.addBufferedAudio(
        cameraId = defaultScreenCaptureCameraId,
        name = screenCaptureCameraName,
        latency = latency,
    )
}

private fun Model.handleScreenCaptureStopped() {
    makeToast(title = localized("Screen capture stopped"))
    media.removeBufferedVideo(cameraId = defaultScreenCaptureCameraId)
    media.removeBufferedAudio(cameraId = defaultScreenCaptureCameraId)
}

fun Model.senderConnected() {
    mainScope.launch {
        handleScreenCaptureStarted(screenRecordingLatency)
    }
}

fun Model.senderDisconnected() {
    mainScope.launch {
        handleScreenCaptureStopped()
    }
}

fun Model.handleSampleBuffer(type: SampleBufferType, sampleBuffer: MediaSample) {
    when (type) {
        SampleBufferType.video -> media.appendBufferedVideoSampleBuffer(
            cameraId = defaultScreenCaptureCameraId,
            sampleBuffer = sampleBuffer,
        )
        SampleBufferType.audioApp -> media.appendBufferedAudioSampleBuffer(
            cameraId = defaultScreenCaptureCameraId,
            sampleBuffer = sampleBuffer,
        )
        else -> Unit
    }
}
