package com.moblin.android.various.settings

import com.moblin.android.localized
import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.swiftui.Published
import com.moblin.android.various.utils.Named
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonObject

@Serializable(with = SettingsGimbalPreset.Serializer::class)
class SettingsGimbalPreset : Named {
    var id: UUID = UUID.randomUUID()

    override var name: String by Published(baseName)
    var x: Float by Published(0f)
    var y: Float by Published(0f)
    var zoomX: Float by Published(1f)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("x", x)
        encode("y", y)
        encode("zoomX", zoomX)
    }

    companion object {
        val baseName: String = localized("My preset")

        fun decode(container: JsonObject): SettingsGimbalPreset {
            val preset = SettingsGimbalPreset()
            preset.id = container.decode("id", UUID.randomUUID())
            preset.name = container.decode("name", SettingsGimbalPreset.baseName)
            preset.x = container.decode("x", 0.0f)
            preset.y = container.decode("y", 0.0f)
            preset.zoomX = container.decode("zoomX", 1f)
            return preset
        }
    }

    object Serializer : KSerializer<SettingsGimbalPreset> by JsonObjectSerializer(
        "SettingsGimbalPreset",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsGimbal.Serializer::class)
class SettingsGimbal {
    var zoomSpeed: Float by Published(zoomSpeedDefault)
    var naturalZoom: Boolean by Published(true)
    var tracking: Boolean by Published(true)
    var functionShutter: SettingsControllerFunction by Published(SettingsControllerFunction.RECORD)
    var functionDataShutter: SettingsControllerFunctionData by Published(SettingsControllerFunctionData())
    var functionFlip: SettingsControllerFunction by Published(SettingsControllerFunction.SWITCH_SCENE)
    var functionDataFlip: SettingsControllerFunctionData by Published(SettingsControllerFunctionData())
    var presets: List<SettingsGimbalPreset> by Published(emptyList())

    fun encode(): JsonObject = encodeContainer {
        encode("zoomSpeed", zoomSpeed)
        encode("naturalZoom", naturalZoom)
        encode("tracking", tracking)
        encode("functionShutter", functionShutter)
        encode("shutterSceneId", functionDataShutter.sceneId)
        encode("shutterWidgetId", functionDataShutter.widgetId)
        encode("shutterGimbalPresetId", functionDataShutter.gimbalPresetId)
        encode("shutterMotion", functionDataShutter.gimbalMotion)
        encode("shutterMacroId", functionDataShutter.macroId)
        encode("shutterStreamDeckLayoutId", functionDataShutter.streamDeckLayoutId)
        encode("shutterSoundId", functionDataShutter.soundId)
        encode("functionFlip", functionFlip)
        encode("flipSceneId", functionDataFlip.sceneId)
        encode("flipWidgetId", functionDataFlip.widgetId)
        encode("flipGimbalPresetId", functionDataFlip.gimbalPresetId)
        encode("flipMotion", functionDataFlip.gimbalMotion)
        encode("flipMacroId", functionDataFlip.macroId)
        encode("flipStreamDeckLayoutId", functionDataFlip.streamDeckLayoutId)
        encode("flipSoundId", functionDataFlip.soundId)
        encode("presets", presets, ListSerializer(SettingsGimbalPreset.serializer()))
    }

    companion object {
        internal const val zoomSpeedDefault: Float = 50f

        fun decode(container: JsonObject): SettingsGimbal {
            val gimbal = SettingsGimbal()
            gimbal.zoomSpeed = container.decode("zoomSpeed", zoomSpeedDefault)
            gimbal.naturalZoom = container.decode("naturalZoom", true)
            gimbal.tracking = container.decode("tracking", true)
            gimbal.functionShutter = container.decode("functionShutter", SettingsControllerFunction.RECORD)
            gimbal.functionDataShutter = SettingsControllerFunctionData(
                sceneId = container.decode<UUID?>("shutterSceneId", null),
                widgetId = container.decode<UUID?>("shutterWidgetId", null),
                gimbalPresetId = container.decode<UUID?>("shutterGimbalPresetId", null),
                gimbalMotion = container.decode("shutterMotion", SettingsGimbalMotion.KAPOW),
                macroId = container.decode<UUID?>("shutterMacroId", null),
                streamDeckLayoutId = container.decode<UUID?>("shutterStreamDeckLayoutId", null),
                soundId = container.decode<UUID?>("shutterSoundId", null),
            )
            gimbal.functionFlip = container.decode("functionFlip", SettingsControllerFunction.SWITCH_SCENE)
            gimbal.functionDataFlip = SettingsControllerFunctionData(
                sceneId = container.decode<UUID?>("flipSceneId", null),
                widgetId = container.decode<UUID?>("flipWidgetId", null),
                gimbalPresetId = container.decode<UUID?>("flipGimbalPresetId", null),
                gimbalMotion = container.decode("flipMotion", SettingsGimbalMotion.KAPOW),
                macroId = container.decode<UUID?>("flipMacroId", null),
                streamDeckLayoutId = container.decode<UUID?>("flipStreamDeckLayoutId", null),
                soundId = container.decode<UUID?>("flipSoundId", null),
            )
            gimbal.presets = container.decode("presets", ListSerializer(SettingsGimbalPreset.serializer()), emptyList())
            return gimbal
        }
    }

    object Serializer : KSerializer<SettingsGimbal> by JsonObjectSerializer(
        "SettingsGimbal",
        { it.encode() },
        { decode(it) },
    )
}
