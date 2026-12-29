package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun decoded(json: String): Database = codableJson.decodeFromString(Database.serializer(), json)

@RunWith(RobolectricTestRunner::class)
class SettingsAudioSuite {
    @Test
    fun bluetoothOutputOnlyIsOnByDefault() {
        assertTrue(Database().audio.bluetoothOutputOnly.value)
        assertTrue(decoded("{}").audio.bluetoothOutputOnly.value)
    }

    @Test
    fun bluetoothOutputOnlyMovesFromDebug() {
        val json = """{"debug":{"bluetoothOutputOnly":false},"audio":{"gainDb":3}}"""
        val database = decoded(json)
        assertFalse(database.audio.bluetoothOutputOnly.value)
        assertEquals(3f, database.audio.gainDb.value)
    }

    @Test
    fun bluetoothOutputOnlyIsMigratedOnce() {
        val database = Database()
        database.audio._bluetoothOutputOnly.value = false
        val migrated = decoded("""{"debug":{"bluetoothOutputOnly":false},"audio":{}}""")
        migrated.audio._bluetoothOutputOnly.value = true
        for (current in listOf(database, migrated)) {
            val stored = decoded(current.toJsonString())
            assertEquals(current.audio.bluetoothOutputOnly.value, stored.audio.bluetoothOutputOnly.value)
        }
    }
}
