package com.moblin.android.various.network

import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsSrtlaServerStream
import org.junit.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PortsSuite {
    @Test
    fun udpPortsNotInUse() {
        val cases: List<Pair<List<Int>, UdpPortOwner>> = listOf(
            listOf(4000) to UdpPortOwner.Srt,
            listOf(4999) to UdpPortOwner.Srt,
            listOf(5001, 5002) to UdpPortOwner.Srtla,
            listOf(6500) to UdpPortOwner.Rist,
            listOf(5002) to UdpPortOwner.Rist,
        )
        for ((ports, owner) in cases) {
            assertNull(Database().udpPortsInUseError(ports = ports, owner = owner))
        }
    }

    @Test
    fun udpPortsInUse() {
        val cases: List<Pair<List<Int>, UdpPortOwner>> = listOf(
            listOf(5000) to UdpPortOwner.Srt,
            listOf(5001) to UdpPortOwner.Srt,
            listOf(6500) to UdpPortOwner.Srt,
            listOf(3999, 4000) to UdpPortOwner.Srtla,
            listOf(6500, 6501) to UdpPortOwner.Srtla,
            listOf(4000) to UdpPortOwner.Rist,
            listOf(5001) to UdpPortOwner.Rist,
        )
        for ((ports, owner) in cases) {
            assertNotNull(Database().udpPortsInUseError(ports = ports, owner = owner))
        }
    }

    @Test
    fun streamSrtPortIsInUse() {
        val owners: List<UdpPortOwner> = listOf(
            UdpPortOwner.Srt,
            UdpPortOwner.Srtla,
            UdpPortOwner.Rist,
            UdpPortOwner.SrtStream(UUID.randomUUID()),
        )
        for (owner in owners) {
            val database = Database()
            val stream = SettingsSrtlaServerStream()
            stream.srtPort = 4002
            database.srtlaServer.streams = mutableListOf(stream)
            assertNotNull(database.udpPortsInUseError(ports = listOf(4002), owner = owner))
        }
    }

    @Test
    fun streamCanKeepItsSrtPort() {
        val database = Database()
        val stream = SettingsSrtlaServerStream()
        stream.srtPort = 4002
        database.srtlaServer.streams = mutableListOf(stream)
        assertNull(
            database.udpPortsInUseError(
                ports = listOf(4002),
                owner = UdpPortOwner.SrtStream(stream.id),
            ),
        )
    }

    @Test
    fun uniqueSrtStreamPortSkipsUsedPorts() {
        val database = Database()
        assertEquals(4001, database.makeUniqueSrtStreamPort())
        val stream = SettingsSrtlaServerStream()
        stream.srtPort = 4001
        database.srtlaServer.streams = mutableListOf(stream)
        database.ristServer.port = 4002
        assertEquals(4003, database.makeUniqueSrtStreamPort())
    }
}
