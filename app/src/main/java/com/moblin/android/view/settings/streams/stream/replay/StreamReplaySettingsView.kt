package com.moblin.android.view.settings.streams.stream.replay

import android.util.Size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moblin.android.LocalModel
import com.moblin.android.common.various.formatShortDuration
import com.moblin.android.localized
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormButton
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.streamReplayEnabledUpdated
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.SettingsStreamReplay
import com.moblin.android.various.settings.SettingsStreamReplayStinger
import com.moblin.android.various.settings.SettingsStreamReplayTransitionType
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorAlignedLayout
import com.moblin.android.view.settings.scenes.widgets.widget.AlignmentPickerView
import com.moblin.android.view.settings.scenes.widgets.widget.CopyPasteLayoutView
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.CommandCopyView
import com.moblin.android.view.utils.DocumentPickerView
import com.moblin.android.view.utils.PositionEditView
import com.moblin.android.view.utils.SizeEditView
import com.moblin.android.view.utils.TextButtonView
import java.io.File

private const val ffmpegCommand =
    "ffmpeg -c:v libvpx-vp9 -i input.webm -c:v hevc_videotoolbox -alpha_quality 1 -vtag hvc1 output.mov"

@Composable
private fun HelpView(presentingHelp: Boolean, onPresentingHelpChange: (Boolean) -> Unit) {
    Form(
        title = "Help",
        toolbar = {
            CloseToolbar(
                presenting = presentingHelp,
                onPresentingChange = onPresentingHelpChange,
            )
        },
    ) {
        Section(
            header = "How to convert `.webm` (VP9) to `.mov` (HEVC) with alpha channel",
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(localized("NOTE: Only works on Mac as `hevc_videotoolbox` uses Apple’s encoder."))
                Text("")
                CommandCopyView(command = ffmpegCommand)
            }
        }
    }
}

@Composable
private fun StingerView(
    model: Model = LocalModel.current,
    title: String,
    stinger: MutableState<SettingsStreamReplayStinger>,
) {
    var showPicker by remember { mutableStateOf(false) }
    var presentingHelp by remember { mutableStateOf(false) }

    fun onUrl(url: String) {
        stinger.value = stinger.value.copy(name = url.substringAfterLast('/'))
        val filename = stinger.value.makeFilename()
        if (filename != null) {
            model.replayTransitionsStorage.remove(filename = filename)
            model.replayTransitionsStorage.add(filename = filename, url = File(url))
        }
    }

    NavigationLink(
        destination = {
            Form(title = title) {
                Section(
                    footer = "Use the HEVC/H.265 codec with alpha channel for transparent background.",
                ) {
                    FormButton(
                        title = if (stinger.value.name.isEmpty()) "Select video" else stinger.value.name,
                        centered = true,
                    ) {
                        showPicker = true
                        model.onDocumentPickerUrl = { url -> onUrl(url) }
                    }
                }
                Section {
                    TextButtonView(
                        title = localized("Help"),
                        action = { presentingHelp = true },
                    )
                }
            }
            if (showPicker) {
                Sheet(onDismissRequest = { showPicker = false }) {
                    DocumentPickerView(
                        model = model,
                        types = listOf("movie"),
                    )
                }
            }
            if (presentingHelp) {
                Sheet(onDismissRequest = { presentingHelp = false }) {
                    HelpView(
                        presentingHelp = presentingHelp,
                        onPresentingHelpChange = { presentingHelp = it },
                    )
                }
            }
        },
    ) {
        Text(localized(title))
        Spacer(modifier = Modifier.weight(1f))
        GrayTextView(text = stinger.value.name)
    }
}

