package com.moblin.android.remotecontrol

import com.moblin.android.common.various.isValidIngestLatency
import com.moblin.android.common.various.isValidRistVirtualPort
import com.moblin.android.common.various.isValidUrl
import com.moblin.android.various.settings.SettingsMobcamClient
import com.moblin.android.various.settings.SettingsRistServer
import com.moblin.android.various.settings.SettingsRtmpServer
import com.moblin.android.various.settings.SettingsRtspClient
import com.moblin.android.various.settings.SettingsSrtClient
import com.moblin.android.various.settings.SettingsSrtlaServer
import com.moblin.android.various.settings.SettingsWhepClient
import com.moblin.android.various.settings.SettingsWhipServer
import com.moblin.android.various.utils.Identifiable
import com.moblin.android.various.utils.Named
import com.moblin.android.view.settings.ingests.srtlaserver.srtlaStreamIdError
import java.util.UUID

private fun <T> isValidStreams(streams: List<T>, new: List<T>, isValid: (T?, T) -> Boolean): Boolean
    where T : Named, T : Identifiable<UUID>
{
    return hasUniqueRemoteControlIds(new) &&
        new.all { newStream ->
            isValidRemoteControlName(newStream, new, streams) &&
                isValid(streams.firstOrNull { it.id == newStream.id }, newStream)
        }
}

private fun <T> isUniqueChange(old: List<T>, new: List<T>): Boolean {
    return old == new || new.toSet().size == new.size
}

private fun isValidLatency(old: Int?, new: Int): Boolean {
    return old == new || isValidIngestLatency(value = new.toString()) == null
}

private fun isValidStreamUrl(old: String?, new: String, allowedSchemes: List<String>): Boolean {
    return old == new || isValidUrl(value = new, allowedSchemes = allowedSchemes) == null
}

private fun udpPorts(ingests: RemoteControlIngests): List<Int> {
    return listOf(
        ingests.srtlaServer.srtPort,
        ingests.srtlaServer.srtlaPort,
        ingests.srtlaServer.srtlaSrtPort(),
        ingests.ristServer.port,
    ) + ingests.srtlaServer.streams.mapNotNull { it.srtPort }
}

private fun isValidUdpPorts(ingests: RemoteControlIngests, new: RemoteControlIngests): Boolean {
    if (new.srtlaServer.srtlaPort >= UShort.MAX_VALUE.toInt()) {
        return false
    }
    val newPorts = udpPorts(new)
    return !newPorts.contains(0) && isUniqueChange(udpPorts(ingests), newPorts)
}

private fun isValidRtmpServer(server: SettingsRtmpServer, new: SettingsRtmpServer): Boolean {
    return new.port > 0 &&
        isUniqueChange(server.streams.map { it.streamKey }, new.streams.map { it.streamKey }) &&
        isValidStreams(server.streams, new.streams) { stream, newStream ->
            isValidLatency(stream?.latency, newStream.latency)
        }
}

private fun isValidSrtlaServer(server: SettingsSrtlaServer, new: SettingsSrtlaServer): Boolean {
    return isUniqueChange(server.streams.map { it.streamId }, new.streams.map { it.streamId }) &&
        isValidStreams(server.streams, new.streams) { stream, newStream ->
            stream?.streamId == newStream.streamId ||
                srtlaStreamIdError(streamId = newStream.streamId, existingStreamIds = emptyList()) == null
        }
}

private fun isValidRistServer(server: SettingsRistServer, new: SettingsRistServer): Boolean {
    return isUniqueChange(
        server.streams.map { it.virtualDestinationPort },
        new.streams.map { it.virtualDestinationPort },
    ) &&
        isValidStreams(server.streams, new.streams) { stream, newStream ->
            isValidRistVirtualPort(value = newStream.virtualDestinationPort.toString()) == null &&
                isValidLatency(stream?.latency, newStream.latency)
        }
}

private fun isValidWhipServer(server: SettingsWhipServer, new: SettingsWhipServer): Boolean {
    return new.port > 0 &&
        isUniqueChange(server.streams.map { it.streamKey }, new.streams.map { it.streamKey }) &&
        isValidStreams(server.streams, new.streams) { stream, newStream ->
            isValidLatency(stream?.latency, newStream.latency)
        }
}

private fun isValidSrtClient(client: SettingsSrtClient, new: SettingsSrtClient): Boolean {
    return isValidStreams(client.streams, new.streams) { stream, newStream ->
        isValidStreamUrl(stream?.url, newStream.url, listOf("srt"))
    }
}

private fun isValidRtspClient(client: SettingsRtspClient, new: SettingsRtspClient): Boolean {
    return isValidStreams(client.streams, new.streams) { stream, newStream ->
        isValidStreamUrl(stream?.url, newStream.url, listOf("rtsp")) &&
            isValidLatency(stream?.latency, newStream.latency)
    }
}

private fun isValidWhepClient(client: SettingsWhepClient, new: SettingsWhepClient): Boolean {
    return isValidStreams(client.streams, new.streams) { stream, newStream ->
        isValidStreamUrl(stream?.url, newStream.url, listOf("http", "https")) &&
            isValidLatency(stream?.latency, newStream.latency)
    }
}

private fun isValidMobcamClient(client: SettingsMobcamClient?, new: SettingsMobcamClient?): Boolean {
    if (client == null || new == null) {
        return client == null && new == null
    }
    return isValidStreams(client.streams, new.streams) { stream, newStream ->
        newStream.port > 0 && isValidLatency(stream?.latency, newStream.latency)
    }
}

fun isValidRemoteControlIngestsUpdate(ingests: RemoteControlIngests, new: RemoteControlIngests): Boolean {
    return isValidUdpPorts(ingests, new) &&
        isValidRtmpServer(ingests.rtmpServer, new.rtmpServer) &&
        isValidSrtlaServer(ingests.srtlaServer, new.srtlaServer) &&
        isValidSrtClient(ingests.srtClient, new.srtClient) &&
        isValidRistServer(ingests.ristServer, new.ristServer) &&
        isValidRtspClient(ingests.rtspClient, new.rtspClient) &&
        isValidWhipServer(ingests.whipServer, new.whipServer) &&
        isValidWhepClient(ingests.whepClient, new.whepClient) &&
        isValidMobcamClient(ingests.mobcamClient, new.mobcamClient)
}
