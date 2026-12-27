package com.moblin.android.view.settings.scenes.widgets.widget.alerts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.isValidNonEmpty
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.IndexSet
import com.moblin.android.platform.swiftui.LocalTint
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsWidgetAlertsAlert
import com.moblin.android.various.settings.SettingsWidgetAlertsSpeechToText
import com.moblin.android.various.settings.SettingsWidgetAlertsSpeechToTextString
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextEditNavigationView

@Composable
private fun SpeechToTextStringView(
    model: Model = LocalModel.current,
    alert: SettingsWidgetAlertsAlert,
    string: SettingsWidgetAlertsSpeechToTextString,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var text by remember { mutableStateOf(string.string) }

    NavigationLink(
        destination = {
            SpeechToTextStringDetailView(
                model = model,
                alert = alert,
                string = string,
                onNavigate = onNavigate,
            )
        },
    ) {
        Text(text = text)
    }
}

@Composable
fun SpeechToTextStringDetailView(
    model: Model = LocalModel.current,
    alert: SettingsWidgetAlertsAlert,
    string: SettingsWidgetAlertsSpeechToTextString,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var text by remember { mutableStateOf(string.string) }

    fun onSubmit(value: String) {
        string.string = value
        text = value
        model.updateAlertsSettings()
    }

    Form(title = localized("String")) {
        Section {
            Toggle(
                title = localized("Enabled"),
                isOn = alert.enabled,
                onChange = { value ->
                    alert.enabled = value
                    model.updateAlertsSettings()
                },
            )
        }
        Section(
            footerContent = {
                Text(localized("Trigger by saying '$text'."))
            },
        ) {
            TextEditNavigationView(
                title = localized("String"),
                value = text,
                onChange = { isValidNonEmpty(it) },
                onSubmit = { value -> onSubmit(value) },
                onNavigate = onNavigate,
            )
        }
        AlertMediaView(model = model, alert = alert)
        AlertPositionView(model = model, alert = alert)
        Section {
            TextButtonView(title = "Test") {
                model.testAlert(com.moblin.android.videoeffects.alerts.AlertsEffectAlert.SpeechToTextString(string.id))
            }
        }
    }
}

@Composable
private fun CreateSpeechToTextStringView(
    model: Model = LocalModel.current,
    speechToText: SettingsWidgetAlertsSpeechToText,
    presenting: MutableState<Boolean>,
) {
    var text by remember { mutableStateOf("") }
    val palette = formPalette()
    val canCreate = isValidNonEmpty(text.trim()) == null

    fun create() {
        val string = SettingsWidgetAlertsSpeechToTextString()
        string.string = text.trim()
        speechToText.strings = speechToText.strings + string
        model.fixAlertMedias()
        model.updateAlertsSettings()
        presenting.value = false
    }

    Form(
        title = localized("Create string"),
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        Section(
            headerContent = {
                Text(localized("String"))
            },
            footerContent = {
                if (text.trim().isNotEmpty()) {
                    Text(localized("Trigger by saying '${text.trim()}'."))
                }
            },
        ) {
            FormRow {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    textStyle = formBodyStyle,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                    singleLine = true,
                    cursorBrush = SolidColor(palette.accent),
                )
            }
        }
        Section {
            CompositionLocalProvider(
                LocalTint provides if (canCreate) palette.accent else palette.gray,
            ) {
                TextButtonView(title = "Create") {
                    if (canCreate) {
                        create()
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetAlertsSpeechToTextSettingsView(
    model: Model = LocalModel.current,
    speechToText: SettingsWidgetAlertsSpeechToText,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val presentingCreate = remember { mutableStateOf(false) }

    fun deleteString(indexes: IndexSet) {
        speechToText.strings = speechToText.strings.removing(atOffsets = indexes)
        model.updateAlertsSettings()
    }

    Form(title = localized("Speech to text")) {
        Section(
            footerContent = {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(localized("Trigger alerts when you say something."))
                    Text("")
                    SwipeLeftToDeleteHelpView(kind = localized("a string"))
                }
            },
        ) {
            ForEach(
                speechToText.strings,
                id = { it.id },
                onDelete = { deleteString(it) },
            ) { string ->
                ContextMenuDeleteButton(
                    action = {
                        val index = speechToText.strings.indexOfFirst { it.id == string.id }
                        if (index >= 0) {
                            deleteString(setOf(index))
                        }
                    },
                ) {
                    SpeechToTextStringView(
                        model = model,
                        alert = string.alert,
                        string = string,
                        onNavigate = onNavigate,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateSpeechToTextStringView(
                    model = model,
                    speechToText = speechToText,
                    presenting = presentingCreate,
                )
            }
        }
    }
}
