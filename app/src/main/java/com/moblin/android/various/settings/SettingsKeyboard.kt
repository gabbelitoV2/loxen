package com.moblin.android.various.settings

import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.swiftui.Published
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonObject

@Serializable(with = SettingsKeyboardKey.Serializer::class)
class SettingsKeyboardKey {
    var id: UUID = UUID.randomUUID()

    var key: String by Published("")
    var global: Boolean by Published(false)
    var function: SettingsControllerFunction by Published(SettingsControllerFunction.UNUSED)
    var functionData: SettingsControllerFunctionData by Published(SettingsControllerFunctionData())

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("key", key)
        encode("global", global)
        encode("function", function)
        encode("sceneId", functionData.sceneId)
        encode("widgetId", functionData.widgetId)
        encode("gimbalPresetId", functionData.gimbalPresetId)
        encode("gimbalMotion", functionData.gimbalMotion)
        encode("macroId", functionData.macroId)
        encode("streamDeckLayoutId", functionData.streamDeckLayoutId)
        encode("soundId", functionData.soundId)
    }

    companion object {
        fun decode(container: JsonObject): SettingsKeyboardKey {
            val key = SettingsKeyboardKey()
            key.id = container.decode("id", UUID.randomUUID())
            key.key = container.decode("key", "")
            key.global = container.decode("global", false)
            key.function = container.decode("function", SettingsControllerFunction.UNUSED)
            key.functionData = SettingsControllerFunctionData(
                sceneId = container.decode<UUID?>("sceneId", null),
                widgetId = container.decode<UUID?>("widgetId", null),
                gimbalPresetId = container.decode<UUID?>("gimbalPresetId", null),
                gimbalMotion = container.decode("gimbalMotion", SettingsGimbalMotion.KAPOW),
                macroId = container.decode<UUID?>("macroId", null),
                streamDeckLayoutId = container.decode<UUID?>("streamDeckLayoutId", null),
                soundId = container.decode<UUID?>("soundId", null),
            )
            return key
        }
    }

    object Serializer : KSerializer<SettingsKeyboardKey> by JsonObjectSerializer(
        "SettingsKeyboardKey",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsKeyboard.Serializer::class)
class SettingsKeyboard {
    var keys: List<SettingsKeyboardKey> by Published(emptyList())
    var globalControl: Boolean by Published(true)
    var globalOption: Boolean by Published(true)
    var globalShift: Boolean by Published(false)
    var globalCommand: Boolean by Published(true)

    fun encode(): JsonObject = encodeContainer {
        encode("keys", keys)
        encode("globalControl", globalControl)
        encode("globalOption", globalOption)
        encode("globalShift", globalShift)
        encode("globalCommand", globalCommand)
    }

    companion object {
        fun decode(container: JsonObject): SettingsKeyboard {
            val keyboard = SettingsKeyboard()
            keyboard.keys = container.decode("keys", ListSerializer(SettingsKeyboardKey.serializer()), emptyList())
            keyboard.globalControl = container.decode("globalControl", true)
            keyboard.globalOption = container.decode("globalOption", true)
            keyboard.globalShift = container.decode("globalShift", false)
            keyboard.globalCommand = container.decode("globalCommand", true)
            return keyboard
        }
    }

    object Serializer : KSerializer<SettingsKeyboard> by JsonObjectSerializer(
        "SettingsKeyboard",
        { it.encode() },
        { decode(it) },
    )
}
