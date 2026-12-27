package com.moblin.android.various.model

import com.moblin.android.localized
import com.moblin.android.streamingplatforms.doink.removeDoinkAccessTokenInKeychain
import com.moblin.android.streamingplatforms.doink.storeDoinkAccessTokenInKeychain
import com.moblin.android.various.settings.SettingsStream

fun Model.doinkLogin(stream: SettingsStream, onComplete: () -> Unit) {
    doinkAuth.login { accessToken ->
        if (accessToken == null) {
            makeErrorToast(title = localized("Login failed"))
            return@login
        }
        storeDoinkAccessTokenInKeychain(streamId = stream.id, accessToken = accessToken)
        stream.doinkAccessToken = accessToken
        onComplete()
    }
}

fun Model.doinkLogout(stream: SettingsStream) {
    stream.doinkAccessToken = ""
    stream.doinkChannelName = ""
    removeDoinkAccessTokenInKeychain(streamId = stream.id)
}
