package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsSrtlaServerSuite {
    @Test
    fun streamWithoutSrtPortIsLoaded() {
        val json = """{"srtPort": 4001, "streams": [{"name": "Camera", "streamId": "abc"}]}"""
        val server = codableJson.decodeFromString(SettingsSrtlaServer.serializer(), json)
        val stream = assertNotNull(server.streams.firstOrNull())
        assertEquals(4001, server.srtPort)
        assertEquals("Camera", stream.name)
        assertEquals("abc", stream.streamId)
        assertNull(stream.srtPort)
    }

    @Test
    fun streamSrtPortIsKept() {
        val stream = SettingsSrtlaServerStream()
        stream.srtPort = 4010
        val server = SettingsSrtlaServer()
        server.streams = mutableListOf(stream)
        val loaded = codableJson.decodeFromString(
            SettingsSrtlaServer.serializer(),
            codableJson.encodeToString(SettingsSrtlaServer.serializer(), server),
        )
        assertEquals(listOf<Int?>(4010), loaded.clone().streams.map { it.srtPort })
    }
}
