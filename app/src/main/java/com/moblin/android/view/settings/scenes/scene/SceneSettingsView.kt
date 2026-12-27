package com.moblin.android.view.settings.scenes.scene

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.color
import com.moblin.android.localized
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.swiftui.*
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.various.model.Mic
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.VideoSources
import com.moblin.android.various.model.addableWidgets
import com.moblin.android.various.model.appendWidgetToScene
import com.moblin.android.various.model.cameraIdToSettingsCameraId
import com.moblin.android.various.model.findWidget
import com.moblin.android.various.model.getCameraId
import com.moblin.android.various.model.getCameraPositionName
import com.moblin.android.various.model.getMicById
import com.moblin.android.various.model.getSelectedScene
import com.moblin.android.various.model.isCaptureDeviceWidget
import com.moblin.android.various.model.isSceneShownInSelectedScene
import com.moblin.android.various.model.isSceneVideoSourceActive
import com.moblin.android.various.model.isScreenCaptureCamera
import com.moblin.android.various.model.resetSelectedScene
import com.moblin.android.various.model.sceneBackgroundColorChanged
import com.moblin.android.various.model.sceneMicChanged
import com.moblin.android.various.model.sceneQuickSwitchGroupChanged
import com.moblin.android.various.model.sceneSetCamera
import com.moblin.android.various.model.sceneUpdated
import com.moblin.android.various.model.sceneVideoSourceRotationChanged
import com.moblin.android.various.model.sceneVideoSourceSettingsChanged
import com.moblin.android.various.model.switchMicIfNeededAfterSceneSwitch
import com.moblin.android.various.model.widgetEnabledChanged
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.defaultSegmentedPickerSelectedColor
import com.moblin.android.various.settings.videoStabilizationModes
import com.moblin.android.view.settings.audio.MicMixerView
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetWizardSheetView
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.AddButtonView
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.DraggableItemPrefixView
import com.moblin.android.view.utils.FeatureVideosSectionView
import com.moblin.android.view.utils.IconAndTextView
import com.moblin.android.view.utils.InlinePickerItem
import com.moblin.android.view.utils.InlinePickerView
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.RgbColorPickerView
import com.moblin.android.view.utils.SwipeLeftToRemoveHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.VideoSourcePickerView
import com.moblin.android.view.utils.VideoSourceRotationView
import com.moblin.android.various.FeatureVideo

@Composable
private fun VideoStabilizationView(model: Model = LocalModel.current, scene: SettingsScene) {
    Picker(
        title = localized("Video stabilization"),
        selection = scene.videoStabilizationMode,
        options = videoStabilizationModes,
        onChange = { value ->
            scene.videoStabilizationMode = value
            model.sceneVideoSourceSettingsChanged()
        },
    )
}

@Composable
private fun MicView(
    model: Model = LocalModel.current,
    scene: SettingsScene,
    mic: Mic,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val micId = scene.micId
    LaunchedEffect(Unit) {
        if (micId.isEmpty()) {
            scene.micId = mic.current.value.id
        }
    }
    NavigationLink(
        destination = {
            val mics by model.database.mics.mics.collectAsState()
            InlinePickerView(
                title = "Mic",
                onChange = { id ->
                    scene.micId = id
                    model.sceneMicChanged(scene = scene)
                },
                items = mics.map { InlinePickerItem(id = it.id, text = it.name) },
                initialSelectedId = scene.micId,
            )
        },
    ) {
        Text(localized("Mic"))
        Spacer(Modifier.weight(1f))
        GrayTextView(model.getMicById(id = micId)?.name ?: localized("Unknown 😢"))
    }
}

