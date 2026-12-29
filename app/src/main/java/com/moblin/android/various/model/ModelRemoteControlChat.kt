package com.moblin.android.various.model

import androidx.compose.ui.graphics.Color
import com.moblin.android.common.various.RgbColor
import com.moblin.android.common.various.cleanUrl
import com.moblin.android.common.various.deepCopy
import com.moblin.android.platform.core.uuidString
import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlChatUpdate
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsChatBotAlias
import com.moblin.android.various.settings.SettingsChatBotPermissions
import com.moblin.android.various.settings.SettingsChatBotPermissionsCommand

private fun RgbColor.color(): Color =
    Color(red = red / 255.0f, green = green / 255.0f, blue = blue / 255.0f)

private data class ChatUpdateEffects(
    var chats: ChangeTracker = ChangeTracker(),
    var messages: ChangeTracker = ChangeTracker(),
    var customCommands: ChangeTracker = ChangeTracker(),
    var textToSpeechOff: Boolean = false,
    var bluetoothSpeakerOnly: ChangeTracker = ChangeTracker(),
)

private fun updatePermissions(
    permissions: SettingsChatBotPermissionsCommand,
    new: SettingsChatBotPermissionsCommand,
) {
    permissions.moderatorsEnabled = new.moderatorsEnabled
    permissions.subscribersEnabled = new.subscribersEnabled
    permissions.minimumSubscriberTier = new.minimumSubscriberTier
    permissions.othersEnabled = new.othersEnabled
    permissions.sendChatMessages = new.sendChatMessages
    permissions.cooldown = new.cooldown
}

fun updateChatBotAliases(chat: SettingsChat, new: List<SettingsChatBotAlias>) {
    chat.aliases = new.map { newAlias ->
        val alias = chat.aliases.firstOrNull { it.id == newAlias.id }
        if (alias == null) {
            newAlias
        } else {
            alias.alias = newAlias.alias
            alias.replacement = newAlias.replacement
            alias
        }
    }.toMutableList()
}

fun updateChatBotPermissions(permissions: SettingsChatBotPermissions, new: SettingsChatBotPermissions) {
    for ((command, newCommand) in permissions.all().zip(new.all())) {
        updatePermissions(command, newCommand)
    }
}

fun Model.remoteControlGetChat(secrets: Boolean): SettingsChat? {
    val copy = database.chat.deepCopy() ?: return null
    if (!secrets) {
        copy.removeSecrets()
    }
    return copy
}

fun Model.remoteControlPatchChat(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
    val patched = remoteControlPatched(database.chat, patch) ?: return false
    return remoteControlUpdateChat(chat = patched, secrets = secrets)
}

fun Model.remoteControlUpdateChat(chat: SettingsChat, secrets: Boolean): Boolean {
    val current = database.chat
    if (!secrets) {
        chat.keepSecrets(current)
    }
    if (!isValidRemoteControlChatUpdate(chat = current, new = chat)) {
        return false
    }
    val effects = ChatUpdateEffects()
    effects.chats.apply({ current.enabled }, { current.enabled = it }, chat.enabled)
    current.activityFeed = chat.activityFeed
    current.background = chat.background
    updateChatAppearance(current, chat, effects)
    updateChatLayout(current, chat, effects)
    current.filters = chat.filters.toMutableList()
    var nicknames = current.nicknames.nicknames.map { listOf(it.id.uuidString, it.user, it.nickname) }
    effects.messages.apply(
        { nicknames },
        { nicknames = it },
        chat.nicknames.nicknames.map { listOf(it.id.uuidString, it.user, it.nickname) },
    )
    current.nicknames.nicknames = chat.nicknames.nicknames.toMutableList()
    current.maximumAge = chat.maximumAge
    current.maximumAgeEnabled = chat.maximumAgeEnabled
    effects.messages.apply(
        { current.showDeletedMessages },
        { current.showDeletedMessages = it },
        chat.showDeletedMessages,
    )
    updateChatTextToSpeech(current, chat, effects)
    updateChatBot(current, chat, effects)
    if (effects.chats.changed) {
        reloadChats()
    }
    if (effects.messages.changed) {
        reloadChatMessages()
    }
    if (effects.customCommands.changed) {
        chatBotCustomCommandsTextChanged()
    }
    if (effects.textToSpeechOff) {
        chatTextToSpeech.reset(true)
    }
    chatTextToSpeech.setRate(current.textToSpeechRate)
    chatTextToSpeech.setVolume(current.textToSpeechSayVolume)
    chatTextToSpeech.setVoices(current.textToSpeechLanguageVoices)
    chatTextToSpeech.setSayUsername(current.textToSpeechSayUsername)
    chatTextToSpeech.setDefaultLanguage(current.textToSpeechDefaultLanguage)
    chatTextToSpeech.setDetectLanguagePerMessage(current.textToSpeechDetectLanguagePerMessage)
    chatTextToSpeech.setFilter(current.textToSpeechFilter)
    chatTextToSpeech.setFilterMentions(current.textToSpeechFilterMentions)
    chatTextToSpeech.setFilterMentionsOnlyAtStart(current.textToSpeechFilterMentionsOnlyAtStart)
    chatTextToSpeech.setPauseBetweenMessages(current.textToSpeechPauseBetweenMessages)
    if (effects.bluetoothSpeakerOnly.changed) {
        stopTextToSpeechIfOutputNotAllowed()
    }
    return true
}

