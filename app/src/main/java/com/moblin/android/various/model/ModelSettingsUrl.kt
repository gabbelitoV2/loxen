package com.moblin.android.various.model

import android.net.Uri
import com.moblin.android.localized
import com.moblin.android.common.various.trim
import com.moblin.android.various.MoblinSettingsUrl
import com.moblin.android.various.MoblinSettingsUrlStream
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.fpss
import com.moblin.android.various.utils.makeUniqueName

private fun streamImportCollisionTitle(names: Set<String>): String {
    if (names.size <= 1) {
        return String.format(
            localized("A stream named ‘%s’ already exists."),
            names.firstOrNull() ?: "",
        )
    }
    val joined = names.joinToString(", ") { "‘$it’" }
    return String.format(localized("Streams named %s already exist."), joined)
}

private fun Model.handleSettingsUrlsDefaultStreams(
    settings: MoblinSettingsUrl,
    replaceCollisions: Boolean,
) {
    var newSelectedStream: SettingsStream? = null
    for (stream in settings.streams ?: emptyList()) {
        val targetStream: SettingsStream
        val existingStream = if (replaceCollisions) {
            database.streams.firstOrNull { it.name == stream.name }
        } else {
            null
        }
        if (existingStream != null) {
            targetStream = existingStream
            if (targetStream.enabled && newSelectedStream == null) {
                newSelectedStream = targetStream
            }
        } else {
            targetStream = SettingsStream(
                name = makeUniqueName(name = stream.name, existingNames = database.streams),
            )
            database.streams.add(targetStream)
        }
        targetStream.url = stream.url
        if (stream.selected == true) {
            newSelectedStream = targetStream
        }
        val backgroundStreaming = stream.backgroundStreaming
        if (backgroundStreaming != null) {
            targetStream.backgroundStreaming = backgroundStreaming
        }
        val backgroundStreamingPiP = stream.backgroundStreamingPiP
        if (backgroundStreamingPiP != null) {
            targetStream.backgroundStreamingPiP = backgroundStreamingPiP
        }
        val video = stream.video
        if (video != null) {
            val resolution = video.resolution
            if (resolution != null) {
                targetStream.resolution = resolution
            }
            val fps = video.fps
            if (fps != null) {
                targetStream.fps = fps
            }
            val bitrate = video.bitrate
            if (bitrate != null) {
                targetStream.bitrate = bitrate.toInt()
            }
            val codec = video.codec
            if (codec != null) {
                targetStream.codec = codec
            }
            val bFrames = video.bFrames
            if (bFrames != null) {
                targetStream.bFrames = bFrames
            }
            val maxKeyFrameInterval = video.maxKeyFrameInterval
            if (maxKeyFrameInterval != null) {
                targetStream.maxKeyFrameInterval = maxKeyFrameInterval
            }
        }
        val audio = stream.audio
        if (audio != null) {
            val codec = audio.codec
            if (codec != null) {
                targetStream.audioCodec = codec
            }
            val bitrate = audio.bitrate
            if (bitrate != null) {
                targetStream.audioBitrate = bitrate
            }
        }
        val srt = stream.srt
        if (srt != null) {
            val latency = srt.latency
            if (latency != null) {
                targetStream.srt.latency = latency
            }
            val adaptiveBitrateEnabled = srt.adaptiveBitrateEnabled
            if (adaptiveBitrateEnabled != null) {
                targetStream.srt.adaptiveBitrateEnabled = adaptiveBitrateEnabled
            }
            val dnsLookupStrategy = srt.dnsLookupStrategy
            if (dnsLookupStrategy != null) {
                targetStream.srt.dnsLookupStrategy = dnsLookupStrategy
            }
            val implementation = srt.implementation
            if (implementation != null) {
                targetStream.srt.implementation = implementation
            }
        }
        val obs = stream.obs
        if (obs != null) {
            targetStream.obsWebSocketEnabled = true
            targetStream.obsWebSocketUrl = obs.webSocketUrl
            targetStream.obsWebSocketPassword = obs.webSocketPassword.trim()
        }
        val twitch = stream.twitch
        if (twitch != null) {
            targetStream.twitchChannelName = twitch.channelName.trim()
            targetStream.twitchChannelId = twitch.channelId.trim()
        }
        val kick = stream.kick
        if (kick != null) {
            targetStream.kickChannelName = kick.channelName.trim()
        }
    }
    val selectedStream = newSelectedStream
    if (selectedStream != null) {
        setCurrentStream(stream = selectedStream)
        reloadStreamIfEnabled(stream = selectedStream)
    }
}

private fun Model.handleSettingsUrlsDefaultQuickButtons(settings: MoblinSettingsUrl) {
    val quickButtons = settings.quickButtons ?: return
    val twoColumns = quickButtons.twoColumns
    if (twoColumns != null) {
        database.display.quickButtons.twoColumns.value = twoColumns
    }
    val showName = quickButtons.showName
    if (showName != null) {
        database.display.quickButtons.showName.value = showName
    }
    val enableScroll = quickButtons.enableScroll
    if (enableScroll != null) {
        database.display.quickButtons.enableScroll.value = enableScroll
    }
    if (quickButtons.disableAllButtons == true) {
        for (databaseQuickButton in database.display.buttons) {
            databaseQuickButton.enabled.value = false
        }
    }
    for (quickButton in quickButtons.buttons ?: emptyList()) {
        val databaseQuickButton = database.display.buttons.firstOrNull { quickButton.type == it.type }
        if (databaseQuickButton != null) {
            val enabled = quickButton.enabled
            if (enabled != null) {
                databaseQuickButton.enabled.value = enabled
            }
            val page = quickButton.page
            if (page != null) {
                databaseQuickButton.page.value = page
            }
        }
    }
}

