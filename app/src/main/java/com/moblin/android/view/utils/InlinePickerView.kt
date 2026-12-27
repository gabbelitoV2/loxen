package com.moblin.android.view.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.PickerStyle
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formFootnoteStyle
import com.moblin.android.platform.swiftui.rememberDismiss
import com.moblin.android.various.model.Model
import com.moblin.android.various.utils.isPhone
import com.moblin.android.view.settings.ingests.mobcamclient.MobcamClientStreamDeviceView
import com.moblin.android.view.settings.screencapture.ScreenCaptureTargetView
import com.moblin.android.LocalModel
import com.moblin.android.various.model.getMobcamStream
import com.moblin.android.various.model.getScreenCapture

data class InlinePickerItem(
    val id: String,
    val text: String,
)

@Composable
private fun InlinePickerSectionView(
    onChange: (String) -> Unit,
    footers: List<String>,
    items: List<InlinePickerItem>,
    selectedId: MutableState<String>,
) {
    val selectedIdValue = selectedId.value

    val options = if (items.any { it.id == selectedIdValue }) {
        items
    } else {
        items + InlinePickerItem(id = selectedIdValue, text = localized("Unknown 😢"))
    }

    val selectedItem = options.firstOrNull { it.id == selectedIdValue }
        ?: InlinePickerItem(id = selectedIdValue, text = selectedIdValue)

    val footerContent: (@Composable () -> Unit)? = if (footers.isEmpty()) {
        null
    } else {
        {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                footers.forEach { footer ->
                    Text(text = footer, style = formFootnoteStyle)
                }
            }
        }
    }

    Section(footerContent = footerContent) {
        Picker(
            title = "",
            selection = selectedItem,
            options = options,
            text = { it.text },
            pickerStyle = PickerStyle.inline,
            onChange = { item ->
                selectedId.value = item.id
                onChange(item.id)
            },
        )
    }
}

@Composable
fun InlinePickerView(
    title: String,
    onChange: (String) -> Unit,
    footers: List<String> = emptyList(),
    items: List<InlinePickerItem>,
    initialSelectedId: String,
    onDismiss: () -> Unit = rememberDismiss(),
) {
    val selectedId = remember(initialSelectedId) { mutableStateOf(initialSelectedId) }

    Form(title = localized(title)) {
        InlinePickerSectionView(
            onChange = { id ->
                onChange(id)
                onDismiss()
            },
            footers = footers,
            items = items,
            selectedId = selectedId,
        )
    }
}

@Composable
fun VideoSourcePickerView(
    model: Model = LocalModel.current,
    title: String = "Video source",
    onChange: (String) -> Unit,
    footers: List<String> = emptyList(),
    items: List<InlinePickerItem>,
    initialSelectedId: String,
) {
    val selectedIdState = remember(initialSelectedId) { mutableStateOf(initialSelectedId) }
    val selectedId by selectedIdState

    Form(title = localized(title)) {
        InlinePickerSectionView(
            onChange = onChange,
            footers = footers + (if (isPhone()) {
                listOf(localized("iPhone does not support USB cameras."))
            } else {
                emptyList()
            }),
            items = items,
            selectedId = selectedIdState,
        )
        model.getScreenCapture(idString = selectedId)?.let { screenCapture ->
            ScreenCaptureTargetView(model = model, screenCapture = screenCapture)
        }
        model.getMobcamStream(idString = selectedId)?.let { stream ->
            MobcamClientStreamDeviceView(
                model = model,
                mobcamClient = model.database.mobcamClient,
                stream = stream,
            )
        }
        ShortcutSectionView {
            IngestsShortcutView(model = model)
            ScreenCapturesShortcutView(model = model)
        }
    }
}
