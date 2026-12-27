package com.moblin.android.view.settings.ingests.srtlaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.isValidPort
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.StatusOther
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsSrtlaServer
import com.moblin.android.various.settings.SettingsSrtlaServerStream
import com.moblin.android.view.settings.ingests.rtmpserver.IngestStreamItemView
import androidx.compose.ui.text.input.KeyboardType
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.TextEditNavigationView
import com.moblin.android.view.utils.UrlsView
import com.moblin.android.various.model.isSrtlaStreamConnected
import com.moblin.android.various.model.updateSrtlaVideoSourcesAndMics
import java.util.UUID
import com.moblin.android.various.network.UdpPortOwner
import com.moblin.android.various.network.makeUniqueSrtStreamPort
import com.moblin.android.various.network.udpPortsInUseError

enum class SrtlaStreamIdentifier {
    streamId,
    port;

    override fun toString(): String {
        return when (this) {
            streamId -> localized("Stream id")
            port -> localized("Port")
        }
    }
}

@Composable
fun SrtlaStreamIdentifierPickerView(
    identifier: MutableState<SrtlaStreamIdentifier>,
    enabled: Boolean = true,
) {
    Picker(
        title = localized("Identify by"),
        selection = identifier.value,
        options = SrtlaStreamIdentifier.entries,
        enabled = enabled,
        text = { it.toString() },
    ) {
        identifier.value = it
    }
}

fun srtlaStreamPortHelp(): String {
    return localized(
        "Only needed for cameras that cannot send a stream id. Any stream id is accepted on this port."
    )
}

fun srtlaStreamPortError(database: Database, id: UUID, value: String): String? {
    val error = isValidPort(value = value)
    if (error != null) {
        return error
    }
    return database.udpPortsInUseError(
        ports = listOf(value.toInt()),
        owner = UdpPortOwner.SrtStream(id = id),
    )
}

fun srtlaStreamIdHelp(): String {
    return localized("May only contain letters and digits.")
}

fun srtlaStreamIdError(streamId: String, existingStreamIds: List<String>): String? {
    if (!Regex("[a-zA-Z0-9]*").matches(streamId)) {
        return localized("Bad character")
    }
    if (existingStreamIds.contains(streamId)) {
        return localized("Already in use")
    }
    return null
}

private fun changeStreamId(value: String, srtlaServer: SettingsSrtlaServer): String? {
    return srtlaStreamIdError(
        streamId = value.trim(),
        existingStreamIds = srtlaServer.streams.map { it.streamId },
    )
}

private fun submitStreamId(
    value: String,
    srtlaServer: SettingsSrtlaServer,
    stream: SettingsSrtlaServerStream,
) {
    val streamId = value.trim()
    if (srtlaStreamIdError(
            streamId = streamId,
            existingStreamIds = srtlaServer.streams.map { it.streamId },
        ) != null
    ) {
        return
    }
    stream.streamId = streamId
}

private fun changeSrtPort(
    value: String,
    database: Database,
    stream: SettingsSrtlaServerStream,
): String? {
    return srtlaStreamPortError(database = database, id = stream.id, value = value)
}

private fun updateIdentifier(
    identifier: SrtlaStreamIdentifier,
    model: Model,
    stream: SettingsSrtlaServerStream,
) {
    when (identifier) {
        SrtlaStreamIdentifier.streamId -> stream.srtPort = null
        SrtlaStreamIdentifier.port -> {
            if (stream.srtPort == null) {
                stream.srtPort = model.database.makeUniqueSrtStreamPort()
            }
        }
    }
}

private fun formatSrtUrl(
    ip: String,
    stream: SettingsSrtlaServerStream,
    srtlaServer: SettingsSrtlaServer,
): String {
    val port = stream.srtPort
    if (port != null) {
        return "srt://$ip:$port"
    }
    return formatUrl(proto = "srt", ip = ip, port = srtlaServer.srtPort, stream = stream)
}

