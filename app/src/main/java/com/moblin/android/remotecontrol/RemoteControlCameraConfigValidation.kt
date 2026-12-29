package com.moblin.android.remotecontrol

import com.moblin.android.various.settings.SettingsCamera
import com.moblin.android.various.settings.SettingsColor
import com.moblin.android.various.settings.SettingsColorLut
import com.moblin.android.various.settings.SettingsColorSpace
import com.moblin.android.various.settings.SettingsVideoStabilizationMode
import com.moblin.android.various.settings.SettingsZoom
import com.moblin.android.various.settings.SettingsZoomPreset
import com.moblin.android.various.settings.minZoomX
import java.util.UUID

data class RemoteControlCameraLimits(
    var backZoomX: ClosedFloatingPointRange<Float> = 1f..1f,
    var frontZoomX: ClosedFloatingPointRange<Float> = 1f..1f,
    var colorSpaces: List<SettingsColorSpace> = SettingsColorSpace.entries,
    var videoStabilizationModes: List<SettingsVideoStabilizationMode> = SettingsVideoStabilizationMode.entries,
    var isColorSpaceLocked: Boolean = false,
)

private fun <T> isValidChange(old: T, new: T, isValid: (T) -> Boolean): Boolean {
    return old == new || isValid(new)
}

private fun hasUniqueIds(ids: List<UUID>): Boolean {
    return ids.toSet().size == ids.size
}

fun isValidRemoteControlCameraUpdate(
    camera: SettingsCamera,
    new: SettingsCamera,
    limits: RemoteControlCameraLimits,
): Boolean {
    return isValidZoom(camera.zoom, new.zoom, limits) &&
        isValidChange(camera.videoStabilizationMode, new.videoStabilizationMode) {
            limits.videoStabilizationModes.contains(it)
        } &&
        isValidColor(camera.color, new.color, limits)
}

private fun isValidZoom(zoom: SettingsZoom, new: SettingsZoom, limits: RemoteControlCameraLimits): Boolean {
    return isValidChange(zoom.speed, new.speed) { it in 1f..10f } &&
        isValidPresets(zoom.back, new.back, limits.backZoomX) &&
        isValidPresets(zoom.front, new.front, limits.frontZoomX) &&
        isValidChange(zoom.switchToBack.x, new.switchToBack.x) { it in limits.backZoomX } &&
        isValidChange(zoom.switchToFront.x, new.switchToFront.x) { it in limits.frontZoomX }
}

private fun isValidPresets(
    presets: List<SettingsZoomPreset>,
    new: List<SettingsZoomPreset>,
    zoomX: ClosedFloatingPointRange<Float>,
): Boolean {
    return new.isNotEmpty() &&
        hasUniqueIds(new.map { it.id }) &&
        new.all { newPreset ->
            val preset = presets.firstOrNull { it.id == newPreset.id }
            preset?.x == newPreset.x || newPreset.x in minZoomX..zoomX.endInclusive
        }
}

private fun isValidColor(color: SettingsColor, new: SettingsColor, limits: RemoteControlCameraLimits): Boolean {
    return isValidChange(color.space, new.space) {
        !limits.isColorSpaceLocked && limits.colorSpaces.contains(it)
    } &&
        isValidDiskLuts(color.diskLutsCube, new.diskLutsCube) &&
        isValidDiskLuts(color.diskLutsPng, new.diskLutsPng) &&
        isValidChange(color.lut, new.lut) { lut ->
            (color.bundledLuts + new.diskLutsCube + new.diskLutsPng).any { it.id == lut }
        }
}

private fun isValidDiskLuts(luts: List<SettingsColorLut>, new: List<SettingsColorLut>): Boolean {
    return hasUniqueIds(new.map { it.id }) &&
        new.all { newLut -> luts.any { it.id == newLut.id } }
}
