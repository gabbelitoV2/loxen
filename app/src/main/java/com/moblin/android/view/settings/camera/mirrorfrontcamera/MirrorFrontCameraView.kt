package com.moblin.android.view.settings.camera.mirrorfrontcamera

import androidx.compose.runtime.Composable
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsMirrorFrontCamera

@Composable
fun MirrorFrontCameraView(model: Model = LocalModel.current, database: Database) {
    Picker(
        title = "Mirror front camera",
        selection = database.mirrorFrontCamera,
        options = SettingsMirrorFrontCamera.entries,
        text = { it.toString() },
    ) {
        database.mirrorFrontCamera = it
        model.attachCamera()
    }
}
