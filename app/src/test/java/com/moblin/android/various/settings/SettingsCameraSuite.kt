package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val olderVersion = """
{
    "zoom": {"speed": 7, "back": [{"id": "${UUID.randomUUID()}", "name": "2x", "x": 2}]},
    "tapToFocus": true,
    "videoStabilizationMode": "Cinematic",
    "color": {"space": "P3 D65", "lutEnabled": false},
    "mirrorFrontCamera": "Off",
    "alwaysAttachCameraPreview": true,
    "alwaysAttachPhotoShoot": true,
    "cameraControlsEnabled": true,
    "fixedHorizon": true
}
"""

private fun database(json: String): Database = codableJson.decodeFromString(Database.serializer(), json)

private fun decoded(json: String): SettingsCamera = database(json).camera

private fun keys(value: Database): Set<String> = codableJson.parseToJsonElement(value.toJsonString()).jsonObject.keys

@RunWith(RobolectricTestRunner::class)
class SettingsCameraSuite {
    @Test
    fun olderVersionZoom() {
        val camera = decoded(olderVersion)
        assertEquals(7f, camera.zoom.speed)
        assertEquals(listOf(2f), camera.zoom.back.map { it.x })
    }

    @Test
    fun olderVersionColor() {
        val camera = decoded(olderVersion)
        assertEquals(SettingsColorSpace.p3D65, camera.color.space)
        assertFalse(camera.color.lutEnabled)
    }

    @Test
    fun olderVersionGeneral() {
        val camera = decoded(olderVersion)
        assertTrue(camera.tapToFocus)
        assertEquals(SettingsVideoStabilizationMode.cinematic, camera.videoStabilizationMode)
        assertEquals(SettingsMirrorFrontCamera.off, camera.mirrorFrontCamera)
        assertTrue(camera.alwaysAttachCameraPreview)
        assertTrue(camera.alwaysAttachPhotoShoot)
        assertTrue(camera.controlsEnabled)
        assertTrue(camera.fixedHorizon)
    }

    @Test
    fun olderVersionMirrorFrontCameraOnStream() {
        assertEquals(
            SettingsMirrorFrontCamera.screenOnly,
            decoded("""{"mirrorFrontCameraOnStream": false}""").mirrorFrontCamera,
        )
    }

    @Test
    fun migratedOnce() {
        val camera = decoded("""{"camera": {}, "cameraMigrated": true, "tapToFocus": true, "fixedHorizon": true}""")
        assertFalse(camera.tapToFocus)
        assertFalse(camera.fixedHorizon)
    }

    @Test
    fun olderVersionIsNotWritten() {
        val written = keys(database(olderVersion))
        assertTrue(written.contains("camera"))
        assertTrue(written.contains("cameraMigrated"))
        for (key in listOf(
            "zoom", "tapToFocus", "videoStabilizationMode", "color", "mirrorFrontCamera",
            "alwaysAttachCameraPreview", "alwaysAttachPhotoShoot", "cameraControlsEnabled",
            "fixedHorizon",
        )) {
            assertFalse(written.contains(key), key)
        }
    }

    @Test
    fun roundTrip() {
        val camera = decoded(database(olderVersion).toJsonString())
        assertTrue(camera.tapToFocus)
        assertTrue(camera.controlsEnabled)
        assertEquals(listOf(2f), camera.zoom.back.map { it.x })
    }
}
