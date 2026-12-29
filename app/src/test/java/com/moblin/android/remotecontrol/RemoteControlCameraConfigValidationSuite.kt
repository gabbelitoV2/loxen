package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.settings.SettingsCamera
import com.moblin.android.various.settings.SettingsColorLut
import com.moblin.android.various.settings.SettingsColorLutType
import com.moblin.android.various.settings.SettingsColorSpace
import com.moblin.android.various.settings.SettingsMirrorFrontCamera
import com.moblin.android.various.settings.SettingsVideoStabilizationMode
import com.moblin.android.various.settings.SettingsZoomPreset
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private fun copy(camera: SettingsCamera): SettingsCamera =
    codableJson.decodeFromString(
        SettingsCamera.serializer(),
        codableJson.encodeToString(SettingsCamera.serializer(), camera),
    )

private fun makeCamera(): SettingsCamera {
    val camera = SettingsCamera()
    camera.zoom.back = mutableListOf(
        SettingsZoomPreset(id = UUID.randomUUID(), name = "1x", x = 1f),
        SettingsZoomPreset(id = UUID.randomUUID(), name = "20x", x = 20f),
    )
    camera.zoom.front = mutableListOf(SettingsZoomPreset(id = UUID.randomUUID(), name = "1x", x = 1f))
    camera.color.diskLutsCube = listOf(SettingsColorLut(type = SettingsColorLutType.diskCube, name = "Mine"))
    camera.color.diskLutsPng = listOf(SettingsColorLut(type = SettingsColorLutType.disk, name = "Other"))
    camera.color.lut = camera.color.bundledLuts[0].id
    return camera
}

private val limits = RemoteControlCameraLimits(
    backZoomX = 0.5f..10f,
    frontZoomX = 1f..5f,
    colorSpaces = listOf(SettingsColorSpace.srgb, SettingsColorSpace.p3D65),
    videoStabilizationModes = listOf(SettingsVideoStabilizationMode.off, SettingsVideoStabilizationMode.standard),
)

private fun isValid(used: RemoteControlCameraLimits = limits, edit: (SettingsCamera) -> Unit): Boolean {
    val camera = makeCamera()
    val new = copy(camera)
    edit(new)
    return isValidRemoteControlCameraUpdate(camera = camera, new = new, limits = used)
}

private fun newLut(): SettingsColorLut = SettingsColorLut(type = SettingsColorLutType.diskCube, name = "New")

private fun newPreset(x: Float): SettingsZoomPreset = SettingsZoomPreset(id = UUID.randomUUID(), name = "", x = x)

@RunWith(RobolectricTestRunner::class)
class RemoteControlCameraConfigValidationSuite {
    @Test
    fun unchangedIsValid() {
        assertTrue(isValid { })
    }

    @Test
    fun togglesAreValid() {
        assertTrue(
            isValid {
                it.tapToFocus = true
                it.fixedHorizon = true
                it.controlsEnabled = true
                it.mirrorFrontCamera = SettingsMirrorFrontCamera.off
                it.alwaysAttachCameraPreview = true
                it.alwaysAttachPhotoShoot = true
            },
        )
    }

    @Test
    fun zoomSpeed() {
        assertTrue(isValid { it.zoom.speed = 10f })
        assertFalse(isValid { it.zoom.speed = 0.5f })
        assertFalse(isValid { it.zoom.speed = 11f })
    }

    @Test
    fun zoomPresetX() {
        assertTrue(isValid { it.zoom.back[0].x = 10f })
        assertTrue(isValid { it.zoom.front[0].x = 0.5f })
        assertFalse(isValid { it.zoom.back[0].x = 11f })
        assertFalse(isValid { it.zoom.front[0].x = 6f })
        assertFalse(isValid { it.zoom.back[0].x = 0.4f })
    }

    @Test
    fun zoomPresetOutOfRangeIsKept() {
        assertTrue(isValid { it.zoom.back[0].x = 2f })
    }

    @Test
    fun zoomPresetsAreAddedRemovedAndMoved() {
        assertTrue(isValid { it.zoom.back.add(newPreset(3f)) })
        assertTrue(isValid { it.zoom.back.removeAt(it.zoom.back.lastIndex) })
        assertTrue(isValid { it.zoom.back.reverse() })
        assertFalse(isValid { it.zoom.back.add(newPreset(30f)) })
        assertFalse(isValid { it.zoom.front = mutableListOf() })
        assertFalse(isValid { it.zoom.back.add(it.zoom.back[0]) })
    }

