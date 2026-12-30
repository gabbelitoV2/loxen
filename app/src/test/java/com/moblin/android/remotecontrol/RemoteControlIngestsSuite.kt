package com.moblin.android.remotecontrol

import com.moblin.android.common.various.deepCopy
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.settings.SettingsMobcamClient
import com.moblin.android.various.settings.SettingsMobcamClientStream
import com.moblin.android.various.settings.SettingsRistServerStream
import com.moblin.android.various.settings.SettingsRtmpServerStream
import com.moblin.android.various.settings.SettingsRtspClientStream
import com.moblin.android.various.settings.SettingsSrtClientStream
import com.moblin.android.various.settings.SettingsSrtlaServerStream
import com.moblin.android.various.settings.SettingsWhepClientStream
import com.moblin.android.various.settings.SettingsWhipServerStream
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private fun makeIngests(): RemoteControlIngests {
    val ingests = RemoteControlIngests()
    val rtmpStream = SettingsRtmpServerStream()
    rtmpStream.name = "Drone"
    rtmpStream.streamKey = "rtmpKey"
    val otherRtmpStream = SettingsRtmpServerStream()
    otherRtmpStream.name = "Action camera"
    otherRtmpStream.streamKey = "otherRtmpKey"
    ingests.rtmpServer.streams = mutableListOf(rtmpStream, otherRtmpStream)
    val srtlaStream = SettingsSrtlaServerStream()
    srtlaStream.streamId = "srtlaId"
    srtlaStream.srtPort = 4001
    ingests.srtlaServer.streams = mutableListOf(srtlaStream)
    val srtStream = SettingsSrtClientStream()
    srtStream.url = "srt://foo.com:4000?streamid=1"
    ingests.srtClient.streams = mutableListOf(srtStream)
    ingests.ristServer.streams = mutableListOf(SettingsRistServerStream())
    val rtspStream = SettingsRtspClientStream()
    rtspStream.url = "rtsp://user:password@192.168.1.83/stream1"
    ingests.rtspClient.streams = mutableListOf(rtspStream)
    val whipStream = SettingsWhipServerStream()
    whipStream.streamKey = "whipKey"
    ingests.whipServer.streams = mutableListOf(whipStream)
    val whepStream = SettingsWhepClientStream()
    whepStream.url = "https://foo.com/whep"
    ingests.whepClient.streams = mutableListOf(whepStream)
    ingests.mobcamClient = SettingsMobcamClient()
    ingests.mobcamClient?.streams = mutableListOf(SettingsMobcamClientStream())
    return ingests
}

private class IngestsUpdateCase(
    val testDescription: String,
    val edit: (RemoteControlIngests) -> Unit,
)

private fun rtmpStream(edit: (SettingsRtmpServerStream) -> Unit): SettingsRtmpServerStream {
    val stream = SettingsRtmpServerStream()
    stream.name = "New"
    stream.streamKey = "newKey"
    edit(stream)
    return stream
}

private val validCases = listOf(
    IngestsUpdateCase("unchanged") { },
    IngestsUpdateCase("servers enabled") {
        it.rtmpServer.enabled = true
        it.srtlaServer.enabled = true
        it.ristServer.enabled = true
        it.whipServer.enabled = true
    },
    IngestsUpdateCase("clients enabled") {
        it.srtClient.streams[0].enabled = true
        it.rtspClient.streams[0].enabled = true
        it.whepClient.streams[0].enabled = true
        it.mobcamClient!!.streams[0].enabled = true
    },
    IngestsUpdateCase("ports") {
        it.rtmpServer.port = 1936
        it.srtlaServer.srtPort = 4100
        it.srtlaServer.srtlaPort = 5100
        it.ristServer.port = 6600
        it.whipServer.port = 8311
        it.srtlaServer.streams[0].srtPort = null
    },
    IngestsUpdateCase("swapped names") {
        it.rtmpServer.streams[0].name = "Action camera"
        it.rtmpServer.streams[1].name = "Drone"
    },
    IngestsUpdateCase("new stream") { it.rtmpServer.streams.add(rtmpStream { }) },
    IngestsUpdateCase("no streams") { it.rtmpServer.streams = mutableListOf() },
    IngestsUpdateCase("lowest latency") { it.rtspClient.streams[0].latency = 5 },
    IngestsUpdateCase("highest latency") { it.rtspClient.streams[0].latency = 10000 },
)

