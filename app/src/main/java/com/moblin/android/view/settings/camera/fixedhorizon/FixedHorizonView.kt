package com.moblin.android.view.settings.camera.fixedhorizon

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.runtime.Composable
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.sceneUpdated
import com.moblin.android.LocalModel

@Composable
fun FixedHorizonView(model: Model = LocalModel.current, camera: SettingsCamera) {
    Toggle(
        title = "Fixed horizon",
        isOn = camera.fixedHorizon,
        onChange = { value ->
            camera.fixedHorizon = value
            model.sceneUpdated()
        },
    )
}