    @Test
    fun zoomSwitchTo() {
        assertTrue(
            isValid {
                it.zoom.switchToBack.enabled = true
                it.zoom.switchToBack.x = 0.5f
            },
        )
        assertFalse(isValid { it.zoom.switchToBack.x = 11f })
        assertFalse(isValid { it.zoom.switchToFront.x = 0.5f })
    }

    @Test
    fun videoStabilizationMode() {
        assertTrue(isValid { it.videoStabilizationMode = SettingsVideoStabilizationMode.standard })
        assertFalse(isValid { it.videoStabilizationMode = SettingsVideoStabilizationMode.cinematic })
    }

    @Test
    fun colorSpace() {
        assertTrue(isValid { it.color.space = SettingsColorSpace.p3D65 })
        assertFalse(isValid { it.color.space = SettingsColorSpace.appleLog })
        val locked = limits.copy(isColorSpaceLocked = true)
        assertFalse(isValid(locked) { it.color.space = SettingsColorSpace.p3D65 })
        assertTrue(isValid(locked) { it.color.lutEnabled = false })
    }

    @Test
    fun lut() {
        assertTrue(isValid { it.color.lut = it.color.diskLutsCube[0].id })
        assertTrue(isValid { it.color.lut = it.color.bundledLuts[1].id })
        assertFalse(isValid { it.color.lut = UUID.randomUUID() })
        assertFalse(
            isValid {
                it.color.lut = it.color.diskLutsPng[0].id
                it.color.diskLutsPng = emptyList()
            },
        )
    }

    @Test
    fun diskLutsAreRenamedAndRemovedButNotAdded() {
        assertTrue(isValid { it.color.diskLutsCube[0].name = "Renamed" })
        assertTrue(isValid { it.color.diskLutsPng = emptyList() })
        assertFalse(isValid { it.color.diskLutsCube = it.color.diskLutsCube + newLut() })
        assertFalse(isValid { it.color.diskLutsPng = it.color.diskLutsPng + it.color.diskLutsPng[0] })
        assertFalse(isValid { it.color.diskLutsPng = it.color.diskLutsCube })
    }

    @Test
    fun patchKeepsWhatItDoesNotName() {
        val camera = makeCamera()
        val patched = assertNotNull(remoteControlPatched(camera, json("""{"zoom":{"speed":3}}""")))
        assertEquals(3f, patched.zoom.speed)
        assertEquals(camera.zoom.back.map { it.id }, patched.zoom.back.map { it.id })
        assertEquals(camera.color.lut, patched.color.lut)
        assertTrue(isValidRemoteControlCameraUpdate(camera = camera, new = patched, limits = limits))
    }

    @Test
    fun patchChangesAPresetById() {
        val camera = makeCamera()
        val ids = camera.zoom.back.map { it.id.uuidString }
        val patch = json("""{"zoom":{"back":[{"id":"${ids[0]}","x":4},{"id":"${ids[1]}"}]}}""")
        val patched = assertNotNull(remoteControlPatched(camera, patch))
        assertEquals(listOf(4f, 20f), patched.zoom.back.map { it.x })
        assertEquals(listOf("1x", "20x"), patched.zoom.back.map { it.name })
    }

    @Test
    fun requestsDecode() {
        fun decoded(text: String): RemoteControlRequest = RemoteControlRequest.fromJson(text)
        assertEquals(RemoteControlRequest.GetCamera, decoded("""{"getCamera":{}}"""))
        val update = decoded("""{"updateCamera":{"camera":{"tapToFocus":true}}}""")
            as RemoteControlRequest.UpdateCamera
        assertTrue(update.camera.tapToFocus)
        assertEquals(SettingsMirrorFrontCamera.streamAndScreen, update.camera.mirrorFrontCamera)
        val patch = decoded("""{"patchCamera":{"patch":{"tapToFocus":true}}}""") as RemoteControlRequest.PatchCamera
        assertEquals(json("""{"tapToFocus":true}"""), patch.patch)
    }
}
