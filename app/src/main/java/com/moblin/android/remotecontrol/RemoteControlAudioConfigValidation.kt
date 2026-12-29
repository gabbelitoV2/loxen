package com.moblin.android.remotecontrol

import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsStreamAudioCodec

private fun <T> isValidChange(old: T, new: T, disabled: Boolean = false, isValid: (T) -> Boolean): Boolean {
    return old == new || !disabled && isValid(new)
}

fun isValidRemoteControlAudioUpdate(
    audio: SettingsAudio,
    new: SettingsAudio,
    isLiveOrRecording: Boolean,
    audioMixer: Boolean,
    codec: SettingsStreamAudioCodec,
): Boolean {
    val channels = audio.outputToInputChannelsMap
    val newChannels = new.outputToInputChannelsMap
    val noMixerFormat = isLiveOrRecording || !audioMixer
    return isValidChange(audio.gainDb.value, new.gainDb.value) { it in 0f..24f } &&
        isValidChange(channels.channel1, newChannels.channel1, disabled = isLiveOrRecording) { it >= -1 } &&
        isValidChange(channels.channel2, newChannels.channel2, disabled = isLiveOrRecording) { it >= -1 } &&
        isValidChange(audio.mixerChannels.value, new.mixerChannels.value, disabled = noMixerFormat) { true } &&
        isValidChange(audio.mixerSampleRate.value, new.mixerSampleRate.value, disabled = noMixerFormat) {
            codec.mixerSampleRates().contains(it)
        }
}
