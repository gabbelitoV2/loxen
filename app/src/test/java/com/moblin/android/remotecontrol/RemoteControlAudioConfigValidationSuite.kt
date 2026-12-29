package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAudioMixerChannels
import com.moblin.android.various.settings.SettingsAudioMixerSampleRate
import com.moblin.android.various.settings.SettingsStreamAudioCodec
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private fun copy(audio: SettingsAudio): SettingsAudio =
    codableJson.decodeFromString(
        SettingsAudio.serializer(),
        codableJson.encodeToString(SettingsAudio.serializer(), audio),
    )

private fun isValid(
    live: Boolean = false,
    mixer: Boolean = true,
    codec: SettingsStreamAudioCodec = SettingsStreamAudioCodec.aac,
    edit: (SettingsAudio) -> Unit,
): Boolean {
    val audio = SettingsAudio()
    val new = copy(audio)
    edit(new)
    return isValidRemoteControlAudioUpdate(
        audio = audio,
        new = new,
        isLiveOrRecording = live,
        audioMixer = mixer,
        codec = codec,
    )
}

@RunWith(RobolectricTestRunner::class)
class RemoteControlAudioConfigValidationSuite {
    @Test
    fun unchangedIsValid() {
        assertTrue(isValid(live = true) { })
    }

    @Test
    fun gainInRange() {
        assertTrue(isValid { it._gainDb.value = 24f })
        assertFalse(isValid { it._gainDb.value = 25f })
        assertFalse(isValid { it._gainDb.value = -1f })
    }

    @Test
    fun togglesWhileLive() {
        assertTrue(isValid(live = true) { it._preferStereoMic.value = true })
        assertTrue(isValid(live = true) { it._bluetoothOutputOnly.value = false })
    }

    @Test
    fun outputChannels() {
        assertTrue(isValid { it.outputToInputChannelsMap.channel1 = -1 })
        assertTrue(isValid { it.outputToInputChannelsMap.channel2 = 5 })
        assertFalse(isValid { it.outputToInputChannelsMap.channel1 = -2 })
        assertFalse(isValid(live = true) { it.outputToInputChannelsMap.channel1 = 1 })
        assertFalse(isValid(live = true) { it.outputToInputChannelsMap.channel2 = 0 })
    }

    @Test
    fun mixerFormat() {
        val stereo = SettingsAudioMixerChannels.stereo
        val rate = SettingsAudioMixerSampleRate.hz44100
        assertTrue(isValid { it._mixerChannels.value = stereo })
        assertTrue(isValid { it._mixerSampleRate.value = rate })
        assertFalse(isValid(codec = SettingsStreamAudioCodec.opus) { it._mixerSampleRate.value = rate })
        assertFalse(isValid(live = true) { it._mixerChannels.value = stereo })
        assertFalse(isValid(mixer = false) { it._mixerChannels.value = stereo })
        assertFalse(isValid(mixer = false) { it._mixerSampleRate.value = rate })
    }

    @Test
    fun patchKeepsTheRest() {
        val audio = SettingsAudio()
        audio._preferStereoMic.value = true
        val patch = json("""{"gainDb":6,"audioOutputToInputChannelsMap":{"channel2":-1}}""")
        val patched = assertNotNull(remoteControlPatched(audio, patch))
        assertEquals(6f, patched.gainDb.value)
        assertTrue(patched.preferStereoMic.value)
        assertEquals(0, patched.outputToInputChannelsMap.channel1)
        assertEquals(-1, patched.outputToInputChannelsMap.channel2)
    }

    @Test
    fun requestsDecode() {
        fun decoded(text: String): RemoteControlRequest = RemoteControlRequest.fromJson(text)
        assertEquals(RemoteControlRequest.GetAudio, decoded("""{"getAudio":{}}"""))
        val update = decoded("""{"updateAudio":{"audio":{"gainDb":3}}}""") as RemoteControlRequest.UpdateAudio
        assertEquals(3f, update.audio.gainDb.value)
        assertTrue(update.audio.bluetoothOutputOnly.value)
        val patch = decoded("""{"patchAudio":{"patch":{"gainDb":3}}}""") as RemoteControlRequest.PatchAudio
        assertEquals(json("""{"gainDb":3}"""), patch.patch)
    }
}
