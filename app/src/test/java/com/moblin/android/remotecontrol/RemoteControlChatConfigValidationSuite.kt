package com.moblin.android.remotecontrol

import com.moblin.android.various.model.updateChatBotAliases
import com.moblin.android.various.model.updateChatBotPermissions
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsChatBotAlias
import com.moblin.android.various.settings.SettingsChatBotCustomCommand
import com.moblin.android.various.settings.SettingsChatBotPermissions
import com.moblin.android.various.settings.SettingsChatFilter
import com.moblin.android.various.settings.SettingsChatNickname
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun modified(chat: SettingsChat, edit: (SettingsChat) -> Unit = {}): SettingsChat {
    val copy = SettingsChat.decode(chat.encode())
    edit(copy)
    return copy
}

private fun alias(alias: String, replacement: String): SettingsChatBotAlias {
    val botAlias = SettingsChatBotAlias()
    botAlias.alias = alias
    botAlias.replacement = replacement
    return botAlias
}

private fun nickname(user: String, name: String): SettingsChatNickname {
    val nickname = SettingsChatNickname()
    nickname.user = user
    nickname.nickname = name
    return nickname
}

private fun customCommand(name: String): SettingsChatBotCustomCommand {
    val command = SettingsChatBotCustomCommand()
    command.name = name
    return command
}

private fun sortedJson(element: JsonElement): String {
    return when (element) {
        is JsonObject -> element.entries.sortedBy { it.key }.joinToString(
            separator = ",",
            prefix = "{",
            postfix = "}",
        ) { (key, value) ->
            "${JsonPrimitive(key)}:${sortedJson(value)}"
        }
        is JsonArray -> element.joinToString(separator = ",", prefix = "[", postfix = "]") { sortedJson(it) }
        else -> element.toString()
    }
}

private fun encoded(value: SettingsChatBotPermissions): String = sortedJson(value.encode())

private fun encoded(value: List<SettingsChatBotAlias>): String =
    sortedJson(JsonArray(value.map { it.encode() }))

private fun withCommands(
    chat: SettingsChat,
    edit: (MutableMap<String, JsonElement>, String) -> Unit,
): SettingsChat {
    val json = chat.encode().toMutableMap()
    val commands = (json["botCommandPermissions"] as JsonObject).toMutableMap()
    for (name in commands.keys.toList()) {
        val command = (commands[name] as JsonObject).toMutableMap()
        edit(command, name)
        commands[name] = JsonObject(command)
    }
    json["botCommandPermissions"] = JsonObject(commands)
    return SettingsChat.decode(JsonObject(json))
}

private val commandNames = SettingsChatBotPermissions().encode().keys.sorted()

@RunWith(RobolectricTestRunner::class)
class RemoteControlChatConfigValidationSuite {
    class Fixture {
        val chat = SettingsChat()

        init {
            chat.filters = mutableListOf(SettingsChatFilter(), SettingsChatFilter())
            chat.nicknames.nicknames = mutableListOf(SettingsChatNickname(), SettingsChatNickname())
            chat.aliases = mutableListOf(alias("!old", "!moblinx"), alias("!scene", "!moblin scene Main"))
            chat.customCommands = mutableListOf(customCommand("first"), customCommand(""))
            chat.botCommandSnapshot.webRemoteControlUrl = ""
            chat.botCommandPermissions.fix.cooldown = 7
        }
    }

    class ChatCase(
        val testDescription: String,
        val edit: (SettingsChat) -> Unit,
    )

    @Test
    fun tierOfEveryCommandIsChecked() {
        for (name in commandNames) {
            val chat = SettingsChat()
            val new = withCommands(chat) { command, commandName ->
                if (commandName == name) {
                    command["minimumSubscriberTier"] = JsonPrimitive(4)
                }
            }
            assertFalse(isValidRemoteControlChatUpdate(chat, new))
        }
    }

    @Test
    fun everyCommandIsUpdated() {
        val chat = SettingsChat()
        val new = withCommands(chat) { command, _ ->
            command["othersEnabled"] = JsonPrimitive(true)
            command["cooldown"] = JsonPrimitive(5)
        }
        updateChatBotPermissions(chat.botCommandPermissions, new.botCommandPermissions)
        assertEquals(encoded(new.botCommandPermissions), encoded(chat.botCommandPermissions))
    }

    @Test
    fun existingAliasIsUpdatedInPlace() {
        val fixture = Fixture()
        val alias = fixture.chat.aliases[1]
        val new = modified(fixture.chat) {
            it.aliases[1].alias = "!main"
            it.aliases.reverse()
        }
        updateChatBotAliases(fixture.chat, new.aliases)
        assertSame(alias, fixture.chat.aliases[0])
        assertEquals(encoded(new.aliases), encoded(fixture.chat.aliases))
    }

    @Test
    fun echoIsAccepted() {
        val fixture = Fixture()
        assertTrue(isValidRemoteControlChatUpdate(fixture.chat, modified(fixture.chat)))
    }

