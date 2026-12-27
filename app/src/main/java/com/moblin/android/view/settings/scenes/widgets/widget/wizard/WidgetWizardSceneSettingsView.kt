package com.moblin.android.view.settings.scenes.widgets.widget.wizard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.PickerStyle
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.various.model.CreateWidgetWizard
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsWidgetScene
import com.moblin.android.view.settings.scenes.scene.SceneWizardSheetView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.TextButtonView
import java.util.UUID
import com.moblin.android.LocalModel
import com.moblin.android.various.model.sceneEnabledChanged
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetWizardCreateButtonView
import com.moblin.android.view.settings.scenes.widgets.widget.basicWidgetSettingsTitle

@Composable
fun WidgetWizardSceneSettingsView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsWidgetScene,
    createWidgetWizard: CreateWidgetWizard,
    presentingCreateWizard: Boolean,
    onPresentingCreateWizardChange: (Boolean) -> Unit,
) {
    var presentingCreateSceneWizard by remember { mutableStateOf(false) }

    fun sceneCreated(newScene: SettingsScene) {
        newScene.enabled = false
        model.sceneEnabledChanged(scene = newScene)
        scene.sceneId = newScene.id
    }

    Form(
        title = basicWidgetSettingsTitle(createWidgetWizard),
        toolbar = {
            CloseToolbar(
                presenting = presentingCreateWizard,
                onPresentingChange = onPresentingCreateWizardChange,
            )
        },
    ) {
        Section(header = "Scene") {
            val sceneOptions = listOf<UUID?>(null) + database.scenes.map { it.id as UUID? }
            Picker(
                title = "",
                selection = scene.sceneId,
                options = sceneOptions,
                text = { id ->
                    if (id == null) {
                        localized("-- None --")
                    } else {
                        database.scenes.firstOrNull { it.id == id }?.name ?: ""
                    }
                },
                pickerStyle = PickerStyle.inline,
                onChange = { scene.sceneId = it },
            )
            TextButtonView(title = "Create scene") {
                model.createSceneWizard.reset()
                presentingCreateSceneWizard = true
            }
            Sheet(
                isPresented = presentingCreateSceneWizard,
                onDismissRequest = { presentingCreateSceneWizard = false },
            ) {
                SceneWizardSheetView(
                    database = database,
                    presentingCreateWizard = presentingCreateSceneWizard,
                    onPresentingCreateWizardChange = { presentingCreateSceneWizard = it },
                    nameOnly = true,
                    onCreated = { newScene -> sceneCreated(newScene = newScene) },
                    model = model,
                )
            }
        }
        WidgetWizardCreateButtonView(
            model = model,
            createWidgetWizard = createWidgetWizard,
            presentingCreateWizard = presentingCreateWizard,
            onPresentingCreateWizardChange = onPresentingCreateWizardChange,
        )
    }
}
