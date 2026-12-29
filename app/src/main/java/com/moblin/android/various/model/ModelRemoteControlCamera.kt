package com.moblin.android.various.model

import androidx.compose.ui.graphics.Color
import com.moblin.android.common.various.RgbColor
import com.moblin.android.common.various.formatOneDecimal
import com.moblin.android.common.various.replace
import com.moblin.android.remotecontrol.RemoteControlCameraLimits
import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlCameraUpdate
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.platform.avfoundation.AVCaptureDevice
import com.moblin.android.various.settings.SettingsCamera
import com.moblin.android.various.settings.SettingsColor
import com.moblin.android.various.settings.SettingsColorLut
import com.moblin.android.various.settings.SettingsColorSpace
import com.moblin.android.various.settings.SettingsZoom
import com.moblin.android.various.settings.SettingsZoomPreset
import com.moblin.android.various.settings.SettingsZoomSwitchTo
import com.moblin.android.various.settings.videoStabilizationModes

private fun RgbColor.color(): Color =
    Color(
        red = red.toFloat() / 255f,
        green = green.toFloat() / 255f,
        blue = blue.toFloat() / 255f,
    )

private fun zoomPresetName(x: Float): String {
    return "${formatOneDecimal(x)}x".replace(".0", "")
}

private fun updateZoomPresets(presets: MutableList<SettingsZoomPreset>, new: List<SettingsZoomPreset>): Boolean {
    val changes = ChangeTracker()
    val newPresets = new.map { newPreset ->
        val preset = presets.firstOrNull { it.id == newPreset.id }
        if (preset == null) {
            changes.apply({ newPreset.name }, { newPreset.name = it }, zoomPresetName(x = newPreset.x))
            return@map newPreset
        }
        if (changes.apply({ preset.x }, { preset.x = it }, newPreset.x)) {
            preset.name = zoomPresetName(x = newPreset.x)
        }
        preset
    }
    changes.applyItems(presets, newPresets) { it.id }
    presets.clear()
    presets.addAll(newPresets)
    return changes.changed
}

private fun updateZoomSwitchTo(switchTo: SettingsZoomSwitchTo, new: SettingsZoomSwitchTo) {
    switchTo.enabled = new.enabled
    switchTo.x = new.x
}

fun Model.remoteControlGetCamera(): SettingsCamera {
    return database.camera
}

fun Model.remoteControlPatchCamera(patch: RemoteControlJsonValue): Boolean {
    val patched = remoteControlPatched(database.camera, patch) ?: return false
    return remoteControlUpdateCamera(camera = patched)
}

fun Model.remoteControlUpdateCamera(camera: SettingsCamera): Boolean {
    val new = camera
    val camera = database.camera
    if (!isValidRemoteControlCameraUpdate(camera = camera, new = new, limits = remoteControlCameraLimits())) {
        return false
    }
    updateCameraZoom(camera.zoom, new.zoom)
    val changes = ChangeTracker()
    changes.apply(
        { camera.videoStabilizationMode },
        { camera.videoStabilizationMode = it },
        new.videoStabilizationMode,
    )
    changes.apply({ camera.mirrorFrontCamera }, { camera.mirrorFrontCamera = it }, new.mirrorFrontCamera)
    changes.apply(
        { camera.alwaysAttachCameraPreview },
        { camera.alwaysAttachCameraPreview = it },
        new.alwaysAttachCameraPreview,
    )
    changes.apply(
        { camera.alwaysAttachPhotoShoot },
        { camera.alwaysAttachPhotoShoot = it },
        new.alwaysAttachPhotoShoot,
    )
    if (changes.changed) {
        attachCamera()
    }
    if (changes.apply({ camera.fixedHorizon }, { camera.fixedHorizon = it }, new.fixedHorizon)) {
        sceneUpdated()
    }
    if (changes.apply({ camera.tapToFocus }, { camera.tapToFocus = it }, new.tapToFocus) && !new.tapToFocus) {
        setAutoFocus()
    }
    if (changes.apply({ camera.controlsEnabled }, { camera.controlsEnabled = it }, new.controlsEnabled)) {
        setCameraControlsEnabled()
    }
    updateCameraColor(camera.color, new.color)
    return true
}

private fun Model.remoteControlCameraLimits(): RemoteControlCameraLimits {
    val (backMinX, backMaxX) = getMinMaxZoomX(position = AVCaptureDevice.Position.BACK)
    val (frontMinX, frontMaxX) = getMinMaxZoomX(position = AVCaptureDevice.Position.FRONT)
    return RemoteControlCameraLimits(
        backZoomX = backMinX..maxOf(backMinX, backMaxX),
        frontZoomX = frontMinX..maxOf(frontMinX, frontMaxX),
        colorSpaces = SettingsColorSpace.entries.filter {
            when (it) {
                SettingsColorSpace.hlgBt2020 -> supportsHlg
                SettingsColorSpace.appleLog -> supportsAppleLog
                SettingsColorSpace.appleLog2 -> supportsAppleLog2
                else -> true
            }
        },
        videoStabilizationModes = videoStabilizationModes,
        isColorSpaceLocked = isLive.value || isRecording.value,
    )
}

private fun Model.updateCameraZoom(zoom: SettingsZoom, new: SettingsZoom) {
    zoom.speed = new.speed
    if (updateZoomPresets(zoom.back, new.back)) {
        backZoomPresetSettingsUpdated()
    }
    if (updateZoomPresets(zoom.front, new.front)) {
        frontZoomPresetSettingUpdated()
    }
    updateZoomSwitchTo(zoom.switchToBack, new.switchToBack)
    updateZoomSwitchTo(zoom.switchToFront, new.switchToFront)
    if (zoom.backgroundColor != new.backgroundColor) {
        zoom.backgroundColor = new.backgroundColor
        zoom.backgroundColorColor = new.backgroundColor.color()
    }
}

private fun Model.updateCameraColor(color: SettingsColor, new: SettingsColor) {
    val changes = ChangeTracker()
    if (changes.apply({ color.space }, { color.space = it }, new.space)) {
        colorSpaceUpdated()
    }
    updateCameraDiskLuts(color.diskLutsCube, new.diskLutsCube) { removeLutCube(offsets = it) }
    updateCameraDiskLuts(color.diskLutsPng, new.diskLutsPng) { removeLutPng(offsets = it) }
    if (changes.apply({ color.lutEnabled }, { color.lutEnabled = it }, new.lutEnabled)) {
        lutEnabledUpdated()
    }
    if (changes.apply({ color.lut }, { color.lut = it }, new.lut)) {
        lutUpdated()
    }
}

private fun Model.updateCameraDiskLuts(
    luts: List<SettingsColorLut>,
    new: List<SettingsColorLut>,
    remove: (List<Int>) -> Unit,
) {
    for (newLut in new) {
        val lut = luts.firstOrNull { it.id == newLut.id }
        if (lut != null && lut.name != newLut.name) {
            setLutName(lut = lut, name = newLut.name)
        }
    }
    val removed = luts.indices.filter { index -> new.none { it.id == luts[index].id } }
    if (removed.isNotEmpty()) {
        remove(removed)
    }
}
