package com.moblin.android.view.settings.ingests.rtmpserver

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import com.moblin.android.common.various.streamKeyInUseError
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.LocalTint
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.reloadRtmpServer
import com.moblin.android.various.model.updateRtmpVideoSourcesAndMics
import com.moblin.android.various.settings.SettingsRtmpServer
import com.moblin.android.various.settings.SettingsRtmpServerStream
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

@Composable
private fun CreateRtmpServerStreamView(
    model: Model = LocalModel.current,
    rtmpServer: SettingsRtmpServer,
    presenting: MutableState<Boolean>,
) {
    val existingNames = remember { mutableStateOf(emptyList<String>()) }
    val name = remember { mutableStateOf("") }
    val streamKey = remember { mutableStateOf("") }
    val existingStreamKeys = remember { mutableStateOf(emptyList<String>()) }
    val palette = formPalette()

    fun idError(): String? {
        return streamKeyInUseError(
            streamKey = streamKey.value.trim(),
            existingStreamKeys = existingStreamKeys.value,
        )
    }

    fun create() {
        val stream = SettingsRtmpServerStream()
        stream.name = makeCreateName(
            name = name.value,
            baseName = SettingsRtmpServerStream.baseName,
            existingNames = rtmpServer.streams,
        )
        stream.streamKey = streamKey.value.trim()
        rtmpServer.streams.add(stream)
        model.updateRtmpVideoSourcesAndMics()
        presenting.value = false
    }

    LaunchedEffect(Unit) {
        existingNames.value = rtmpServer.streams.map { it.name }
        existingStreamKeys.value = rtmpServer.streams.map { it.streamKey }
        do {
            streamKey.value = randomHumanString()
        } while (existingStreamKeys.value.contains(streamKey.value))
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
            baseName = SettingsRtmpServerStream.baseName,
            existingNames = existingNames.value,
        )
        Section(
            header = localized("Stream key"),
            footerContent = {
                FormFieldError(error = idError() ?: "")
            },
        ) {
            BasicTextField(
                value = streamKey.value,
                onValueChange = { streamKey.value = it },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrect = false,
                ),
                textStyle = formBodyStyle.copy(color = palette.label),
                cursorBrush = SolidColor(palette.accent),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Section {
            val canCreate = nameInUseError(
                name = name.value.trim(),
                existingNames = existingNames.value,
            ) == null && idError() == null
            CompositionLocalProvider(
                LocalTint provides if (canCreate) palette.accent else palette.gray,
            ) {
                TextButtonView(title = localized("Create")) {
                    if (canCreate) {
                        create()
                    }
                }
            }
        }
    }
}

@Composable
fun RtmpServerSettingsView(
    model: Model = LocalModel.current,
    rtmpServer: SettingsRtmpServer,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    NavigationLink(
        destination = {
            RtmpServerSettingsForm(
                model = model,
                rtmpServer = rtmpServer,
                presentingCreate = presentingCreate,
            )
        },
    ) {
        Text(localized("RTMP server"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status(rtmpServer))
    }
}

@Composable
fun RtmpServerSettingsForm(
    model: Model = LocalModel.current,
    rtmpServer: SettingsRtmpServer,
    presentingCreate: MutableState<Boolean> = remember { mutableStateOf(false) },
) {
    Form(title = localized("RTMP server")) {
        Section {
            Text(
                localized(
                    "The RTMP server allows Moblin to receive video streams over the network. " +
                        "This allows the use of some drones and other cameras as sources.",
                ),
            )
        }
        Section {
            Toggle("Enabled", isOn = rtmpServer.enabled) { newValue ->
                rtmpServer.enabled = newValue
                model.reloadRtmpServer()
            }
        }
        if (rtmpServer.enabled) {
            InfoBannerView(text = localized("Disable the RTMP server to change its settings."))
        }
        Section(
            footer = localized("The TCP port the RTMP server listens for RTMP publishers on."),
        ) {
            TextEditNavigationView(
                title = localized("Port"),
                value = rtmpServer.port.toString(),
                onChange = { isValidPort(it) },
                onSubmit = { submitPort(model, rtmpServer, it) },
                keyboardType = KeyboardType.Number,
            )
        }
        Section(
            header = localized("Streams"),
            footerContent = {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        localized(
                            "Each stream can receive video from one RTMP publisher, typically a drone.",
                        ),
                    )
                    Text("")
                    SwipeLeftToDeleteHelpView(kind = localized("a stream"))
                }
            },
        ) {
            ForEach(
                rtmpServer.streams,
                id = { it.id },
                onDelete = if (!rtmpServer.enabled) {
                    { offsets -> deleteStream(model, rtmpServer, offsets.toList()) }
                } else {
                    null
                },
            ) { stream ->
                ContextMenuDeleteButton(
                    disabled = rtmpServer.enabled,
                    action = {
                        val index = rtmpServer.streams
                            .indexOfFirst { it.id == stream.id }
                        if (index >= 0) {
                            deleteStream(model, rtmpServer, listOf(index))
                        }
                    },
                ) {
                    RtmpServerStreamSettingsView(
                        status = model.statusOther,
                        rtmpServer = rtmpServer,
                        stream = stream,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateRtmpServerStreamView(
                    model = model,
                    rtmpServer = rtmpServer,
                    presenting = presentingCreate,
                )
            }
        }
    }
}

private fun submitPort(model: Model, rtmpServer: SettingsRtmpServer, value: String) {
    val port = value.toIntOrNull() ?: return
    if (port < 0 || port > 65535) {
        return
    }
    rtmpServer.port = port
    model.reloadRtmpServer()
}

private fun status(rtmpServer: SettingsRtmpServer): String {
    return if (rtmpServer.enabled) {
        rtmpServer.streams.size.toString()
    } else {
        "0"
    }
}

private fun deleteStream(model: Model, rtmpServer: SettingsRtmpServer, indexes: List<Int>) {
    for (index in indexes.sortedDescending()) {
        if (index in rtmpServer.streams.indices) {
            rtmpServer.streams.removeAt(index)
        }
    }
    model.reloadRtmpServer()
    model.updateRtmpVideoSourcesAndMics()
}
