package com.moblin.android.view.settings.keyboard

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.moblin.android.LocalModel
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsKeyboard
import com.moblin.android.various.settings.SettingsKeyboardKey
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.updateMacGlobalHotkeys
import com.moblin.android.various.settings.SettingsControllerFunction
import com.moblin.android.various.settings.SettingsControllerFunctionData
import com.moblin.android.various.utils.isMac
import com.moblin.android.view.settings.gamecontrollers.ControllerButtonView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.TextButtonView
import java.text.BreakIterator

private fun keyboardClampKey(value: String): String {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(value)
    var count = 0
    var start = iterator.first()
    var end = iterator.next()
    var lastStart = start
    var lastEnd = end
    while (end != BreakIterator.DONE) {
        count++
        lastStart = start
        lastEnd = end
        start = end
        end = iterator.next()
    }
    return if (count > 1) value.substring(lastStart, lastEnd) else value
}

@Composable
private fun CreateKeyboardKeyView(
    model: Model = LocalModel.current,
    keyboard: SettingsKeyboard,
    presenting: MutableState<Boolean>,
) {
    val key = remember { mutableStateOf("") }
    val function = remember { mutableStateOf(SettingsControllerFunction.UNUSED) }
    val functionData = remember { mutableStateOf(SettingsControllerFunctionData()) }

    fun create() {
        val keyboardKey = SettingsKeyboardKey()
        keyboardKey.key = key.value
        keyboardKey.function = function.value
        keyboardKey.functionData = functionData.value
        keyboard.keys = keyboard.keys + keyboardKey
        presenting.value = false
    }

    val palette = formPalette()
    Form(
        title = "Create keyboard key",
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        Section(header = "Key") {
            BasicTextField(
                value = key.value,
                onValueChange = { key.value = keyboardClampKey(it) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = formBodyStyle.copy(color = palette.label),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                ),
                singleLine = true,
                cursorBrush = SolidColor(palette.accent),
            )
        }
        Section {
            ControllerButtonView(
                model = model,
                functions = SettingsControllerFunction.entries,
                function = function.value,
                onFunctionChange = { function.value = it },
                functionData = functionData.value,
                onFunctionDataChange = { functionData.value = it },
            )
        }
        Section {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (key.value.isEmpty()) 0.5f else 1f),
            ) {
                TextButtonView("Create") {
                    if (key.value.isNotEmpty()) {
                        create()
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalHotkeysView(
    model: Model = LocalModel.current,
    keyboard: SettingsKeyboard,
) {
    Section(
        header = "Global hotkey modifier keys",
        footer = "Keys with global hotkey enabled work in any app when pressed together with these modifier keys. At least one of Control, Option and Command must be enabled.",
    ) {
        Toggle("Control", isOn = keyboard.globalControl) { newValue ->
            keyboard.globalControl = newValue
            model.updateMacGlobalHotkeys()
        }
        Toggle("Option", isOn = keyboard.globalOption) { newValue ->
            keyboard.globalOption = newValue
            model.updateMacGlobalHotkeys()
        }
        Toggle("Shift", isOn = keyboard.globalShift) { newValue ->
            keyboard.globalShift = newValue
            model.updateMacGlobalHotkeys()
        }
        Toggle("Command", isOn = keyboard.globalCommand) { newValue ->
            keyboard.globalCommand = newValue
            model.updateMacGlobalHotkeys()
        }
    }
}

@Composable
fun KeyboardSettingsView(
    model: Model = LocalModel.current,
    keyboard: SettingsKeyboard,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = "Keyboard") {
        Section {
            Text(localized("Use a keyboard to zoom, set scene, and more."))
        }
        Section(footerContent = { SwipeLeftToDeleteHelpView(kind = localized("a key")) }) {
            ForEach(
                keyboard.keys,
                id = { it.id },
                onDelete = { indexSet ->
                    keyboard.keys = keyboard.keys.removing(atOffsets = indexSet)
                    model.updateMacGlobalHotkeys()
                },
            ) { keyValue ->
                ContextMenuDeleteButton(action = {
                    keyboard.keys = keyboard.keys.filterNot { it.id == keyValue.id }
                    model.updateMacGlobalHotkeys()
                }) {
                    KeyboardKeySettingsView(model = model, key = keyValue)
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateKeyboardKeyView(model = model, keyboard = keyboard, presenting = presentingCreate)
            }
        }
        if (isMac()) {
            GlobalHotkeysView(model = model, keyboard = keyboard)
        }
    }
}
