package com.moblin.android.remotecontrol

import com.moblin.android.common.various.cleanUrl
import com.moblin.android.common.various.isValidHttpUrl
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsChatBotAlias
import com.moblin.android.various.settings.SettingsChatBotCustomCommand
import com.moblin.android.various.settings.SettingsChatBotPermissions
import com.moblin.android.various.settings.SettingsChatBotPermissionsCommand
import java.text.BreakIterator
import java.util.UUID

private fun <T> isValidChange(old: T, new: T, isValid: (T) -> Boolean): Boolean {
    return old == new || isValid(new)
}

private fun isValidChatBotAlias(alias: String): Boolean {
    return alias.startsWith("!") &&
        graphemeCount(alias) > 1 &&
        !alias.startsWith("!moblin") &&
        graphemeSplitOnSpace(alias).size == 1
}

private fun isValidChatBotAliasReplacement(replacement: String): Boolean {
    return replacement.startsWith("!moblin") && graphemeSplitOnSpace(replacement).size > 1
}

fun isValidRemoteControlChatUpdate(chat: SettingsChat, new: SettingsChat): Boolean {
    return isValidChange(chat.fontSize, new.fontSize) { it.toDouble() in 10.0..30.0 } &&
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
        hasUniqueIds(new.filters.map { it.id }) &&
        hasUniqueIds(new.nicknames.nicknames.map { it.id }) &&
        isValidBotUpdate(chat, new)
}

private fun hasUniqueIds(ids: List<UUID>): Boolean {
    return ids.toSet().size == ids.size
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
        hasUniqueIds(new.customCommands.map { it.id }) &&
        new.customCommands.all { isValidCustomCommand(chat, it) } &&
        hasUniqueIds(new.aliases.map { it.id }) &&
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
    return isValidChange(alias.alias, new.alias) { isValidChatBotAlias(it) } &&
        isValidChange(alias.replacement, new.replacement) { isValidChatBotAliasReplacement(it) }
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

private fun graphemeCount(value: String): Int {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(value)
    var count = 0
    var boundary = iterator.first()
    while (boundary != BreakIterator.DONE) {
        val next = iterator.next()
        if (next == BreakIterator.DONE) {
            break
        }
        count += 1
        boundary = next
    }
    return count
}

private fun graphemeSplitOnSpace(value: String): List<String> {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(value)
    val parts = mutableListOf<String>()
    var start = 0
    var boundary = iterator.first()
    while (boundary != BreakIterator.DONE) {
        val next = iterator.next()
        if (next == BreakIterator.DONE) {
            break
        }
        if (value.substring(boundary, next) == " ") {
            parts.add(value.substring(start, boundary))
            start = next
        }
        boundary = next
    }
    parts.add(value.substring(start))
    return parts.filter { it.isNotEmpty() }
}
