package com.moblin.android.view.settings.scenes.widgets.widget.wizard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.various.model.CreateWidgetWizard
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.VideoSources
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsWidgetVideoSource
import com.moblin.android.view.settings.ingests.mobcamclient.MobcamClientStreamDeviceView
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetWizardCreateButtonView
import com.moblin.android.view.settings.scenes.widgets.widget.basicWidgetSettingsTitle
import com.moblin.android.view.settings.screencapture.ScreenCaptureTargetView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.IngestsShortcutView
import com.moblin.android.view.utils.InlinePickerItem
import com.moblin.android.view.utils.ScreenCapturesShortcutView
import com.moblin.android.view.utils.ShortcutSectionView
import com.moblin.android.various.model.cameraIdToSettingsCameraId
import com.moblin.android.various.model.getCameraId
import com.moblin.android.various.model.getMobcamStream
import com.moblin.android.various.model.getScreenCapture

@Composable
fun WizardVideoSourcePickerView(
    model: Model = LocalModel.current,
    onChange: (String) -> Unit,
    items: List<InlinePickerItem>,
    selectedId: String,
) {
    var selected by remember { mutableStateOf(selectedId) }
    var options = items.map { it.id }
    if (options.none { it == selected }) {
        options = options + selected
    }
    Section {
        Picker(
            title = "Video source",
            selection = selected,
            options = options,
            text = { id -> items.firstOrNull { it.id == id }?.text ?: "Unknown 😢" },
            onChange = { id ->
                selected = id
                onChange(id)
            },
        )
    }
    model.getScreenCapture(idString = selected)?.let { screenCapture ->
        ScreenCaptureTargetView(
            model = model,
            screenCapture = screenCapture,
        )
    }
    model.getMobcamStream(idString = selected)?.let { stream ->
        MobcamClientStreamDeviceView(
            model = model,
            mobcamClient = model.database.mobcamClient,
            stream = stream,
        )
    }
    ShortcutSectionView {
        IngestsShortcutView(model = model)
        ScreenCapturesShortcutView(model = model)
    }
}

@Composable
fun WidgetWizardVideoSourceSettingsView(
    model: Model = LocalModel.current,
    database: Database,
    createWidgetWizard: CreateWidgetWizard,
    videoSource: SettingsWidgetVideoSource,
    videoSources: VideoSources,
    presentingCreateWizard: Boolean,
    onPresentingCreateWizardChange: (Boolean) -> Unit,
) {
    Form(
        title = basicWidgetSettingsTitle(createWidgetWizard),
        toolbar = {
            CloseToolbar(
                presenting = presentingCreateWizard,
                onPresentingChange = onPresentingCreateWizardChange,
            )
        },
    ) {
        WizardVideoSourcePickerView(
            model = model,
            onChange = { cameraId ->
                onCameraChange(
                    model = model,
                    videoSource = videoSource,
                    cameraId = cameraId,
                )
            },
            items = videoSources.all().map {
                InlinePickerItem(id = it.id, text = it.name)
            },
            selectedId = model.getCameraId(videoSourceWidget = videoSource),
        )
        WidgetWizardCreateButtonView(
            model = model,
            createWidgetWizard = createWidgetWizard,
            presentingCreateWizard = presentingCreateWizard,
            onPresentingCreateWizardChange = onPresentingCreateWizardChange,
        )
    }
}

private fun onCameraChange(
    model: Model,
    videoSource: SettingsWidgetVideoSource,
    cameraId: String,
) {
    videoSource.updateCameraId(
        settingsCameraId = model.cameraIdToSettingsCameraId(cameraId = cameraId),
    )
}
