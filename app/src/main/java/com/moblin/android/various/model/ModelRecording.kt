package com.moblin.android.various.model

import com.moblin.android.common.various.formatBytes
import com.moblin.android.common.various.noValue
import com.moblin.android.common.various.sizeFormatter
import com.moblin.android.localized
import com.moblin.android.remotecontrol.RemoteControlState
import com.moblin.android.various.settings.MacroEvent
import com.moblin.android.various.settings.SettingsColorSpace
import com.moblin.android.various.settings.SettingsMacrosEvent
import com.moblin.android.various.settings.SettingsQuickButtonType
import java.io.File
import java.time.Instant
import com.moblin.android.platform.swiftui.PublishedStateFlow as MutableStateFlow
import com.moblin.android.common.various.uptimeFormatter
import com.moblin.android.common.various.formatShortDuration
import com.moblin.android.platform.core.ContinuousClock

class RecordingProvider {
    private val _length = MutableStateFlow(noValue)

    var length: String
        get() = _length.value
        set(value) {
            _length.value = value
        }
}

class RecorderRestartBackoff {
    private var delay = 1.0
    private var restartTime: ContinuousClock.Instant? = null

    fun nextDelay(now: ContinuousClock.Instant): Double {
        val restartTime = restartTime
        if (restartTime != null && now < restartTime.advanced(bySeconds = 60.0)) {
            delay = minOf(2 * delay, 60.0)
        } else {
            delay = 1.0
        }
        this.restartTime = now.advanced(bySeconds = delay)
        return delay
    }
}

fun Model.startRecording() {
    if (isChatPhone()) {
        return
    }
    setIsRecording(value = true)
    recorderRestartBackoff = RecorderRestartBackoff()
    if (!resumeRecording()) {
        if (stream.value.recording.isDefaultRecordingPath()) {
            makeErrorToast(title = localized("Failed to start recording"))
        } else {
            makeErrorToast(
                title = localized("Failed to start recording"),
                subTitle = localized("Is the disk connected?")
            )
        }
        setIsRecording(value = false)
        return
    }
    macrosEventOccurred(MacroEvent(event = SettingsMacrosEvent.START_RECORDING))
}

fun Model.stopRecording(toastTitle: String? = null, toastSubTitle: String? = null) {
    if (!isRecording.value) {
        return
    }
    macrosEventOccurred(MacroEvent(event = SettingsMacrosEvent.STOP_RECORDING))
    setIsRecording(value = false)
    toastTitle?.let { title ->
        makeToast(title = title, subTitle = toastSubTitle)
    }
    suspendRecording().also { media.setRecordUrl(url = null) }
}

fun Model.resumeRecording(): Boolean {
    currentRecording = recordingsStorage.createRecording(recording = stream.value.recording.clone())
    if (currentRecording == null) {
        return false
    }
    media.setRecordUrl(url = currentRecording?.url()?.let { com.moblin.android.platform.Bookmark.url(it) })
    startRecorderIfNeeded()
    return true
}

fun Model.suspendRecording() {
    stopRecorderIfNeeded()
    updateRecordingLength(now = Instant.now())
    currentRecording = null
}

fun Model.startRecorderIfNeeded() {
    if (isRecorderRecording || (!isRecording.value && !stream.value.replay.enabled)) {
        return
    }
    isRecorderRecording = true
    val bitrate = stream.value.recording.videoBitrate.toInt()
    val keyFrameInterval = stream.value.recording.maxKeyFrameInterval.toInt()
    val audioBitrate = stream.value.recording.audioBitrate.toInt()
    media.startRecording(
        url = if (isRecording.value) currentRecording?.url()?.let { com.moblin.android.platform.Bookmark.url(it) } else null,
        replay = stream.value.replay.enabled,
        videoCodec = stream.value.recording.videoCodec,
        videoBitrate = if (bitrate != 0) bitrate else null,
        keyFrameInterval = if (keyFrameInterval != 0) keyFrameInterval else null,
        audioBitrate = if (audioBitrate != 0) audioBitrate else null,
        audioSampleRate = if (database.debug.audioMixer.value) database.audio
            .effectiveMixerSampleRate(codec = stream.value.audioCodec).rawValue else 48000,
        hdr = database.camera.color.space == SettingsColorSpace.hlgBt2020
    )
}

fun Model.stopRecorderIfNeeded(forceStop: Boolean = false) {
    if (!isRecorderRecording) {
        return
    }
    if (forceStop || (!isRecording.value && !stream.value.replay.enabled)) {
        media.stopRecording()
        isRecorderRecording = false
    }
}

fun Model.handleRecorderFailed() {
    val delay = recorderRestartBackoff.nextDelay(now = ContinuousClock.now).toInt()
    if (isRecording.value) {
        makeErrorToast(
            title = localized("Recording failed"),
            subTitle = localized("Restarting in ${formatShortDuration(seconds = delay)}")
        )
        suspendRecording()
    }
    stopRecorderIfNeeded(forceStop = true)
    recorderRestartTimer.startSingleShot(timeout = delay.toDouble()) {
        restartRecorderAfterFailure()
    }
}

private fun Model.restartRecorderAfterFailure() {
    if (isRecording.value && currentRecording == null && !resumeRecording()) {
        handleRecorderFailed()
    } else {
        startRecorderIfNeeded()
    }
}

fun Model.updateRecordingLength(now: Instant) {
    val current = currentRecording
    if (current != null) {
        val elapsed = uptimeFormatter.string(from = java.time.Duration.between(current.startTime, now).toMillis() / 1000.0)!!
        val url = current.url()
        val size = if (url != null) sizeFormatter.string(fromByteCount = url.length()) else "-"
        recording.length = "$elapsed ($size)"
        if (isWatchLocal()) {
            sendRecordingLengthToWatch(recordingLength = recording.length)
        }
    } else if (recording.length != noValue) {
        recording.length = noValue
        if (isWatchLocal()) {
            sendRecordingLengthToWatch(recordingLength = recording.length)
        }
    }
}

fun Model.toggleRecording() {
    if (isRecording.value) {
        stopRecording()
    } else {
        startRecording()
    }
}

fun Model.setIsRecording(value: Boolean) {
    isRecording.value = value
    updateLiveActivity()
    updateMacStatusItem()
    setQuickButton(type = SettingsQuickButtonType.values().first { it.name.equals("record", ignoreCase = true) }, isOn = value)
    updatePictureInPicture()
    if (isWatchLocal()) {
        sendIsRecordingToWatch(isRecording = isRecording)
    }
    remoteControlStateChanged(state = RemoteControlState(recording = isRecording.value))
}

fun Model.setCleanRecordings() {
    media.setCleanRecordings(enabled = stream.value.recording.cleanRecordings)
}

fun Model.isShowingStatusRecording(): Boolean {
    return isRecording.value
}
