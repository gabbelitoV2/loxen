package com.moblin.android.view.utils

import androidx.compose.runtime.Composable

@Composable
fun SizeEditView(
    number: Double,
    onNumberChange: (Double) -> Unit,
    zero: Double = 0.0,
    total: Double,
    onSubmit: () -> Unit,
    onEditing: (Boolean) -> Unit = { _ -> },
) {
    ValueEditCompactView(
        title = "Size",
        number = number,
        onNumberChange = onNumberChange,
        minimum = 1.0,
        maximum = 100.0,
        zero = zero,
        total = total,
        onSubmit = onSubmit,
        incrementImageName = "square.resize.up",
        decrementImageName = "square.resize.down",
        mirror = false,
        onEditing = onEditing,
    )
}
