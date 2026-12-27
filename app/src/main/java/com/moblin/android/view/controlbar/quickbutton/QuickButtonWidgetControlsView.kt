package com.moblin.android.view.controlbar.quickbutton

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.SceneSelector
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import com.moblin.android.view.settings.scenes.widgets.widget.bingocard.WidgetBingoCardQuickButtonControlsView
import com.moblin.android.view.settings.scenes.widgets.widget.pomodorotimer.WidgetPomodoroTimerQuickButtonControlsView
import com.moblin.android.view.settings.scenes.widgets.widget.scoreboard.WidgetScoreboardQuickButtonControlsView
import com.moblin.android.view.settings.scenes.widgets.widget.text.WidgetTextQuickButtonControlsView
import com.moblin.android.view.settings.scenes.widgets.widget.wheelofluck.WidgetWheelOfLuckQuickButtonControlsView
import com.moblin.android.view.utils.IconAndTextView
import com.moblin.android.LocalModel
import com.moblin.android.various.model.getBingoCardEffect
import com.moblin.android.various.model.widgetControlsInSelectedScene

@Composable
fun WidgetQuickButtonControlsView(model: Model = LocalModel.current, widget: SettingsWidget) {
    when (widget.type) {
        SettingsWidgetType.text -> {
            WidgetTextQuickButtonControlsView(
                model = model,
                widget = widget,
                text = widget.text,
            )
        }
        SettingsWidgetType.wheelOfLuck -> {
            WidgetWheelOfLuckQuickButtonControlsView(model = model, widget = widget)
        }
        SettingsWidgetType.bingoCard -> {
            WidgetBingoCardQuickButtonControlsView(
                bingoCard = widget.bingoCard,
                updateEffect = {
                    model.getBingoCardEffect(id = widget.id)?.setSettings(settings = widget.bingoCard)
                },
            )
        }
        SettingsWidgetType.scoreboard -> {
            WidgetScoreboardQuickButtonControlsView(
                model = model,
                widget = widget,
                scoreboard = widget.scoreboard,
            )
        }
        SettingsWidgetType.pomodoroTimer -> {
            WidgetPomodoroTimerQuickButtonControlsView(pomodoroTimer = widget.pomodoroTimer)
        }
        else -> Unit
    }
}

@Composable
private fun WidgetView(model: Model = LocalModel.current, widget: SettingsWidget) {
    Column(modifier = Modifier.fillMaxWidth()) {
        IconAndTextView(
            image = widget.image(),
            text = widget.name,
            longDivider = true,
        )
        WidgetQuickButtonControlsView(model = model, widget = widget)
    }
}

@Composable
fun QuickButtonWidgetControlsView(model: Model = LocalModel.current, sceneSelector: SceneSelector) {
    val widgets = model.widgetControlsInSelectedScene()
    Form(title = "Widget controls") {
        Section {
            if (widgets.isEmpty()) {
                Text(
                    text = localized("No widgets with controls in this scene"),
                    style = formBodyStyle,
                )
            } else {
                ForEach(widgets, id = { it.widget.id }) { item ->
                    WidgetView(model = model, widget = item.widget)
                }
            }
        }
    }
}
