package com.moblin.android.view.settings.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.LocalModel
import com.moblin.android.localized
import com.moblin.android.common.various.redThresholdDb
import com.moblin.android.common.various.yellowThresholdDb
import com.moblin.android.common.various.zeroThresholdDb
import com.moblin.android.common.various.formatOneDecimal
import com.moblin.android.common.various.formatTwoDecimals
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.FormSlider
import com.moblin.android.platform.swiftui.Label
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.view.utils.HCenter
import com.moblin.android.view.utils.ShortcutSectionView
import com.moblin.android.various.model.AudioLevel
import com.moblin.android.various.model.AudioMixerMic
import com.moblin.android.various.model.AudioMixerMicFormat
import com.moblin.android.various.model.AudioMixerMicMeter
import com.moblin.android.various.model.AudioMixerMicVideoSource
import com.moblin.android.various.model.AudioProvider
import com.moblin.android.various.model.Mic
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.SceneSelector
import com.moblin.android.various.model.getAudioMixerMics
import com.moblin.android.various.model.makeAudioMixerBuiltInMics
import com.moblin.android.various.model.makeAudioMixerOutputFormat
import com.moblin.android.various.model.micDelayRange
import com.moblin.android.various.model.sceneOverrideBuiltInMicChanged
import com.moblin.android.various.model.setAudioMixerChannels
import com.moblin.android.various.model.setAudioMixerSampleRate
import com.moblin.android.various.model.setMicMuted
import com.moblin.android.various.model.setSceneMicMode
import com.moblin.android.various.model.startMonitoringAudioMixer
import com.moblin.android.various.model.stopMonitoringAudioMixer
import com.moblin.android.various.model.updateAudioMixer
import com.moblin.android.various.model.updateMicDelay
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAudioMixerChannels
import com.moblin.android.various.settings.SettingsAudioMixerSampleRate
import com.moblin.android.various.settings.SettingsMics
import com.moblin.android.various.settings.SettingsMicsMic
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneMicMode
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.SettingsStreamAudioCodec
import java.text.DecimalFormat
import java.util.UUID
import kotlin.math.roundToInt
import com.moblin.android.various.model.updateAudioGain

private fun formatAudioFormat(numberOfChannels: Int, sampleRate: Double): String {
    val channels = when (numberOfChannels) {
        1 -> localized("Mono")
        2 -> localized("Stereo")
        else -> localized("$numberOfChannels channels")
    }
    val kiloHertz = DecimalFormat("0.##").format(sampleRate / 1000)
    return "$channels · $kiloHertz kHz"
}

@Composable
private fun LevelMeterView(level: AudioLevel, active: Boolean, modifier: Modifier = Modifier) {
    val levelValue by level.level.collectAsState()
    fun color(): Color {
        return if (!active) {
            Color(0xFF8E8E93)
        } else if (levelValue > redThresholdDb) {
            Color(0xFFFF3B30)
        } else if (levelValue > yellowThresholdDb) {
            Color(0xFFFFCC00)
        } else {
            Color(0xFF34C759)
        }
    }
    fun fraction(): Float {
        return (1f - levelValue / zeroThresholdDb).coerceIn(0f, 1f)
    }
    Box(modifier = modifier.fillMaxWidth().height(6.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF8E8E93).copy(alpha = 0.25f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction())
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color()),
        )
    }
}

@Composable
private fun LevelRowView(
    level: AudioLevel,
    active: Boolean,
    muted: Boolean,
    showingControls: MutableState<Boolean>,
    onToggleMute: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        LevelMeterView(level = level, active = active, modifier = Modifier.weight(1f))
        Button(action = { onToggleMute() }) {
            Box(modifier = Modifier.size(width = 30.dp, height = 24.dp), contentAlignment = Alignment.Center) {
                SystemImage(
                    name = if (muted) "mic.slash" else "mic",
                    fontSize = 17.sp,
                    tint = if (muted) Color(0xFFFF3B30) else Color(0xFF007AFF),
                )
            }
        }
        Button(action = { showingControls.value = !showingControls.value }) {
            Box(modifier = Modifier.size(width = 30.dp, height = 24.dp), contentAlignment = Alignment.Center) {
                SystemImage(name = "slider.horizontal.3", fontSize = 17.sp, tint = Color(0xFF007AFF))
            }
        }
    }
}

