package com.moblin.android.view.settings.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.DeleteDisabled
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formFootnoteStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.monospacedDigit
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.DraggableItemPrefixView
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.makeAudioMixerBuiltInMics
import com.moblin.android.various.settings.SettingsMics
import com.moblin.android.various.settings.SettingsMicsMic
import com.moblin.android.LocalModel
import com.moblin.android.various.model.moveAudioMixerBuiltInMicToTop
import com.moblin.android.various.model.moveAudioMixerBuiltInMics

@Composable
private fun BuiltInMicItemView(model: Model = LocalModel.current, mic: SettingsMicsMic, priority: Int) {
    val connected by mic.connected.collectAsState()
    val palette = formPalette()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DraggableItemPrefixView()
        Text(
            text = priority.toString(),
            modifier = Modifier.widthIn(min = 20.dp),
            color = palette.secondaryLabel,
            style = formBodyStyle.monospacedDigit(),
            textAlign = TextAlign.End,
        )
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = mic.name,
                color = if (connected) palette.label else palette.secondaryLabel,
                style = formBodyStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!connected) {
                Text(
                    text = localized("Disconnected"),
                    style = formFootnoteStyle,
                    color = palette.secondaryLabel,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (connected && priority > 1) {
            Button(title = "Use") {
                model.moveAudioMixerBuiltInMicToTop(mic = mic)
            }
        }
    }
}

@Composable
private fun BuiltInMicsListView(model: Model = LocalModel.current, mics: SettingsMics) {
    val list by mics.mics.collectAsState()
    val builtInMics = makeAudioMixerBuiltInMics(mics = list)
    ForEach(
        items = builtInMics.withIndex().toList(),
        id = { it.value.id },
        onDelete = { offsets ->
            val ids = offsets.map { builtInMics[it].id }
            mics._mics.value = mics.mics.value.filterNot { ids.contains(it.id) }
        },
        onMove = { froms, to ->
            model.moveAudioMixerBuiltInMics(fromOffsets = froms, toOffset = to)
        },
    ) { entry ->
        val mic = entry.value
        val connected by mic.connected.collectAsState()
        ContextMenuDeleteButton(
            disabled = connected,
            action = {
                mics._mics.value = mics.mics.value.filterNot { it.id == mic.id }
            },
        ) {
            DeleteDisabled(disabled = connected) {
                BuiltInMicItemView(model = model, mic = mic, priority = entry.index + 1)
            }
        }
    }
}

@Composable
fun BuiltInMicsView(model: Model = LocalModel.current, mics: SettingsMics) {
    Section(
        header = localized("Mic priority, all scenes"),
        footer = localized("Only one of these mics can be used at a time. The highest priority connected mic is used, unless a scene overrides it."),
    ) {
        BuiltInMicsListView(model = model, mics = mics)
    }
}
