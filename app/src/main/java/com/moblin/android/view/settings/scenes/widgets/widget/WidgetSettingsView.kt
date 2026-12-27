package com.moblin.android.view.settings.scenes.widgets.widget

import android.util.Size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.LocalModel
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.Divider
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.sceneEditorLayoutChangeEnded
import com.moblin.android.various.model.sceneEditorLayoutChangeStarted
import com.moblin.android.various.model.sceneEditorSetWidgetAlignment
import com.moblin.android.various.model.sceneEditorWidgetWidth
import com.moblin.android.various.model.sceneUpdated
import com.moblin.android.various.model.sceneUpdatedThrottled
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import com.moblin.android.various.settings.SettingsWidgetType
import com.moblin.android.various.settings.widgetLayoutWidthAndHeightRange
import com.moblin.android.view.settings.scenes.widgets.widget.alerts.WidgetAlertsSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.bingocard.WidgetBingoCardSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.browser.WidgetBrowserSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.chat.WidgetChatSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.chatemotecombo.WidgetChatEmoteComboSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.image.WidgetImageSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.map.WidgetMapSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.pngtuber.WidgetPngTuberSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.pomodorotimer.WidgetPomodoroTimerSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.qrcode.WidgetQrCodeSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.scene.WidgetSceneSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.scoreboard.WidgetScoreboardSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.slideshow.WidgetSlideshowSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.snapshot.WidgetSnapshotSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.text.WidgetTextSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.videosource.WidgetVideoSourceSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.vtuber.WidgetVTuberSettingsView
import com.moblin.android.view.settings.scenes.widgets.widget.wheelofluck.WidgetWheelOfLuckSettingsView
import com.moblin.android.view.utils.HCenter
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.PositionEditView
import com.moblin.android.view.utils.SizeEditView
import com.moblin.android.view.utils.ValueEditCompactView

@Composable
fun AlignmentOptionView(
    selected: SettingsAlignment,
    alignment: SettingsAlignment,
    onChange: (SettingsAlignment) -> Unit,
) {
    Button(
        action = {
            onChange(alignment)
        },
    ) {
        SystemImage(
            name = if (selected == alignment) "square.fill" else "square",
            fontSize = 28.sp,
        )
    }
}

@Composable
fun AlignmentPickerView(alignment: SettingsAlignment, onChange: (SettingsAlignment) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.topLeft, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.topCenter, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.topRight, onChange = onChange)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.leftCenter, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.center, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.rightCenter, onChange = onChange)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.bottomLeft, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.bottomCenter, onChange = onChange)
            AlignmentOptionView(selected = alignment, alignment = SettingsAlignment.bottomRight, onChange = onChange)
        }
    }
}

@Composable
fun CopyLayoutButtonView(
    model: Model = LocalModel.current,
    layout: MutableState<SettingsWidgetLayout>,
) {
    Button(
        action = {
            model.layout.value = layout.value
        },
    ) {
        HCenter {
            Text("Copy layout")
        }
    }
}

@Composable
fun PasteLayoutButtonView(
    model: Model = LocalModel.current,
    layout: MutableState<SettingsWidgetLayout>,
    hasCrop: Boolean,
    onEditing: (Boolean) -> Unit = {},
) {
    Button(
        action = {
            onEditing(true)
            paste(model, layout, hasCrop)
            onEditing(false)
            model.sceneUpdated()
        },
        enabled = model.layout.value != null,
    ) {
        Row {
            Text("")
            Spacer(Modifier.weight(1f))
            Text("Paste layout")
            Spacer(Modifier.weight(1f))
            Text("")
        }
    }
}

private fun paste(model: Model, layout: MutableState<SettingsWidgetLayout>, hasCrop: Boolean) {
    var newLayout = model.layout.value ?: return
    if (!hasCrop) {
        newLayout = newLayout.copy(crop = SettingsWidgetLayoutCrop())
    }
    layout.value = newLayout
}

@Composable
fun CopyPasteLayoutView(
    model: Model = LocalModel.current,
    layout: MutableState<SettingsWidgetLayout>,
    hasCrop: Boolean,
    onEditing: (Boolean) -> Unit = {},
) {
    Column(horizontalAlignment = Alignment.Start) {
        Spacer(Modifier.weight(1f))
        CopyLayoutButtonView(model = model, layout = layout)
        Spacer(Modifier.weight(1f))
        PasteLayoutButtonView(model = model, layout = layout, hasCrop = hasCrop, onEditing = onEditing)
        Spacer(Modifier.weight(1f))
    }
}

private fun dimensions(model: Model): Size =
    model.stream.value.resolution.dimensions(portrait = model.stream.value.portrait)