    @Test
    fun invalidChangeIsRefused() {
        val cases = listOf(
            ChatCase("Font size too small") { it.fontSize = 9f },
            ChatCase("Font size too big") { it.fontSize = 51f },
            ChatCase("Big GIF scale too small") { it.bigGifScale = 0f },
            ChatCase("Big GIF scale too big") { it.bigGifScale = 11f },
            ChatCase("Height too small") { it.height = 0.1 },
            ChatCase("Height too big") { it.height = 1.1 },
            ChatCase("Width too small") { it.width = 0.1 },
            ChatCase("Bottom negative") { it.bottomPoints = -5.0 },
            ChatCase("Bottom too big") { it.bottomPoints = 205.0 },
            ChatCase("Maximum age zero") { it.maximumAge = 0 },
            ChatCase("Volume too low") { it.textToSpeechSayVolume = 0.2f },
            ChatCase("Rate too high") { it.textToSpeechRate = 0.7f },
            ChatCase("Pause too short") { it.textToSpeechPauseBetweenMessages = 0.0 },
            ChatCase("Pause too long") { it.textToSpeechPauseBetweenMessages = 15.5 },
            ChatCase("Two filters with the same id") { it.filters[1].id = it.filters[0].id },
            ChatCase("Two nicknames with the same id") {
                it.nicknames.nicknames[1].id = it.nicknames.nicknames[0].id
            },
            ChatCase("New nickname without user") { it.nicknames.nicknames.add(nickname("", "Name")) },
            ChatCase("New nickname without nickname") { it.nicknames.nicknames.add(nickname("user", "")) },
            ChatCase("New nickname with blank user") { it.nicknames.nicknames.add(nickname(" ", "Name")) },
            ChatCase("Nickname changed to blank") { it.nicknames.nicknames[0].nickname = " " },
            ChatCase("Two custom commands with the same id") {
                it.customCommands[1].id = it.customCommands[0].id
            },
            ChatCase("Malformed AI base URL") { it.botCommandAi.baseUrl = "no url" },
            ChatCase("Malformed snapshot URL") { it.botCommandSnapshot.webRemoteControlUrl = "no url" },
            ChatCase("Subscriber tier too low") { it.botCommandPermissions.tts.minimumSubscriberTier = 0 },
            ChatCase("Subscriber tier too high") { it.botCommandPermissions.vibrate.minimumSubscriberTier = 4 },
            ChatCase("Cooldown not in list") { it.botCommandPermissions.scene.cooldown = 4 },
            ChatCase("Renamed custom command to empty") { it.customCommands[0].name = "" },
            ChatCase("New custom command without name") { it.customCommands.add(customCommand("")) },
            ChatCase("Custom command cooldown not in list") { it.customCommands[0].permissions.cooldown = 4 },
            ChatCase("New custom command with tier too high") {
                val command = customCommand("second")
                command.permissions.minimumSubscriberTier = 4
                it.customCommands.add(command)
            },
            ChatCase("Alias without !") { it.aliases[0].alias = "alias" },
            ChatCase("Alias of only !") { it.aliases[0].alias = "!" },
            ChatCase("Alias starting with !moblin") { it.aliases[0].alias = "!moblinx" },
            ChatCase("Alias of two words") { it.aliases[0].alias = "!my alias" },
            ChatCase("Replacement not starting with !moblin") { it.aliases[0].replacement = "!other tts on" },
            ChatCase("New replacement of one word") { it.aliases.add(alias("!other", "!moblintts")) },
            ChatCase("New alias with the old replacement of another alias") {
                it.aliases.add(alias("!other", "!moblinx"))
            },
            ChatCase("Replacement set to the old replacement of another alias") {
                it.aliases[1].replacement = "!moblinx"
            },
            ChatCase("Two aliases with the same id") { it.aliases[1].id = it.aliases[0].id },
        )
        for (testCase in cases) {
            val fixture = Fixture()
            assertFalse(
                isValidRemoteControlChatUpdate(fixture.chat, modified(fixture.chat, testCase.edit)),
                message = testCase.testDescription,
            )
        }
    }

    @Test
    fun validChangeIsAccepted() {
        val cases = listOf(
            ChatCase("Font size at the limits") { it.fontSize = 50f },
            ChatCase("Height at the lower limit") { it.height = 0.2 },
            ChatCase("Bottom at the upper limit") { it.bottomPoints = 200.0 },
            ChatCase("Rate at the upper limit") { it.textToSpeechRate = 0.6f },
            ChatCase("Empty AI base URL") { it.botCommandAi.baseUrl = "" },
            ChatCase("Snapshot URL") { it.botCommandSnapshot.webRemoteControlUrl = "http://192.168.1.10:80" },
            ChatCase("Cooldown") { it.botCommandPermissions.scene.cooldown = 60 },
            ChatCase("No cooldown") { it.botCommandPermissions.fix.cooldown = null },
            ChatCase("Other field of a command with an old cooldown") {
                it.botCommandPermissions.fix.othersEnabled = true
            },
            ChatCase("Text of a custom command with an old empty name") {
                it.customCommands[1].formatString = "Hi"
            },
            ChatCase("New custom command") { it.customCommands.add(customCommand("second")) },
            ChatCase("Removed custom command") { it.customCommands.removeAt(0) },
            ChatCase("New alias") { it.aliases.add(alias("!scene", "!moblin scene Main")) },
            ChatCase("Alias next to an old one word replacement") { it.aliases[0].alias = "!other" },
            ChatCase("New alias with default values") { it.aliases.add(SettingsChatBotAlias()) },
            ChatCase("Removed alias") { it.aliases.removeAt(0) },
            ChatCase("Reordered aliases") { it.aliases.reverse() },
            ChatCase("Removed filter") { it.filters.removeAt(it.filters.size - 1) },
            ChatCase("New nickname") { it.nicknames.nicknames.add(nickname("user", "Name")) },
            ChatCase("User of a nickname with an old empty nickname") {
                it.nicknames.nicknames[0].user = "user"
            },
            ChatCase("Reordered nicknames") { it.nicknames.nicknames.reverse() },
        )
        for (testCase in cases) {
            val fixture = Fixture()
            assertTrue(
                isValidRemoteControlChatUpdate(fixture.chat, modified(fixture.chat, testCase.edit)),
                message = testCase.testDescription,
            )
        }
    }
}
