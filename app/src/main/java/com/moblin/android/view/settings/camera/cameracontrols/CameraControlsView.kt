package com.moblin.android.view.settings.camera.cameracontrols

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.runtime.Composable
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.setCameraControlsEnabled
import com.moblin.android.LocalModel

@Composable
fun CameraControlsView(model: Model = LocalModel.current, camera: SettingsCamera) {
    Toggle(
        title = "Camera controls",
        isOn = camera.controlsEnabled,
        onChange = {
            camera.controlsEnabled = it
            model.setCameraControlsEnabled()
        },
    )
}
