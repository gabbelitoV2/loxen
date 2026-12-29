package com.moblin.android.various.model

import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlAudioUpdate
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsAudio

fun Model.remoteControlGetAudio(): SettingsAudio {
    return database.audio
}

fun Model.remoteControlPatchAudio(patch: RemoteControlJsonValue): Boolean {
    val patched = remoteControlPatched(database.audio, patch) ?: return false
    return remoteControlUpdateAudio(audio = patched)
}

fun Model.remoteControlUpdateAudio(audio: SettingsAudio): Boolean {
    val new = audio
    val audio = database.audio
    if (!isValidRemoteControlAudioUpdate(
            audio = audio,
            new = new,
            isLiveOrRecording = isLive.value || isRecording.value,
            audioMixer = database.debug.audioMixer.value,
            codec = stream.value.audioCodec,
        )
    ) {
        return false
    }
    val gain = ChangeTracker()
    if (gain.apply({ audio.gainDb.value }, { audio._gainDb.value = it }, new.gainDb.value)) {
        updateAudioGain()
    }
    val bluetoothOutputOnly = ChangeTracker()
    if (bluetoothOutputOnly.apply(
            { audio.bluetoothOutputOnly.value },
            { audio._bluetoothOutputOnly.value = it },
            new.bluetoothOutputOnly.value,
        )
    ) {
        reloadAudioSession()
    }
    val preferStereoMic = ChangeTracker()
    if (preferStereoMic.apply(
            { audio.preferStereoMic.value },
            { audio._preferStereoMic.value = it },
            new.preferStereoMic.value,
        ) && mic.current.value.isAudioSession()
    ) {
        reloadAudioSession()
        selectMicDefault(mic = mic.current.value)
    }
    val channels = ChangeTracker()
    channels.apply(
        { audio.outputToInputChannelsMap.channel1 },
        { audio.outputToInputChannelsMap.channel1 = it },
        new.outputToInputChannelsMap.channel1,
    )
    channels.apply(
        { audio.outputToInputChannelsMap.channel2 },
        { audio.outputToInputChannelsMap.channel2 = it },
        new.outputToInputChannelsMap.channel2,
    )
    if (channels.changed) {
        reloadStreamIfEnabled(stream = stream.value)
    }
    val mixer = ChangeTracker()
    mixer.apply({ audio.mixerChannels.value }, { audio._mixerChannels.value = it }, new.mixerChannels.value)
    mixer.apply({ audio.mixerSampleRate.value }, { audio._mixerSampleRate.value = it }, new.mixerSampleRate.value)
    if (mixer.changed) {
        updateAudioMixer()
    }
    return true
}