private fun editingChanged(model: Model, sceneWidget: SettingsSceneWidget, editing: Boolean) {
    if (editing) {
        model.sceneEditorLayoutChangeStarted(sceneWidget = sceneWidget)
    } else {
        model.sceneEditorLayoutChangeEnded()
    }
}

private fun width(
    model: Model,
    widget: SettingsWidget,
    layout: SettingsWidgetLayout,
    size: Double,
): Double {
    val dimensions = dimensions(model)
    return model.sceneEditorWidgetWidth(
        widget = widget,
        layout = layout,
        size = size,
        canvasSize = CGSize(
            width = dimensions.width.toDouble(),
            height = dimensions.height.toDouble(),
        ),
    )
}

@Composable
private fun generalAndAlignmentPicker(
    model: Model = LocalModel.current,
    sceneWidget: SettingsSceneWidget,
    widget: SettingsWidget,
    size: CGSize,
) {
    Row {
        Row {
            CopyPasteLayoutView(
                model = model,
                layout = binding(get = { sceneWidget.layout }, set = { sceneWidget.layout = it }),
                hasCrop = widget.hasCrop(),
                onEditing = { editingChanged(model, sceneWidget, it) },
            )
            Spacer(Modifier.weight(1f))
        }
        Divider()
        AlignmentPickerView(
            alignment = sceneWidget.layout.alignment,
            onChange = { alignment ->
                model.sceneEditorSetWidgetAlignment(
                    sceneWidget = sceneWidget,
                    size = size,
                    alignment = alignment,
                )
            },
        )
    }
}

@Composable
private fun horizontalPositioning(
    model: Model = LocalModel.current,
    sceneWidget: SettingsSceneWidget,
) {
    PositionEditView(
        title = "X",
        number = sceneWidget.layout.x,
        onNumberChange = { sceneWidget.layout = sceneWidget.layout.copy(x = it) },
        onSubmit = {
            model.sceneUpdatedThrottled()
        },
        incrementImageName = "arrow.forward.circle",
        decrementImageName = "arrow.backward.circle",
        mirror = sceneWidget.layout.alignment.mirrorPositionHorizontally(),
        total = dimensions(model).width.toDouble(),
        onEditing = { editingChanged(model, sceneWidget, it) },
    )
}

@Composable
private fun widthOrHeightEdit(
    model: Model = LocalModel.current,
    sceneWidget: SettingsSceneWidget,
    title: String,
    number: Double,
    onNumberChange: (Double) -> Unit,
    total: Int,
) {
    ValueEditCompactView(
        title = title,
        number = number,
        onNumberChange = onNumberChange,
        minimum = widgetLayoutWidthAndHeightRange.start,
        maximum = widgetLayoutWidthAndHeightRange.endInclusive,
        total = total.toDouble(),
        onSubmit = {
            model.sceneUpdatedThrottled()
        },
        incrementImageName = "plus.circle",
        decrementImageName = "minus.circle",
        mirror = false,
        onEditing = { editingChanged(model, sceneWidget, it) },
    )
}

@Composable
private fun verticalPositioning(
    model: Model = LocalModel.current,
    sceneWidget: SettingsSceneWidget,
) {
    PositionEditView(
        title = "Y",
        number = sceneWidget.layout.y,
        onNumberChange = { sceneWidget.layout = sceneWidget.layout.copy(y = it) },
        onSubmit = {
            model.sceneUpdatedThrottled()
        },
        incrementImageName = "arrow.down.circle",
        decrementImageName = "arrow.up.circle",
        mirror = sceneWidget.layout.alignment.mirrorPositionVertically(),
        total = dimensions(model).height.toDouble(),
        onEditing = { editingChanged(model, sceneWidget, it) },
    )
}

