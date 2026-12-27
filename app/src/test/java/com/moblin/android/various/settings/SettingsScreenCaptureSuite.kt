package com.moblin.android.various.settings

import com.moblin.android.media.haishinkit.media.MacScreenCaptureTargetKind
import com.moblin.android.media.haishinkit.media.MacScreenCaptureWindow
import com.moblin.android.media.haishinkit.media.findMacScreenCaptureWindow
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.various.model.defaultScreenCaptureCameraId
import java.util.UUID
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val safari = "com.apple.Safari"
private val notes = "com.apple.Notes"

private val windows = listOf(
    MacScreenCaptureWindow(
        id = 1,
        bundleIdentifier = notes,
        applicationName = "Notes",
        title = "Notes",
    ),
    MacScreenCaptureWindow(
        id = 2,
        bundleIdentifier = safari,
        applicationName = "Safari",
        title = "Apple",
    ),
    MacScreenCaptureWindow(
        id = 3,
        bundleIdentifier = safari,
        applicationName = "Safari",
        title = "Moblin",
    ),
)

data class FindWindowCase(
    val testDescription: String,
    val bundleIdentifier: String,
    val id: Int,
    val index: Int?,
)

@RunWith(RobolectricTestRunner::class)
class SettingsScreenCaptureSuite {
    @Test
    fun videoSourceKeepsScreenCaptureId() {
        val id = UUID.randomUUID()
        val widget = SettingsWidgetVideoSource()
        widget.videoSource = widget.videoSource.copy(
            cameraPosition = SettingsSceneCameraPosition.screenCapture,
            screenCaptureCameraId = id,
        )
        val decoded = SettingsWidgetVideoSource.decode(widget.encode())
        assertEquals(SettingsSceneCameraPosition.screenCapture, decoded.videoSource.cameraPosition)
        assertEquals(id, decoded.videoSource.screenCaptureCameraId)
    }

    @Test
    fun videoSourceWithoutScreenCaptureIdIsDefaultScreenCapture() {
        val json = """{"cameraPosition": "Screen capture"}"""
        val widget = SettingsWidgetVideoSource.decode(codableJson.parseToJsonElement(json).jsonObject)
        assertEquals(SettingsSceneCameraPosition.screenCapture, widget.videoSource.cameraPosition)
        assertEquals(defaultScreenCaptureCameraId, widget.videoSource.screenCaptureCameraId)
    }

    @Test
    fun emptyScreenCaptureDecodesToDefaults() {
        val screenCapture = SettingsScreenCapture.decode(codableJson.parseToJsonElement("{}").jsonObject)
        assertEquals(SettingsScreenCapture.baseName, screenCapture.name)
        assertEquals(SettingsScreenCaptureType.display, screenCapture.type)
        assertEquals("", screenCapture.bundleIdentifier)
        assertEquals(0u, screenCapture.windowId)
        assertEquals("", screenCapture.windowTitle)
        assertTrue(screenCapture.showCursor)
    }

    @Test
    fun unknownScreenCaptureTypeDecodesToDisplay() {
        val json = """{"type": "Region"}"""
        val screenCapture = SettingsScreenCapture.decode(codableJson.parseToJsonElement(json).jsonObject)
        assertEquals(SettingsScreenCaptureType.display, screenCapture.type)
    }

    @Test
    fun windowScreenCaptureTarget() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.type = SettingsScreenCaptureType.window
        screenCapture.bundleIdentifier = safari
        screenCapture.windowId = 3u
        assertEquals(
            MacScreenCaptureTargetKind.Window(bundleIdentifier = safari, id = 3),
            screenCapture.toTarget()?.kind,
        )
    }

    @Test
    fun windowScreenCaptureIsRestored() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.type = SettingsScreenCaptureType.window
        screenCapture.bundleIdentifier = safari
        screenCapture.applicationName = "Safari"
        screenCapture.windowId = 3u
        screenCapture.windowTitle = "Moblin"
        val decoded = SettingsScreenCapture.decode(screenCapture.encode())
        assertEquals(
            MacScreenCaptureTargetKind.Window(bundleIdentifier = safari, id = 3),
            decoded.toTarget()?.kind,
        )
    }

    @Test
    fun displayScreenCaptureIsRestored() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.displayUuid = "37D8832A-2D66-02CA-B9F7-8F30A301B230"
        val decoded = SettingsScreenCapture.decode(screenCapture.encode())
        assertEquals(
            MacScreenCaptureTargetKind.Display(uuid = "37D8832A-2D66-02CA-B9F7-8F30A301B230"),
            decoded.toTarget()?.kind,
        )
    }

    @Test
    fun applicationScreenCaptureIsRestored() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.type = SettingsScreenCaptureType.application
        screenCapture.bundleIdentifier = safari
        val decoded = SettingsScreenCapture.decode(screenCapture.encode())
        assertEquals(
            MacScreenCaptureTargetKind.Application(bundleIdentifier = safari),
            decoded.toTarget()?.kind,
        )
    }

    @Test
    fun setTypeClearsTarget() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.type = SettingsScreenCaptureType.window
        screenCapture.bundleIdentifier = safari
        screenCapture.windowId = 3u
        screenCapture.setType(SettingsScreenCaptureType.application)
        assertNull(screenCapture.toTarget())
    }

    @Test
    fun hiddenCursorScreenCaptureTarget() {
        val screenCapture = SettingsScreenCapture()
        screenCapture.displayUuid = "37D8832A-2D66-02CA-B9F7-8F30A301B230"
        screenCapture.showCursor = false
        val decoded = SettingsScreenCapture.decode(screenCapture.encode())
        assertEquals(false, decoded.toTarget()?.showCursor)
    }

    @Test
    fun findWindow() {
        val testCases = listOf(
            FindWindowCase(
                testDescription = "Window match",
                bundleIdentifier = safari,
                id = 3,
                index = 2,
            ),
            FindWindowCase(
                testDescription = "No window when window is gone",
                bundleIdentifier = safari,
                id = 4,
                index = null,
            ),
            FindWindowCase(
                testDescription = "Window in other application",
                bundleIdentifier = safari,
                id = 1,
                index = null,
            ),
            FindWindowCase(
                testDescription = "Application without windows",
                bundleIdentifier = "com.apple.Music",
                id = 1,
                index = null,
            ),
        )
        for (testCase in testCases) {
            assertEquals(
                testCase.index,
                findMacScreenCaptureWindow(
                    windows = windows,
                    bundleIdentifier = testCase.bundleIdentifier,
                    id = testCase.id,
                ),
                testCase.testDescription,
            )
        }
    }
}