@Composable
private fun LayoutView(
    model: Model = LocalModel.current,
    replay: SettingsStreamReplay,
) {
    val layout = binding(get = { replay.layout }, set = { replay.layout = it })

    fun dimensions(): Size {
        return model.stream.value.resolution.dimensions(model.stream.value.portrait)
    }

    @Composable
    fun generalAndAlignmentPicker() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(IntrinsicSize.Min),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                CopyPasteLayoutView(
                    layout = layout,
                    hasCrop = false,
                )
                Spacer(modifier = Modifier.weight(1f))
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(formPalette().separator),
            )
            AlignmentPickerView(alignment = replay.layout.alignment) { alignment ->
                val dimensions = dimensions()
                val canvasSize = CGSize(
                    width = dimensions.width.toDouble(),
                    height = dimensions.height.toDouble(),
                )
                val size = CGSize(
                    width = canvasSize.width * replay.layout.size / 100,
                    height = canvasSize.height * replay.layout.size / 100,
                )
                replay.layout = sceneEditorAlignedLayout(
                    layout = replay.layout,
                    alignment = alignment,
                    size = size,
                    canvasSize = canvasSize,
                )
            }
        }
    }

    Section(header = "Layout") {
        generalAndAlignmentPicker()
        PositionEditView(
            title = "X",
            number = replay.layout.x,
            onNumberChange = { replay.layout = replay.layout.copy(x = it) },
            onSubmit = {},
            incrementImageName = "arrow.forward.circle",
            decrementImageName = "arrow.backward.circle",
            mirror = replay.layout.alignment.mirrorPositionHorizontally(),
            total = dimensions().width.toDouble(),
        )
        PositionEditView(
            title = "Y",
            number = replay.layout.y,
            onNumberChange = { replay.layout = replay.layout.copy(y = it) },
            onSubmit = {},
            incrementImageName = "arrow.down.circle",
            decrementImageName = "arrow.up.circle",
            mirror = replay.layout.alignment.mirrorPositionVertically(),
            total = dimensions().height.toDouble(),
        )
        SizeEditView(
            number = replay.layout.size,
            onNumberChange = { replay.layout = replay.layout.copy(size = it) },
            total = dimensions().width.toDouble(),
            onSubmit = {},
        )
    }

    LaunchedEffect(
        replay.layout.alignment,
        replay.layout.x,
        replay.layout.y,
        replay.layout.size,
    ) {
        model.replayEffect?.setLayout(layout = replay.layout)
    }
}

@Composable
fun StreamReplaySettingsView(
    model: Model = LocalModel.current,
    stream: SettingsStream,
    replay: SettingsStreamReplay,
) {
    Form(title = "Replay") {
        Section {
            Toggle(
                title = "Enabled",
                isOn = replay.enabled,
                onChange = { enabled ->
                    replay.enabled = enabled
                    if (stream.enabled) {
                        model.streamReplayEnabledUpdated()
                    }
                },
            )
        }
        LayoutView(
            model = model,
            replay = replay,
        )
        Section {
            Picker(
                title = "Transition",
                selection = replay.transitionType,
                options = SettingsStreamReplayTransitionType.entries,
                text = { it.toString() },
            ) { transitionType ->
                replay.transitionType = transitionType
            }
            when (replay.transitionType) {
                SettingsStreamReplayTransitionType.fade -> Unit
                SettingsStreamReplayTransitionType.stingers -> {
                    StingerView(
                        model = model,
                        title = "In video",
                        stinger = binding(get = { replay.inStinger }, set = { replay.inStinger = it }),
                    )
                    StingerView(
                        model = model,
                        title = "Out video",
                        stinger = binding(get = { replay.outStinger }, set = { replay.outStinger = it }),
                    )
                }
                SettingsStreamReplayTransitionType.none -> Unit
            }
        }
        Section(
            footer = "Seconds to record after the Instant replay/Save replay button is pressed.",
        ) {
            Picker(
                title = "Post trigger delay",
                selection = replay.postTriggerDelay,
                options = listOf(2, 3, 4, 5),
                text = { formatShortDuration(seconds = it) },
            ) { delay ->
                replay.postTriggerDelay = delay
            }
        }
    }
}
