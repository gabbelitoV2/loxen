package com.moblin.android.remotecontrol

import com.moblin.android.common.various.cleanUrl
import com.moblin.android.common.various.trim
import com.moblin.android.localized
import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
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
import com.moblin.android.various.utils.makeUniqueName
import com.moblin.android.various.utils.randomHumanString
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable(with = RemoteControlIngests.Serializer::class)
class RemoteControlIngests {
    var rtmpServer: SettingsRtmpServer = SettingsRtmpServer()
    var srtlaServer: SettingsSrtlaServer = SettingsSrtlaServer()
    var srtClient: SettingsSrtClient = SettingsSrtClient()
    var ristServer: SettingsRistServer = SettingsRistServer()
    var rtspClient: SettingsRtspClient = SettingsRtspClient()
    var whipServer: SettingsWhipServer = SettingsWhipServer()
    var whepClient: SettingsWhepClient = SettingsWhepClient()
    var mobcamClient: SettingsMobcamClient? = null
    var softwareVideoDecoding: Boolean = false

    fun encode(): JsonObject = encodeContainer {
        encode("rtmpServer", rtmpServer)
        encode("srtlaServer", srtlaServer)
        encode("srtClient", srtClient)
        encode("ristServer", ristServer)
        encode("rtspClient", rtspClient)
        encode("whipServer", whipServer)
        encode("whepClient", whepClient)
        encode("mobcamClient", mobcamClient)
        encode("softwareVideoDecoding", softwareVideoDecoding)
    }

    fun removeSecrets() {
        for (stream in rtmpServer.streams) {
            stream.streamKey = ""
        }
        for (stream in srtlaServer.streams) {
            stream.streamId = ""
        }
        for (stream in whipServer.streams) {
            stream.streamKey = ""
        }
        for (stream in srtClient.streams) {
            stream.url = secretsRemoved(url = stream.url)
        }
        for (stream in rtspClient.streams) {
            stream.url = secretsRemoved(url = stream.url)
        }
        for (stream in whepClient.streams) {
            stream.url = secretsRemoved(url = stream.url)
        }
    }

    fun keepSecrets(from: RemoteControlIngests) {
        for (stream in rtmpServer.streams) {
            stream.streamKey = findItem(from.rtmpServer.streams, stream.id)?.streamKey ?: ""
        }
        for (stream in srtlaServer.streams) {
            stream.streamId = findItem(from.srtlaServer.streams, stream.id)?.streamId ?: ""
        }
        for (stream in whipServer.streams) {
            stream.streamKey = findItem(from.whipServer.streams, stream.id)?.streamKey ?: ""
        }
        for (stream in srtClient.streams) {
            stream.url = findItem(from.srtClient.streams, stream.id)?.url ?: ""
        }
        for (stream in rtspClient.streams) {
            stream.url = findItem(from.rtspClient.streams, stream.id)?.url ?: ""
        }
        for (stream in whepClient.streams) {
            stream.url = findItem(from.whepClient.streams, stream.id)?.url ?: ""
        }
    }

    fun cleanChanges(old: RemoteControlIngests) {
        for (stream in rtmpServer.streams) {
            val oldStream = findItem(old.rtmpServer.streams, stream.id)
            stream.streamKey = trimmed(stream.streamKey, oldStream?.streamKey)
        }
        for (stream in srtlaServer.streams) {
            val oldStream = findItem(old.srtlaServer.streams, stream.id)
            stream.streamId = trimmed(stream.streamId, oldStream?.streamId)
        }
        for (stream in whipServer.streams) {
            val oldStream = findItem(old.whipServer.streams, stream.id)
            stream.streamKey = trimmed(stream.streamKey, oldStream?.streamKey)
        }
        for (stream in srtClient.streams) {
            stream.url = cleaned(stream.url, findItem(old.srtClient.streams, stream.id)?.url)
        }
        for (stream in rtspClient.streams) {
            stream.url = cleaned(stream.url, findItem(old.rtspClient.streams, stream.id)?.url)
        }
        for (stream in whepClient.streams) {
            stream.url = cleaned(stream.url, findItem(old.whepClient.streams, stream.id)?.url)
        }
    }

