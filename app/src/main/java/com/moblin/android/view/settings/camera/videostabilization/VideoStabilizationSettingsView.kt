package com.moblin.android.view.settings.camera.videostabilization

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.runtime.Composable
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.videoStabilizationModes
import com.moblin.android.LocalModel

@Composable
fun VideoStabilizationSettingsView(model: Model = LocalModel.current, camera: SettingsCamera) {
    Picker(
        title = localized("Video stabilization"),
        selection = camera.videoStabilizationMode,
        options = videoStabilizationModes,
        text = { it.toString() },
        onChange = {
            camera.videoStabilizationMode = it
            model.attachCamera()
        },
    )
}
