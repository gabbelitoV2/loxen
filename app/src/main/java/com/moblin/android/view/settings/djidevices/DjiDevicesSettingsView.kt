package com.moblin.android.view.settings.djidevices

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.IndexSet
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.moving
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.removeDjiDevices
import com.moblin.android.various.settings.SettingsDjiDevice
import com.moblin.android.various.settings.SettingsDjiDevices
import com.moblin.android.view.settings.catprinters.IntegrationImageView
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameSectionView
import com.moblin.android.view.utils.DraggableItemPrefixView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.makeCreateName
import com.moblin.android.view.utils.nameInUseError

@Composable
private fun DjiDeviceSettingsWrapperView(
    model: Model = LocalModel.current,
    djiDevices: SettingsDjiDevices,
    device: SettingsDjiDevice,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(
        destination = {
            val status = model.statusTopRight
            DjiDeviceSettingsView(
                model = model,
                djiDevices = djiDevices,
                device = device,
                status = status,
            )
        },
    ) {
        DraggableItemPrefixView()
        Text(device.name)
        Spacer(modifier = Modifier.weight(1f))
        GrayTextView(text = formatDjiDeviceState(state = device.state))
    }
}

@Composable
private fun CreateDjiDeviceView(
    djiDevices: SettingsDjiDevices,
    presenting: Boolean,
    onPresentingChange: (Boolean) -> Unit,
) {
    val device = remember { SettingsDjiDevice() }
    val existingNames = remember { mutableStateOf(emptyList<String>()) }
    val name = remember { mutableStateOf("") }

    fun create() {
        device.name = makeCreateName(
            name = name.value,
            baseName = SettingsDjiDevice.baseName,
            existingNames = djiDevices.devices,
        )
        djiDevices.devices = djiDevices.devices + device
        onPresentingChange(false)
    }

    Form(
        title = "Create device",
        toolbar = {
            CloseToolbar(presenting = presenting, onPresentingChange = onPresentingChange)
        },
    ) {
        LaunchedEffect(Unit) {
            existingNames.value = djiDevices.devices.map { it.name }
        }
        CreateNameSectionView(
            name = name,
            baseName = SettingsDjiDevice.baseName,
            existingNames = existingNames.value,
        )
        DjiDeviceSelectDeviceSettingsView(device = device, onNavigate = LocalOnNavigate.current)
        Section {
            TextButtonView(title = "Create") {
                if (nameInUseError(name = name.value.trim(), existingNames = existingNames.value) == null &&
                    device.bluetoothPeripheralId != null
                ) {
                    create()
                }
            }
        }
    }
}

@Composable
fun DjiDevicesSettingsView(
    model: Model = LocalModel.current,
    djiDevices: SettingsDjiDevices,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val presentingCreate = remember { mutableStateOf(false) }

    fun deleteDevice(offsets: IndexSet) {
        model.removeDjiDevices(offsets = offsets)
    }

    Form(title = "DJI devices") {
        Section {
            IntegrationImageView(imageName = "DjiOa4", height = 180.0)
        }
        Section(
            footerContent = {
                SwipeLeftToDeleteHelpView(kind = localized("a device"))
            },
        ) {
            ForEach(
                djiDevices.devices,
                id = { it.id },
                onDelete = { deleteDevice(it) },
                onMove = { froms, to ->
                    djiDevices.devices = djiDevices.devices.moving(fromOffsets = froms, toOffset = to)
                },
            ) { device ->
                ContextMenuDeleteButton(action = {
                    val offset = djiDevices.devices.indexOfFirst { it.id == device.id }
                    if (offset != -1) {
                        deleteDevice(setOf(offset))
                    }
                }) {
                    DjiDeviceSettingsWrapperView(
                        model = model,
                        djiDevices = djiDevices,
                        device = device,
                        onNavigate = onNavigate,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateDjiDeviceView(
                    djiDevices = djiDevices,
                    presenting = presentingCreate.value,
                    onPresentingChange = { presentingCreate.value = it },
                )
            }
        }
    }
}
