package com.moblin.android.various.model

import com.moblin.android.common.various.deepCopy
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.remotecontrol.RemoteControlIngests
import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlIngestsUpdate
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsMobcamClient
import com.moblin.android.various.settings.SettingsRistServer
import com.moblin.android.various.settings.SettingsRtmpServer
import com.moblin.android.various.settings.SettingsRtspClient
import com.moblin.android.various.settings.SettingsSrtClient
import com.moblin.android.various.settings.SettingsSrtlaServer
import com.moblin.android.various.settings.SettingsWhepClient
import com.moblin.android.various.settings.SettingsWhipServer
import com.moblin.android.various.utils.isMac
import kotlinx.serialization.serializer

private inline fun <reified T> isSame(value: T, new: T): Boolean {
    val data = runCatching { codableJson.encodeToJsonElement(serializer<T>(), value) }.getOrNull()
    val newData = runCatching { codableJson.encodeToJsonElement(serializer<T>(), new) }.getOrNull()
    if (data == null || newData == null) {
        return false
    }
    return data == newData
}

private fun running(client: SettingsSrtClient): List<List<String>> {
    return client.streams.filter { it.enabled }.map { listOf(it.id.uuidString, it.url) }
}

private fun running(client: SettingsRtspClient): List<List<String>> {
    return client.streams.filter { it.enabled }.map {
        listOf(it.id.uuidString, it.url, it.transport.rawValue, it.latency.toString())
    }
}

private fun running(client: SettingsWhepClient): List<List<String>> {
    return client.streams.filter { it.enabled }.map {
        listOf(it.id.uuidString, it.url, it.latency.toString(), it.syncTimestamps.toString())
    }
}

private fun running(client: SettingsMobcamClient): List<List<String>> {
    return client.streams.filter { it.enabled }.map {
        listOf(it.id.uuidString, it.serial, it.port.toString(), it.latency.toString())
    }
}

fun Model.remoteControlGetIngests(secrets: Boolean): RemoteControlIngests? {
    val copy = remoteControlIngests().deepCopy() ?: return null
    if (!secrets) {
        copy.removeSecrets()
    }
    return copy
}

fun Model.remoteControlPatchIngests(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
    val patched = remoteControlPatched(remoteControlIngests(), patch) ?: return false
    return remoteControlUpdateIngests(ingests = patched, secrets = secrets)
}

fun Model.remoteControlUpdateIngests(ingests: RemoteControlIngests, secrets: Boolean): Boolean {
    val new = ingests
    val old = remoteControlIngests()
    if (!secrets) {
        new.keepSecrets(from = old)
    }
    new.cleanChanges(old = old)
    new.fillInNewStreams(old = old)
    if (!isValidRemoteControlIngestsUpdate(ingests = old, new = new)) {
        return false
    }
    updateIngestsRtmpServer(new.rtmpServer)
    updateIngestsSrtlaServer(new.srtlaServer)
    updateIngestsSrtClient(new.srtClient)
    updateIngestsRistServer(new.ristServer)
    updateIngestsRtspClient(new.rtspClient)
    updateIngestsWhipServer(new.whipServer)
    updateIngestsWhepClient(new.whepClient)
    val mobcamClient = new.mobcamClient
    if (mobcamClient != null) {
        updateIngestsMobcamClient(mobcamClient)
    }
    if (database.ingestsSoftwareVideoDecoding != new.softwareVideoDecoding) {
        database.ingestsSoftwareVideoDecoding = new.softwareVideoDecoding
        reloadIngests()
    }
    return true
}

private fun Model.remoteControlIngests(): RemoteControlIngests {
    val ingests = RemoteControlIngests()
    ingests.rtmpServer = database.rtmpServer
    ingests.srtlaServer = database.srtlaServer
    ingests.srtClient = database.srtClient
    ingests.ristServer = database.ristServer
    ingests.rtspClient = database.rtspClient
    ingests.whipServer = database.whipServer
    ingests.whepClient = database.whepClient
    ingests.mobcamClient = if (isMac()) database.mobcamClient else null
    ingests.softwareVideoDecoding = database.ingestsSoftwareVideoDecoding
    return ingests
}

