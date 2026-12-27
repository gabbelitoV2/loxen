package com.moblin.android.various.model

import com.moblin.android.common.various.clamped
import com.moblin.android.common.various.zeroThresholdDb
import com.moblin.android.media.haishinkit.media.audio.AudioMixerInputFormat
import com.moblin.android.media.haishinkit.media.audio.AudioMixerOutputFormat
import com.moblin.android.media.haishinkit.media.audio.AudioMixerSettings
import com.moblin.android.media.haishinkit.media.audio.AudioMixerSourceSettings
import com.moblin.android.media.haishinkit.media.audio.AudioMixerStatus
import com.moblin.android.platform.swiftui.IndexSet
import com.moblin.android.platform.swiftui.move
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAudioMixerChannels
import com.moblin.android.various.settings.SettingsAudioMixerSampleRate
import com.moblin.android.various.settings.SettingsDebug
import com.moblin.android.various.settings.SettingsMicsMic
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneMicMode
import com.moblin.android.various.settings.SettingsStreamAudioCodec
import com.moblin.android.various.settings.SettingsVideoSource
import java.util.UUID
import kotlin.math.log10
import kotlin.math.pow
import kotlinx.coroutines.flow.MutableStateFlow

fun makeAudioMixerBuiltInMics(mics: List<SettingsMicsMic>): List<SettingsMicsMic> {
    return mics.filter { it.isAudioSession() }
}

fun makeAudioMixerBuiltInMic(mics: List<SettingsMicsMic>): SettingsMicsMic? {
    val builtInMics = makeAudioMixerBuiltInMics(mics = mics)
    return builtInMics.firstOrNull { it.connected.value } ?: builtInMics.firstOrNull()
}

fun makeAudioMixerSceneBuiltInMic(mics: List<SettingsMicsMic>, scene: SettingsScene): SettingsMicsMic? {
    if (!scene.overrideBuiltInMic || scene.builtInMicId.isEmpty()) {
        return makeAudioMixerBuiltInMic(mics = mics)
    }
    return makeAudioMixerBuiltInMics(mics = mics).firstOrNull { it.id == scene.builtInMicId }
}

fun moveAudioMixerBuiltInMics(
    mics: List<SettingsMicsMic>,
    fromOffsets: IndexSet,
    toOffset: Int,
): List<SettingsMicsMic> {
    val builtInMics = makeAudioMixerBuiltInMics(mics = mics).toMutableList()
    builtInMics.move(fromOffsets = fromOffsets, toOffset = toOffset)
    val iterator = builtInMics.iterator()
    return mics.map { mic ->
        if (mic.isAudioSession()) {
            if (iterator.hasNext()) iterator.next() else mic
        } else {
            mic
        }
    }
}

sealed class AudioMixerMicVideoSource {
    data object scene : AudioMixerMicVideoSource()
    data class widget(val name: String) : AudioMixerMicVideoSource()
}

data class AudioMixerMic(
    val mic: SettingsMicsMic,
    val mode: SettingsSceneMicMode,
    val videoSource: AudioMixerMicVideoSource?,
) {
    val id: String
        get() = mic.id

    val isPlaying: Boolean
        get() = when (mode) {
            SettingsSceneMicMode.auto -> mic.isAudioSession() || videoSource != null
            SettingsSceneMicMode.on -> true
            SettingsSceneMicMode.off -> false
        }

    val isAvailable: Boolean
        get() = mic.connected.value || !mic.isAudioSession()

    val isAudible: Boolean
        get() = isPlaying && !mic.muted.value && isAvailable

    val isHiddenByDefault: Boolean
        get() = !mic.isAudioSession() && videoSource == null && !isPlaying
}

fun makeAudioMixerMics(
    mics: List<SettingsMicsMic>,
    builtInMic: SettingsMicsMic?,
    scene: SettingsScene,
    resolvedScene: ResolvedScene,
): List<AudioMixerMic> {
    val videoSources = mutableListOf<Pair<SettingsVideoSource, AudioMixerMicVideoSource>>(
        scene.videoSource to AudioMixerMicVideoSource.scene,
    )
    for (widget in resolvedScene.localDrawnWidgets().map { it.widget }) {
        val videoSource = widget.getVideoSource()
        if (videoSource != null) {
            videoSources.add(videoSource to AudioMixerMicVideoSource.widget(widget.name))
        }
    }
    val candidates = (builtInMic?.let { listOf(it) } ?: emptyList()) + mics.filter { !it.isAudioSession() }
    return candidates.map { mic ->
        AudioMixerMic(
            mic = mic,
            mode = scene.getMicMode(mic = mic),
            videoSource = videoSources.firstOrNull { mic.isMic(videoSource = it.first) }?.second,
        )
    }
}