private fun formatUrl(
    proto: String,
    ip: String,
    port: Int,
    stream: SettingsSrtlaServerStream,
): String {
    var url = "$proto://$ip:$port"
    if (stream.streamId.isNotEmpty()) {
        url += "?streamid=${stream.streamId}"
    }
    return url
}

@Composable
fun SrtlaServerStreamSettingsView(
    model: Model = LocalModel.current,
    status: StatusOther,
    srtlaServer: SettingsSrtlaServer,
    stream: SettingsSrtlaServerStream,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(
        destination = {
            SrtlaServerStreamSettingsDetailView(
                model = model,
                status = status,
                srtlaServer = srtlaServer,
                stream = stream,
            )
        },
    ) {
        IngestStreamItemView(
            name = stream.name,
            connected = model.isSrtlaStreamConnected(streamId = stream.streamId),
        )
    }
}

@Composable
fun SrtlaServerStreamSettingsDetailView(
    model: Model = LocalModel.current,
    status: StatusOther,
    srtlaServer: SettingsSrtlaServer,
    stream: SettingsSrtlaServerStream,
) {
    val identifier = remember { mutableStateOf(SrtlaStreamIdentifier.streamId) }
    val lastIdentifier = remember { mutableStateOf<SrtlaStreamIdentifier?>(null) }
    LaunchedEffect(Unit) {
        identifier.value = if (stream.srtPort == null) {
            SrtlaStreamIdentifier.streamId
        } else {
            SrtlaStreamIdentifier.port
        }
    }
    LaunchedEffect(identifier.value) {
        val previous = lastIdentifier.value
        lastIdentifier.value = identifier.value
        if (previous != null && previous != identifier.value) {
            updateIdentifier(identifier = identifier.value, model = model, stream = stream)
        }
    }
    val srtPort = stream.srtPort
    Form(title = localized("Stream")) {
        Section(
            footer = localized(
                "The stream name is shown in the list of cameras in scene settings."
            ),
        ) {
            NameEditView(
                name = stream.name,
                onNameChange = {
                    stream.name = it
                    model.updateSrtlaVideoSourcesAndMics()
                },
                existingNames = srtlaServer.streams,
            )
        }
        Section(
            footer = if (srtPort != null) {
                srtlaStreamPortHelp()
            } else {
                null
            },
        ) {
            SrtlaStreamIdentifierPickerView(
                identifier = identifier,
                enabled = !srtlaServer.enabled,
            )
            if (srtPort != null) {
                TextEditNavigationView(
                    title = localized("SRT port"),
                    value = srtPort.toString(),
                    onChange = {
                        changeSrtPort(
                            value = it,
                            database = model.database,
                            stream = stream,
                        )
                    },
                    onSubmit = {
                        stream.srtPort = it.toInt()
                    },
                    keyboardType = KeyboardType.Number,
                )
            } else {
                TextEditNavigationView(
                    title = localized("Stream id"),
                    value = stream.streamId,
                    onChange = {
                        changeStreamId(value = it, srtlaServer = srtlaServer)
                    },
                    onSubmit = {
                        submitStreamId(
                            value = it,
                            srtlaServer = srtlaServer,
                            stream = stream,
                        )
                    },
                    footers = listOf(srtlaStreamIdHelp()),
                )
            }
        }
        Section(
            header = localized("Publish URLs"),
            footer = localized(
                "Enter one of the URLs into the SRT(LA) publisher device to send video " +
                    "to this stream. Usually enter the WiFi or Personal Hotspot URL."
            ),
        ) {
            UrlsView(
                status = status,
                title = localized("SRT URLs"),
                formatUrl = {
                    formatSrtUrl(ip = it, stream = stream, srtlaServer = srtlaServer)
                },
            )
            if (srtPort == null) {
                UrlsView(
                    status = status,
                    title = localized("SRTLA URLs"),
                    formatUrl = {
                        formatUrl(
                            proto = "srtla",
                            ip = it,
                            port = srtlaServer.srtlaPort,
                            stream = stream,
                        )
                    },
                )
            }
        }
    }
}
