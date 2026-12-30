package com.moblin.android.various.settings

import com.moblin.android.common.various.RgbColor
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
    "quickButtons": {"twoColumns": false},
    "globalButtons": [{"type": "Torch", "page": 2, "enabled": false}],
    "streamButtonColor": {"red": 1, "green": 2, "blue": 3},
    "show": {"chat": false},
    "bigAudioLevelMeter": true,
    "verticalButtons": true,
    "bigButtons": true,
    "externalDisplayContent": "Chat",
    "networkInterfaceNames": [{"id": "${UUID.randomUUID()}", "interfaceName": "en5", "name": "Modem"}],
    "lowBitrateWarning": false,
    "startStopRecordingConfirmations": false,
    "vibrate": true,
    "autoRotateToPortrait": true,
    "portrait": true,
    "portraitVideoOffsetFromTop": 0.5
}
"""

private fun database(json: String): Database = codableJson.decodeFromString(Database.serializer(), json)

private fun decoded(json: String): SettingsDisplay = database(json).display

private fun keys(json: String): Set<String> = codableJson.parseToJsonElement(json).jsonObject.keys

@RunWith(RobolectricTestRunner::class)
class SettingsDisplaySuite {
    @Test
    fun olderVersionQuickButtons() {
        val display = decoded(olderVersion)
        assertFalse(display.quickButtons.twoColumns.value)
        assertEquals(listOf(SettingsQuickButtonType.torch), display.buttons.map { it.type })
        assertEquals(listOf(2), display.buttons.map { it.page.value })
        assertEquals(listOf(false), display.buttons.map { it.enabled.value })
    }

    @Test
    fun olderVersionStreamButtonColor() {
        assertEquals(RgbColor(red = 1, green = 2, blue = 3), decoded(olderVersion).streamButtonColor)
    }

    @Test
    fun olderVersionLocalOverlays() {
        val display = decoded(olderVersion)
        assertFalse(display.show.chat)
        assertTrue(display.bigAudioLevelMeter)
        assertEquals(SettingsZoomAndSceneButtonsLayout.vertical, display.zoomAndSceneButtonsLayout)
        assertTrue(display.zoomAndSceneBigButtons)
    }

    @Test
    fun olderVersionGeneral() {
        val display = decoded(olderVersion)
        assertEquals(SettingsExternalDisplayContent.chat, display.externalDisplayContent)
        assertEquals(listOf("Modem"), display.networkInterfaceNames.map { it.name })
        assertFalse(display.lowBitrateWarning)
        assertFalse(display.startStopRecordingConfirmations)
        assertTrue(display.vibrate)
        assertTrue(display.autoRotateToPortrait)
        assertTrue(display.portrait)
        assertEquals(0.5, display.portraitVideoOffsetFromTop)
    }

    @Test
    fun quickButtonIdIsNotEncoded() {
        val button = decoded(olderVersion).buttons[0]
        assertFalse(keys(codableJson.encodeToString(SettingsQuickButton.serializer(), button)).contains("id"))
    }

    @Test
    fun migratedOnce() {
        val display = decoded("""{"display": {}, "displayMigrated": true, "vibrate": true, "bigButtons": true}""")
        assertFalse(display.vibrate)
        assertFalse(display.zoomAndSceneBigButtons)
    }

    @Test
    fun olderVersionIsNotWritten() {
        val database = database(olderVersion)
        val displayKeys = keys(codableJson.encodeToString(SettingsDisplay.serializer(), database.display))
        val moved = displayKeys + listOf("globalButtons", "bigButtons")
        assertEquals(emptySet(), keys(database.toJsonString()).intersect(moved))
    }

    @Test
    fun roundTrip() {
        val display = decoded(database(olderVersion).toJsonString())
        assertTrue(display.vibrate)
        assertTrue(display.zoomAndSceneBigButtons)
        assertEquals(listOf(SettingsQuickButtonType.torch), display.buttons.map { it.type })
    }
}
