package com.moblin.android.various.model

import com.moblin.android.remotecontrol.RemoteControlState
import com.moblin.android.remotecontrol.RemoteControlZoomCamera
import com.moblin.android.remotecontrol.RemoteControlZoomCameraPosition
import com.moblin.android.remotecontrol.RemoteControlZoomPreset
import com.moblin.android.various.MainTimer
import com.moblin.android.various.settings.SettingsSceneCameraPosition
import com.moblin.android.various.settings.SettingsZoomPreset
import com.moblin.android.platform.avfoundation.AVCaptureDevice
import com.moblin.android.various.utils.hasUltraWideBackCamera
import com.moblin.android.various.utils.hasUltraWideFrontCamera
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.pow
import kotlinx.coroutines.flow.MutableStateFlow

private val noBackZoomPresetId = UUID.randomUUID()
private val noFrontZoomPresetId = UUID.randomUUID()

class ZoomLevel {
    val x = MutableStateFlow(1.0f)

    fun statusText(): String {
        return String.format(Locale.US, "%.1f", x.value)
    }
}

class Zoom {
    val level = ZoomLevel()
    var xPinch: Float = 1.0f
    var backX: Float = 0.5f
    var frontX: Float = 0.5f
    var speedActive = false
    val speedTimer = MainTimer()
    val remoteControlTimer = MainTimer()
    var remoteControlTimerRunning = false
    var remoteControlPending = false
    val backPresetId = MutableStateFlow(UUID.randomUUID())
    val frontPresetId = MutableStateFlow(UUID.randomUUID())
    val hasZoom = MutableStateFlow(true)
    val backZoomPresets = MutableStateFlow<List<SettingsZoomPreset>>(emptyList())
    val frontZoomPresets = MutableStateFlow<List<SettingsZoomPreset>>(emptyList())
}

fun Model.setZoomPreset(id: UUID) {
    val preset = findZoomPreset(id)
    if (preset != null) {
        when (cameraPosition) {
            AVCaptureDevice.Position.BACK.ordinal -> setBackZoomPreset(id)
            AVCaptureDevice.Position.FRONT.ordinal -> setFrontZoomPreset(id)
            else -> {}
        }
        if (setCameraZoomX(preset.x, database.camera.zoom.speed) != null) {
            setZoomXWhenInRange(preset.x)
            when (getSelectedScene()?.videoSource?.cameraPosition) { SettingsSceneCameraPosition.backTripleLowEnergy -> attachBackTripleLowEnergyCamera(force = false); SettingsSceneCameraPosition.backDualLowEnergy -> attachBackDualLowEnergyCamera(force = false); SettingsSceneCameraPosition.backWideDualLowEnergy -> attachBackWideDualLowEnergyCamera(force = false); else -> {} }
        }
    } else {
        clearZoomPresetId()
    }
}

fun Model.setZoomX(x: Float, rate: Float? = null, setPinch: Boolean = true) {
    val newX = setCameraZoomX(x, rate)
    if (newX != null) {
        setZoomXWhenInRange(newX, setPinch)
    }
}

fun Model.setZoomXWhenInRange(x: Float, setPinch: Boolean = true) {
    when (cameraPosition) {
        AVCaptureDevice.Position.BACK.ordinal -> {
            zoom.backX = x
            updateBackZoomPresetId()
        }
        AVCaptureDevice.Position.FRONT.ordinal -> {
            zoom.frontX = x
            updateFrontZoomPresetId()
        }
        else -> {}
    }
    zoom.level.x.value = x
    remoteControlZoomChanged()
    if (isWatchLocal()) {
        sendZoomToWatch(x)
    }
    if (setPinch) {
        zoom.xPinch = zoom.level.x.value
    }
}

private fun Model.remoteControlZoomChanged() {
    if (zoom.remoteControlTimerRunning) {
        zoom.remoteControlPending = true
        return
    }
    remoteControlStateChanged(RemoteControlState(zoom = zoom.level.x.value))
    zoom.remoteControlTimerRunning = true
    zoom.remoteControlTimer.startSingleShot(timeout = 0.5) {
        zoom.remoteControlTimerRunning = false
        if (zoom.remoteControlPending) {
            zoom.remoteControlPending = false
            remoteControlZoomChanged()
        }
    }
}

fun Model.changeZoomX(amount: Float, rate: Float? = null) {
    if (!zoom.hasZoom.value) {
        return
    }
    setZoomX(zoom.xPinch * amount, rate, setPinch = false)
}