@Composable
private fun SceneWidgetView(
    model: Model = LocalModel.current,
    database: Database,
    sceneWidget: SettingsSceneWidget,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val widget = database.findWidget(id = sceneWidget.widgetId) ?: return
    val enabled = binding(
        get = { widget.enabled },
        set = { value ->
            widget.enabled = value
            model.widgetEnabledChanged(widget = widget)
        },
    )
    Toggle(isOn = enabled.value, onChange = { enabled.value = it }) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DraggableItemPrefixView()
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("")
                SystemImage(widget.image(), fontSize = 17.sp)
                Text(widget.name)
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

val startScreenCatptureHelp = localized("Start a screen capture by long-pressing the record button in iOS Control Center and select Moblin.")

@Composable
private fun VideoSourceView(
    model: Model = LocalModel.current,
    scene: SettingsScene,
    videoSources: VideoSources,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var presentingScreenCaptureAlert by remember { mutableStateOf(false) }
    val videoSource = scene.videoSource
    val videoSourceRotation = scene.videoSourceRotation
    val mirror = scene.mirror
    val overrideVideoStabilizationMode = scene.overrideVideoStabilizationMode
    val fillFrame = scene.fillFrame
    val faceEffectsEnabled = scene.faceEffectsEnabled
    Section(
        header = localized("Video source"),
        footer = localized("Enable Override video stabilization to override Settings → Camera → Video stabilization in this scene."),
    ) {
        NavigationLink(
            destination = {
                VideoSourcePickerView(
                    model = model,
                    title = "Name",
                    onChange = { cameraId ->
                        model.sceneSetCamera(
                            scene = scene,
                            settingsCameraId = model.cameraIdToSettingsCameraId(cameraId = cameraId),
                        )
                        if (model.isScreenCaptureCamera(cameraId = cameraId)) {
                            presentingScreenCaptureAlert = true
                        }
                    },
                    footers = listOf(
                        localized(
                            "The ultra wide camera does not perform well in low light conditions. Likewise, the " +
                                "auto cameras do not perform well when zoom is 0.5-1.0x since the ultra wide camera " +
                                "will be used.",
                        ),
                        localized(
                            "Auto cameras use more energy as multiple cameras are powered on, even if only " +
                                "one is used at a time. This allows the phone to quickly change camera when zooming.",
                        ),
                    ),
                    items = videoSources.all().map { InlinePickerItem(id = it.id, text = it.name) },
                    initialSelectedId = model.getCameraId(scene = scene),
                )
            },
        ) {
            SystemImage("camera", fontSize = 17.sp)
            Text(localized("Name"))
            Spacer(Modifier.weight(1f))
            if (!model.isSceneVideoSourceActive(scene = scene)) {
                SystemImage("cable.connector.slash", fontSize = 17.sp)
            }
            GrayTextView(model.getCameraPositionName(scene = scene))
        }
        if (videoSource.cameraPosition != null) {
            VideoSourceRotationView(
                selectedRotation = videoSourceRotation,
                onSelectedRotationChange = { value ->
                    scene.videoSourceRotation = value
                    model.sceneVideoSourceRotationChanged()
                },
            )
        }
        Toggle(
            localized("Mirror"),
            isOn = mirror,
            onChange = { value ->
                scene.mirror = value
                model.sceneVideoSourceSettingsChanged()
            },
        )
        Toggle(
            localized("Override video stabilization"),
            isOn = overrideVideoStabilizationMode,
            onChange = { value ->
                scene.overrideVideoStabilizationMode = value
                model.sceneVideoSourceSettingsChanged()
            },
        )
        if (overrideVideoStabilizationMode) {
            VideoStabilizationView(model = model, scene = scene)
        }
        if (videoSource.cameraPosition != null) {
            Toggle(
                localized("Fill frame"),
                isOn = fillFrame,
                onChange = { value ->
                    scene.fillFrame = value
                    model.sceneVideoSourceSettingsChanged()
                },
            )
            Toggle(
                localized("Face effects"),
                isOn = faceEffectsEnabled,
                onChange = { value ->
                    scene.faceEffectsEnabled = value
                    model.sceneUpdated()
                },
            )
        }
    }
    Alert(
        title = startScreenCatptureHelp,
        isPresented = presentingScreenCaptureAlert,
        onDismissRequest = { presentingScreenCaptureAlert = false },
    ) {
        Button("Got it") {
            presentingScreenCaptureAlert = false
        }
    }
}

@Composable
private fun QuickSwitchGroupView(model: Model = LocalModel.current, database: Database, scene: SettingsScene) {
    val quickSwitchGroup = scene.quickSwitchGroup
    val forceSceneSwitchTransition = database.forceSceneSwitchTransition
    Section(
        footerContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(localized("Switching between scenes in the same group may be instant."))
                if (forceSceneSwitchTransition) {
                    Text("")
                    Text(localized("⚠️ Disable Settings → Scenes → Scene switching → Force transition to enable groups."))
                }
            }
        },
    ) {
        Picker(
            title = localized("Quick switch group"),
            selection = quickSwitchGroup,
            options = listOf<Int?>(null, 1, 2, 3, 4),
            text = { it?.toString() ?: localized("-- None --") },
            onChange = { value ->
                scene.quickSwitchGroup = value
                model.sceneQuickSwitchGroupChanged(scene = scene)
            },
        )
    }
}

@Composable
private fun SceneColorView(model: Model = LocalModel.current, scene: SettingsScene) {
    val backgroundColorColor = scene.backgroundColorColor
    Section(
        header = localized("Color"),
        footer = localized("Background color of the scene button when selected."),
    ) {
        RgbColorPickerView(
            title = "Background",
            color = backgroundColorColor,
            opacity = true,
            onColorChanged = { scene.backgroundColorColor = it },
            onChange = { rgbColor ->
                scene.backgroundColor = rgbColor
                model.sceneBackgroundColorChanged()
            },
        )
        TextButtonView("Reset") {
            scene.backgroundColor = defaultSegmentedPickerSelectedColor
            scene.backgroundColorColor = scene.backgroundColor.color()
            model.sceneBackgroundColorChanged()
        }
    }
}

