package com.moblin.android.view.settings.display.localoverlays

import com.moblin.android.various.settings.SettingsDisplay
import androidx.compose.runtime.Composable
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.various.settings.SettingsShow
import com.moblin.android.various.settings.SettingsZoomAndSceneButtonsLayout
import com.moblin.android.view.utils.FeatureVideosSectionView
import com.moblin.android.various.FeatureVideo

@Composable
fun LocalOverlaysZoomAndSceneControlsSettingsView(display: SettingsDisplay, show: SettingsShow) {
    Form(title = "Zoom and scene controls") {
        Section(
            header = "General",
            footer = "The layout is only used in landscape.",
        ) {
            Picker(
                title = "Layout",
                selection = display.zoomAndSceneButtonsLayout,
                options = SettingsZoomAndSceneButtonsLayout.entries,
                text = { it.toString() },
            ) {
                display.zoomAndSceneButtonsLayout = it
            }
            Toggle(
                title = "Big buttons",
                isOn = binding({ display.zoomAndSceneBigButtons }, { display.zoomAndSceneBigButtons = it }),
            )
        }
        Section(header = "Zoom") {
            Toggle(
                title = "Buttons",
                isOn = binding({ show.zoomPresets }, { show.zoomPresets = it }),
            )
            Toggle(
                title = "Slider",
                isOn = binding({ show.zoomSlider }, { show.zoomSlider = it }),
            )
        }
        FeatureVideosSectionView(videos = listOf(FeatureVideo.zoomAndSceneControls))
    }
}
