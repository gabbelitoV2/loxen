package com.moblin.android.various.network

import com.moblin.android.localized
import com.moblin.android.various.settings.Database
import java.util.UUID

object DefaultTcpPorts {
    const val remoteControlWeb: Int = 80
    const val rtmpServer: Int = 1935
    const val remoteControlAssistant: Int = 2345
    const val moblinkStreamer: Int = 7777
    const val mobcamStream: Int = 7790
    const val whipServer: Int = 8310
    const val httpProxy: Int = 8450
}

object DefaultUdpPorts {
    const val srtServer: Int = 4000
    const val srtlaServer: Int = 5000
    const val ristServer: Int = 6500
}

sealed class UdpPortOwner {
    object Srt : UdpPortOwner()
    data class SrtStream(val id: UUID) : UdpPortOwner()
    object Srtla : UdpPortOwner()
    object Rist : UdpPortOwner()
}

fun Database.udpPortsInUseError(ports: List<Int>, owner: UdpPortOwner): String? {
    val usedPorts = mutableListOf<Int>()
    if (owner != UdpPortOwner.Srt) {
        usedPorts += srtlaServer.srtPort
    }
    for (stream in srtlaServer.streams) {
        if (owner != UdpPortOwner.SrtStream(stream.id)) {
            stream.srtPort?.let { usedPorts += it }
        }
    }
    if (owner != UdpPortOwner.Srtla) {
        usedPorts += srtlaServer.srtlaPort
        usedPorts += srtlaServer.srtlaSrtPort()
    }
    if (owner != UdpPortOwner.Rist) {
        usedPorts += ristServer.port
    }
    if (ports.any { it in usedPorts }) {
        return localized("Already in use")
    }
    return null
}

fun Database.makeUniqueSrtStreamPort(): Int {
    var port = DefaultUdpPorts.srtServer + 1
    while (udpPortsInUseError(listOf(port), UdpPortOwner.SrtStream(UUID.randomUUID())) != null) {
        port += 1
    }
    return port
}