private val invalidCases = listOf(
    IngestsUpdateCase("RTMP port 0") { it.rtmpServer.port = 0 },
    IngestsUpdateCase("WHIP port 0") { it.whipServer.port = 0 },
    IngestsUpdateCase("RIST port 0") { it.ristServer.port = 0 },
    IngestsUpdateCase("SRTLA port without a next port") { it.srtlaServer.srtlaPort = 65535 },
    IngestsUpdateCase("SRT port in use by SRTLA") { it.srtlaServer.srtPort = 5001 },
    IngestsUpdateCase("RIST port in use by a stream") { it.ristServer.port = 4001 },
    IngestsUpdateCase("stream port in use by SRT") { it.srtlaServer.streams[0].srtPort = 4000 },
    IngestsUpdateCase("empty name") { it.rtmpServer.streams[0].name = "" },
    IngestsUpdateCase("name in use") { it.rtmpServer.streams[0].name = "Action camera" },
    IngestsUpdateCase("stream key in use") { it.rtmpServer.streams[0].streamKey = "otherRtmpKey" },
    IngestsUpdateCase("id in use") { it.rtmpServer.streams[0].id = it.rtmpServer.streams[1].id },
    IngestsUpdateCase("new stream with a stream key in use") {
        it.rtmpServer.streams.add(rtmpStream { stream -> stream.streamKey = "rtmpKey" })
    },
    IngestsUpdateCase("bad stream id") { it.srtlaServer.streams[0].streamId = "a-b" },
    IngestsUpdateCase("odd virtual port") { it.ristServer.streams[0].virtualDestinationPort = 3 },
    IngestsUpdateCase("too low latency") { it.rtmpServer.streams[0].latency = 4 },
    IngestsUpdateCase("too high latency") { it.mobcamClient!!.streams[0].latency = 10001 },
    IngestsUpdateCase("SRT URL without port") { it.srtClient.streams[0].url = "srt://foo.com" },
    IngestsUpdateCase("RTSP URL with wrong scheme") { it.rtspClient.streams[0].url = "http://foo.com" },
    IngestsUpdateCase("empty WHEP URL") { it.whepClient.streams[0].url = "" },
    IngestsUpdateCase("mobcam port 0") { it.mobcamClient!!.streams[0].port = 0 },
    IngestsUpdateCase("mobcam removed") { it.mobcamClient = null },
)

@RunWith(RobolectricTestRunner::class)
class RemoteControlIngestsSuite {
    @Test
    fun validUpdate() {
        for (testCase in validCases) {
            val ingests = makeIngests()
            val new = assertNotNull(ingests.deepCopy())
            testCase.edit(new)
            assertTrue(
                isValidRemoteControlIngestsUpdate(ingests = ingests, new = new),
                message = testCase.testDescription,
            )
        }
    }

    @Test
    fun invalidUpdate() {
        for (testCase in invalidCases) {
            val ingests = makeIngests()
            val new = assertNotNull(ingests.deepCopy())
            testCase.edit(new)
            assertFalse(
                isValidRemoteControlIngestsUpdate(ingests = ingests, new = new),
                message = testCase.testDescription,
            )
        }
    }

    @Test
    fun mobcamIsRefusedWithoutMobcam() {
        val ingests = makeIngests()
        val new = assertNotNull(ingests.deepCopy())
        ingests.mobcamClient = null
        assertFalse(isValidRemoteControlIngestsUpdate(ingests = ingests, new = new))
    }

    @Test
    fun secretsAreRemoved() {
        val ingests = makeIngests()
        ingests.removeSecrets()
        assertEquals(listOf("", ""), ingests.rtmpServer.streams.map { it.streamKey })
        assertEquals(listOf(""), ingests.srtlaServer.streams.map { it.streamId })
        assertEquals(listOf(""), ingests.whipServer.streams.map { it.streamKey })
        assertEquals(listOf("srt://"), ingests.srtClient.streams.map { it.url })
        assertEquals(listOf("rtsp://"), ingests.rtspClient.streams.map { it.url })
        assertEquals(listOf("https://"), ingests.whepClient.streams.map { it.url })
        assertEquals(listOf("Drone", "Action camera"), ingests.rtmpServer.streams.map { it.name })
        assertEquals(4001, ingests.srtlaServer.streams[0].srtPort)
    }

    @Test
    fun secretsAreKept() {
        val ingests = makeIngests()
        val new = assertNotNull(ingests.deepCopy())
        new.removeSecrets()
        new.rtmpServer.streams.reverse()
        new.rtspClient.streams[0].url = "rtsp://attacker.com"
        new.keepSecrets(from = ingests)
        assertEquals(listOf("otherRtmpKey", "rtmpKey"), new.rtmpServer.streams.map { it.streamKey })
        assertEquals(listOf("srtlaId"), new.srtlaServer.streams.map { it.streamId })
        assertEquals(listOf("whipKey"), new.whipServer.streams.map { it.streamKey })
        assertEquals(listOf("srt://foo.com:4000?streamid=1"), new.srtClient.streams.map { it.url })
        assertEquals(listOf("rtsp://user:password@192.168.1.83/stream1"), new.rtspClient.streams.map { it.url })
        assertEquals(listOf("https://foo.com/whep"), new.whepClient.streams.map { it.url })
    }