@Composable
private fun ValueHeaderView(title: String, value: String, isDefault: Boolean, onReset: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(localized(title))
        Spacer(modifier = Modifier.weight(1f))
        Text(value)
        Button(action = { onReset() }, enabled = !isDefault) {
            Box(modifier = Modifier.size(width = 30.dp, height = 24.dp), contentAlignment = Alignment.Center) {
                SystemImage(name = "arrow.counterclockwise", fontSize = 17.sp, tint = formPalette().accent)
            }
        }
    }
}

@Composable
private fun StepButtonView(systemImage: String, enabled: Boolean = true, action: () -> Unit) {
    Button(action = { action() }, enabled = enabled) {
        Box(modifier = Modifier.size(width = 30.dp, height = 24.dp), contentAlignment = Alignment.Center) {
            SystemImage(name = systemImage, fontSize = 17.sp, tint = formPalette().accent)
        }
    }
}

private val gainRange: ClosedFloatingPointRange<Float> = -24.0f..24.0f

@Composable
private fun GainView(gainDb: MutableState<Float>, onChange: () -> Unit) {
    fun setGain(value: Float) {
        if (gainDb.value != value) {
            gainDb.value = value
            onChange()
        }
    }
    fun step(steps: Float) {
        setGain((gainDb.value.roundToInt().toFloat() + steps).coerceIn(gainRange))
    }
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ValueHeaderView(
            title = "Gain",
            value = "${formatOneDecimal(gainDb.value)} dB",
            isDefault = gainDb.value == 0f,
        ) {
            setGain(0f)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FormSlider(
                value = gainDb.value,
                onValueChange = { setGain(it) },
                modifier = Modifier.weight(1f),
                valueRange = gainRange,
            )
            StepButtonView(systemImage = "minus.circle", enabled = gainDb.value > gainRange.start) {
                step(-1f)
            }
            StepButtonView(systemImage = "plus.circle", enabled = gainDb.value < gainRange.endInclusive) {
                step(1f)
            }
        }
    }
}

@Composable
private fun DelayView(model: Model = LocalModel.current, mic: SettingsMicsMic) {
    val delay by mic.delay.collectAsState()
    fun setDelay(value: Double) {
        mic._delay.value = value.coerceIn(micDelayRange)
        model.updateMicDelay()
    }
    fun step(steps: Double) {
        setDelay(((mic.delay.value * 100).roundToInt() + steps) / 100.0)
    }
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ValueHeaderView(
            title = "Delay",
            value = "${formatTwoDecimals(delay)} s",
            isDefault = delay == 0.0,
        ) {
            setDelay(0.0)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FormSlider(
                value = delay.toFloat(),
                onValueChange = { mic._delay.value = it.toDouble().coerceIn(micDelayRange) },
                modifier = Modifier.weight(1f),
                valueRange = micDelayRange.start.toFloat()..micDelayRange.endInclusive.toFloat(),
                onValueChangeFinished = { model.updateMicDelay() },
            )
            StepButtonView(systemImage = "minus.circle", enabled = delay > micDelayRange.start) {
                step(-1.0)
            }
            StepButtonView(systemImage = "plus.circle", enabled = delay < micDelayRange.endInclusive) {
                step(1.0)
            }
        }
    }
}

