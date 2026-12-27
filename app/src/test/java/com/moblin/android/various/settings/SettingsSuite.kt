package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.various.network.DefaultTcpPorts
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import com.moblin.android.various.ChatPostSegment
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
class SettingsSuite {
    @Test
    fun streamUrlSchemeSelectsProtocol() {
        val stream = SettingsStream(name = "Test")
        stream.url = "mobcam://localhost:7777"
        assertEquals(SettingsStreamProtocol.mobcam, stream.getProtocol())
        assertEquals(SettingsStreamDetailedProtocol.mobcam, stream.getDetailedProtocol())
        assertEquals("Mobcam", stream.protocolString())
        assertEquals(7777, stream.mobcamPort())
        assertFalse(stream.isBonding())
        stream.url = "mobcam://localhost"
        assertEquals(DefaultTcpPorts.mobcamStream, stream.mobcamPort())
    }

    @Test
    fun chatFilter() {
        val filter = SettingsChatFilter()
        filter.enabled = true
        filter.user = ""
        filter.messageStartWords = mutableListOf("!")
        assertTrue(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(ChatPostSegment(id = 0, text = "!moblin")),
            ),
        )
        assertTrue(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(ChatPostSegment(id = 0, text = "!")),
            ),
        )
        assertFalse(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(ChatPostSegment(id = 0, text = "@foo")),
            ),
        )
        assertFalse(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(ChatPostSegment(id = 0, text = "@")),
            ),
        )
        filter.messageStartWords = mutableListOf("hell", "h")
        assertTrue(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(
                    ChatPostSegment(id = 0, text = "hell"),
                    ChatPostSegment(id = 0, text = "hi"),
                    ChatPostSegment(id = 0, text = "ho"),
                ),
            ),
        )
        assertFalse(
            filter.isMatching(
                user = "erik",
                segments = mutableListOf(
                    ChatPostSegment(id = 0, text = "hello"),
                    ChatPostSegment(id = 0, text = "hi"),
                    ChatPostSegment(id = 0, text = "ho"),
                ),
            ),
        )
    }

    @Test
    fun chatFilterMatchesUserIgnoringCase() {
        for (user in listOf("erik", "Erik", "ERIK")) {
            val filter = SettingsChatFilter()
            filter.enabled = true
            filter.user = "Erik"
            assertTrue(filter.isMatching(user = user, segments = emptyList()))
        }
    }

    @Test
    fun chatFilterDoesNotMatchOtherUser() {
        for (user in listOf<String?>(null, "", "eri", "erik2")) {
            val filter = SettingsChatFilter()
            filter.enabled = true
            filter.user = "Erik"
            assertFalse(filter.isMatching(user = user, segments = emptyList()))
        }
    }

    @Test
    fun chatNicknameMatchesUserIgnoringCase() {
        for (user in listOf("erik", "Erik", "ERIK")) {
            val nickname = SettingsChatNickname()
            nickname.user = "Erik"
            nickname.nickname = "Boss"
            val nicknames = SettingsChatNicknames()
            nicknames.nicknames = mutableListOf(nickname)
            assertEquals("Boss", nicknames.getNickname(user = user))
        }
    }

    @Test
    fun chatNicknameDoesNotMatchOtherUser() {
        for (user in listOf("", "eri", "erik2")) {
            val nickname = SettingsChatNickname()
            nickname.user = "Erik"
            nickname.nickname = "Boss"
            val nicknames = SettingsChatNicknames()
            nicknames.nicknames = mutableListOf(nickname)
            assertNull(nicknames.getNickname(user = user))
        }
    }

    @Test
    fun removedCropWidgetIsDroppedOnDecode() {
        val cropId = UUID.randomUUID()
        val textId = UUID.randomUUID()
        val json = """{"widgets":[{"id":"$cropId","type":"Crop","name":"Crop"},{"id":"$textId","type":"Text","name":"Text"}],"scenes":[{"name":"Main","widgets":[{"widgetId":"$cropId"},{"widgetId":"$textId"}]}]}"""
        val database = codableJson.decodeFromString(Database.serializer(), json)
        assertEquals(listOf(textId), database.widgets.map { it.id })
        assertEquals(listOf(textId), database.scenes[0].widgets.map { it.widgetId })
    }

    @Test
    fun textToSpeechVoicesWithoutElevenLabsDecode() {
        val json = """{"textToSpeechLanguageVoices":{"en":{"type":"ttsMonster","apple":{"voice":""},"ttsMonster":{"name":"Axel","voiceId":"abc"}}}}"""
        val chat = codableJson.decodeFromString(SettingsChat.serializer(), json)
        val voice = assertNotNull(chat.textToSpeechLanguageVoices["en"])
        assertEquals(SettingsVoiceType.ttsMonster, voice.type)
        assertEquals("abc", voice.ttsMonster.voiceId)
        assertEquals("", voice.elevenLabs.voiceId)
    }

    @Test
    fun textToSpeechElevenLabsVoiceRoundTrips() {
        val chat = SettingsChat()
        chat.elevenLabs.apiKey = "key"
        val voice = SettingsVoice()
        voice.type = SettingsVoiceType.elevenLabs
        voice.elevenLabs.name = "Rachel"
        voice.elevenLabs.voiceId = "21m00Tcm4TlvDq8ikWAM"
        chat.textToSpeechLanguageVoices["en"] = voice
        val decoded = codableJson.decodeFromString(
            SettingsChat.serializer(),
            codableJson.encodeToString(SettingsChat.serializer(), chat),
        )
        assertEquals("key", decoded.elevenLabs.apiKey)
        val decodedVoice = assertNotNull(decoded.textToSpeechLanguageVoices["en"])
        assertEquals(SettingsVoiceType.elevenLabs, decodedVoice.type)
        assertEquals("Rachel", decodedVoice.elevenLabs.name)
        assertEquals("21m00Tcm4TlvDq8ikWAM", decodedVoice.elevenLabs.voiceId)
    }

    @Test
    fun textToSpeechSayEmotesDefaultsToOff() {
        val chat = codableJson.decodeFromString(SettingsChat.serializer(), "{}")
        assertFalse(chat.textToSpeechSayEmotes)
    }

    @Test
    fun textToSpeechSayEmotesIsPersisted() {
        val chat = SettingsChat()
        chat.textToSpeechSayEmotes = true
        val decoded = codableJson.decodeFromString(
            SettingsChat.serializer(),
            codableJson.encodeToString(SettingsChat.serializer(), chat),
        )
        assertTrue(decoded.textToSpeechSayEmotes)
    }

    @Test
    fun mobcamClientStreamDefaults() {
        val stream = codableJson.decodeFromString(SettingsMobcamClientStream.serializer(), "{}")
        assertEquals("", stream.serial)
        assertEquals(7790, stream.port)
        assertEquals(100, stream.latency)
        assertFalse(stream.enabled)
    }

    @Test
    fun mobcamClientIsPersisted() {
        val mobcamClient = SettingsMobcamClient()
        val stream = SettingsMobcamClientStream()
        stream.serial = "00008140-0012345678"
        stream.port = 7791
        stream.latency = 50
        stream.enabled = true
        mobcamClient.streams.add(stream)
        mobcamClient.rememberDevice(serial = "00008140-0012345678", name = "Erik's iPhone")
        val decoded = codableJson.decodeFromString(
            SettingsMobcamClient.serializer(),
            codableJson.encodeToString(SettingsMobcamClient.serializer(), mobcamClient),
        )
        val decodedStream = assertNotNull(decoded.streams.firstOrNull())
        assertEquals(stream.id, decodedStream.id)
        assertEquals("00008140-0012345678", decodedStream.serial)
        assertEquals(7791, decodedStream.port)
        assertEquals(50, decodedStream.latency)
        assertTrue(decodedStream.enabled)
        assertEquals("Erik's iPhone", decoded.deviceName(serial = "00008140-0012345678"))
    }

    @Test
    fun mobcamClientRememberDeviceUpdatesName() {
        val mobcamClient = SettingsMobcamClient()
        mobcamClient.rememberDevice(serial = "a", name = "Old")
        mobcamClient.rememberDevice(serial = "a", name = "New")
        assertEquals(1, mobcamClient.knownDevices.size)
        assertEquals("New", mobcamClient.deviceName(serial = "a"))
    }

    @Test
    fun debugAudioMixerDefaultsToOff() {
        val debug = codableJson.decodeFromString(SettingsDebug.serializer(), "{}")
        assertFalse(debug.audioMixer.value)
    }

    @Test
    fun debugAudioMixerIsPersisted() {
        val debug = SettingsDebug()
        debug.audioMixer.value = true
        val decoded = codableJson.decodeFromString(
            SettingsDebug.serializer(),
            codableJson.encodeToString(SettingsDebug.serializer(), debug),
        )
        assertTrue(decoded.audioMixer.value)
    }

    @Test
    fun sceneMicModesDefaultToAuto() {
        val scene = codableJson.decodeFromString(SettingsScene.serializer(), "{}")
        assertTrue(scene.micModes.isEmpty())
        assertEquals(SettingsSceneMicMode.auto, scene.getMicMode(mic = SettingsMicsMic()))
    }

    @Test
    fun sceneMicModesArePersisted() {
        val scene = SettingsScene(name = "Scene")
        scene.micModes = mutableMapOf(
            "1" to SettingsSceneMicMode.on,
            "2" to SettingsSceneMicMode.off,
        )
        val decoded = codableJson.decodeFromString(
            SettingsScene.serializer(),
            codableJson.encodeToString(SettingsScene.serializer(), scene),
        )
        assertEquals(
            mapOf("1" to SettingsSceneMicMode.on, "2" to SettingsSceneMicMode.off),
            decoded.micModes,
        )
    }

    @Test
    fun sceneOverrideBuiltInMicIsPersisted() {
        val scene = SettingsScene(name = "Scene")
        scene.overrideBuiltInMic = true
        val decoded = codableJson.decodeFromString(
            SettingsScene.serializer(),
            codableJson.encodeToString(SettingsScene.serializer(), scene),
        )
        assertTrue(decoded.overrideBuiltInMic)
        assertTrue(scene.clone().overrideBuiltInMic)
    }

    @Test
    fun sceneBuiltInMicIsPersisted() {
        val scene = SettingsScene(name = "Scene")
        scene.builtInMicId = "Mic"
        val decoded = codableJson.decodeFromString(
            SettingsScene.serializer(),
            codableJson.encodeToString(SettingsScene.serializer(), scene),
        )
        assertEquals("Mic", decoded.builtInMicId)
        assertEquals("Mic", scene.clone().builtInMicId)
    }

    @Test
    fun sceneMicModesAreCloned() {
        val scene = SettingsScene(name = "Scene")
        scene.micModes = mutableMapOf("1" to SettingsSceneMicMode.on)
        assertEquals(mapOf("1" to SettingsSceneMicMode.on), scene.clone().micModes)
    }

    @Test
    fun sceneMicModeAutoIsNotStored() {
        val scene = SettingsScene(name = "Scene")
        val mic = SettingsMicsMic()
        scene.setMicMode(mic = mic, mode = SettingsSceneMicMode.off)
        assertEquals(SettingsSceneMicMode.off, scene.getMicMode(mic = mic))
        scene.setMicMode(mic = mic, mode = SettingsSceneMicMode.auto)
        assertTrue(scene.micModes.isEmpty())
    }

    @Test
    fun sceneMicModeOnIsNotStoredForLocalMic() {
        val scene = SettingsScene(name = "Scene")
        val mic = SettingsMicsMic()
        mic.builtInOrientation = SettingsMic.bottom
        scene.setMicMode(mic = mic, mode = SettingsSceneMicMode.on)
        assertTrue(scene.micModes.isEmpty())
    }

    @Test
    fun audioMixerOutput() {
        val audio = SettingsAudio()
        var decoded = codableJson.decodeFromString(SettingsAudio.serializer(), "{}")
        assertEquals(SettingsAudioMixerSampleRate.hz48000, decoded.mixerSampleRate.value)
        assertEquals(SettingsAudioMixerChannels.mono, decoded.mixerChannels.value)
        decoded = codableJson.decodeFromString(
            SettingsAudio.serializer(),
            codableJson.encodeToString(SettingsAudio.serializer(), audio),
        )
        assertEquals(SettingsAudioMixerSampleRate.hz48000, decoded.mixerSampleRate.value)
        assertEquals(SettingsAudioMixerChannels.mono, decoded.mixerChannels.value)
        audio._mixerSampleRate.value = SettingsAudioMixerSampleRate.hz44100
        audio._mixerChannels.value = SettingsAudioMixerChannels.stereo
        decoded = codableJson.decodeFromString(
            SettingsAudio.serializer(),
            codableJson.encodeToString(SettingsAudio.serializer(), audio),
        )
        assertEquals(SettingsAudioMixerSampleRate.hz44100, decoded.mixerSampleRate.value)
        assertEquals(SettingsAudioMixerChannels.stereo, decoded.mixerChannels.value)
    }

    @Test
    fun widgetSceneId() {
        val scene = SettingsWidgetScene()
        assertNull(scene.sceneId)
        var decoded = codableJson.decodeFromString(
            SettingsWidgetScene.serializer(),
            codableJson.encodeToString(SettingsWidgetScene.serializer(), scene),
        )
        assertNull(decoded.sceneId)
        scene.sceneId = UUID.randomUUID()
        decoded = codableJson.decodeFromString(
            SettingsWidgetScene.serializer(),
            codableJson.encodeToString(SettingsWidgetScene.serializer(), scene),
        )
        assertEquals(scene.sceneId, decoded.sceneId)
        decoded = codableJson.decodeFromString(SettingsWidgetScene.serializer(), "{}")
        assertNull(decoded.sceneId)
    }
}