fun makeAudioMixerSourceMics(
    mics: List<AudioMixerMic>,
    enabledScenesMics: List<AudioMixerMic>,
    isMonitoring: Boolean,
): List<AudioMixerMic> {
    val playingMicIds = enabledScenesMics.filter { it.isPlaying }.map { it.id }.toSet()
    return mics.filter {
        (it.isPlaying && it.isAvailable) ||
            (it.mic.connected.value && (isMonitoring || playingMicIds.contains(it.id)))
    }
}

fun calcAudioMixerLevel(current: Float, peak: Float, gainDb: Float): Float {
    val level = if (peak > 0f) {
        (20.0 * log10(peak.toDouble()) + gainDb.toDouble()).toFloat()
    } else {
        zeroThresholdDb
    }
    return maxOf(level, current - 2f, zeroThresholdDb)
}

fun makeAudioMixerOutputFormat(
    audio: SettingsAudio,
    codec: SettingsStreamAudioCodec,
): AudioMixerOutputFormat {
    return AudioMixerOutputFormat(
        sampleRate = audio.effectiveMixerSampleRate(codec = codec).rawValue.toDouble(),
        numberOfChannels = audio.mixerChannels.value.numberOfChannels(),
    )
}

fun isPreviewStreamAudioMixerSampleRateSupported(
    debug: SettingsDebug,
    audio: SettingsAudio,
    codec: SettingsStreamAudioCodec,
): Boolean {
    return !debug.audioMixer.value ||
        SettingsStreamAudioCodec.opus.mixerSampleRates()
            .contains(audio.effectiveMixerSampleRate(codec = codec))
}

val micDelayRange: ClosedFloatingPointRange<Double> = -0.5..0.5

class AudioMixerMicFormat {
    val format = MutableStateFlow<AudioMixerInputFormat?>(null)
}

class AudioMixerMicMeter {
    val level = AudioLevel()
    val format = AudioMixerMicFormat()
}

class AudioMixerMeters {
    val output = AudioLevel()
    var numberOfMonitors = 0
    var mics: MutableMap<String, AudioMixerMicMeter> = mutableMapOf()
        private set

    fun getMic(id: String): AudioMixerMicMeter {
        return mics.getOrPut(id) { AudioMixerMicMeter() }
    }
}

fun Model.startAudioMixer() {
    setAudioChannelsMap(channelsMap = mapOf(0 to 0, 1 to 1))
    updateAudioGain()
}

fun Model.stopAudioMixer() {
    media.setAudioMixer(settings = null)
    if (mic.mixedMics.value.isNotEmpty()) {
        mic.mixedMics.value = emptyList()
    }
}

fun Model.sceneOverrideBuiltInMicChanged(scene: SettingsScene) {
    if (scene.overrideBuiltInMic && scene.builtInMicId.isEmpty()) {
        scene.builtInMicId = makeAudioMixerBuiltInMic(mics = database.mics.mics.value)?.id ?: ""
    }
    updateAudioMixer()
}

fun Model.moveAudioMixerBuiltInMics(fromOffsets: IndexSet, toOffset: Int) {
    database.mics._mics.value = moveAudioMixerBuiltInMics(
        mics = database.mics.mics.value,
        fromOffsets = fromOffsets,
        toOffset = toOffset,
    )
    updateAudioMixer()
}

fun Model.moveAudioMixerBuiltInMicToTop(mic: SettingsMicsMic) {
    val index = makeAudioMixerBuiltInMics(mics = database.mics.mics.value).indexOf(mic)
    if (index == -1) {
        return
    }
    moveAudioMixerBuiltInMics(fromOffsets = setOf(index), toOffset = 0)
}

fun Model.setAudioMixerSampleRate(sampleRate: SettingsAudioMixerSampleRate) {
    database.audio._mixerSampleRate.value = sampleRate
    updateAudioMixer()
}

fun Model.setAudioMixerChannels(channels: SettingsAudioMixerChannels) {
    database.audio._mixerChannels.value = channels
    updateAudioMixer()
}

fun Model.setMicMuted(mic: SettingsMicsMic, muted: Boolean) {
    mic._muted.value = muted
    updateAudioMixer()
}

fun Model.setSceneMicMode(scene: SettingsScene, mic: SettingsMicsMic, mode: SettingsSceneMicMode) {
    scene.setMicMode(mic = mic, mode = mode)
    updateAudioMixer()
}

fun Model.getAudioMixerMics(scene: SettingsScene, resolver: SceneResolver? = null): List<AudioMixerMic> {
    return makeAudioMixerMics(
        mics = database.mics.mics.value,
        builtInMic = makeAudioMixerSceneBuiltInMic(mics = database.mics.mics.value, scene = scene),
        scene = scene,
        resolvedScene = (resolver ?: makeSceneResolver()).resolve(scene),
    )
}

