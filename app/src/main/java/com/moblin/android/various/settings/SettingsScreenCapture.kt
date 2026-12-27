package com.moblin.android.various.settings

import com.moblin.android.common.various.screenCaptureCamera
import com.moblin.android.localized
import com.moblin.android.media.haishinkit.media.MacScreenCaptureTarget
import com.moblin.android.media.haishinkit.media.MacScreenCaptureTargetKind
import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.UUIDSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.swiftui.Published
import com.moblin.android.platform.swiftui.PublishedList
import com.moblin.android.various.utils.Identifiable
import com.moblin.android.various.utils.Named
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonObject

@Serializable(with = SettingsScreenCaptureType.Serializer::class)
enum class SettingsScreenCaptureType(val rawValue: String) {
    display("Display"),
    application("Application"),
    window("Window");

    override fun toString(): String {
        return when (this) {
            display -> localized("Display")
            application -> localized("Application")
            window -> localized("Window")
        }
    }

    companion object {
        fun fromRawValue(rawValue: String): SettingsScreenCaptureType? =
            entries.firstOrNull { it.rawValue == rawValue }
    }

    object Serializer : KSerializer<SettingsScreenCaptureType> {
        override val descriptor: SerialDescriptor =
            PrimitiveSerialDescriptor("SettingsScreenCaptureType", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: SettingsScreenCaptureType) {
            encoder.encodeString(value.rawValue)
        }

        override fun deserialize(decoder: Decoder): SettingsScreenCaptureType {
            return SettingsScreenCaptureType.fromRawValue(decoder.decodeString()) ?: SettingsScreenCaptureType.display
        }
    }
}

@Serializable(with = SettingsScreenCapture.Serializer::class)
class SettingsScreenCapture : Identifiable<UUID>, Named {
    override var id: UUID = UUID.randomUUID()
    override var name: String by Published(baseName)
    var type: SettingsScreenCaptureType by Published(SettingsScreenCaptureType.display)
    var displayUuid: String by Published("")
    var bundleIdentifier: String by Published("")
    var applicationName: String by Published("")
    var windowId: UInt by Published(0u)
    var windowTitle: String by Published("")
    var showCursor: Boolean by Published(true)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id, UUIDSerializer)
        encode("name", name)
        encode("type", type, SettingsScreenCaptureType.Serializer)
        encode("displayUuid", displayUuid)
        encode("bundleIdentifier", bundleIdentifier)
        encode("applicationName", applicationName)
        encode("windowId", windowId)
        encode("windowTitle", windowTitle)
        encode("showCursor", showCursor)
    }

    fun camera(): String {
        return screenCaptureCamera(name)
    }

    @JvmName("updateType") fun setType(type: SettingsScreenCaptureType) {
        this.type = type
        displayUuid = ""
        bundleIdentifier = ""
        applicationName = ""
        windowId = 0u
        windowTitle = ""
    }

    fun toTarget(): MacScreenCaptureTarget? {
        val kind: MacScreenCaptureTargetKind = when (type) {
            SettingsScreenCaptureType.display -> {
                if (displayUuid.isEmpty()) {
                    return null
                }
                MacScreenCaptureTargetKind.Display(displayUuid)
            }
            SettingsScreenCaptureType.application -> {
                if (bundleIdentifier.isEmpty()) {
                    return null
                }
                MacScreenCaptureTargetKind.Application(bundleIdentifier)
            }
            SettingsScreenCaptureType.window -> {
                if (windowId == 0u) {
                    return null
                }
                MacScreenCaptureTargetKind.Window(bundleIdentifier, windowId.toInt())
            }
        }
        return MacScreenCaptureTarget(id = id, name = camera(), kind = kind, showCursor = showCursor)
    }

    companion object {
        val baseName: String = localized("My screen capture")

        fun decode(container: JsonObject): SettingsScreenCapture {
            val x = SettingsScreenCapture()
            x.id = container.decode("id", UUIDSerializer, UUID.randomUUID())
            x.name = container.decode("name", baseName)
            x.type = container.decode("type", SettingsScreenCaptureType.Serializer, SettingsScreenCaptureType.display)
            x.displayUuid = container.decode("displayUuid", "")
            x.bundleIdentifier = container.decode("bundleIdentifier", "")
            x.applicationName = container.decode("applicationName", "")
            x.windowId = container.decode("windowId", 0u)
            x.windowTitle = container.decode("windowTitle", "")
            x.showCursor = container.decode("showCursor", true)
            return x
        }
    }

    object Serializer : KSerializer<SettingsScreenCapture> by JsonObjectSerializer(
        "SettingsScreenCapture",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsScreenCaptures.Serializer::class)
class SettingsScreenCaptures {
    var captures: MutableList<SettingsScreenCapture> by PublishedList()

    fun encode(): JsonObject = encodeContainer {
        encode("captures", captures, ListSerializer(SettingsScreenCapture.Serializer))
    }

    companion object {
        fun decode(container: JsonObject): SettingsScreenCaptures {
            val x = SettingsScreenCaptures()
            x.captures = container.decode(
                "captures",
                ListSerializer(SettingsScreenCapture.Serializer),
                emptyList(),
            ).toMutableList()
            return x
        }
    }

    object Serializer : KSerializer<SettingsScreenCaptures> by JsonObjectSerializer(
        "SettingsScreenCaptures",
        { it.encode() },
        { decode(it) },
    )
}