@Composable
fun WidgetLayoutView(
    model: Model = LocalModel.current,
    sceneWidget: SettingsSceneWidget,
    widget: SettingsWidget,
    size: CGSize,
) {
    if (widget.hasAlignment() || widget.hasPosition() || widget.hasSize()) {
        Section(
            headerContent = {
                Text("Layout")
            },
            footerContent = {
                Text(
                    "Use copy/paste layout to position a widget in the same place in multiple " +
                        "scenes. Alternatively, use a Scene widget to easily show the same widgets " +
                        "in multiple scenes.",
                )
            },
        ) {
            if (widget.hasAlignment()) {
                generalAndAlignmentPicker(model, sceneWidget, widget, size)
            } else {
                Row {
                    val layout = binding(get = { sceneWidget.layout }, set = { sceneWidget.layout = it })
                    CopyLayoutButtonView(model = model, layout = layout)
                    PasteLayoutButtonView(
                        model = model,
                        layout = layout,
                        hasCrop = widget.hasCrop(),
                        onEditing = { editingChanged(model, sceneWidget, it) },
                    )
                }
            }
            if (widget.hasPosition()) {
                horizontalPositioning(model, sceneWidget)
                verticalPositioning(model, sceneWidget)
            }
            if (widget.hasSize()) {
                SizeEditView(
                    number = sceneWidget.layout.size,
                    onNumberChange = { sceneWidget.layout = sceneWidget.layout.copy(size = it) },
                    zero = width(model, widget, sceneWidget.layout, 0.0),
                    total = width(model, widget, sceneWidget.layout, 100.0),
                    onSubmit = {
                        model.sceneUpdatedThrottled()
                    },
                    onEditing = { editingChanged(model, sceneWidget, it) },
                )
            }
            if (widget.hasWidthAndHeight()) {
                widthOrHeightEdit(
                    model = model,
                    sceneWidget = sceneWidget,
                    title = "Width",
                    number = sceneWidget.layout.width,
                    onNumberChange = { sceneWidget.layout = sceneWidget.layout.copy(width = it) },
                    total = dimensions(model).width,
                )
                widthOrHeightEdit(
                    model = model,
                    sceneWidget = sceneWidget,
                    title = "Height",
                    number = sceneWidget.layout.height,
                    onNumberChange = { sceneWidget.layout = sceneWidget.layout.copy(height = it) },
                    total = dimensions(model).height,
                )
            }
        }
    }
}

@Composable
fun WidgetNameView(widget: SettingsWidget) {
    Row {
        SystemImage(name = widget.image(), fontSize = 17.sp)
        Text(widget.name)
    }
}

@Composable
fun WidgetSettingsSectionsView(
    model: Model = LocalModel.current,
    database: Database,
    widget: SettingsWidget,
) {
    Section {
        NameEditView(
            name = widget.name,
            onNameChange = { widget.name = it },
            existingNames = database.widgets,
        )
    }
    when (widget.type) {
        SettingsWidgetType.image ->
            WidgetImageSettingsView(model = model, widget = widget)
        SettingsWidgetType.browser ->
            WidgetBrowserSettingsView(model = model, widget = widget, browser = widget.browser)
        SettingsWidgetType.text ->
            WidgetTextSettingsView(widget = widget, text = widget.text)
        SettingsWidgetType.map ->
            WidgetMapSettingsView(
                widget = widget,
                initialDelay = widget.map.delay,
                initialSize = widget.map.size,
            )
        SettingsWidgetType.scene ->
            WidgetSceneSettingsView(scene = widget.scene)
        SettingsWidgetType.slideshow ->
            WidgetSlideshowSettingsView(widget = widget)
        SettingsWidgetType.qrCode ->
            WidgetQrCodeSettingsView(model = model, widget = widget)
        SettingsWidgetType.alerts ->
            WidgetAlertsSettingsView(model = model, widget = widget)
        SettingsWidgetType.videoSource ->
            WidgetVideoSourceSettingsView(
                widget = widget,
                videoSource = widget.videoSource,
                videoSources = model.videoSources,
            )
        SettingsWidgetType.scoreboard ->
            WidgetScoreboardSettingsView(
                model = model,
                widget = widget,
                scoreboard = widget.scoreboard,
                web = database.remoteControl.web,
            )
        SettingsWidgetType.vTuber ->
            WidgetVTuberSettingsView(
                model = model,
                widget = widget,
                vTuber = widget.vTuber,
                videoSources = model.videoSources,
            )
        SettingsWidgetType.pngTuber ->
            WidgetPngTuberSettingsView(
                model = model,
                widget = widget,
                pngTuber = widget.pngTuber,
                videoSources = model.videoSources,
            )
        SettingsWidgetType.snapshot ->
            WidgetSnapshotSettingsView(model = model, widget = widget, snapshot = widget.snapshot)
        SettingsWidgetType.chat ->
            WidgetChatSettingsView(model = model, widget = widget, chat = widget.chat)
        SettingsWidgetType.chatEmoteCombo ->
            WidgetChatEmoteComboSettingsView(
                model = model,
                widget = widget,
                chatEmoteCombo = widget.chatEmoteCombo,
            )
        SettingsWidgetType.wheelOfLuck ->
            WidgetWheelOfLuckSettingsView(model = model, widget = widget, wheelOfLuck = widget.wheelOfLuck)
        SettingsWidgetType.bingoCard ->
            WidgetBingoCardSettingsView(model = model, widget = widget, bingoCard = widget.bingoCard)
        SettingsWidgetType.pomodoroTimer ->
            WidgetPomodoroTimerSettingsView(model = model, pomodoroTimer = widget.pomodoroTimer)
    }
}

@Composable
fun WidgetSettingsView(
    model: Model = LocalModel.current,
    database: Database,
    widget: SettingsWidget,
) {
    Form(title = "${widget.type} widget") {
        WidgetSettingsSectionsView(model = model, database = database, widget = widget)
    }
}
