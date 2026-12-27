package com.moblin.android.various.model

import com.moblin.android.common.various.mediaPlayerCamera
import com.moblin.android.common.various.rtmpCamera
import com.moblin.android.common.various.srtlaCamera
import com.moblin.android.media.haishinkit.media.audio.AudioMixerOutputFormat
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAudioMixerChannels
import com.moblin.android.various.settings.SettingsAudioMixerSampleRate
import com.moblin.android.various.settings.SettingsDebug
import com.moblin.android.various.settings.SettingsMic
import com.moblin.android.various.settings.SettingsMicsMic
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneCameraPosition
import com.moblin.android.various.settings.SettingsSceneMicMode
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsStreamAudioCodec
import com.moblin.android.various.settings.SettingsVideoSource
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun createBuiltinMic(orientation: SettingsMic, dataSourceId: Int): SettingsMicsMic {
    val mic = SettingsMicsMic(
        name = orientation.rawValue,
        inputUid = "BuiltInMicrophoneDevice",
        connected = true,
    )
    mic.dataSourceId = dataSourceId
    mic.builtInOrientation = orientation
    return mic
}

private fun createDisconnectedMic(mic: SettingsMicsMic): SettingsMicsMic {
    val disconnectedMic = SettingsMicsMic(name = mic.name, inputUid = mic.inputUid, connected = false)
    disconnectedMic.dataSourceId = mic.dataSourceId
    disconnectedMic.builtInOrientation = mic.builtInOrientation
    return disconnectedMic
}

private val frontMic = createBuiltinMic(SettingsMic.front, 1)
private val backMic = createBuiltinMic(SettingsMic.back, 2)
private val usbMic = SettingsMicsMic(name = "USB Audio", inputUid = "AppleUSBAudioEngine:1", connected = true)
private val bluetoothMic = SettingsMicsMic(name = "AirPods", inputUid = "00:11:22-tsco", connected = true)
private val srtlaMic = SettingsMicsMic(
    name = srtlaCamera(name = "Cam 2"),
    inputUid = UUID.randomUUID().uuidString,
    connected = true,
)
private val rtmpMic = SettingsMicsMic(
    name = rtmpCamera(name = "Cam 3"),
    inputUid = UUID.randomUUID().uuidString,
    connected = false,
)
private val mediaPlayerMic = SettingsMicsMic(
    name = mediaPlayerCamera(name = "Music"),
    inputUid = UUID.randomUUID().uuidString,
    connected = true,
)
private val screenCaptureMic = SettingsMicsMic(
    name = screenCaptureCameraName,
    inputUid = defaultScreenCaptureCameraId.uuidString,
    connected = true,
)

private fun useSrtla(videoSource: SettingsVideoSource): SettingsVideoSource {
    return videoSource.copy(
        cameraPosition = SettingsSceneCameraPosition.srtla,
        srtlaCameraId = UUID.fromString(srtlaMic.inputUid),
    )
}

@RunWith(RobolectricTestRunner::class)
class ModelAudioMixerSuite {
    data class BuiltInMicCase(
        val testDescription: String,
        val mics: List<SettingsMicsMic>,
        val expected: SettingsMicsMic?,
    )

    data class MoveBuiltInMicsCase(
        val testDescription: String,
        val from: Int,
        val to: Int,
        val expected: List<SettingsMicsMic>,
    )

    class SceneFixture {
        val scene = SettingsScene(name = "Main")
        val nestedScene = SettingsScene(name = "Nested")
        val pictureInPicture = SettingsWidget(name = "PiP")
        val sceneWidget = SettingsWidget(name = "Nested scene")

        init {
            scene.videoSource = scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.none)
            pictureInPicture.type = SettingsWidgetType.videoSource
            sceneWidget.type = SettingsWidgetType.scene
            sceneWidget.scene.sceneId = nestedScene.id
        }

