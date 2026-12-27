package com.moblin.android.view.settings.catprinters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.moblin.android.LocalModel
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.AssetImage
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.StatusTopRight
import com.moblin.android.various.settings.SettingsCatPrinter
import com.moblin.android.various.settings.SettingsCatPrinters
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameSectionView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.makeCreateName
import com.moblin.android.view.utils.nameInUseError
import com.moblin.android.view.utils.CloseToolbar

fun Modifier.integrationImageRow(height: Double? = null): Modifier = this
    .background(Color.White)
    .fillMaxWidth()
    .then(if (height != null) Modifier.height(height.dp) else Modifier)
    .widthIn(max = 500.dp)
    .clearAndSetSemantics {}

@Composable
fun IntegrationImageView(imageName: String, height: Double? = null) {
    AssetImage(
        name = imageName,
        modifier = Modifier
            .integrationImageRow(height = height),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun CatPrinterSettingsWrapperView(
    catPrinters: SettingsCatPrinters,
    device: SettingsCatPrinter,
    status: StatusTopRight,
) {
    NavigationLink(destination = {
        CatPrinterSettingsView(catPrinters = catPrinters, device = device, status = status)
    }) {
        Text(device.name)
    }
}

@Composable
private fun CreateCatPrinterView(
    catPrinters: SettingsCatPrinters,
    presenting: MutableState<Boolean>,
) {
    val device = remember { SettingsCatPrinter() }
    val existingNames = remember { mutableStateOf(listOf<String>()) }
    val name = remember { mutableStateOf("") }
    val bluetoothPeripheralId by device.bluetoothPeripheralId.collectAsState()

    fun create() {
        device.name = makeCreateName(
            name = name.value,
            baseName = SettingsCatPrinter.baseName,
            existingNames = catPrinters.devices.value,
        )
        catPrinters.devices.value = catPrinters.devices.value + device
        presenting.value = false
    }

    val canCreate = nameInUseError(name = name.value.trim(), existingNames = existingNames.value) == null &&
        bluetoothPeripheralId != null

    Form(
        title = "Create printer",
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        CreateNameSectionView(
            name = name,
            baseName = SettingsCatPrinter.baseName,
            existingNames = existingNames.value,
        )
        Section(header = "Device") {
            CatPrinterSelectDeviceView(device = device)
        }
        Section {
            TextButtonView(title = "Create") {
                if (canCreate) {
                    create()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        existingNames.value = catPrinters.devices.value.map { it.name }
    }
}

@Composable
fun CatPrintersSettingsView(model: Model = LocalModel.current, catPrinters: SettingsCatPrinters) {
    val devices by catPrinters.devices.collectAsState()
    val backgroundPrinting by catPrinters.backgroundPrinting.collectAsState()
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = "Cat printers") {
        Section {
            IntegrationImageView(imageName = "CatPrinter", height = 180.0)
        }
        Section {
            Text(localized("A small affordable black and white printer."))
        }
        Section(footer = "Print when the app is in background mode.") {
            Toggle(
                title = "Background printing",
                isOn = backgroundPrinting,
                onChange = { catPrinters.backgroundPrinting.value = it },
            )
        }
        Section(footerContent = {
            SwipeLeftToDeleteHelpView(kind = localized("a printer"))
        }) {
            ForEach(
                devices,
                id = { it.id },
                onDelete = { offsets ->
                    catPrinters.devices.value = catPrinters.devices.value.removing(atOffsets = offsets)
                },
            ) { device ->
                ContextMenuDeleteButton(action = {
                    catPrinters.devices.value = catPrinters.devices.value.filterNot { it.id == device.id }
                }) {
                    CatPrinterSettingsWrapperView(
                        catPrinters = catPrinters,
                        device = device,
                        status = model.statusTopRight,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateCatPrinterView(catPrinters = catPrinters, presenting = presentingCreate)
            }
        }
    }
}