    @Test
    fun changesAreCleaned() {
        val ingests = makeIngests()
        val new = assertNotNull(ingests.deepCopy())
        new.rtmpServer.streams[0].streamKey = " newRtmpKey "
        new.srtlaServer.streams[0].streamId = " newSrtlaId "
        new.whipServer.streams[0].streamKey = " newWhipKey "
        new.srtClient.streams[0].url = " SRT://foo.com:4001 "
        new.rtspClient.streams[0].url = "RTSP://foo.com/ stream2"
        new.whepClient.streams[0].url = "HTTPS://foo.com/whep2 "
        new.cleanChanges(old = ingests)
        assertEquals(listOf("newRtmpKey", "otherRtmpKey"), new.rtmpServer.streams.map { it.streamKey })
        assertEquals(listOf("newSrtlaId"), new.srtlaServer.streams.map { it.streamId })
        assertEquals(listOf("newWhipKey"), new.whipServer.streams.map { it.streamKey })
        assertEquals(listOf("srt://foo.com:4001"), new.srtClient.streams.map { it.url })
        assertEquals(listOf("rtsp://foo.com/stream2"), new.rtspClient.streams.map { it.url })
        assertEquals(listOf("https://foo.com/whep2"), new.whepClient.streams.map { it.url })
        assertTrue(isValidRemoteControlIngestsUpdate(ingests = ingests, new = new))
    }

    @Test
    fun unchangedValuesAreNotCleaned() {
        val ingests = makeIngests()
        ingests.rtmpServer.streams[0].streamKey = " rtmpKey "
        ingests.srtClient.streams[0].url = "SRT://foo.com:4000"
        val new = assertNotNull(ingests.deepCopy())
        new.cleanChanges(old = ingests)
        assertEquals(" rtmpKey ", new.rtmpServer.streams[0].streamKey)
        assertEquals("SRT://foo.com:4000", new.srtClient.streams[0].url)
    }

    @Test
    fun newStreamsAreFilledIn() {
        val ingests = makeIngests()
        ingests.rtmpServer.streams[0].streamKey = ""
        val new = assertNotNull(ingests.deepCopy())
        new.rtmpServer.streams.add(
            rtmpStream {
                it.name = ""
                it.streamKey = ""
            },
        )
        new.fillInNewStreams(old = ingests)
        assertTrue(new.rtmpServer.streams[0].streamKey.isEmpty())
        assertEquals(SettingsRtmpServerStream.baseName, new.rtmpServer.streams[2].name)
        assertTrue(new.rtmpServer.streams[2].streamKey.isNotEmpty())
        assertTrue(isValidRemoteControlIngestsUpdate(ingests = ingests, new = new))
    }

    @Test
    fun patchKeepsWhatItDoesNotName() {
        val ingests = makeIngests()
        val ids = ingests.rtmpServer.streams.map { it.id.uuidString }
        val patch = json(
            """{"rtmpServer":{"enabled":true,"streams":[{"id":"${ids[0]}","latency":500},{"id":"${ids[1]}"}]}}""",
        )
        val patched = assertNotNull(remoteControlPatched(ingests, patch))
        assertTrue(patched.rtmpServer.enabled)
        assertEquals(listOf(500, 2000), patched.rtmpServer.streams.map { it.latency })
        assertEquals(listOf("rtmpKey", "otherRtmpKey"), patched.rtmpServer.streams.map { it.streamKey })
        assertEquals(4001, patched.srtlaServer.streams[0].srtPort)
        assertEquals(1, patched.mobcamClient?.streams?.size)
    }

    @Test
    fun patchClearsAStreamPort() {
        val ingests = makeIngests()
        val id = ingests.srtlaServer.streams[0].id.uuidString
        val patch = json("""{"srtlaServer":{"streams":[{"id":"$id","srtPort":null}]}}""")
        val patched = assertNotNull(remoteControlPatched(ingests, patch))
        assertNull(patched.srtlaServer.streams[0].srtPort)
        assertEquals("srtlaId", patched.srtlaServer.streams[0].streamId)
    }

    @Test
    fun patchWithAnUnknownValueIsRefused() {
        val ingests = makeIngests()
        assertNull(remoteControlPatched(ingests, json("""{"rtmpServer":{"port":70000}}""")))
        assertNull(remoteControlPatched(ingests, json("""{"rtmpServer":{"enabled":"yes"}}""")))
        assertNull(remoteControlPatched(ingests, json("""{"bogus":true}""")))
    }

    @Test
    fun requestsDecode() {
        fun decoded(text: String): RemoteControlRequest = RemoteControlRequest.fromJson(text)
        val get = decoded("""{"getIngests":{"secrets":true}}""") as RemoteControlRequest.GetIngests
        assertTrue(get.secrets)
        assertFailsWith<Exception> { decoded("""{"getIngests":{}}""") }
        val update = decoded("""{"updateIngests":{"ingests":{"rtmpServer":{"enabled":true}},"secrets":false}}""")
            as RemoteControlRequest.UpdateIngests
        assertFalse(update.secrets)
        assertTrue(update.ingests.rtmpServer.enabled)
        assertEquals(1935, update.ingests.rtmpServer.port)
        assertNull(update.ingests.mobcamClient)
        val patch = decoded("""{"patchIngests":{"patch":{"softwareVideoDecoding":true},"secrets":true}}""")
            as RemoteControlRequest.PatchIngests
        assertTrue(patch.secrets)
        assertEquals(json("""{"softwareVideoDecoding":true}"""), patch.patch)
    }
}
