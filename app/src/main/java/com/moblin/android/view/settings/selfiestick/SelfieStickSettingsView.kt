package com.moblin.android.view.settings.selfiestick

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsControllerFunction
import com.moblin.android.various.settings.SettingsSelfieStick
import com.moblin.android.view.settings.gamecontrollers.ControllerButtonView
import com.moblin.android.view.utils.TradingCardView

@Composable
fun SelfieStickDoesNotWorkView(camera: SettingsCamera, selfieStick: SettingsSelfieStick) {
    val cameraControlsEnabled = camera.controlsEnabled
    val enabled by selfieStick.enabled.collectAsState()
    if (cameraControlsEnabled && enabled) {
        Text("⚠️ Selfie stick button does not work with Camera controls enabled.")
    }
}

private fun functions(): List<SettingsControllerFunction> {
    return SettingsControllerFunction.entries.filter {
        it != SettingsControllerFunction.UNUSED &&
            it != SettingsControllerFunction.ZOOM_IN &&
            it != SettingsControllerFunction.ZOOM_OUT
    }
}

@Composable
fun SelfieStickSettingsView(model: Model = LocalModel.current, selfieStick: SettingsSelfieStick) {
    Form(title = "Selfie stick") {
        Section {
            TradingCardView(
                name = "SelfieStick",
                background = Color(red = 0xD2 / 255f, green = 0xE0 / 255f, blue = 0xD8 / 255f),
            )
        }
        Section(
            header = "Button",
            footer = "⚠️ Hijacks volume buttons. You can only change volume in Control Center when enabled.",
        ) {
            val enabled by selfieStick.enabled.collectAsState()
            val function by selfieStick.function.collectAsState()
            val functionData by selfieStick.functionData.collectAsState()
            Toggle("Enabled", isOn = enabled) { selfieStick.enabled.value = it }
            ControllerButtonView(
                model = model,
                functions = functions(),
                function = function,
                onFunctionChange = { selfieStick.function.value = it },
                functionData = functionData,
                onFunctionDataChange = { selfieStick.functionData.value = it },
            )
            SelfieStickDoesNotWorkView(camera = model.database.camera, selfieStick = selfieStick)
        }
    }
}
