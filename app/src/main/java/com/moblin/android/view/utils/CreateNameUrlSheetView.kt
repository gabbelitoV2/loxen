package com.moblin.android.view.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.moblin.android.common.various.cleanUrl
import com.moblin.android.common.various.isValidUrl
import com.moblin.android.common.various.trim
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.LocalTint
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.utils.Named
import com.moblin.android.view.settings.ingests.rtspclient.UrlExamplesButtonView

@Composable
private fun <Item : Named> CreateNameUrlView(
    title: String,
    existingItems: List<Item>,
    baseName: String,
    placeholder: String,
    allowedSchemes: List<String>?,
    examples: List<Pair<String, String>>,
    presenting: MutableState<Boolean>,
    onCreate: (String, String) -> Unit,
) {
    val existingNames = remember { mutableStateOf(emptyList<String>()) }
    val name = remember { mutableStateOf("") }
    val url = remember { mutableStateOf("") }
    val palette = formPalette()

    fun urlError(): String? {
        val cleanedUrl = cleanUrl(url.value)
        if (cleanedUrl.isEmpty()) {
            return null
        }
        return isValidUrl(value = cleanedUrl, allowedSchemes = allowedSchemes)
    }

    fun createDisabled(): Boolean {
        return nameInUseError(name = name.value.trim(), existingNames = existingNames.value) != null ||
            cleanUrl(url.value).isEmpty() ||
            urlError() != null
    }

    fun create() {
        val newName = makeCreateName(
            name = name.value,
            baseName = baseName,
            existingNames = existingItems,
        )
        presenting.value = false
        onCreate(newName, cleanUrl(url.value))
    }

    DisposableEffect(Unit) {
        existingNames.value = existingItems.map { it.name }
        onDispose { }
    }

    Form(
        title = title,
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        CreateNameSectionView(
            name = name,
            baseName = baseName,
            existingNames = existingNames.value,
        )
        Section(
            header = "URL",
            footerContent = {
                urlError()?.let { error ->
                    FormFieldError(error = error)
                }
            },
        ) {
            FormRow {
                BasicTextField(
                    value = url.value,
                    onValueChange = { url.value = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = formBodyStyle.copy(color = palette.label),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                    ),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (url.value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = palette.tertiaryLabel,
                                    style = formBodyStyle,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }
            if (!examples.isEmpty()) {
                UrlExamplesButtonView(examples = examples)
            }
        }
        Section {
            val disabled = createDisabled()
            CompositionLocalProvider(
                LocalTint provides if (disabled) palette.gray else LocalTint.current,
            ) {
                TextButtonView("Create") {
                    if (!disabled) {
                        create()
                    }
                }
            }
        }
    }
}

@Composable
fun <Item : Named> CreateNameUrlSheetView(
    title: String,
    existingItems: List<Item>,
    baseName: String,
    placeholder: String,
    allowedSchemes: List<String>?,
    examples: List<Pair<String, String>>,
    presenting: MutableState<Boolean>,
    onCreate: (String, String) -> Unit,
) {
    CreateNameUrlView(
        title = title,
        existingItems = existingItems,
        baseName = baseName,
        placeholder = placeholder,
        allowedSchemes = allowedSchemes,
        examples = examples,
        presenting = presenting,
        onCreate = onCreate,
    )
}
