package com.moblin.android.view.settings.blacksharkcoolers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsBlackSharkCoolerDevice
import com.moblin.android.various.settings.SettingsBlackSharkCoolerDevices
import com.moblin.android.view.settings.catprinters.IntegrationImageView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameSectionView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.makeCreateName
import com.moblin.android.view.utils.nameInUseError
import com.moblin.android.LocalModel

@Composable
private fun CreateBlackSharkCoolerDeviceView(
    blackSharkCoolerDevices: SettingsBlackSharkCoolerDevices,
    presenting: MutableState<Boolean>,
) {
    val device = remember { SettingsBlackSharkCoolerDevice() }
    val existingNames = remember { mutableStateOf(emptyList<String>()) }
    val name = remember { mutableStateOf("") }

    fun create() {
        device.name = makeCreateName(
            name = name.value,
            baseName = SettingsBlackSharkCoolerDevice.baseName,
            existingNames = blackSharkCoolerDevices.devices,
        )
        blackSharkCoolerDevices.devices = blackSharkCoolerDevices.devices + device
        presenting.value = false
    }

    LaunchedEffect(Unit) {
        existingNames.value = blackSharkCoolerDevices.devices.map { it.name }
    }

    Form(
        title = "Create cooler",
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        CreateNameSectionView(
            name = name,
            baseName = SettingsBlackSharkCoolerDevice.baseName,
            existingNames = existingNames.value,
        )
        Section(header = "Device") {
            BlackSharkCoolerSelectDeviceView(device = device)
        }
        Section {
            val createEnabled = nameInUseError(
                name = name.value.trim(),
                existingNames = existingNames.value,
            ) == null && device.bluetoothPeripheralId != null
            TextButtonView(title = localized("Create"), action = { if (createEnabled) create() })
        }
    }
}

@Composable
fun BlackSharkCoolerDevicesSettingsView(
    model: Model = LocalModel.current,
    blackSharkCoolerDevices: SettingsBlackSharkCoolerDevices,
) {
    val presentingCreate = remember { mutableStateOf(false) }

    Form(title = "Black Shark coolers") {
        Section {
            IntegrationImageView(imageName = "BlackSharkMagCooler4Pro", height = 180.0)
        }
        Section(footerContent = {
            SwipeLeftToDeleteHelpView(kind = localized("a cooler"))
        }) {
            ForEach(
                blackSharkCoolerDevices.devices,
                id = { it.id },
                onDelete = { offsets ->
                    blackSharkCoolerDevices.devices = blackSharkCoolerDevices.devices
                        .removing(atOffsets = offsets)
                },
            ) { device ->
                ContextMenuDeleteButton(disabled = false, action = {
                    blackSharkCoolerDevices.devices = blackSharkCoolerDevices.devices
                        .filterNot { it.id == device.id }
                }) {
                    BlackSharkCoolerDeviceSettingsView(
                        model = model,
                        blackSharkCoolerDevices = blackSharkCoolerDevices,
                        device = device,
                        status = model.statusTopRight,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateBlackSharkCoolerDeviceView(
                    blackSharkCoolerDevices = blackSharkCoolerDevices,
                    presenting = presentingCreate,
                )
            }
        }
    }
}
