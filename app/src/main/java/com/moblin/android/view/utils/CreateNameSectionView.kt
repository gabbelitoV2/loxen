package com.moblin.android.view.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formPalette

@Composable
fun CreateNameSectionView(
    name: MutableState<String>,
    baseName: String,
    existingNames: List<String>,
) {
    Section(
        header = "Name",
        footerContent = {
            val message = nameInUseError(name = name.value.trim(), existingNames = existingNames)
            if (message != null) {
                Text(
                    text = message,
                    color = formPalette().red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            }
        },
    ) {
        FormRow {
            val palette = formPalette()
            BasicTextField(
                value = name.value,
                onValueChange = { name.value = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 17.sp, color = palette.label),
                cursorBrush = SolidColor(palette.accent),
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box {
                        if (name.value.isEmpty()) {
                            Text(
                                text = baseName,
                                color = palette.tertiaryLabel,
                                fontSize = 17.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
    }
}
