package com.moblin.android.view.settings.ingests.mobcamclient

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.isValidIngestLatency
import com.moblin.android.common.various.isValidPort
import com.moblin.android.localized
import com.moblin.android.media.mobcamstream.listUsbmuxDevices
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import androidx.compose.ui.text.input.KeyboardType
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.TextEditNavigationView
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsMobcamClient
import com.moblin.android.various.settings.SettingsMobcamClientStream
import kotlinx.coroutines.launch
import com.moblin.android.LocalModel
import com.moblin.android.various.model.reloadMobcamClient
import com.moblin.android.various.model.updateMobcamVideoSourcesAndMics

@Composable
private fun DeviceView(
    model: Model = LocalModel.current,
    mobcamClient: SettingsMobcamClient,
    stream: SettingsMobcamClientStream,
    enabled: Boolean = true,
) {
    var attachedSerials by remember { mutableStateOf<List<String>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun serials(): List<String> {
        val serials = attachedSerials.toMutableList()
        for (device in mobcamClient.knownDevices) {
            if (!serials.contains(device.serial)) {
                serials.add(device.serial)
            }
        }
        if (stream.serial.isNotEmpty() && !serials.contains(stream.serial)) {
            serials.add(stream.serial)
        }
        return serials
    }

    fun deviceName(serial: String): String {
        val name = mobcamClient.deviceName(serial = serial)
        if (name == null || name.isEmpty()) {
            return serial
        }
        return "$name ($serial)"
    }

    Picker(
        title = "Device",
        selection = stream.serial,
        options = listOf("") + serials(),
        enabled = enabled,
        text = { serial -> if (serial.isEmpty()) localized("Any") else deviceName(serial) },
        onChange = { serial ->
            stream.serial = serial
            model.reloadMobcamClient()
        },
    )

    LaunchedEffect(Unit) {
        listUsbmuxDevices { devices ->
            scope.launch {
                attachedSerials = devices.map { it.serial }
            }
        }
    }
}

@Composable
fun MobcamClientStreamDeviceView(
    model: Model = LocalModel.current,
    mobcamClient: SettingsMobcamClient,
    stream: SettingsMobcamClientStream,
) {
    Section(footer = "The iPhone or iPad to receive from. Any connects to the first one found.") {
        Toggle(
            title = "Enabled",
            isOn = stream.enabled,
            onChange = { enabled ->
                stream.enabled = enabled
                model.reloadMobcamClient()
            },
        )
        DeviceView(
            model = model,
            mobcamClient = mobcamClient,
            stream = stream,
            enabled = !stream.enabled,
        )
    }
}

@Composable
fun MobcamClientStreamSettingsView(
    model: Model = LocalModel.current,
    mobcamClient: SettingsMobcamClient,
    stream: SettingsMobcamClientStream,
) {
    val navigate = LocalOnNavigate.current

    fun submitPort(value: String) {
        val port = value.toUShortOrNull() ?: return
        stream.port = port.toInt()
        model.reloadMobcamClient()
    }

    NavigationLink(
        destination = {
            Form(title = "Stream") {
                Section {
                    NameEditView(
                        name = stream.name,
                        onNameChange = { name ->
                            stream.name = name
                            model.updateMobcamVideoSourcesAndMics()
                        },
                        onNavigate = { route -> if (!stream.enabled) navigate(route) },
                        existingNames = mobcamClient.streams,
                    )
                }
                Section(footer = "The iPhone or iPad to receive from. Any connects to the first one found.") {
                    DeviceView(
                        model = model,
                        mobcamClient = mobcamClient,
                        stream = stream,
                        enabled = !stream.enabled,
                    )
                }
                Section(footer = "The port in the stream URL in Moblin on the iPhone or iPad. 7790 by default.") {
                    TextEditNavigationView(
                        title = localized("Port"),
                        value = stream.port.toString(),
                        onChange = { isValidPort(it) },
                        onSubmit = { submitPort(it) },
                        keyboardType = KeyboardType.Number,
                        onNavigate = { route -> if (!stream.enabled) navigate(route) },
                    )
                }
                Section(footer = "The higher, the lower risk of stuttering.") {
                    TextEditNavigationView(
                        title = localized("Latency"),
                        value = stream.latency.toString(),
                        onChange = { isValidIngestLatency(it) },
                        onSubmit = { value ->
                            val latency = value.toIntOrNull()
                            if (latency != null) {
                                stream.latency = latency
                                model.reloadMobcamClient()
                            }
                        },
                        footers = listOf(localized("5 or more milliseconds. 100 ms by default.")),
                        keyboardType = KeyboardType.Number,
                        valueFormat = { "${it} ms" },
                        onNavigate = { route -> if (!stream.enabled) navigate(route) },
                    )
                }
            }
        },
    ) {
        Toggle(
            isOn = stream.enabled,
            onChange = { enabled ->
                stream.enabled = enabled
                model.reloadMobcamClient()
            },
        ) {
            Text(stream.name)
        }
    }
}