fun Model.commitZoomX(amount: Float, rate: Float? = null) {
    if (!zoom.hasZoom.value) {
        return
    }
    setZoomX(zoom.xPinch * amount, rate)
}

fun Model.setZoomSpeed(speed: Float) {
    if (!zoom.hasZoom.value) {
        return
    }
    if (abs(speed) < 0.05f) {
        stopCameraZoom()
        return
    }
    if (!zoom.speedActive) {
        zoom.speedActive = true
        clearZoomPresetId()
        zoom.speedTimer.startPeriodic(interval = 0.1) {
            updateZoomXFromCamera()
        }
    }
    val x = if (speed > 0) cameraZoomXMaximum else cameraZoomXMinimum
    setCameraZoomX(x, 0.05f + 3 * abs(speed).pow(2))
}

fun Model.stopZoomSpeed() {
    if (!zoom.speedActive) {
        return
    }
    zoom.speedActive = false
    zoom.speedTimer.stop()
    val x = stopCameraZoom()
    if (x != null) {
        setZoomXWhenInRange(x)
    }
}

private fun Model.updateZoomXFromCamera() {
    val device = cameraDevice as? AVCaptureDevice
    if (device != null) {
        zoom.level.x.value = device.videoZoomFactor * cameraZoomLevelToXScale
    }
}

private fun Model.clearZoomPresetId() {
    when (cameraPosition) {
        AVCaptureDevice.Position.BACK.ordinal -> setBackZoomPreset(noBackZoomPresetId)
        AVCaptureDevice.Position.FRONT.ordinal -> setFrontZoomPreset(noFrontZoomPresetId)
        else -> {}
    }
}

private fun Model.setBackZoomPreset(presetId: UUID) {
    if (presetId == zoom.backPresetId.value) {
        return
    }
    zoom.backPresetId.value = presetId
    if (cameraPosition == AVCaptureDevice.Position.BACK.ordinal) {
        remoteControlStateChanged(RemoteControlState(zoomPreset = presetId))
        if (isWatchLocal()) {
            sendZoomPresetToWatch()
        }
    }
}

private fun Model.setFrontZoomPreset(presetId: UUID) {
    if (presetId == zoom.frontPresetId.value) {
        return
    }
    zoom.frontPresetId.value = presetId
    if (cameraPosition == AVCaptureDevice.Position.FRONT.ordinal) {
        remoteControlStateChanged(RemoteControlState(zoomPreset = presetId))
        if (isWatchLocal()) {
            sendZoomPresetToWatch()
        }
    }
}

private fun Model.findZoomPreset(id: UUID): SettingsZoomPreset? {
    return when (cameraPosition) {
        AVCaptureDevice.Position.BACK.ordinal -> database.camera.zoom.back.firstOrNull { it.id == id }
        AVCaptureDevice.Position.FRONT.ordinal -> database.camera.zoom.front.firstOrNull { it.id == id }
        else -> null
    }
}

fun Model.backZoomPresetSettingsUpdated() {
    if (!database.camera.zoom.back.any { it.id == zoom.backPresetId.value }) {
        setBackZoomPreset(noBackZoomPresetId)
    }
    updateBackZoomPresets()
}

fun Model.frontZoomPresetSettingUpdated() {
    if (!database.camera.zoom.front.any { it.id == zoom.frontPresetId.value }) {
        setFrontZoomPreset(noFrontZoomPresetId)
    }
    updateFrontZoomPresets()
}

fun Model.updateFrontZoomPresets() {
    zoom.frontZoomPresets.value = database.camera.zoom.front.filter { showPreset(it) }
    if (cameraPosition == AVCaptureDevice.Position.FRONT.ordinal) {
        activeZoomPresetsMayHaveChanged()
    }
}

fun Model.updateBackZoomPresets() {
    zoom.backZoomPresets.value = database.camera.zoom.back.filter { showPreset(it) }
    if (cameraPosition == AVCaptureDevice.Position.BACK.ordinal) {
        activeZoomPresetsMayHaveChanged()
    }
}

