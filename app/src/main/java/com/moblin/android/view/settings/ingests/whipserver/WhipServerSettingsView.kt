package com.moblin.android.view.settings.ingests.whipserver

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.IndexSet
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.remove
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
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsWhipServer
import com.moblin.android.various.settings.SettingsWhipServerStream
import com.moblin.android.various.utils.randomHumanString
import com.moblin.android.common.various.isValidPort
import com.moblin.android.common.various.streamKeyInUseError
import com.moblin.android.various.model.reloadWhipServer
import com.moblin.android.various.model.updateWhipVideoSourcesAndMics

@Composable
private fun CreateWhipServerStreamView(
    model: Model = LocalModel.current,
    whipServer: SettingsWhipServer,
    presenting: MutableState<Boolean>,
) {
    val existingNames = remember { mutableStateOf(listOf<String>()) }
    val name = remember { mutableStateOf("") }
    val streamKey = remember { mutableStateOf("") }
    val existingStreamKeys = remember { mutableStateOf(listOf<String>()) }

    fun idError(): String? {
        return streamKeyInUseError(
            streamKey = streamKey.value.trim(),
            existingStreamKeys = existingStreamKeys.value,
        )
    }

    fun create() {
        val stream = SettingsWhipServerStream()
        stream.name = makeCreateName(
            name = name.value,
            baseName = SettingsWhipServerStream.baseName,
            existingNames = whipServer.streams,
        )
        stream.streamKey = streamKey.value.trim()
        whipServer.streams.add(stream)
        model.updateWhipVideoSourcesAndMics()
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
            baseName = SettingsWhipServerStream.baseName,
            existingNames = existingNames.value,
        )
        Section(
            header = localized("Stream key"),
            footerContent = { FormFieldError(error = idError() ?: "") },
        ) {
            BasicTextField(
                value = streamKey.value,
                onValueChange = { streamKey.value = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = formBodyStyle.copy(color = formPalette().label),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                singleLine = true,
            )
        }
        Section {
            TextButtonView(title = localized("Create")) {
                if (nameInUseError(name = name.value.trim(), existingNames = existingNames.value) != null) {
                    return@TextButtonView
                }
                if (idError() != null) {
                    return@TextButtonView
                }
                create()
            }
        }
    }
    DisposableEffect(Unit) {
        existingNames.value = whipServer.streams.map { it.name }
        existingStreamKeys.value = whipServer.streams.map { it.streamKey }
        do {
            streamKey.value = randomHumanString()
        } while (existingStreamKeys.value.contains(streamKey.value))
        onDispose {}
    }
}

@Composable
fun WhipServerSettingsView(
    model: Model = LocalModel.current,
    whipServer: SettingsWhipServer,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    NavigationLink(
        destination = {
            Form(title = localized("WHIP server")) {
                Section {
                    Text(
                        localized(
                            "The WHIP server allows Moblin to receive video streams over the network.",
                        ),
                    )
                }
                Section {
                    Toggle(
                        title = localized("Enabled"),
                        isOn = whipServer.enabled,
                        onChange = { value ->
                            whipServer.enabled = value
                            model.reloadWhipServer()
                        },
                    )
                }
                if (whipServer.enabled) {
                    InfoBannerView(
                        text = localized("Disable the WHIP server to change its settings."),
                    )
                }
                Section(
                    footer = localized(
                        "The TCP port the WHIP server listens for WHIP streams on.",
                    ),
                ) {
                    TextEditNavigationView(
                        title = localized("Port"),
                        value = whipServer.port.toString(),
                        onChange = { isValidPort(it) },
                        onSubmit = { submitPort(model, whipServer, it) },
                        keyboardType = KeyboardType.Number,
                        onNavigate = onNavigate,
                    )
                }
                Section(
                    header = localized("Streams"),
                    footerContent = { SwipeLeftToDeleteHelpView(kind = localized("a stream")) },
                ) {
                    ForEach(
                        whipServer.streams,
                        id = { it.id },
                        onDelete = if (!whipServer.enabled) {
                            { offsets -> deleteStream(model, whipServer, offsets) }
                        } else {
                            null
                        },
                    ) { stream ->
                        ContextMenuDeleteButton(
                            disabled = whipServer.enabled,
                            action = {
                                val offsets = streamIndex(whipServer.streams, stream.id)
                                if (offsets != null) {
                                    deleteStream(model, whipServer, setOf(offsets))
                                }
                            },
                        ) {
                            WhipServerStreamSettingsView(
                                status = model.statusOther,
                                whipServer = whipServer,
                                stream = stream,
                            )
                        }
                    }
                    CreateButtonView {
                        if (whipServer.enabled) {
                            return@CreateButtonView
                        }
                        presentingCreate.value = true
                    }
                    Sheet(isPresented = presentingCreate) {
                        CreateWhipServerStreamView(
                            model = model,
                            whipServer = whipServer,
                            presenting = presentingCreate,
                        )
                    }
                }
            }
        },
    ) {
        Text(localized("WHIP server"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status(whipServer))
    }
}

private fun streamIndex(streams: List<SettingsWhipServerStream>, id: java.util.UUID): Int? {
    val index = streams.indexOfFirst { it.id == id }
    return if (index == -1) null else index
}

private fun status(whipServer: SettingsWhipServer): String {
    return if (whipServer.enabled) {
        whipServer.streams.size.toString()
    } else {
        "0"
    }
}

private fun submitPort(model: Model, whipServer: SettingsWhipServer, value: String) {
    val port = value.toIntOrNull() ?: return
    if (port < 0 || port > 65535) {
        return
    }
    whipServer.port = port
    model.reloadWhipServer()
}

private fun deleteStream(model: Model, whipServer: SettingsWhipServer, indexes: IndexSet) {
    whipServer.streams.remove(atOffsets = indexes)
    model.reloadWhipServer()
    model.updateWhipVideoSourcesAndMics()
}
