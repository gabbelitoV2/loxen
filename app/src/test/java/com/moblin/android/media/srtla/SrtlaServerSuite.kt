package com.moblin.android.media.srtla

import com.moblin.android.media.MediaSample
import com.moblin.android.media.haishinkit.util.Atomic
import com.moblin.android.media.srtla.server.SrtlaServer
import com.moblin.android.media.srtla.server.SrtlaServerDelegate
import com.moblin.android.platform.srt.SrtNative
import com.moblin.android.various.settings.SettingsSrtlaServer
import com.moblin.android.various.settings.SettingsSrtlaServerStream
import com.moblin.android.various.settings.SettingsStreamColorRange
import com.moblin.android.waitUntil
import org.junit.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import java.time.Duration
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private class Delegate : SrtlaServerDelegate {
    val cameraIds = Atomic<List<UUID>>(listOf())

    override fun srtlaServerOnClientStart(cameraId: UUID, name: String) {
        cameraIds.mutate { it.value = it.value + cameraId }
    }

    override fun srtlaServerOnClientStop(cameraId: UUID, name: String) {}

    override fun srtlaServerOnVideoBuffer(cameraId: UUID, sampleBuffer: MediaSample) {}

    override fun srtlaServerOnAudioBuffer(cameraId: UUID, sampleBuffer: MediaSample) {}
}

private fun makeStream(name: String, streamId: String, srtPort: Int): SettingsSrtlaServerStream {
    val stream = SettingsSrtlaServerStream()
    stream.name = name
    stream.streamId = streamId
    stream.srtPort = srtPort
    return stream
}

private fun connectWithoutStreamId(port: Int): Int? {
    val socket = SrtNative.srt_create_socket()
    val addr = SrtNative.sockaddrIn("127.0.0.1", port)
    val result = SrtNative.srt_connect(socket, addr, addr.size)
    if (result == SrtNative.SRT_ERROR) {
        SrtNative.srt_close(socket)
        return null
    }
    return socket
}

private fun srtGetsockstate(socket: Int): Int {
    val value = IntArray(1)
    val size = intArrayOf(4)
    SrtNative.srt_getsockflag(socket, SrtNative.SRTO_STATE, value, size)
    return value[0]
}

@RunWith(RobolectricTestRunner::class)
class SrtlaServerSuite {
    @Test
    fun clientsWithoutStreamIdArePickedByPort() {
        val settings = SettingsSrtlaServer()
        settings.srtPort = 24000
        settings.srtlaPort = 25000
        settings.streams = mutableListOf(
            makeStream("One", "1", 24001),
            makeStream("Two", "2", 24002),
        )
        val delegate = Delegate()
        val server = SrtlaServer(
            settings = settings,
            delegate = delegate,
            timecodesEnabled = false,
            softwareDecoding = false,
            colorRange = SettingsStreamColorRange.limited,
        )
        server.start()
        val sockets = mutableListOf<Int>()
        val cameraIds = mutableListOf<UUID>()
        for (stream in settings.streams.reversed()) {
            cameraIds.add(stream.id)
            assertTrue(waitUntil(Duration.ofSeconds(10)) {
                val socket = connectWithoutStreamId(stream.srtPort!!)
                if (socket == null) {
                    return@waitUntil false
                }
                sockets.add(socket)
                return@waitUntil true
            })
            assertTrue(waitUntil(Duration.ofSeconds(10)) { delegate.cameraIds.value == cameraIds })
            assertTrue(server.isStreamConnected(streamId = stream.streamId))
        }
        sockets.forEach { SrtNative.srt_close(it) }
        server.stop()
    }

    @Test
    fun streamWithSrtPortIsNotPickedByStreamId() {
        val settings = SettingsSrtlaServer()
        settings.srtPort = 24100
        settings.srtlaPort = 25100
        settings.streams = mutableListOf(makeStream("One", "", 24101))
        val delegate = Delegate()
        val server = SrtlaServer(
            settings = settings,
            delegate = delegate,
            timecodesEnabled = false,
            softwareDecoding = false,
            colorRange = SettingsStreamColorRange.limited,
        )
        server.start()
        var socket: Int? = null
        assertTrue(waitUntil(Duration.ofSeconds(10)) {
            socket = connectWithoutStreamId(settings.srtPort)
            socket != null
        })
        val clientSocket = assertNotNull(socket)
        assertTrue(waitUntil(Duration.ofSeconds(10)) { srtGetsockstate(clientSocket) != SrtNative.SRTS_CONNECTED })
        assertTrue(delegate.cameraIds.value.isEmpty())
        SrtNative.srt_close(clientSocket)
        server.stop()
    }
}
