package com.moblin.android.view.settings.camera.mirrorfrontcamera

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.runtime.Composable
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsMirrorFrontCamera

@Composable
fun MirrorFrontCameraView(model: Model = LocalModel.current, camera: SettingsCamera) {
    Picker(
        title = "Mirror front camera",
        selection = camera.mirrorFrontCamera,
        options = SettingsMirrorFrontCamera.entries,
        text = { it.toString() },
    ) {
        camera.mirrorFrontCamera = it
        model.attachCamera()
    }
}
