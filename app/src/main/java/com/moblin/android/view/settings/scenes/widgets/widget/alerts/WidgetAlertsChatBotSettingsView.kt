package com.moblin.android.view.settings.scenes.widgets.widget.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.color
import com.moblin.android.common.various.isValidNonEmpty
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.IndexSet
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsWidgetAlertsAlert
import com.moblin.android.various.settings.SettingsWidgetAlertsChatBot
import com.moblin.android.various.settings.SettingsWidgetAlertsChatBotCommand
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextEditNavigationView

private fun chatBotCommandNameError(value: String): String? =
    isValidNonEmpty(SettingsWidgetAlertsChatBotCommand.cleanName(name = value))

@Composable
private fun ChatBotCommandView(
    model: Model = LocalModel.current,
    alert: SettingsWidgetAlertsAlert,
    command: SettingsWidgetAlertsChatBotCommand,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(
        destination = {
            ChatBotCommandDetailView(model = model, alert = alert, command = command)
        },
    ) {
        Text(command.name.replaceFirstChar { it.titlecase() })
    }
}

@Composable
fun ChatBotCommandDetailView(
    model: Model = LocalModel.current,
    alert: SettingsWidgetAlertsAlert,
    command: SettingsWidgetAlertsChatBotCommand,
) {
    var name by remember { mutableStateOf(command.name) }

    Form(title = localized("Command")) {
        Section {
            Toggle(title = localized("Enabled"), isOn = alert.enabled) { value ->
                alert.enabled = value
                model.updateAlertsSettings()
            }
        }
        Section(footer = localized("Trigger with chat message '!moblin alert $name'")) {
            TextEditNavigationView(
                title = localized("Name"),
                value = name,
                onChange = { value -> chatBotCommandNameError(value) },
                onSubmit = { value ->
                    command.name = SettingsWidgetAlertsChatBotCommand.cleanName(name = value)
                    name = command.name
                    model.updateAlertsSettings()
                },
            )
        }
        AlertMediaView(alert = alert)
        AlertPositionView(model = model, alert = alert)
        AlertColorsView(
            alert = alert,
            textColor = alert.textColor.color(),
            accentColor = alert.accentColor.color(),
        )
        AlertFontView(
            alert = alert,
            fontSize = alert.fontSize.toFloat(),
            fontDesign = alert.fontDesign,
            fontWeight = alert.fontWeight,
        )
        AlertTextToSpeechView(alert = alert)
        Section {
            TextButtonView("Test") {
                model.testAlert(com.moblin.android.videoeffects.alerts.AlertsEffectAlert.ChatBotCommand(name, alertTestNames.random()))
            }
        }
    }
}

@Composable
private fun CreateChatBotCommandView(
    model: Model = LocalModel.current,
    chatBot: SettingsWidgetAlertsChatBot,
    presenting: MutableState<Boolean>,
) {
    val palette = formPalette()
    var name by remember { mutableStateOf("") }

    fun cleanName(): String {
        return SettingsWidgetAlertsChatBotCommand.cleanName(name = name)
    }

    fun create() {
        val command = SettingsWidgetAlertsChatBotCommand()
        command.name = cleanName()
        chatBot.commands = chatBot.commands + command
        model.fixAlertMedias()
        model.updateAlertsSettings()
        presenting.value = false
    }

    Form(
        title = localized("Create command"),
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        Section(
            header = localized("Name"),
            footer = localized("Trigger with chat message '!moblin alert ${cleanName()}'"),
        ) {
            FormRow {
                BasicTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    textStyle = formBodyStyle.copy(color = palette.label),
                    cursorBrush = SolidColor(palette.accent),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        Box {
                            if (name.isEmpty()) {
                                Text("myname", style = formBodyStyle, color = palette.secondaryLabel)
                            }
                            innerTextField()
                        }
                    },
                )
            }
        }
        Section {
            TextButtonView(localized("Create")) {
                if (chatBotCommandNameError(name) == null) {
                    create()
                }
            }
        }
    }
}

@Composable
fun WidgetAlertsChatBotSettingsView(
    model: Model = LocalModel.current,
    chatBot: SettingsWidgetAlertsChatBot,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var presentingCreate by remember { mutableStateOf(false) }

    fun deleteCommand(indexes: IndexSet) {
        chatBot.commands = chatBot.commands.removing(atOffsets = indexes)
        model.updateAlertsSettings()
    }

    Form(title = localized("Chat bot")) {
        Section(
            footerContent = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(localized("Trigger alerts with chat bot commands."))
                    Text("")
                    SwipeLeftToDeleteHelpView(kind = localized("a command"))
                }
            },
        ) {
            ForEach(
                chatBot.commands,
                id = { it.id },
                onDelete = { deleteCommand(it) },
            ) { command ->
                ContextMenuDeleteButton(
                    action = {
                        val index = chatBot.commands.indexOfFirst { it.id == command.id }
                        if (index >= 0) {
                            deleteCommand(setOf(index))
                        }
                    },
                ) {
                    ChatBotCommandView(
                        model = model,
                        alert = command.alert,
                        command = command,
                        onNavigate = onNavigate,
                    )
                }
            }
            CreateButtonView {
                presentingCreate = true
            }
            Sheet(
                isPresented = presentingCreate,
                onDismissRequest = { presentingCreate = false },
            ) {
                CreateChatBotCommandView(
                    model = model,
                    chatBot = chatBot,
                    presenting = binding({ presentingCreate }) { presentingCreate = it },
                )
            }
        }
    }
}
