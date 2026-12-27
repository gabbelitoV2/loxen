package com.moblin.android.view.settings.ingests.ristserver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.isValidPort
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsRistServer
import com.moblin.android.various.settings.SettingsRistServerStream
import com.moblin.android.various.utils.Identifiable
import com.moblin.android.various.utils.makeOffsets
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
import java.util.UUID
import com.moblin.android.various.model.reloadRistServer
import com.moblin.android.various.model.ristServerEnabled
import com.moblin.android.various.model.updateRistVideoSourcesAndMics
import com.moblin.android.various.network.UdpPortOwner
import com.moblin.android.various.network.udpPortsInUseError

@Composable
private fun CreateRistServerStreamView(
    model: Model = LocalModel.current,
    ristServer: SettingsRistServer,
    presenting: MutableState<Boolean>,
) {
    val existingNames = remember { mutableStateOf(emptyList<String>()) }
    val name = remember { mutableStateOf("") }
    val virtualPort = remember { mutableStateOf("") }
    val existingVirtualPorts = remember { mutableStateOf(emptyList<Int>()) }
    val palette = formPalette()

    fun idError(): String? {
        return ristVirtualPortError(
            value = virtualPort.value.trim(),
            usedPorts = existingVirtualPorts.value,
        )
    }

    fun create() {
        val stream = SettingsRistServerStream()
        stream.name = makeCreateName(
            name = name.value,
            baseName = SettingsRistServerStream.baseName,
            existingNames = ristServer.streams,
        )
        stream.virtualDestinationPort = virtualPort.value.trim().toIntOrNull() ?: return
        ristServer.streams.add(stream)
        model.updateRistVideoSourcesAndMics()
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
            baseName = SettingsRistServerStream.baseName,
            existingNames = existingNames.value,
        )
        Section(
            header = localized("Virtual port"),
            footerContent = {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FormFieldError(error = idError() ?: "")
                    Text(localized("The virtual destination port for this stream."))
                }
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = virtualPort.value,
                    onValueChange = { virtualPort.value = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = formBodyStyle.copy(color = palette.label),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Section {
            val disabled = nameInUseError(
                name = name.value.trim(),
                existingNames = existingNames.value,
            ) != null || idError() != null
            Box(modifier = Modifier.alpha(if (disabled) 0.5f else 1f)) {
                TextButtonView(title = localized("Create")) {
                    if (!disabled) {
                        create()
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        existingNames.value = ristServer.streams.map { it.name }
        existingVirtualPorts.value = ristServer.streams.map { it.virtualDestinationPort }
        virtualPort.value = ristServer.makeUniqueVirtualDestinationPort().toString()
        onDispose {}
    }
}

@Composable
fun RistServerSettingsView(
    model: Model = LocalModel.current,
    ristServer: SettingsRistServer,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(
        destination = {
            RistServerSettingsDetailView(model = model, ristServer = ristServer)
        },
    ) {
        Text(localized("RIST server"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status(ristServer))
    }
}

@Composable
fun RistServerSettingsDetailView(
    model: Model = LocalModel.current,
    ristServer: SettingsRistServer,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = localized("RIST server")) {
        Section {
            Text(
                localized(
                    "The RIST server allows Moblin to receive video streams over the network.",
                ),
            )
        }
        Section {
            Toggle(
                title = localized("Enabled"),
                isOn = ristServer.enabled,
                onChange = { value ->
                    ristServer.enabled = value
                    model.reloadRistServer()
                },
            )
        }
        if (ristServer.enabled) {
            InfoBannerView(text = localized("Disable the RIST server to change its settings."))
        }
        Section(
            footer = localized("The UDP port the RIST server listens for RIST publishers on."),
        ) {
            Box(modifier = Modifier.alpha(if (ristServer.enabled) 0.5f else 1f)) {
                TextEditNavigationView(
                    title = localized("Port"),
                    value = ristServer.port.toString(),
                    onChange = { value -> changePort(model, ristServer, value) },
                    onSubmit = { value -> submitPort(model, ristServer, value) },
                    keyboardType = KeyboardType.Number,
                )
            }
        }
        Section(
            header = localized("Streams"),
            footerContent = {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(localized("Each stream can receive video from one RIST publisher."))
                    Text("")
                    SwipeLeftToDeleteHelpView(kind = localized("a stream"))
                }
            },
        ) {
            ForEach(
                ristServer.streams,
                id = { it.id },
                onDelete = if (!ristServer.enabled) {
                    { offsets -> deleteStream(model, ristServer, offsets) }
                } else {
                    null
                },
            ) { stream ->
                ContextMenuDeleteButton(
                    disabled = ristServer.enabled,
                    action = {
                        makeOffsets(
                            ristServer.streams.map {
                                IdentifiedStream(it.id)
                            },
                            stream.id,
                        )?.let { offset ->
                            deleteStream(model, ristServer, setOf(offset))
                        }
                    },
                ) {
                    RistServerStreamSettingsView(
                        status = model.statusOther,
                        ristServer = ristServer,
                        stream = stream,
                    )
                }
            }
            Box(modifier = Modifier.alpha(if (model.ristServerEnabled()) 0.5f else 1f)) {
                CreateButtonView(
                    action = {
                        presentingCreate.value = true
                    },
                )
            }
            Sheet(isPresented = presentingCreate) {
                CreateRistServerStreamView(
                    model = model,
                    ristServer = ristServer,
                    presenting = presentingCreate,
                )
            }
        }
    }
}

private fun changePort(model: Model, ristServer: SettingsRistServer, value: String): String? {
    val error = isValidPort(value)
    if (error != null) {
        return error
    }
    val port = value.toIntOrNull() ?: return null
    return model.database.udpPortsInUseError(
        ports = listOf(port),
        owner = UdpPortOwner.Rist,
    )
}

private fun submitPort(model: Model, ristServer: SettingsRistServer, value: String) {
    val port = value.toIntOrNull() ?: return
    if (port !in 0..65535) {
        return
    }
    ristServer.port = port
    model.reloadRistServer()
}

private fun status(ristServer: SettingsRistServer): String {
    return if (ristServer.enabled) {
        ristServer.streams.size.toString()
    } else {
        "0"
    }
}

private fun deleteStream(model: Model, ristServer: SettingsRistServer, indexes: Set<Int>) {
    for (index in indexes.sortedDescending()) {
        if (index in ristServer.streams.indices) {
            ristServer.streams.removeAt(index)
        }
    }
    model.reloadRistServer()
    model.updateRistVideoSourcesAndMics()
}

private data class IdentifiedStream(override val id: UUID) : Identifiable<UUID>
