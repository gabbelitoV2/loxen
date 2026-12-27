package com.moblin.android.view.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.common.various.formatTwoDecimals
import com.moblin.android.localized
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.swiftui.FormSlider
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.videoeffects.toPixels
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ValueEditView(
    title: String,
    number: Float,
    value: String,
    minimum: Float,
    maximum: Float,
    onSubmit: (String) -> String,
    increment: Float = 1f,
    unit: String? = null,
) {
    val palette = formPalette()
    var numberState by remember { mutableStateOf(number) }
    var valueState by remember { mutableStateOf(value) }
    var initialised by remember { mutableStateOf(false) }

    fun add(offset: Float) {
        val parsed = valueState.toFloatOrNull()
        if (parsed != null) {
            numberState = (parsed + offset).coerceIn(minimum, maximum)
            valueState = numberState.toString()
        }
    }

    fun commit() {
        valueState = onSubmit(valueState.trim())
        add(0f)
    }

    fun snap(raw: Float): Float {
        if (increment <= 0f) {
            return raw.coerceIn(minimum, maximum)
        }
        val steps = ((raw - minimum) / increment).roundToInt()
        return (minimum + steps * increment).coerceIn(minimum, maximum)
    }

    val minusInteractionSource = remember { MutableInteractionSource() }
    val minusPressed by minusInteractionSource.collectIsPressedAsState()
    val plusInteractionSource = remember { MutableInteractionSource() }
    val plusPressed by plusInteractionSource.collectIsPressedAsState()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.width(70.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = title, color = palette.label)
                Spacer(Modifier.weight(1f))
            }
            BasicTextField(
                value = valueState,
                onValueChange = { valueState = it },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState ->
                        if (!focusState.isFocused) {
                            commit()
                        }
                    },
                textStyle = formBodyStyle.copy(color = palette.label),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = {
                    commit()
                }),
                cursorBrush = SolidColor(palette.accent),
            )
            unit?.let { unitName ->
                Text(text = unitName, color = palette.label)
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(palette.separator),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(40.dp)
                    .alpha(if (minusPressed) 0.2f else 1f)
                    .clickable(
                        interactionSource = minusInteractionSource,
                        indication = null,
                    ) {
                        add(-increment)
                        commit()
                    },
            ) {
                Text(text = "-", fontSize = 25.sp, color = palette.accent)
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(palette.separator),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(40.dp)
                    .alpha(if (plusPressed) 0.2f else 1f)
                    .clickable(
                        interactionSource = plusInteractionSource,
                        indication = null,
                    ) {
                        add(increment)
                        commit()
                    },
            ) {
                Text(text = "+", fontSize = 25.sp, color = palette.accent)
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(palette.separator),
            )
        }
        FormSlider(
            value = numberState,
            onValueChange = { raw -> numberState = snap(raw) },
            valueRange = minimum..maximum,
        )
    }

    LaunchedEffect(numberState) {
        if (initialised) {
            valueState = onSubmit(numberState.toString())
        } else {
            initialised = true
        }
    }
}

@Composable
private fun RepeatButtonView(
    image: String,
    disabled: Boolean,
    onEditing: (Boolean) -> Unit,
    action: () -> Unit,
) {
    val palette = formPalette()
    val scope = rememberCoroutineScope()
    var repeater by remember { mutableStateOf<Job?>(null) }
    val latestAction by rememberUpdatedState(action)
    val latestOnEditing by rememberUpdatedState(onEditing)

    fun pressingChanged(pressing: Boolean) {
        latestOnEditing(pressing)
        repeater?.cancel()
        repeater = null
        if (!pressing || disabled) {
            return
        }
        latestAction()
        repeater = scope.launch {
            delay(300)
            while (isActive) {
                latestAction()
                delay(15)
            }
        }
    }

    SystemImage(
        name = image,
        fontSize = 28.sp,
        modifier = Modifier.pointerInput(disabled) {
            detectTapGestures(
                onPress = {
                    pressingChanged(true)
                    tryAwaitRelease()
                    pressingChanged(false)
                },
            )
        },
        tint = if (disabled) palette.tertiaryLabel else palette.accent,
    )

    DisposableEffect(Unit) {
        onDispose {
            repeater?.cancel()
        }
    }
}

@Composable
fun ValueEditCompactView(
    title: String,
    number: Double,
    onNumberChange: (Double) -> Unit,
    minimum: Double,
    maximum: Double,
    zero: Double = 0.0,
    total: Double,
    onSubmit: () -> Unit,
    incrementImageName: String,
    decrementImageName: String,
    mirror: Boolean,
    onEditing: (Boolean) -> Unit = {},
) {
    val palette = formPalette()
    var valueState by remember { mutableStateOf("") }

    fun pixels(number: Double): Double {
        return zero + toPixels(number, total - zero)
    }

    fun format(number: Double): String {
        return formatTwoDecimals(pixels(number))
    }

    fun set(pixels: Double) {
        val newNumber = ((pixels - zero) * 100 / (total - zero)).coerceIn(minimum, maximum)
        onNumberChange(newNumber)
        valueState = format(newNumber)
        onSubmit()
    }

    fun submit() {
        val parsed = valueState.trim().toDoubleOrNull()
        if (parsed != null) {
            onEditing(true)
            set(parsed)
            onEditing(false)
        } else {
            valueState = format(number)
        }
    }

    fun add(offset: Double) {
        set(pixels(number) + offset)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = localized(title),
            color = palette.label,
            modifier = Modifier.widthIn(min = 60.dp),
        )
        BasicTextField(
            value = valueState,
            onValueChange = { valueState = it },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused) {
                        submit()
                    }
                },
            textStyle = formBodyStyle.copy(color = palette.label),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = {
                submit()
            }),
            cursorBrush = SolidColor(palette.accent),
        )
        RepeatButtonView(
            image = decrementImageName,
            disabled = number == (if (mirror) maximum else minimum),
            onEditing = onEditing,
        ) {
            add(if (mirror) 1.0 else -1.0)
        }
        RepeatButtonView(
            image = incrementImageName,
            disabled = number == (if (mirror) minimum else maximum),
            onEditing = onEditing,
        ) {
            add(if (mirror) -1.0 else 1.0)
        }
    }

    var initialised by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        valueState = format(number)
        initialised = true
    }

    LaunchedEffect(number) {
        if (initialised) {
            valueState = format(number)
        }
    }

    LaunchedEffect(total) {
        if (initialised) {
            valueState = format(number)
        }
    }
}