private fun Model.updateChatAppearance(
    chat: SettingsChat,
    new: SettingsChat,
    effects: ChatUpdateEffects,
) {
    effects.messages.apply({ chat.fontSize }, { chat.fontSize = it }, new.fontSize)
    effects.messages.apply({ chat.font }, { chat.font = it }, new.font)
    effects.messages.apply({ chat.boldUsername }, { chat.boldUsername = it }, new.boldUsername)
    effects.messages.apply({ chat.boldMessage }, { chat.boldMessage = it }, new.boldMessage)
    effects.messages.apply({ chat.bigGifScale }, { chat.bigGifScale = it }, new.bigGifScale)
    chat.displayStyle = new.displayStyle
    effects.messages.apply({ chat.timestampColorEnabled }, { chat.timestampColorEnabled = it }, new.timestampColorEnabled)
    effects.messages.apply({ chat.badges }, { chat.badges = it }, new.badges)
    effects.messages.apply({ chat.animatedEmotes }, { chat.animatedEmotes = it }, new.animatedEmotes)
    effects.messages.apply({ chat.sharedChatIcons }, { chat.sharedChatIcons = it }, new.sharedChatIcons)
    effects.messages.apply({ chat.compactEvents }, { chat.compactEvents = it }, new.compactEvents)
    if (effects.messages.apply({ chat.timestampColor }, { chat.timestampColor = it }, new.timestampColor)) {
        chat.timestampColorColor = new.timestampColor.color()
    }
    if (effects.messages.apply({ chat.usernameColor }, { chat.usernameColor = it }, new.usernameColor)) {
        chat.usernameColorColor = new.usernameColor.color()
    }
    chat.sameUsernameColor = new.sameUsernameColor
    if (effects.messages.apply({ chat.messageColor }, { chat.messageColor = it }, new.messageColor)) {
        chat.messageColorColor = new.messageColor.color()
    }
    if (effects.messages.apply({ chat.backgroundColor }, { chat.backgroundColor = it }, new.backgroundColor)) {
        chat.backgroundColorColor = new.backgroundColor.color()
    }
    effects.messages.apply(
        { chat.backgroundColorEnabled },
        { chat.backgroundColorEnabled = it },
        new.backgroundColorEnabled,
    )
    if (effects.messages.apply({ chat.shadowColor }, { chat.shadowColor = it }, new.shadowColor)) {
        chat.shadowColorColor = new.shadowColor.color()
    }
    effects.messages.apply({ chat.shadowColorEnabled }, { chat.shadowColorEnabled = it }, new.shadowColorEnabled)
    chat.meInUsernameColor = new.meInUsernameColor
}

private fun Model.updateChatLayout(
    chat: SettingsChat,
    new: SettingsChat,
    effects: ChatUpdateEffects,
) {
    effects.messages.apply({ chat.height }, { chat.height = it }, new.height)
    effects.messages.apply({ chat.width }, { chat.width = it }, new.width)
    effects.messages.apply({ chat.bottomPoints }, { chat.bottomPoints = it }, new.bottomPoints)
    chat.newMessagesAtTop = new.newMessagesAtTop
    chat.mirrored = new.mirrored
}

