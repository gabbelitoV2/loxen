package com.moblin.android.view.utils

import androidx.compose.runtime.Composable

@Composable
fun PositionEditView(
    title: String,
    number: Double,
    onNumberChange: (Double) -> Unit,
    onSubmit: () -> Unit,
    incrementImageName: String,
    decrementImageName: String,
    mirror: Boolean,
    total: Double,
    onEditing: (Boolean) -> Unit = {},
) {
    ValueEditCompactView(
        title = title,
        number = number,
        onNumberChange = onNumberChange,
        minimum = -100.0,
        maximum = 100.0,
        total = total,
        onSubmit = onSubmit,
        incrementImageName = incrementImageName,
        decrementImageName = decrementImageName,
        mirror = mirror,
        onEditing = onEditing,
    )
}
