package com.moblin.android.remotecontrol

import com.moblin.android.common.various.cleanUrl
import com.moblin.android.common.various.isValidHttpUrl
import com.moblin.android.common.various.trim
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsChatBotAlias
import com.moblin.android.various.settings.SettingsChatBotCustomCommand
import com.moblin.android.various.settings.SettingsChatNickname
import com.moblin.android.various.settings.SettingsChatBotPermissions
import com.moblin.android.various.settings.SettingsChatBotPermissionsCommand
import com.moblin.android.view.settings.chat.chatBotAliasError
import com.moblin.android.view.settings.chat.chatBotAliasReplacementError

fun isValidRemoteControlChatUpdate(chat: SettingsChat, new: SettingsChat): Boolean {
    return isValidChange(chat.fontSize, new.fontSize) { it.toDouble() in 10.0..50.0 } &&
        isValidChange(chat.bigGifScale, new.bigGifScale) { it.toDouble() in 1.0..10.0 } &&
        isValidChange(chat.height, new.height) { it.toDouble() in 0.2..1.0 } &&
        isValidChange(chat.width, new.width) { it.toDouble() in 0.2..1.0 } &&
        isValidChange(chat.bottomPoints, new.bottomPoints) { it.toDouble() in 0.0..200.0 } &&
        isValidChange(chat.maximumAge, new.maximumAge) { it.toDouble() > 0.0 } &&
        isValidChange(chat.textToSpeechSayVolume, new.textToSpeechSayVolume) { it in 0.3f..1.0f } &&
        isValidChange(chat.textToSpeechRate, new.textToSpeechRate) { it in 0.3f..0.6f } &&
        isValidChange(chat.textToSpeechPauseBetweenMessages, new.textToSpeechPauseBetweenMessages) {
            it.toDouble() in 0.5..15.0
        } &&
        hasUniqueRemoteControlIds(new.filters) &&
        hasUniqueRemoteControlIds(new.nicknames.nicknames) &&
        new.nicknames.nicknames.all { isValidNickname(chat, it) } &&
        isValidBotUpdate(chat, new)
}

private fun isValidNickname(chat: SettingsChat, new: SettingsChatNickname): Boolean {
    val nickname = chat.nicknames.nicknames.firstOrNull { it.id == new.id }
    return (nickname?.user == new.user || new.user.trim().isNotEmpty()) &&
        (nickname?.nickname == new.nickname || new.nickname.trim().isNotEmpty())
}

private fun isValidBotUpdate(chat: SettingsChat, new: SettingsChat): Boolean {
    return isValidChange(chat.botCommandAi.baseUrl, new.botCommandAi.baseUrl) {
            isValidHttpUrl(it) == null
        } &&
        isValidChange(
            chat.botCommandSnapshot.webRemoteControlUrl,
            cleanUrl(new.botCommandSnapshot.webRemoteControlUrl),
        ) {
            isValidHttpUrl(it) == null
        } &&
        allBotCommandPermissions(chat.botCommandPermissions)
            .zip(allBotCommandPermissions(new.botCommandPermissions))
            .all { (old, updated) -> isValidPermissionsUpdate(old, updated) } &&
        hasUniqueRemoteControlIds(new.customCommands) &&
        new.customCommands.all { isValidCustomCommand(chat, it) } &&
        hasUniqueRemoteControlIds(new.aliases) &&
        new.aliases.all { isValidAlias(chat, it) }
}

private fun isValidPermissionsUpdate(
    permissions: SettingsChatBotPermissionsCommand,
    new: SettingsChatBotPermissionsCommand,
): Boolean {
    return isValidChange(permissions.minimumSubscriberTier, new.minimumSubscriberTier) {
            it.toDouble() in 1.0..3.0
        } &&
        isValidChange(permissions.cooldown, new.cooldown) {
            it == null || it in listOf(1, 2, 3, 5, 10, 15, 30, 60)
        }
}

private fun isValidCustomCommand(chat: SettingsChat, new: SettingsChatBotCustomCommand): Boolean {
    val customCommand = chat.customCommands.firstOrNull { it.id == new.id }
        ?: return new.name.isNotEmpty() && isValidPermissionsUpdate(
            SettingsChatBotPermissionsCommand(),
            new.permissions,
        )
    return isValidChange(customCommand.name, new.name) { it.isNotEmpty() } &&
        isValidPermissionsUpdate(customCommand.permissions, new.permissions)
}

private fun isValidAlias(chat: SettingsChat, new: SettingsChatBotAlias): Boolean {
    val alias = chat.aliases.firstOrNull { it.id == new.id } ?: SettingsChatBotAlias()
    return isValidChange(alias.alias, new.alias) { chatBotAliasError(value = it) == null } &&
        isValidChange(alias.replacement, new.replacement) { chatBotAliasReplacementError(value = it) == null }
}

private fun allBotCommandPermissions(
    permissions: SettingsChatBotPermissions,
): List<SettingsChatBotPermissionsCommand> {
    return listOf(
        permissions.tts,
        permissions.fix,
        permissions.map,
        permissions.alert,
        permissions.fax,
        permissions.snapshot,
        permissions.filter,
        permissions.zoom,
        permissions.tesla,
        permissions.audio,
        permissions.reaction,
        permissions.scene,
        permissions.stream,
        permissions.widget,
        permissions.location,
        permissions.ai,
        permissions.twitch,
        permissions.gimbal,
        permissions.macro,
        permissions.send,
        permissions.music,
        permissions.torch,
        permissions.vibrate,
    )
}
