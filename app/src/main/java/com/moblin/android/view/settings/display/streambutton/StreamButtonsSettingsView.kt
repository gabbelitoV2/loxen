package com.moblin.android.view.settings.display.streambutton

import com.moblin.android.various.settings.SettingsDisplay
import androidx.compose.runtime.Composable
import com.moblin.android.common.various.color
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.various.settings.defaultStreamButtonColor
import com.moblin.android.view.utils.RgbColorPickerView
import com.moblin.android.view.utils.TextButtonView

@Composable
fun StreamButtonsSettingsView(display: SettingsDisplay) {
    Form(title = localized("Stream button")) {
        Section(header = localized("Color")) {
            RgbColorPickerView(
                title = localized("Background"),
                color = display.streamButtonColorColor,
                onColorChanged = { color ->
                    display.streamButtonColorColor = color
                },
                onChange = { color ->
                    display.streamButtonColor = color
                },
            )
            TextButtonView(
                title = localized("Reset"),
                action = {
                    display.streamButtonColor = defaultStreamButtonColor
                    display.streamButtonColorColor = defaultStreamButtonColor.color()
                },
            )
        }
    }
}