private fun Model.handleSettingsUrlsDefaultWebBrowser(settings: MoblinSettingsUrl) {
    val webBrowser = settings.webBrowser ?: return
    val home = webBrowser.home
    if (home != null) {
        database.webBrowser.home = home
    }
}

private fun Model.handleSettingsUrlsDefaultRemoteControl(settings: MoblinSettingsUrl) {
    val remoteControl = settings.remoteControl ?: return
    val assistant = remoteControl.assistant
    if (assistant != null) {
        database.remoteControl.assistant.enabled = assistant.enabled
        database.remoteControl.assistant.port = assistant.port.toInt()
        val relay = assistant.relay
        if (relay != null) {
            database.remoteControl.assistant.relay.enabled = relay.enabled
            database.remoteControl.assistant.relay.baseUrl = relay.baseUrl
            database.remoteControl.assistant.relay.bridgeId = relay.bridgeId
        }
    }
    val streamer = remoteControl.streamer
    if (streamer != null) {
        database.remoteControl.streamer.enabled = streamer.enabled
        database.remoteControl.streamer.url = streamer.url
    }
    database.remoteControl.password = remoteControl.password
    reloadRemoteControlStreamer()
    reloadRemoteControlAssistant()
    reloadRemoteControlRelay()
}

private fun Model.handleSettingsUrlsDefaultMoblinCloud(settings: MoblinSettingsUrl) {
    val moblinCloud = settings.moblinCloud ?: return
    database.moblinCloud.enabled = moblinCloud.enabled
    database.moblinCloud.key = moblinCloud.key.trim()
    val url = moblinCloud.url
    if (url != null) {
        database.moblinCloud.url = url
    }
    reloadMoblinCloud()
}

private fun Model.handleSettingsUrlsDefault(settings: MoblinSettingsUrl) {
    val collisions = findCollidingStreamNames(streams = settings.streams ?: emptyList())
    if (collisions.isEmpty()) {
        handleSettingsUrlsDefaultStreamCollisions(
            settings = settings,
            replaceStreamCollisions = false,
        )
    } else {
        pendingStreamImportCollisionTitle = streamImportCollisionTitle(names = collisions)
        pendingStreamImportCollisionAction = { replace ->
            handleSettingsUrlsDefaultStreamCollisions(
                settings = settings,
                replaceStreamCollisions = replace,
            )
        }
        presentingStreamImportCollisionConfirmation.value = true
    }
}

private fun Model.handleSettingsUrlsDefaultStreamCollisions(
    settings: MoblinSettingsUrl,
    replaceStreamCollisions: Boolean,
) {
    handleSettingsUrlsDefaultStreams(
        settings = settings,
        replaceCollisions = replaceStreamCollisions,
    )
    handleSettingsUrlsDefaultQuickButtons(settings = settings)
    handleSettingsUrlsDefaultWebBrowser(settings = settings)
    handleSettingsUrlsDefaultRemoteControl(settings = settings)
    handleSettingsUrlsDefaultMoblinCloud(settings = settings)
    makeToast(title = localized("URL import successful"))
    updateQuickButtonPairs()
}

private fun Model.findCollidingStreamNames(streams: List<MoblinSettingsUrlStream>): Set<String> {
    val collisions = mutableSetOf<String>()
    for (stream in streams) {
        if (database.streams.any { stream.name == it.name }) {
            collisions.add(stream.name)
        }
    }
    return collisions
}

fun Model.handleSettingsUrls(urls: Set<Uri>) {
    if (isLive.value || isRecording.value) {
        makeErrorToast(title = localized("Cannot import settings when live or recording"))
        return
    }
    for (url in urls) {
        if (url.scheme == "file" &&
            (url.path ?: "").substringAfterLast('.', "").equals("moblinSettings", ignoreCase = true)
        ) {
            importSettingsWithConfirmation {
                handleSettingsFileImport(url = url)
            }
        } else {
            val message = handleSettingsUrlWithConfirmation(url = url)
            if (message != null) {
                makeErrorToast(
                    title = localized("URL import failed"),
                    subTitle = message,
                )
            }
        }
    }
}

private fun Model.handleSettingsFileImport(url: Uri) {
    if (isLive.value || isRecording.value) {
        return
    }
    importSettingsFromFile(url = url.path ?: return) { _ -> }
}

private fun Model.handleSettingsUrlWithConfirmation(url: Uri): String? {
    if (!url.path.isNullOrEmpty()) {
        return localized("Custom URL path is not empty")
    }
    val query = url.query ?: return localized("Custom URL query is missing")
    val settings = try {
        MoblinSettingsUrl.fromString(query = query)
    } catch (error: Throwable) {
        return error.localizedMessage
    }
    if (createStreamWizard.presenting || createStreamWizard.presentingSetup) {
        handleSettingsUrlsInWizard(settings = settings)
    } else {
        importSettingsWithConfirmation {
            handleSettingsUrlsDefault(settings = settings)
        }
    }
    return null
}