private fun Model.updateChatTextToSpeech(
    chat: SettingsChat,
    new: SettingsChat,
    effects: ChatUpdateEffects,
) {
    effects.textToSpeechOff = chat.textToSpeechEnabled && !new.textToSpeechEnabled
    chat.textToSpeechEnabled = new.textToSpeechEnabled
    chat.textToSpeechLanguageVoices = new.textToSpeechLanguageVoices.toMutableMap()
    chat.textToSpeechSayVolume = new.textToSpeechSayVolume
    chat.textToSpeechRate = new.textToSpeechRate
    chat.textToSpeechPauseBetweenMessages = new.textToSpeechPauseBetweenMessages
    chat.textToSpeechDefaultLanguage = new.textToSpeechDefaultLanguage
    chat.textToSpeechDetectLanguagePerMessage = new.textToSpeechDetectLanguagePerMessage
    chat.textToSpeechSayUsername = new.textToSpeechSayUsername
    chat.textToSpeechSayEmotes = new.textToSpeechSayEmotes
    chat.textToSpeechSubscribersOnly = new.textToSpeechSubscribersOnly
    chat.textToSpeechSharedChat = new.textToSpeechSharedChat
    chat.textToSpeechFilter = new.textToSpeechFilter
    chat.textToSpeechFilterMentions = new.textToSpeechFilterMentions
    chat.textToSpeechFilterMentionsOnlyAtStart = new.textToSpeechFilterMentionsOnlyAtStart
    effects.bluetoothSpeakerOnly.apply(
        { chat.textToSpeechBluetoothSpeakerOnly },
        { chat.textToSpeechBluetoothSpeakerOnly = it },
        new.textToSpeechBluetoothSpeakerOnly,
    )
    if (chat.ttsMonster.apiToken != new.ttsMonster.apiToken) {
        chat.ttsMonster.apiToken = new.ttsMonster.apiToken
        chatTextToSpeech.setTtsMonsterApiToken(chat.ttsMonster.apiToken)
    }
    if (chat.elevenLabs.apiKey != new.elevenLabs.apiKey) {
        chat.elevenLabs.apiKey = new.elevenLabs.apiKey
        chatTextToSpeech.setElevenLabsApiKey(chat.elevenLabs.apiKey)
    }
}

private fun Model.updateChatBot(
    chat: SettingsChat,
    new: SettingsChat,
    effects: ChatUpdateEffects,
) {
    effects.customCommands.apply({ chat.botEnabled }, { chat.botEnabled = it }, new.botEnabled)
    chat.botSendLowBatteryWarning = new.botSendLowBatteryWarning
    updateChatBotPermissions(chat.botCommandPermissions, new.botCommandPermissions)
    chat.botCommandAi.baseUrl = new.botCommandAi.baseUrl
    chat.botCommandAi.apiKey = new.botCommandAi.apiKey
    chat.botCommandAi.model = new.botCommandAi.model
    chat.botCommandAi.personality = new.botCommandAi.personality
    chat.botCommandSnapshot.source = new.botCommandSnapshot.source
    chat.botCommandSnapshot.webRemoteControlMode = new.botCommandSnapshot.webRemoteControlMode
    chat.botCommandSnapshot.webRemoteControlUrl = cleanUrl(new.botCommandSnapshot.webRemoteControlUrl)
    updateChatBotAliases(chat, new.aliases)
    val customCommands = new.customCommands.map { newCustomCommand ->
        val customCommand = chat.customCommands.firstOrNull { it.id == newCustomCommand.id }
        if (customCommand == null) {
            newCustomCommand
        } else {
            customCommand.name = newCustomCommand.name
            effects.customCommands.apply(
                { customCommand.formatString },
                { customCommand.formatString = it },
                newCustomCommand.formatString,
            )
            updatePermissions(customCommand.permissions, newCustomCommand.permissions)
            customCommand
        }
    }
    effects.customCommands.applyItems(chat.customCommands, customCommands) { it.id }
    chat.customCommands = customCommands.toMutableList()
}