@Composable
private fun SceneMicView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val audioMixer by database.debug.audioMixer.collectAsState()
    val overrideMic = scene.overrideMic
    if (audioMixer) {
        Section(
            header = localized("Mic"),
        ) {
            NavigationLink(
                destination = {
                    MicMixerView(
                        model = model,
                        audio = database.audio,
                        mics = database.mics,
                        sceneSelector = model.sceneSelector,
                        sceneId = scene.id,
                    )
                },
            ) {
                Label(title = localized("Audio mixer"), systemImage = "slider.vertical.3")
            }
        }
    } else {
        Section(
            header = localized("Mic"),
            footer = localized("Enable Override to automatically switch to selected mic (if available) when switching to this scene."),
        ) {
            Toggle(
                localized("Override"),
                isOn = overrideMic,
                onChange = { value ->
                    scene.overrideMic = value
                    model.switchMicIfNeededAfterSceneSwitch()
                },
            )
            if (overrideMic) {
                MicView(model = model, scene = scene, mic = model.mic, onNavigate = onNavigate)
            }
        }
    }
}

@Composable
private fun WidgetsView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var presentingAddWidget by remember { mutableStateOf(false) }
    var presentingCreateWizard by remember { mutableStateOf(false) }
    val widgets = model.addableWidgets(scene = scene)

    fun deleteSceneWidget(offsets: IndexSet) {
        var attachCamera = false
        if (model.isSceneShownInSelectedScene(scene = scene)) {
            for (offset in offsets) {
                val widget = model.findWidget(id = scene.widgets[offset].widgetId)
                if (widget != null) {
                    attachCamera = model.isCaptureDeviceWidget(widget = widget)
                }
            }
        }
        scene.widgets.remove(atOffsets = offsets)
        model.sceneUpdated(attachCamera = attachCamera)
        model.sceneSettingsPanelSceneId.value += 1
    }

    Section(
        header = localized("Widgets"),
        footerContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
            ) {
                SwipeLeftToRemoveHelpView(localized("a widget"))
            }
        },
    ) {
        ForEach(
            scene.widgets,
            id = { it.id },
            onDelete = { deleteSceneWidget(it) },
            onMove = { froms, to ->
                scene.widgets.move(fromOffsets = froms, toOffset = to)
                model.sceneUpdated()
                model.sceneSettingsPanelSceneId.value += 1
            },
        ) { sceneWidget ->
            ContextMenuDeleteButton(
                action = {
                    val offset = scene.widgets.indexOfFirst { it.id == sceneWidget.id }
                    if (offset != -1) {
                        deleteSceneWidget(setOf(offset))
                    }
                },
            ) {
                SceneWidgetView(
                    model = model,
                    database = database,
                    sceneWidget = sceneWidget,
                    onNavigate = onNavigate,
                )
            }
        }
        AddButtonView {
            if (widgets.isNotEmpty()) {
                presentingAddWidget = true
            }
        }
        Sheet(isPresented = presentingAddWidget, onDismissRequest = { presentingAddWidget = false }) {
            Column(
                modifier = Modifier
                    .padding(5.dp)
                    .widthIn(min = 220.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                for (widget in widgets) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                model.appendWidgetToScene(scene = scene, widget = widget)
                                presentingAddWidget = false
                            }
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconAndTextView(widget.image(), widget.name)
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        CreateButtonView {
            model.createWidgetWizard.reset(scene = scene)
            presentingCreateWizard = true
        }
        Sheet(isPresented = presentingCreateWizard, onDismissRequest = { presentingCreateWizard = false }) {
            WidgetWizardSheetView(
                model = model,
                database = database,
                presentingCreateWizard = presentingCreateWizard,
                onPresentingCreateWizardChange = { presentingCreateWizard = it },
            )
        }
    }
}

@Composable
fun SceneSettingsView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val name = scene.name
    val scenes = database.scenes
    Form(title = localized("Scene")) {
        NameEditView(
            name = name,
            onNameChange = { scene.name = it },
            existingNames = scenes,
        )
        WidgetsView(model = model, database = database, scene = scene, onNavigate = onNavigate)
        VideoSourceView(
            model = model,
            scene = scene,
            videoSources = model.videoSources,
            onNavigate = onNavigate,
        )
        QuickSwitchGroupView(model = model, database = database, scene = scene)
        SceneMicView(model = model, database = database, scene = scene, onNavigate = onNavigate)
        SceneColorView(model = model, scene = scene)
        FeatureVideosSectionView(videos = listOf(FeatureVideo.widgetPositioning))
    }
}