        fun makeMics(): List<AudioMixerMic> {
            val resolver = SceneResolver(
                scenes = listOf(scene, nestedScene),
                widgets = listOf(pictureInPicture, sceneWidget),
            )
            return makeAudioMixerMics(
                mics = listOf(srtlaMic, frontMic, rtmpMic, backMic),
                builtInMic = backMic,
                scene = scene,
                resolvedScene = resolver.resolve(scene = scene),
            )
        }
    }

    data class SceneBuiltInMicCase(
        val testDescription: String,
        val `override`: Boolean,
        val id: String,
        val expected: SettingsMicsMic?,
    )

    data class SceneMicsCase(
        val testDescription: String,
        val expected: List<SettingsMicsMic>,
        val edit: (SceneFixture) -> Unit,
    )

    data class MicVideoSourceCase(
        val testDescription: String,
        val expected: AudioMixerMicVideoSource?,
        val edit: (SceneFixture) -> Unit,
    )

    data class AudibleMicCase(
        val testDescription: String,
        val mic: SettingsMicsMic,
        val expected: Boolean,
    )

    data class SourceMicsCase(
        val testDescription: String,
        val mic: SettingsMicsMic,
        val mode: SettingsSceneMicMode,
        val otherSceneMode: SettingsSceneMicMode,
        val isMonitoring: Boolean,
        val expected: List<SettingsMicsMic>,
    )

    data class LevelCase(
        val testDescription: String,
        val current: Float,
        val peak: Float,
        val gainDb: Float,
        val expected: Float,
    )

    @Test
    fun builtInMics() {
        assertEquals(
            listOf(frontMic, usbMic, backMic),
            makeAudioMixerBuiltInMics(mics = listOf(srtlaMic, frontMic, usbMic, screenCaptureMic, backMic)),
        )
    }

    @Test
    fun builtInMic() {
        val cases = listOf(
            BuiltInMicCase(
                testDescription = "First mic",
                mics = listOf(usbMic, frontMic, backMic),
                expected = usbMic,
            ),
            BuiltInMicCase(
                testDescription = "First mic disconnected",
                mics = listOf(createDisconnectedMic(usbMic), backMic, frontMic),
                expected = backMic,
            ),
            BuiltInMicCase(
                testDescription = "New mic when the first mic is disconnected",
                mics = listOf(bluetoothMic, createDisconnectedMic(usbMic), frontMic),
                expected = bluetoothMic,
            ),
            BuiltInMicCase(
                testDescription = "Mic below a connected mic",
                mics = listOf(frontMic, bluetoothMic),
                expected = frontMic,
            ),
            BuiltInMicCase(
                testDescription = "Ingest mic first",
                mics = listOf(srtlaMic, frontMic, backMic),
                expected = frontMic,
            ),
            BuiltInMicCase(
                testDescription = "All disconnected",
                mics = listOf(createDisconnectedMic(usbMic), createDisconnectedMic(frontMic)),
                expected = usbMic,
            ),
            BuiltInMicCase(
                testDescription = "No built-in mic",
                mics = listOf(srtlaMic, mediaPlayerMic),
                expected = null,
            ),
        )
        for (testCase in cases) {
            assertEquals(testCase.expected, makeAudioMixerBuiltInMic(mics = testCase.mics))
        }
    }

    @Test
    fun moveBuiltInMics() {
        val cases = listOf(
            MoveBuiltInMicsCase(
                testDescription = "Last to top",
                from = 2,
                to = 0,
                expected = listOf(srtlaMic, backMic, usbMic, rtmpMic, frontMic),
            ),
            MoveBuiltInMicsCase(
                testDescription = "First to bottom",
                from = 0,
                to = 3,
                expected = listOf(srtlaMic, frontMic, backMic, rtmpMic, usbMic),
            ),
            MoveBuiltInMicsCase(
                testDescription = "Same position",
                from = 1,
                to = 1,
                expected = listOf(srtlaMic, usbMic, frontMic, rtmpMic, backMic),
            ),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                moveAudioMixerBuiltInMics(
                    mics = listOf(srtlaMic, usbMic, frontMic, rtmpMic, backMic),
                    fromOffsets = setOf(testCase.from),
                    toOffset = testCase.to,
                ),
            )
        }
    }

    @Test
    fun sceneBuiltInMic() {
        val cases = listOf(
            SceneBuiltInMicCase(
                testDescription = "No override",
                `override` = false,
                id = backMic.id,
                expected = frontMic,
            ),
            SceneBuiltInMicCase(testDescription = "No mic selected", `override` = true, id = "", expected = frontMic),
            SceneBuiltInMicCase(
                testDescription = "Selected mic",
                `override` = true,
                id = backMic.id,
                expected = backMic,
            ),
            SceneBuiltInMicCase(
                testDescription = "Disconnected mic",
                `override` = true,
                id = usbMic.id,
                expected = usbMic,
            ),
            SceneBuiltInMicCase(testDescription = "Unknown mic", `override` = true, id = "Unknown", expected = null),
            SceneBuiltInMicCase(testDescription = "Ingest mic", `override` = true, id = srtlaMic.id, expected = null),
        )
        for (testCase in cases) {
            val scene = SettingsScene(name = "Scene")
            scene.overrideBuiltInMic = testCase.`override`
            scene.builtInMicId = testCase.id
            assertEquals(
                testCase.expected,
                makeAudioMixerSceneBuiltInMic(
                    mics = listOf(srtlaMic, createDisconnectedMic(usbMic), frontMic, backMic),
                    scene = scene,
                ),
            )
        }
    }

    @Test
    fun sceneMicsHaveSelectedBuiltInMicFirst() {
        assertEquals(listOf(backMic, srtlaMic, rtmpMic), SceneFixture().makeMics().map { it.mic })
    }

    @Test
    fun playingMics() {
        val cases = listOf(
            SceneMicsCase(testDescription = "No video source", expected = listOf(backMic)) { _ -> },
            SceneMicsCase(testDescription = "Built-in camera", expected = listOf(backMic)) { f ->
                f.scene.videoSource = f.scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.back)
            },
            SceneMicsCase(testDescription = "External camera", expected = listOf(backMic)) { f ->
                f.scene.videoSource = f.scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.external)
            },
            SceneMicsCase(testDescription = "Ingest camera", expected = listOf(backMic, srtlaMic)) { f ->
                f.scene.videoSource = useSrtla(f.scene.videoSource)
            },
            SceneMicsCase(
                testDescription = "Built-in camera with ingest widget",
                expected = listOf(backMic, srtlaMic),
            ) { f ->
                f.scene.videoSource = f.scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.front)
                f.pictureInPicture.videoSource.videoSource = useSrtla(f.pictureInPicture.videoSource.videoSource)
                f.scene.widgets = mutableListOf(SettingsSceneWidget(widgetId = f.pictureInPicture.id))
            },
            SceneMicsCase(testDescription = "Disabled widget", expected = listOf(backMic)) { f ->
                f.pictureInPicture.videoSource.videoSource = useSrtla(f.pictureInPicture.videoSource.videoSource)
                f.pictureInPicture.enabled = false
                f.scene.widgets = mutableListOf(SettingsSceneWidget(widgetId = f.pictureInPicture.id))
            },
            SceneMicsCase(testDescription = "Widget in nested scene", expected = listOf(backMic, srtlaMic)) { f ->
                f.pictureInPicture.videoSource.videoSource = useSrtla(f.pictureInPicture.videoSource.videoSource)
                f.nestedScene.widgets = mutableListOf(SettingsSceneWidget(widgetId = f.pictureInPicture.id))
                f.scene.widgets = mutableListOf(SettingsSceneWidget(widgetId = f.sceneWidget.id))
            },
            SceneMicsCase(
                testDescription = "On without video source",
                expected = listOf(backMic, rtmpMic),
            ) { f ->
                f.scene.setMicMode(mic = rtmpMic, mode = SettingsSceneMicMode.on)
            },
            SceneMicsCase(testDescription = "Built-in mic off", expected = emptyList()) { f ->
                f.scene.setMicMode(mic = backMic, mode = SettingsSceneMicMode.off)
            },
            SceneMicsCase(
                testDescription = "Built-in mic off with built-in camera",
                expected = emptyList(),
            ) { f ->
                f.scene.videoSource = f.scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.back)
                f.scene.setMicMode(mic = backMic, mode = SettingsSceneMicMode.off)
            },
            SceneMicsCase(testDescription = "Another built-in mic off", expected = emptyList()) { f ->
                f.scene.setMicMode(mic = frontMic, mode = SettingsSceneMicMode.off)
            },
            SceneMicsCase(testDescription = "Off with video source", expected = listOf(backMic)) { f ->
                f.scene.videoSource = useSrtla(f.scene.videoSource)
                f.scene.setMicMode(mic = srtlaMic, mode = SettingsSceneMicMode.off)
            },
        )
        for (testCase in cases) {
            val fixture = SceneFixture()
            testCase.edit(fixture)
            assertEquals(testCase.expected, fixture.makeMics().filter { it.isPlaying }.map { it.mic })
        }
    }

    @Test
    fun hiddenByDefaultMics() {
        val cases = listOf(
            SceneMicsCase(testDescription = "No video source", expected = listOf(srtlaMic, rtmpMic)) { _ -> },
            SceneMicsCase(testDescription = "Built-in camera", expected = listOf(srtlaMic, rtmpMic)) { f ->
                f.scene.videoSource = f.scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.back)
            },
            SceneMicsCase(testDescription = "Ingest camera", expected = listOf(rtmpMic)) { f ->
                f.scene.videoSource = useSrtla(f.scene.videoSource)
            },
            SceneMicsCase(testDescription = "On without video source", expected = listOf(srtlaMic)) { f ->
                f.scene.setMicMode(mic = rtmpMic, mode = SettingsSceneMicMode.on)
            },
            SceneMicsCase(testDescription = "Off without video source", expected = listOf(srtlaMic, rtmpMic)) { f ->
                f.scene.setMicMode(mic = rtmpMic, mode = SettingsSceneMicMode.off)
            },
            SceneMicsCase(testDescription = "Built-in mic off", expected = listOf(srtlaMic, rtmpMic)) { f ->
                f.scene.setMicMode(mic = backMic, mode = SettingsSceneMicMode.off)
            },
            SceneMicsCase(testDescription = "Off with video source", expected = listOf(rtmpMic)) { f ->
                f.scene.videoSource = useSrtla(f.scene.videoSource)
                f.scene.setMicMode(mic = srtlaMic, mode = SettingsSceneMicMode.off)
            },
        )
        for (testCase in cases) {
            val fixture = SceneFixture()
            testCase.edit(fixture)
            assertEquals(testCase.expected, fixture.makeMics().filter { it.isHiddenByDefault }.map { it.mic })
        }
    }

    @Test
    fun micVideoSource() {
        val cases = listOf(
            MicVideoSourceCase(testDescription = "None", expected = null) { _ -> },
            MicVideoSourceCase(testDescription = "Scene", expected = AudioMixerMicVideoSource.scene) { f ->
                f.scene.videoSource = useSrtla(f.scene.videoSource)
            },
            MicVideoSourceCase(
                testDescription = "Widget",
                expected = AudioMixerMicVideoSource.widget(name = "PiP"),
            ) { f ->
                f.pictureInPicture.videoSource.videoSource = useSrtla(f.pictureInPicture.videoSource.videoSource)
                f.scene.widgets = mutableListOf(SettingsSceneWidget(widgetId = f.pictureInPicture.id))
            },
        )
        for (testCase in cases) {
            val fixture = SceneFixture()
            testCase.edit(fixture)
            assertEquals(
                testCase.expected,
                fixture.makeMics().firstOrNull { it.mic == srtlaMic }?.videoSource,
            )
        }
    }

    @Test
    fun mutedMicIsPlayingButNotAudible() {
        val mic = SettingsMicsMic(name = "USB", inputUid = "USB", connected = true)
        mic._muted.value = true
        val audioMixerMic = AudioMixerMic(mic = mic, mode = SettingsSceneMicMode.on, videoSource = null)
        assertTrue(audioMixerMic.isPlaying)
        assertFalse(audioMixerMic.isAudible)
    }

    @Test
    fun audibleMic() {
        val cases = listOf(
            AudibleMicCase(testDescription = "Built-in mic", mic = usbMic, expected = true),
            AudibleMicCase(
                testDescription = "Disconnected built-in mic",
                mic = createDisconnectedMic(usbMic),
                expected = false,
            ),
            AudibleMicCase(testDescription = "Disconnected ingest mic", mic = rtmpMic, expected = true),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                AudioMixerMic(mic = testCase.mic, mode = SettingsSceneMicMode.on, videoSource = null).isAudible,
            )
        }
    }

    @Test
    fun sourceMics() {
        val cases = listOf(
            SourceMicsCase(
                testDescription = "Playing in no scene",
                mic = srtlaMic,
                mode = SettingsSceneMicMode.off,
                otherSceneMode = SettingsSceneMicMode.off,
                isMonitoring = false,
                expected = emptyList(),
            ),
            SourceMicsCase(
                testDescription = "Playing in another scene",
                mic = srtlaMic,
                mode = SettingsSceneMicMode.off,
                otherSceneMode = SettingsSceneMicMode.on,
                isMonitoring = false,
                expected = listOf(srtlaMic),
            ),
            SourceMicsCase(
                testDescription = "Disconnected and playing in another scene",
                mic = rtmpMic,
                mode = SettingsSceneMicMode.off,
                otherSceneMode = SettingsSceneMicMode.on,
                isMonitoring = false,
                expected = emptyList(),
            ),
            SourceMicsCase(
                testDescription = "Disconnected and playing",
                mic = rtmpMic,
                mode = SettingsSceneMicMode.on,
                otherSceneMode = SettingsSceneMicMode.off,
                isMonitoring = false,
                expected = listOf(rtmpMic),
            ),
            SourceMicsCase(
                testDescription = "Disconnected built-in mic",
                mic = createDisconnectedMic(usbMic),
                mode = SettingsSceneMicMode.on,
                otherSceneMode = SettingsSceneMicMode.on,
                isMonitoring = true,
                expected = emptyList(),
            ),
            SourceMicsCase(
                testDescription = "Monitoring",
                mic = srtlaMic,
                mode = SettingsSceneMicMode.off,
                otherSceneMode = SettingsSceneMicMode.off,
                isMonitoring = true,
                expected = listOf(srtlaMic),
            ),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                makeAudioMixerSourceMics(
                    mics = listOf(AudioMixerMic(mic = testCase.mic, mode = testCase.mode, videoSource = null)),
                    enabledScenesMics = listOf(
                        AudioMixerMic(mic = testCase.mic, mode = testCase.otherSceneMode, videoSource = null),
                    ),
                    isMonitoring = testCase.isMonitoring,
                ).map { it.mic },
            )
        }
    }

    @Test
    fun level() {
        val cases = listOf(
            LevelCase(testDescription = "Full scale", current = -60f, peak = 1f, gainDb = 0f, expected = 0f),
            LevelCase(testDescription = "Gain", current = -60f, peak = 1f, gainDb = -12f, expected = -12f),
            LevelCase(testDescription = "Decay", current = -10f, peak = 0f, gainDb = 0f, expected = -12f),
            LevelCase(testDescription = "Silence", current = -160f, peak = 0f, gainDb = 24f, expected = -60f),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                calcAudioMixerLevel(
                    current = testCase.current,
                    peak = testCase.peak,
                    gainDb = testCase.gainDb,
                ),
                1e-4f,
            )
        }
    }

    @Test
    fun outputFormat() {
        val cases = listOf(
            OutputFormatCase(
                sampleRate = SettingsAudioMixerSampleRate.hz48000,
                channels = SettingsAudioMixerChannels.stereo,
                expected = AudioMixerOutputFormat(),
            ),
            OutputFormatCase(
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                channels = SettingsAudioMixerChannels.stereo,
                expected = AudioMixerOutputFormat(sampleRate = 44100.0),
            ),
            OutputFormatCase(
                sampleRate = SettingsAudioMixerSampleRate.hz48000,
                channels = SettingsAudioMixerChannels.mono,
                expected = AudioMixerOutputFormat(numberOfChannels = 1),
            ),
            OutputFormatCase(
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                channels = SettingsAudioMixerChannels.mono,
                expected = AudioMixerOutputFormat(sampleRate = 44100.0, numberOfChannels = 1),
            ),
            OutputFormatCase(
                codec = SettingsStreamAudioCodec.opus,
                sampleRate = SettingsAudioMixerSampleRate.hz48000,
                channels = SettingsAudioMixerChannels.stereo,
                expected = AudioMixerOutputFormat(),
            ),
            OutputFormatCase(
                codec = SettingsStreamAudioCodec.opus,
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                channels = SettingsAudioMixerChannels.stereo,
                expected = AudioMixerOutputFormat(),
            ),
        )
        for (testCase in cases) {
            val audio = SettingsAudio()
            audio._mixerSampleRate.value = testCase.sampleRate
            audio._mixerChannels.value = testCase.channels
            assertEquals(
                testCase.expected,
                makeAudioMixerOutputFormat(audio = audio, codec = testCase.codec),
            )
        }
    }

    @Test
    fun previewStreamSampleRateSupported() {
        val cases = listOf(
            PreviewStreamCase(
                mixer = false,
                codec = SettingsStreamAudioCodec.aac,
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                expected = true,
            ),
            PreviewStreamCase(
                mixer = true,
                codec = SettingsStreamAudioCodec.aac,
                sampleRate = SettingsAudioMixerSampleRate.hz48000,
                expected = true,
            ),
            PreviewStreamCase(
                mixer = true,
                codec = SettingsStreamAudioCodec.aac,
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                expected = false,
            ),
            PreviewStreamCase(
                mixer = true,
                codec = SettingsStreamAudioCodec.opus,
                sampleRate = SettingsAudioMixerSampleRate.hz44100,
                expected = true,
            ),
        )
        for (testCase in cases) {
            val debug = SettingsDebug()
            debug.audioMixer.value = testCase.mixer
            val audio = SettingsAudio()
            audio._mixerSampleRate.value = testCase.sampleRate
            assertEquals(
                testCase.expected,
                isPreviewStreamAudioMixerSampleRateSupported(
                    debug = debug,
                    audio = audio,
                    codec = testCase.codec,
                ),
            )
        }
    }

    data class PreviewStreamCase(
        val mixer: Boolean,
        val codec: SettingsStreamAudioCodec,
        val sampleRate: SettingsAudioMixerSampleRate,
        val expected: Boolean,
    ) {
        val testDescription: String
            get() = "Mixer $mixer ${codec.rawValue} ${sampleRate.rawValue} Hz"
    }

    data class OutputFormatCase(
        val codec: SettingsStreamAudioCodec = SettingsStreamAudioCodec.aac,
        val sampleRate: SettingsAudioMixerSampleRate,
        val channels: SettingsAudioMixerChannels,
        val expected: AudioMixerOutputFormat,
    ) {
        val testDescription: String
            get() = "${codec.rawValue} ${sampleRate.rawValue} Hz ${channels.rawValue}"
    }
}
