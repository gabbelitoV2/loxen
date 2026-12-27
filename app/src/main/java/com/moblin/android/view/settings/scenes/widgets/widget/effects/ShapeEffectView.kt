package com.moblin.android.view.settings.scenes.widgets.widget.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.*
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsVideoEffect
import com.moblin.android.various.settings.SettingsVideoEffectShape
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.view.utils.RgbColorPickerView
import com.moblin.android.various.model.shapeEffectSettingsChanged

@Composable
private fun CornerRadiusView(
    shape: SettingsVideoEffectShape,
    updateWidget: () -> Unit
) {
    Section(header = "Corner radius") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FormSlider(
                value = shape.cornerRadius.toFloat(),
                onValueChange = {
                    shape.cornerRadius = it.toFloat()
                    updateWidget()
                },
                modifier = Modifier.weight(1f),
                valueRange = 0f..1f
            )
            Box(
                modifier = Modifier.width(35.dp),
                contentAlignment = Alignment.Center
            ) {
                Text((shape.cornerRadius * 100).toInt().toString())
            }
        }
    }
}

@Composable
private fun BorderView(
    shape: SettingsVideoEffectShape,
    updateWidget: () -> Unit
) {
    Section(header = "Border") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Width")
            FormSlider(
                value = shape.borderWidth.toFloat(),
                onValueChange = {
                    shape.borderWidth = it.toDouble()
                    updateWidget()
                },
                modifier = Modifier.weight(1f),
                valueRange = 0f..1f
            )
        }
        RgbColorPickerView(
            title = "Color",
            color = shape.borderColorColor,
            onColorChanged = { color: Color ->
                shape.borderColorColor = color
                updateWidget()
            },
            onChange = { color ->
                shape.borderColor = color
                updateWidget()
            }
        )
    }
}

@Composable
fun ShapeEffectView(
    model: Model = LocalModel.current,
    widget: SettingsWidget,
    effect: SettingsVideoEffect,
    shape: SettingsVideoEffectShape
) {
    fun updateWidget() {
        model.shapeEffectSettingsChanged(widget = widget, effect = effect)
    }

    CornerRadiusView(shape = shape, updateWidget = { updateWidget() })
    BorderView(shape = shape, updateWidget = { updateWidget() })
}
