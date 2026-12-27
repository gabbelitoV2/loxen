package com.moblin.android.view.settings.scenes.scene

import androidx.compose.runtime.Composable
import com.moblin.android.LocalModel
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetLayoutView
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetSettingsSectionsView
import com.moblin.android.view.utils.FeatureVideosSectionView
import com.moblin.android.various.FeatureVideo

@Composable
fun SceneWidgetSettingsView(
    model: Model = LocalModel.current,
    database: Database,
    sceneWidget: SettingsSceneWidget,
    widget: SettingsWidget,
    size: CGSize,
) {
    Form(title = widget.name) {
        WidgetLayoutView(model = model, sceneWidget = sceneWidget, widget = widget, size = size)
        WidgetSettingsSectionsView(model = model, database = database, widget = widget)
        FeatureVideosSectionView(videos = listOf(FeatureVideo.widgetPositioning))
    }
}
