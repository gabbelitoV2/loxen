package com.moblin.android.view.settings.ingests.srtlaserver

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.isValidPort
import com.moblin.android.common.various.isValidSrtlaPort
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.LocalTint
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsSrtlaServer
import com.moblin.android.various.settings.SettingsSrtlaServerStream
import com.moblin.android.various.utils.randomHumanString
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameSectionView
import com.moblin.android.view.utils.FormFieldError
import com.moblin.android.view.utils.InfoBannerView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextEditNavigationView
import com.moblin.android.view.utils.makeCreateName
import com.moblin.android.view.utils.nameInUseError
import com.moblin.android.various.model.reloadSrtlaServer
import com.moblin.android.various.model.srtlaServerEnabled
import com.moblin.android.various.model.updateSrtlaVideoSourcesAndMics
import java.util.UUID
import com.moblin.android.various.network.UdpPortOwner
import com.moblin.android.various.network.makeUniqueSrtStreamPort
import com.moblin.android.various.network.udpPortsInUseError

@Composable
private fun CreateSrtlaServerStreamView(
    model: Model = LocalModel.current,
    srtlaServer: SettingsSrtlaServer,
    presenting: MutableState<Boolean>,
) {
    val existingNames = remember { mutableStateOf<List<String>>(emptyList()) }
    val name = remember { mutableStateOf("") }
    val streamId = remember { mutableStateOf("") }
    val existingStreamIds = remember { mutableStateOf<List<String>>(emptyList()) }
    val identifier = remember { mutableStateOf(SrtlaStreamIdentifier.streamId) }
    val srtPort = remember { mutableStateOf("") }

    fun idError(): String? {
        return srtlaStreamIdError(streamId = streamId.value.trim(), existingStreamIds = existingStreamIds.value)
    }

    fun portError(): String? {
        return srtlaStreamPortError(
            database = model.database,
            id = UUID.randomUUID(),
            value = srtPort.value.trim(),
        )
    }

    fun identifierError(): String? {
        return when (identifier.value) {
            SrtlaStreamIdentifier.streamId -> idError()
            SrtlaStreamIdentifier.port -> portError()
        }
    }

    fun makeUniqueStreamId(): String {
        while (true) {
            val candidate = randomHumanString()
            if (!existingStreamIds.value.contains(candidate)) {
                return candidate
            }
        }
    }

    fun create() {
        val stream = SettingsSrtlaServerStream()
        stream.name = makeCreateName(
            name = name.value,
            baseName = SettingsSrtlaServerStream.baseName,
            existingNames = srtlaServer.streams,
        )
        when (identifier.value) {
            SrtlaStreamIdentifier.streamId -> {
                stream.streamId = streamId.value.trim()
            }
            SrtlaStreamIdentifier.port -> {
                stream.streamId = makeUniqueStreamId()
                stream.srtPort = srtPort.value.trim().toInt()
            }
        }
        srtlaServer.streams.add(stream)
        model.updateSrtlaVideoSourcesAndMics()
        presenting.value = false
    }

    Form(
        title = localized("Create stream"),
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        CreateNameSectionView(
            name = name,
            baseName = SettingsSrtlaServerStream.baseName,
            existingNames = existingNames.value,
        )
        Section {
            SrtlaStreamIdentifierPickerView(identifier = identifier)
        }
        when (identifier.value) {
            SrtlaStreamIdentifier.streamId -> {
                Section(
                    header = localized("Stream id"),
                    footerContent = {
                        Column(horizontalAlignment = Alignment.Start) {
                            FormFieldError(error = idError() ?: "")
                            Text(srtlaStreamIdHelp())
                        }
                    },
                ) {
                    FormRow {
                        BasicTextField(
                            value = streamId.value,
                            onValueChange = { streamId.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = formBodyStyle.copy(color = formPalette().label),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                autoCorrectEnabled = false,
                                keyboardType = KeyboardType.Text,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(formPalette().accent),
                        )
                    }
                }
            }
            SrtlaStreamIdentifier.port -> {
                Section(
                    header = localized("SRT port"),
                    footerContent = {
                        Column(horizontalAlignment = Alignment.Start) {
                            FormFieldError(error = portError() ?: "")
                            Text(srtlaStreamPortHelp())
                        }
                    },
                ) {
                    FormRow {
                        BasicTextField(
                            value = srtPort.value,
                            onValueChange = { srtPort.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = formBodyStyle.copy(color = formPalette().label),
                            keyboardOptions = KeyboardOptions(
                                autoCorrectEnabled = false,
                                keyboardType = KeyboardType.Number,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(formPalette().accent),
                        )
                    }
                }
            }
        }
        Section {
            val createEnabled = nameInUseError(
                name = name.value.trim(),
                existingNames = existingNames.value,
            ) == null && identifierError() == null
            CompositionLocalProvider(
                LocalTint provides (if (createEnabled) formPalette().accent else formPalette().gray),
            ) {
                TextButtonView(title = localized("Create")) {
                    if (createEnabled) {
                        create()
                    }
                }
            }
        }
        DisposableEffect(Unit) {
            existingNames.value = srtlaServer.streams.map { it.name }
            existingStreamIds.value = srtlaServer.streams.map { it.streamId }
            streamId.value = makeUniqueStreamId()
            srtPort.value = model.database.makeUniqueSrtStreamPort().toString()
            onDispose {}
        }
    }
}

private fun changeSrtPort(model: Model, value: String): String? {
    isValidPort(value = value)?.let { return it }
    val port = value.toIntOrNull() ?: return null
    return model.database.udpPortsInUseError(ports = listOf(port), owner = UdpPortOwner.Srt)
}

private fun changeSrtlaPort(model: Model, value: String): String? {
    isValidSrtlaPort(value = value)?.let { return it }
    val port = value.toIntOrNull() ?: return null
    return model.database.udpPortsInUseError(ports = listOf(port, port + 1), owner = UdpPortOwner.Srtla)
}

private fun submitSrtPort(srtlaServer: SettingsSrtlaServer, model: Model, value: String) {
    val port = value.toIntOrNull() ?: return
    if (port !in 0..65535) {
        return
    }
    srtlaServer.srtPort = port
    model.reloadSrtlaServer()
}

private fun submitSrtlaPort(srtlaServer: SettingsSrtlaServer, model: Model, value: String) {
    val port = value.toIntOrNull() ?: return
    if (port !in 0..65535) {
        return
    }
    srtlaServer.srtlaPort = port
    model.reloadSrtlaServer()
}

private fun status(srtlaServer: SettingsSrtlaServer): String {
    return if (srtlaServer.enabled) {
        srtlaServer.streams.count().toString()
    } else {
        "0"
    }
}

private fun deleteStream(srtlaServer: SettingsSrtlaServer, model: Model, indexes: List<Int>) {
    indexes.sortedDescending().forEach { index ->
        if (index in srtlaServer.streams.indices) {
            srtlaServer.streams.removeAt(index)
        }
    }
    model.reloadSrtlaServer()
    model.updateSrtlaVideoSourcesAndMics()
}

@Composable
fun SrtlaServerSettingsView(
    model: Model = LocalModel.current,
    srtlaServer: SettingsSrtlaServer,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(destination = { SrtlaServerSettingsForm(model = model, srtlaServer = srtlaServer) }) {
        Text(localized("SRT(LA) server"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status(srtlaServer))
    }
}

@Composable
fun SrtlaServerSettingsForm(
    model: Model = LocalModel.current,
    srtlaServer: SettingsSrtlaServer,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = localized("SRT(LA) server")) {
        Section {
            Toggle(localized("Enabled"), isOn = srtlaServer.enabled) { enabled ->
                srtlaServer.enabled = enabled
                model.reloadSrtlaServer()
            }
        }
        if (srtlaServer.enabled) {
            InfoBannerView(text = localized("Disable the SRT(LA) server to change its settings."))
        }
        Section(
            footer = localized("The UDP port the SRT(LA) server listens for SRT publishers on."),
        ) {
            TextEditNavigationView(
                title = localized("SRT port"),
                value = srtlaServer.srtPort.toString(),
                onChange = { value -> changeSrtPort(model, value) },
                onSubmit = { value -> submitSrtPort(srtlaServer, model, value) },
                keyboardType = KeyboardType.Number,
            )
        }
        Section(
            footerContent = {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(localized("The UDP port the SRT(LA) server listens for SRTLA publishers on."))
                    Text("")
                    Text("The UDP port ${srtlaServer.srtlaSrtPort()} will also be used.")
                }
            },
        ) {
            TextEditNavigationView(
                title = localized("SRTLA port"),
                value = srtlaServer.srtlaPort.toString(),
                onChange = { value -> changeSrtlaPort(model, value) },
                onSubmit = { value -> submitSrtlaPort(srtlaServer, model, value) },
                keyboardType = KeyboardType.Number,
            )
        }
        Section(
            header = localized("Streams"),
            footerContent = {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(localized("Each stream can receive video from one SRT(LA) publisher."))
                    Text("")
                    SwipeLeftToDeleteHelpView(kind = localized("a stream"))
                }
            },
        ) {
            ForEach(
                srtlaServer.streams,
                id = { it.id },
                onDelete = if (!model.srtlaServerEnabled()) {
                    { offsets -> deleteStream(srtlaServer, model, offsets.toList()) }
                } else {
                    null
                },
            ) { stream ->
                ContextMenuDeleteButton(
                    disabled = model.srtlaServerEnabled(),
                    action = {
                        val index = srtlaServer.streams.indexOfFirst { it.id == stream.id }
                        if (index != -1) {
                            deleteStream(srtlaServer, model, listOf(index))
                        }
                    },
                ) {
                    SrtlaServerStreamSettingsView(
                        status = model.statusOther,
                        srtlaServer = srtlaServer,
                        stream = stream,
                    )
                }
            }
            CreateButtonView {
                if (!srtlaServer.enabled) {
                    presentingCreate.value = true
                }
            }
            Sheet(isPresented = presentingCreate) {
                CreateSrtlaServerStreamView(
                    model = model,
                    srtlaServer = srtlaServer,
                    presenting = presentingCreate,
                )
            }
        }
    }
}
