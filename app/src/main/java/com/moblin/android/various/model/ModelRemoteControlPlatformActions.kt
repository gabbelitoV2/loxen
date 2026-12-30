package com.moblin.android.various.model

import com.moblin.android.common.various.trim
import com.moblin.android.remotecontrol.RemoteControlPlatform
import com.moblin.android.remotecontrol.RemoteControlPlatformAction
import com.moblin.android.remotecontrol.RemoteControlPlatformActionResult
import com.moblin.android.various.network.NetworkResponse
import com.moblin.android.various.network.OperationResult

fun Model.remoteControlPlatformAction(
    platform: RemoteControlPlatform,
    action: RemoteControlPlatformAction,
    onCompleted: (RemoteControlPlatformActionResult) -> Unit,
) {
    val onComplete: (OperationResult) -> Unit = {
        onCompleted(RemoteControlPlatformActionResult(response = it))
    }
    when (platform) {
        RemoteControlPlatform.twitch -> {
            if (!stream.value.twitchLoggedIn) {
                onCompleted(RemoteControlPlatformActionResult.notLoggedIn)
                return
            }
            performTwitchAction(action = action, onComplete = onComplete)
        }
        RemoteControlPlatform.kick -> {
            if (!stream.value.kickLoggedIn) {
                onCompleted(RemoteControlPlatformActionResult.notLoggedIn)
                return
            }
            performKickAction(action = action, onComplete = onComplete)
        }
    }
}

private fun Model.performTwitchAction(
    action: RemoteControlPlatformAction,
    onComplete: (OperationResult) -> Unit,
) {
    when (action) {
        is RemoteControlPlatformAction.CreatePoll -> createTwitchPoll(
            title = action.title.trim(),
            choices = action.options.map { it.trim() },
            duration = action.duration,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.CreatePrediction -> createTwitchPrediction(
            title = action.title.trim(),
            outcomes = action.options.map { it.trim() },
            predictionWindow = action.duration,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Raid ->
            createTwitchApi(stream = stream.value).getUserByLogin(login = action.channel) { user ->
                if (user == null) {
                    onComplete(NetworkResponse.Error)
                    return@getUserByLogin
                }
                startRaidTwitchChannel(channelId = user.id, onComplete = onComplete)
            }
        is RemoteControlPlatformAction.RunCommercial ->
            startAds(seconds = action.duration, onComplete = onComplete)
        is RemoteControlPlatformAction.SendAnnouncement -> sendTwitchAnnouncement(
            message = action.message.trim(),
            color = action.color,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.SetSlowMode -> setTwitchSlowMode(
            enabled = action.duration != null,
            duration = action.duration,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.SetFollowersOnly -> setTwitchFollowersMode(
            enabled = action.duration != null,
            duration = (action.duration ?: 0) / 60,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.SetSubscribersOnly ->
            setTwitchSubscribersOnlyMode(enabled = action.on, onComplete = onComplete)
        is RemoteControlPlatformAction.SetEmotesOnly ->
            setTwitchEmoteOnlyMode(enabled = action.on, onComplete = onComplete)
        is RemoteControlPlatformAction.SetShowViewCount -> onComplete(NetworkResponse.Error)
        is RemoteControlPlatformAction.Ban -> banTwitchUser(
            user = action.user,
            duration = null,
            reason = action.reason,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Timeout -> banTwitchUser(
            user = action.user,
            duration = action.duration,
            reason = null,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Unban -> unbanTwitchUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Mod -> modTwitchUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Unmod -> unmodTwitchUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Vip -> vipTwitchUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Unvip -> unvipTwitchUser(user = action.user, onComplete = onComplete)
    }
}

private fun Model.performKickAction(
    action: RemoteControlPlatformAction,
    onComplete: (OperationResult) -> Unit,
) {
    when (action) {
        is RemoteControlPlatformAction.CreatePoll -> createKickPoll(
            title = action.title.trim(),
            options = action.options.map { it.trim() },
            duration = action.duration,
            resultDisplayDuration = 15,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.CreatePrediction -> createKickPrediction(
            title = action.title.trim(),
            outcomes = action.options.map { it.trim() },
            duration = action.duration,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Raid -> hostKickChannel(channel = action.channel, onComplete = onComplete)
        is RemoteControlPlatformAction.RunCommercial,
        is RemoteControlPlatformAction.SendAnnouncement,
        -> onComplete(NetworkResponse.Error)
        is RemoteControlPlatformAction.SetSlowMode -> {
            val duration = action.duration
            if (duration != null) {
                enableKickSlowMode(messageInterval = duration, onComplete = onComplete)
            } else {
                disableKickSlowMode(onComplete = onComplete)
            }
        }
        is RemoteControlPlatformAction.SetFollowersOnly -> {
            val duration = action.duration
            if (duration != null) {
                enableKickFollowersMode(followingMinDuration = duration / 60, onComplete = onComplete)
            } else {
                disableKickFollowersMode(onComplete = onComplete)
            }
        }
        is RemoteControlPlatformAction.SetSubscribersOnly ->
            setKickSubscribersOnlyMode(enabled = action.on, onComplete = onComplete)
        is RemoteControlPlatformAction.SetEmotesOnly ->
            setKickEmoteOnlyMode(enabled = action.on, onComplete = onComplete)
        is RemoteControlPlatformAction.SetShowViewCount ->
            setKickShowViewCount(enabled = action.on, onComplete = onComplete)
        is RemoteControlPlatformAction.Ban -> banKickUser(
            user = action.user,
            duration = null,
            reason = action.reason,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Timeout -> banKickUser(
            user = action.user,
            duration = action.duration,
            onComplete = onComplete,
        )
        is RemoteControlPlatformAction.Unban -> unbanKickUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Mod -> modKickUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Unmod -> unmodKickUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Vip -> vipKickUser(user = action.user, onComplete = onComplete)
        is RemoteControlPlatformAction.Unvip -> unvipKickUser(user = action.user, onComplete = onComplete)
    }
}