@Composable
private fun MicDetailsView(
    mic: SettingsMicsMic,
    format: AudioMixerMicFormat,
    mode: SettingsSceneMicMode,
    videoSource: AudioMixerMicVideoSource?,
) {
    val connected by mic.connected.collectAsState()
    val formatValue by format.format.collectAsState()
    fun formatText(): String? {
        if (!connected) {
            return localized("Disconnected")
        }
        return formatValue?.let {
            formatAudioFormat(numberOfChannels = it.numberOfChannels, sampleRate = it.sampleRate)
        }
    }
    fun videoSourceText(): String? {
        if (mode != SettingsSceneMicMode.auto || mic.isAudioSession()) {
            return null
        }
        return when (videoSource) {
            AudioMixerMicVideoSource.scene -> localized("Video source in scene")
            is AudioMixerMicVideoSource.widget -> localized("Widget ${videoSource.name} in scene")
            null -> localized("Video source not in scene")
        }
    }
    Text(
        text = listOfNotNull(formatText(), videoSourceText()).joinToString(" · "),
        fontSize = 13.sp,
        color = formPalette().secondaryLabel,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun MicView(
    model: Model = LocalModel.current,
    scene: SettingsScene,
    mic: SettingsMicsMic,
    mode: SettingsSceneMicMode,
    videoSource: AudioMixerMicVideoSource?,
    isPlaying: Boolean,
    meter: AudioMixerMicMeter,
) {
    val showingControls = remember { mutableStateOf(false) }
    val muted by mic.muted.collectAsState()
    val gainDb by mic.gainDb.collectAsState()
    fun modes(): List<SettingsSceneMicMode> {
        return if (mic.isAudioSession()) {
            listOf(SettingsSceneMicMode.on, SettingsSceneMicMode.off)
        } else {
            SettingsSceneMicMode.entries
        }
    }
    fun selectedMode(): SettingsSceneMicMode {
        return if (mic.isAudioSession() && mode == SettingsSceneMicMode.auto) {
            SettingsSceneMicMode.on
        } else {
            mode
        }
    }
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FormRow {
            Text(
                text = mic.name,
                modifier = Modifier.weight(1f),
                fontSize = 17.sp,
                color = if (isPlaying) formPalette().label else formPalette().secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Picker(
                title = "",
                selection = selectedMode(),
                options = modes(),
                text = { it.toString() },
            ) { value ->
                model.setSceneMicMode(scene = scene, mic = mic, mode = value)
            }
        }
        LevelRowView(
            level = meter.level,
            active = isPlaying && !muted,
            muted = muted,
            showingControls = showingControls,
        ) {
            model.setMicMuted(mic = mic, muted = !muted)
        }
        if (showingControls.value) {
            Text(text = localized("All scenes"), fontSize = 13.sp, color = formPalette().secondaryLabel)
            GainView(gainDb = binding({ gainDb }, { mic._gainDb.value = it })) {
                model.updateAudioGain()
            }
            DelayView(model = model, mic = mic)
        }
        MicDetailsView(mic = mic, format = meter.format, mode = mode, videoSource = videoSource)
    }
}

@Composable
private fun MicOverrideView(model: Model = LocalModel.current, mics: SettingsMics, scene: SettingsScene) {
    val micList by mics.mics.collectAsState()
    val builtInMics = makeAudioMixerBuiltInMics(mics = micList)
    Toggle(
        title = "Mic override",
        isOn = scene.overrideBuiltInMic,
        onChange = { value ->
            scene.overrideBuiltInMic = value
            model.sceneOverrideBuiltInMicChanged(scene = scene)
        },
    )
    if (scene.overrideBuiltInMic) {
        val options = buildList {
            if (builtInMics.none { it.id == scene.builtInMicId }) {
                add(scene.builtInMicId)
            }
            addAll(builtInMics.map { it.id })
        }
        Picker(
            title = "Mic",
            selection = scene.builtInMicId,
            options = options,
            text = { id -> builtInMics.firstOrNull { it.id == id }?.name ?: localized("Unknown 😢") },
        ) { id ->
            scene.builtInMicId = id
            model.updateAudioMixer()
        }
    }
}

@Composable
private fun SceneView(model: Model = LocalModel.current, mics: SettingsMics, modelMic: Mic, scene: SettingsScene) {
    val showingHiddenMics = remember { mutableStateOf(false) }
    val micList by mics.mics.collectAsState()
    val audioMixerMics = model.getAudioMixerMics(scene = scene)
    Section(header = "Scene: ${scene.name}") {
        MicOverrideView(model = model, mics = mics, scene = scene)
        ForEach(
            items = audioMixerMics.filter { showingHiddenMics.value || !it.isHiddenByDefault },
            id = { it.id },
        ) { mic ->
            MicView(
                model = model,
                scene = scene,
                mic = mic.mic,
                mode = mic.mode,
                videoSource = mic.videoSource,
                isPlaying = mic.isPlaying,
                meter = model.audioMixerMeters.getMic(id = mic.id),
            )
        }
        if (audioMixerMics.any { it.isHiddenByDefault }) {
            Button(action = { showingHiddenMics.value = !showingHiddenMics.value }) {
                HCenter {
                    Text(
                        localized(
                            if (showingHiddenMics.value) {
                                "Hide inputs not in scene"
                            } else {
                                "Show inputs not in scene"
                            },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun OutputFormatView(model: Model = LocalModel.current, audio: SettingsAudio, stream: SettingsStream) {
    val isLive by model.isLive.collectAsState()
    val isRecording by model.isRecording.collectAsState()
    val mixerChannels by audio.mixerChannels.collectAsState()
    val mixerSampleRate by audio.mixerSampleRate.collectAsState()
    fun isDisabled(): Boolean = isLive || isRecording
    Picker(
        title = "Channels",
        selection = mixerChannels,
        options = SettingsAudioMixerChannels.entries,
        enabled = !isDisabled(),
        text = { it.toString() },
    ) { value ->
        model.setAudioMixerChannels(channels = value)
    }
    Picker(
        title = "Sample rate",
        selection = audio.effectiveMixerSampleRate(codec = stream.audioCodec),
        options = stream.audioCodec.mixerSampleRates(),
        enabled = !isDisabled(),
        text = { it.toString() },
    ) { value ->
        model.setAudioMixerSampleRate(sampleRate = value)
    }
}

@Composable
private fun OutputFooterView(model: Model = LocalModel.current, stream: SettingsStream) {
    val isLive by model.isLive.collectAsState()
    val isRecording by model.isRecording.collectAsState()
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isLive || isRecording) {
            Text(localized("Channels and sample rate cannot be changed when live or recording."))
        }
        if (stream.audioCodec == SettingsStreamAudioCodec.opus) {
            Text(localized("Opus does not support 44.1 kHz."))
        }
    }
}

@Composable
private fun OutputView(model: Model = LocalModel.current, audio: SettingsAudio, modelAudio: AudioProvider) {
    val showingControls = remember { mutableStateOf(false) }
    val stream by model.stream.collectAsState()
    val muted by modelAudio.muted.collectAsState()
    val gainDb by audio.gainDb.collectAsState()
    val format = makeAudioMixerOutputFormat(audio = audio, codec = stream.audioCodec)
    Section(
        header = "Output, all scenes",
        footerContent = {
            if (showingControls.value) {
                OutputFooterView(model = model, stream = stream)
            }
        },
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LevelRowView(
                level = model.audioMixerMeters.output,
                active = !muted,
                muted = muted,
                showingControls = showingControls,
            ) {
                model.setMuteOn(value = !muted)
            }
            if (showingControls.value) {
                GainView(gainDb = binding({ gainDb }, { audio._gainDb.value = it })) {
                    model.updateAudioGain()
                }
            }
            Text(
                text = formatAudioFormat(
                    numberOfChannels = format.numberOfChannels,
                    sampleRate = format.sampleRate,
                ),
                fontSize = 13.sp,
                color = formPalette().secondaryLabel,
            )
        }
        if (showingControls.value) {
            OutputFormatView(model = model, audio = audio, stream = stream)
        }
    }
}

@Composable
fun MicMixerView(
    model: Model = LocalModel.current,
    audio: SettingsAudio,
    mics: SettingsMics,
    sceneSelector: SceneSelector,
    sceneId: UUID? = null,
    showingAudioShortcut: Boolean = true,
) {
    val selectedSceneId = sceneSelector.selectedSceneId
    Form(title = "Audio mixer") {
        val scene = model.database.findScene(id = sceneId ?: selectedSceneId)
        if (scene != null) {
            SceneView(model = model, mics = mics, modelMic = model.mic, scene = scene)
        }
        OutputView(model = model, audio = audio, modelAudio = model.audio)
        BuiltInMicsView(model = model, mics = mics)
        if (showingAudioShortcut) {
            ShortcutSectionView {
                NavigationLink(destination = {
                    val stream by model.stream.collectAsState()
                    AudioSettingsView(
                        model = model,
                        database = model.database,
                        stream = stream,
                        mic = model.mic,
                        debug = model.database.debug,
                        audio = audio,
                    )
                }) {
                    Label(title = "Audio", systemImage = "waveform")
                }
            }
        }
    }
    DisposableEffect(Unit) {
        model.startMonitoringAudioMixer()
        onDispose {
            model.stopMonitoringAudioMixer()
        }
    }
}