    fun fillInNewStreams(old: RemoteControlIngests) {
        for (stream in rtmpServer.streams.filter { findItem(old.rtmpServer.streams, it.id) == null }) {
            stream.streamKey = filledIn(stream.streamKey)
            stream.name = filledIn(stream.name, rtmpServer.streams)
        }
        for (stream in srtlaServer.streams.filter { findItem(old.srtlaServer.streams, it.id) == null }) {
            stream.streamId = filledIn(stream.streamId)
            stream.name = filledIn(stream.name, srtlaServer.streams)
        }
        for (stream in whipServer.streams.filter { findItem(old.whipServer.streams, it.id) == null }) {
            stream.streamKey = filledIn(stream.streamKey)
            stream.name = filledIn(stream.name, whipServer.streams)
        }
        for (stream in ristServer.streams.filter { findItem(old.ristServer.streams, it.id) == null }) {
            stream.name = filledIn(stream.name, ristServer.streams)
        }
        for (stream in srtClient.streams.filter { findItem(old.srtClient.streams, it.id) == null }) {
            stream.name = filledIn(stream.name, srtClient.streams)
        }
        for (stream in rtspClient.streams.filter { findItem(old.rtspClient.streams, it.id) == null }) {
            stream.name = filledIn(stream.name, rtspClient.streams)
        }
        for (stream in whepClient.streams.filter { findItem(old.whepClient.streams, it.id) == null }) {
            stream.name = filledIn(stream.name, whepClient.streams)
        }
        val mobcamClient = mobcamClient
        if (mobcamClient != null) {
            val oldStreams = old.mobcamClient?.streams ?: emptyList()
            for (stream in mobcamClient.streams.filter { findItem(oldStreams, it.id) == null }) {
                stream.name = filledIn(stream.name, mobcamClient.streams)
            }
        }
    }

    private fun secretsRemoved(url: String): String {
        val index = url.indexOf("://")
        if (index == -1) {
            return ""
        }
        return url.substring(0, index + 3)
    }

    private fun trimmed(secret: String, old: String?): String {
        return if (secret == old) secret else secret.trim()
    }

    private fun cleaned(url: String, old: String?): String {
        return if (url == old) url else cleanUrl(url)
    }

    private fun filledIn(secret: String): String {
        return secret.ifEmpty { randomHumanString() }
    }

    private fun filledIn(name: String, streams: List<Named>): String {
        return name.ifEmpty { makeUniqueName(name = localized("My stream"), existingNames = streams) }
    }

    private fun <T : Identifiable<UUID>> findItem(items: List<T>, id: UUID): T? {
        return items.firstOrNull { it.id == id }
    }

    companion object {
        fun decode(container: JsonObject): RemoteControlIngests {
            val ingests = RemoteControlIngests()
            ingests.rtmpServer = container.decode("rtmpServer", SettingsRtmpServer.serializer(), SettingsRtmpServer())
            ingests.srtlaServer =
                container.decode("srtlaServer", SettingsSrtlaServer.serializer(), SettingsSrtlaServer())
            ingests.srtClient = container.decode("srtClient", SettingsSrtClient.serializer(), SettingsSrtClient())
            ingests.ristServer = container.decode("ristServer", SettingsRistServer.serializer(), SettingsRistServer())
            ingests.rtspClient = container.decode("rtspClient", SettingsRtspClient.serializer(), SettingsRtspClient())
            ingests.whipServer = container.decode("whipServer", SettingsWhipServer.serializer(), SettingsWhipServer())
            ingests.whepClient = container.decode("whepClient", SettingsWhepClient.serializer(), SettingsWhepClient())
            ingests.mobcamClient = container.decode<SettingsMobcamClient?>("mobcamClient", null)
            ingests.softwareVideoDecoding = container.decode("softwareVideoDecoding", false)
            return ingests
        }
    }

    object Serializer : KSerializer<RemoteControlIngests> by JsonObjectSerializer(
        "RemoteControlIngests",
        { it.encode() },
        { decode(it) },
    )
}