fun Model.updateAudioMixer(resolver: SceneResolver? = null) {
    if (!database.debug.audioMixer.value || isChatPhone()) {
        return
    }
    val resolvedResolver = resolver ?: makeSceneResolver()
    val scene = getSelectedScene()
    val builtInMic = if (scene != null) {
        makeAudioMixerSceneBuiltInMic(mics = database.mics.mics.value, scene = scene)
    } else {
        makeAudioMixerBuiltInMic(mics = database.mics.mics.value)
    }
    if (builtInMic != null) {
        if (!builtInMic.connected.value) {
            if (builtInMic == mic.current.value) {
                mic.current.value = noMic
            }
        } else if (builtInMic != mic.current.value) {
            selectAudioMixerBuiltInMic(mic = builtInMic)
        }
    }
    val mics = if (scene != null) {
        getAudioMixerMics(scene = scene, resolver = resolvedResolver)
    } else {
        (builtInMic?.let { listOf(it) } ?: emptyList()).map {
            AudioMixerMic(mic = it, mode = SettingsSceneMicMode.on, videoSource = null)
        }
    }
    val mixedMics = mics.filter { it.isAudible }.map { it.mic }
    if (mixedMics != mic.mixedMics.value) {
        mic.mixedMics.value = mixedMics
    }
    updateMacScreenCaptureMics()
    val isMonitoring = audioMixerMeters.numberOfMonitors > 0
    val sourceMics = makeAudioMixerSourceMics(
        mics = mics,
        enabledScenesMics = if (isMonitoring) {
            emptyList()
        } else {
            enabledScenes.flatMap {
                getAudioMixerMics(scene = it, resolver = resolvedResolver)
            }
        },
        isMonitoring = isMonitoring,
    )
    media.setAudioMixer(
        settings = AudioMixerSettings(
            sources = sourceMics.mapNotNull { makeAudioMixerSourceSettings(it) },
            channelsMap = makeAudioInputChannelsMap(),
            outputFormat = makeAudioMixerOutputFormat(audio = database.audio, codec = stream.value.audioCodec),
            isMonitoring = isMonitoring,
        ),
    )
}

fun Model.startMonitoringAudioMixer() {
    audioMixerMeters.numberOfMonitors += 1
    updateAudioMixer()
}

fun Model.stopMonitoringAudioMixer() {
    audioMixerMeters.numberOfMonitors -= 1
    updateAudioMixer()
}

fun Model.handleAudioMixerStatus(status: AudioMixerStatus) {
    updateAudioMixerLevel(level = audioMixerMeters.output, peak = status.outputPeak, gainDb = 0f)
    for ((id, meter) in audioMixerMeters.mics) {
        val input = status.inputs[id]
        if (input?.format != meter.format.format.value) {
            meter.format.format.value = input?.format
        }
        updateAudioMixerLevel(
            level = meter.level,
            peak = input?.peak ?: 0f,
            gainDb = getMicById(id = id)?.gainDb?.value ?: 0f,
        )
    }
}

private fun Model.updateAudioMixerLevel(level: AudioLevel, peak: Float, gainDb: Float) {
    val newLevel = calcAudioMixerLevel(current = level.level.value, peak = peak, gainDb = gainDb)
    if (newLevel != level.level.value) {
        level.level.value = newLevel
    }
}

private fun Model.selectAudioMixerBuiltInMic(mic: SettingsMicsMic) {
    if (this.mic.current.value != noMic) {
        makeMicChangeToast(name = mic.name)
    }
    selectMicDefault(mic = mic)
    this.mic.current.value = mic
}

private fun Model.makeAudioMixerSourceSettings(audioMixerMic: AudioMixerMic): AudioMixerSourceSettings? {
    val mic = audioMixerMic.mic
    val cameraId = if (mic.isAudioSession()) {
        null
    } else {
        runCatching { UUID.fromString(mic.inputUid) }.getOrNull()
    }
    if (cameraId == null && !mic.isAudioSession()) {
        return null
    }
    return AudioMixerSourceSettings(
        id = mic.id,
        cameraId = cameraId,
        gain = if (audioMixerMic.isAudible) {
            10.0.pow(mic.gainDb.value.toDouble() / 20.0).toFloat()
        } else {
            0f
        },
        delay = mic.delay.value.clamped(to = micDelayRange),
    )
}

fun Model.makeAudioInputChannelsMap(): Map<Int, Int> {
    return mapOf(
        0 to database.audio.outputToInputChannelsMap.channel1,
        1 to database.audio.outputToInputChannelsMap.channel2,
    )
}