fun Model.activeZoomPresetsMayHaveChanged() {
    val presets: List<SettingsZoomPreset> = when (cameraPosition) {
        AVCaptureDevice.Position.BACK.ordinal -> zoom.backZoomPresets.value
        AVCaptureDevice.Position.FRONT.ordinal -> zoom.frontZoomPresets.value
        else -> emptyList()
    }
    remoteControlStateChanged(RemoteControlState(
        zoomPreset = getRemoteControlZoomPresetId(),
        zoomCamera = makeRemoteControlZoomCamera()
    ))
    if (isWatchLocal()) {
        sendZoomPresetsToWatch(presets)
    }
}

fun Model.makeRemoteControlZoomPresets(presets: List<SettingsZoomPreset>): List<RemoteControlZoomPreset> {
    return presets.map { RemoteControlZoomPreset(it.id, it.name, it.x) }
}

fun Model.makeRemoteControlZoomCamera(): RemoteControlZoomCamera {
    val position: RemoteControlZoomCameraPosition = when (cameraPosition) {
        AVCaptureDevice.Position.FRONT.ordinal -> RemoteControlZoomCameraPosition.Front
        AVCaptureDevice.Position.BACK.ordinal -> RemoteControlZoomCameraPosition.Back
        else -> RemoteControlZoomCameraPosition.Other
    }
    return RemoteControlZoomCamera(position, cameraZoomXMinimum, cameraZoomXMaximum)
}

fun Model.getRemoteControlZoomPresetId(): UUID? {
    return when (cameraPosition) {
        AVCaptureDevice.Position.FRONT.ordinal -> zoom.frontPresetId.value
        AVCaptureDevice.Position.BACK.ordinal -> zoom.backPresetId.value
        else -> null
    }
}

fun Model.lowEnergyCameraUpdateBackZoom(force: Boolean) {
    if (force) {
        updateBackZoomSwitchTo()
    }
}

private fun Model.updateBackZoomPresetId() {
    val preset = database.camera.zoom.back.firstOrNull { it.x == zoom.backX }
    setBackZoomPreset(preset?.id ?: noBackZoomPresetId)
}

private fun Model.updateFrontZoomPresetId() {
    val preset = database.camera.zoom.front.firstOrNull { it.x == zoom.frontX }
    setFrontZoomPreset(preset?.id ?: noFrontZoomPresetId)
}

fun Model.updateBackZoomSwitchTo() {
    if (database.camera.zoom.switchToBack.enabled) {
        zoom.backX = database.camera.zoom.switchToBack.x
        updateBackZoomPresetId()
    }
}

fun Model.updateFrontZoomSwitchTo() {
    if (database.camera.zoom.switchToFront.enabled) {
        zoom.frontX = database.camera.zoom.switchToFront.x
        updateFrontZoomPresetId()
    }
}

private fun Model.factorToX(position: AVCaptureDevice.Position, factor: Float): Float {
    if (position == AVCaptureDevice.Position.BACK && hasUltraWideBackCamera) {
        return factor / 2
    } else if (position == AVCaptureDevice.Position.FRONT && hasUltraWideFrontCamera) {
        return factor / 2
    }
    return factor
}

fun Model.getMinMaxZoomX(position: AVCaptureDevice.Position): Pair<Float, Float> {
    var minX: Float
    var maxX: Float
    val camera = AVCaptureDevice.default(AVCaptureDevice.DeviceType.BUILT_IN_WIDE_ANGLE_CAMERA, position)
    if (camera != null) {
        minX = factorToX(position, camera.minAvailableVideoZoomFactor)
        maxX = factorToX(position, camera.maxAvailableVideoZoomFactor)
    } else {
        minX = 1.0f
        maxX = 1.0f
    }
    return Pair(minX, maxX)
}

fun Model.isShowingStatusZoom(): Boolean {
    return database.display.show.zoom && zoom.hasZoom.value && !isChatPhone()
}

private fun Model.showPreset(preset: SettingsZoomPreset): Boolean {
    val x = preset.x
    return x >= cameraZoomXMinimum && x <= cameraZoomXMaximum
}

fun Model.setCameraZoomX(x: Float, rate: Float? = null): Float? {
    return cameraZoomLevelToX(media.setCameraZoomLevel(cameraDevice, x / cameraZoomLevelToXScale, rate))
}

fun Model.stopCameraZoom(): Float? {
    return cameraZoomLevelToX(media.stopCameraZoomLevel(cameraDevice))
}

private fun Model.cameraZoomLevelToX(level: Float?): Float? {
    if (level != null) {
        return level * cameraZoomLevelToXScale
    }
    return null
}