private fun Model.updateIngestsRtmpServer(new: SettingsRtmpServer) {
    val server = database.rtmpServer
    if (isSame(server, new)) {
        return
    }
    val reload = server.enabled || new.enabled
    if (reload) {
        stopRtmpServer()
    }
    server.enabled = new.enabled
    server.port = new.port
    server.streams = updatedItems(server.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.streamKey = newStream.streamKey
        stream.latency = newStream.latency
    }.toMutableList()
    if (reload) {
        reloadRtmpServer()
    }
    updateRtmpVideoSourcesAndMics()
}

private fun Model.updateIngestsSrtlaServer(new: SettingsSrtlaServer) {
    val server = database.srtlaServer
    if (isSame(server, new)) {
        return
    }
    val reload = server.enabled || new.enabled
    if (reload) {
        stopSrtlaServer()
    }
    server.enabled = new.enabled
    server.srtPort = new.srtPort
    server.srtlaPort = new.srtlaPort
    server.streams = updatedItems(server.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.streamId = newStream.streamId
        stream.srtPort = newStream.srtPort
    }.toMutableList()
    if (reload) {
        reloadSrtlaServer()
    }
    updateSrtlaVideoSourcesAndMics()
}

private fun Model.updateIngestsRistServer(new: SettingsRistServer) {
    val server = database.ristServer
    if (isSame(server, new)) {
        return
    }
    val reload = server.enabled || new.enabled
    if (reload) {
        stopRistServer()
    }
    server.enabled = new.enabled
    server.port = new.port
    server.streams = updatedItems(server.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.virtualDestinationPort = newStream.virtualDestinationPort
        stream.latency = newStream.latency
    }.toMutableList()
    if (reload) {
        reloadRistServer()
    }
    updateRistVideoSourcesAndMics()
}

private fun Model.updateIngestsWhipServer(new: SettingsWhipServer) {
    val server = database.whipServer
    if (isSame(server, new)) {
        return
    }
    val reload = server.enabled || new.enabled
    if (reload) {
        stopWhipServer()
    }
    server.enabled = new.enabled
    server.port = new.port
    server.streams = updatedItems(server.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.streamKey = newStream.streamKey
        stream.latency = newStream.latency
        stream.syncTimestamps = newStream.syncTimestamps
    }.toMutableList()
    if (reload) {
        reloadWhipServer()
    }
    updateWhipVideoSourcesAndMics()
}

private fun Model.updateIngestsSrtClient(new: SettingsSrtClient) {
    val client = database.srtClient
    if (isSame(client, new)) {
        return
    }
    val reload = running(client) != running(new)
    if (reload) {
        stopSrtClient()
    }
    client.streams = updatedItems(client.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.url = newStream.url
        stream.enabled = newStream.enabled
    }.toMutableList()
    if (reload) {
        reloadSrtClient()
    }
    updateSrtClientVideoSourcesAndMics()
}

private fun Model.updateIngestsRtspClient(new: SettingsRtspClient) {
    val client = database.rtspClient
    if (isSame(client, new)) {
        return
    }
    val reload = running(client) != running(new)
    if (reload) {
        stopRtspClient()
    }
    client.streams = updatedItems(client.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.url = newStream.url
        stream.enabled = newStream.enabled
        stream.latency = newStream.latency
        stream.transport = newStream.transport
    }.toMutableList()
    if (reload) {
        reloadRtspClient()
    }
    updateRtspVideoSources()
}

private fun Model.updateIngestsWhepClient(new: SettingsWhepClient) {
    val client = database.whepClient
    if (isSame(client, new)) {
        return
    }
    val reload = running(client) != running(new)
    if (reload) {
        stopWhepClient()
    }
    client.streams = updatedItems(client.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.url = newStream.url
        stream.enabled = newStream.enabled
        stream.latency = newStream.latency
        stream.syncTimestamps = newStream.syncTimestamps
    }.toMutableList()
    if (reload) {
        reloadWhepClient()
    }
    updateWhepVideoSourcesAndMics()
}

private fun Model.updateIngestsMobcamClient(new: SettingsMobcamClient) {
    val client = database.mobcamClient
    new.knownDevices = client.knownDevices
    if (isSame(client, new)) {
        return
    }
    val reload = running(client) != running(new)
    if (reload) {
        stopMobcamClient()
    }
    client.streams = updatedItems(client.streams, new.streams) { stream, newStream ->
        stream.name = newStream.name
        stream.serial = newStream.serial
        stream.port = newStream.port
        stream.enabled = newStream.enabled
        stream.latency = newStream.latency
    }.toMutableList()
    if (reload) {
        reloadMobcamClient()
    }
    updateMobcamVideoSourcesAndMics()
}
