package com.moblin.android.media.mobcamstream

import com.moblin.android.media.haishinkit.util.ByteReader
import com.moblin.android.media.haishinkit.util.ByteWriter
import com.moblin.android.platform.codable.codableJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val mobcamStreamProtocolVersion: UByte = 1u
private const val mobcamStreamMaximumMessageSize = 100 * 1024 * 1024

enum class MobcamStreamMessageType(val rawValue: UByte) {
    hostHello(0x01u),
    deviceHello(0x02u),
    videoConfig(0x03u),
    videoFrame(0x04u),
    audioConfig(0x05u),
    audioFrame(0x06u);

    companion object {
        fun fromRawValue(rawValue: UByte): MobcamStreamMessageType? =
            entries.firstOrNull { it.rawValue == rawValue }
    }
}

enum class MobcamStreamVideoCodec(val rawValue: UByte) {
    h264(0u),
    hevc(1u);

    companion object {
        fun fromRawValue(rawValue: UByte): MobcamStreamVideoCodec? =
            entries.firstOrNull { it.rawValue == rawValue }
    }
}

enum class MobcamStreamAudioCodec(val rawValue: UByte) {
    aac(0u),
    opus(1u);

    companion object {
        fun fromRawValue(rawValue: UByte): MobcamStreamAudioCodec? =
            entries.firstOrNull { it.rawValue == rawValue }
    }
}

sealed class MobcamStreamProtocolError(message: String) : Exception(message) {
    class UnsupportedVersion(val version: UByte) :
        MobcamStreamProtocolError("Unsupported version: $version")

    class UnknownVideoCodec(val codec: UByte) :
        MobcamStreamProtocolError("Unknown video codec: $codec")

    class UnknownAudioCodec(val codec: UByte) :
        MobcamStreamProtocolError("Unknown audio codec: $codec")

    class MessageTooBig(val length: Int) :
        MobcamStreamProtocolError("Message too big: $length")
}

@Serializable
data class MobcamStreamDeviceInfo(
    val name: String,
    val version: String,
)

private fun packMobcamStreamMessage(
    type: MobcamStreamMessageType,
    payloadLength: Int,
): ByteWriter {
    val writer = ByteWriter(ByteArray(5 + payloadLength))
    writer.writeUInt8(type.rawValue)
    writer.writeUInt32(payloadLength.toUInt())
    return writer
}

fun packMobcamStreamHostHello(): ByteArray {
    val writer = packMobcamStreamMessage(MobcamStreamMessageType.hostHello, 1)
    writer.writeUInt8(mobcamStreamProtocolVersion)
    return writer.data
}

fun unpackMobcamStreamHostHello(payload: ByteArray) {
    val reader = ByteReader(payload)
    val version = reader.readUInt8()
    if (version != mobcamStreamProtocolVersion) {
        throw MobcamStreamProtocolError.UnsupportedVersion(version)
    }
}

fun packMobcamStreamDeviceHello(info: MobcamStreamDeviceInfo): ByteArray {
    val encoded = runCatching { Json.encodeToString(info) }
        .getOrNull()
        ?.encodeToByteArray()
        ?: ByteArray(0)
    val writer = packMobcamStreamMessage(MobcamStreamMessageType.deviceHello, 5 + encoded.size)
    writer.writeUInt8(mobcamStreamProtocolVersion)
    writer.writeUInt32(encoded.size.toUInt())
    writer.writeBytes(encoded)
    return writer.data
}

fun unpackMobcamStreamDeviceHello(payload: ByteArray): MobcamStreamDeviceInfo {
    val reader = ByteReader(payload)
    val version = reader.readUInt8()
    if (version != mobcamStreamProtocolVersion) {
        throw MobcamStreamProtocolError.UnsupportedVersion(version)
    }
    val length = reader.readUInt32().toInt()
    return codableJson.decodeFromString(
        MobcamStreamDeviceInfo.serializer(),
        reader.readBytes(length).decodeToString(),
    )
}

data class MobcamStreamVideoConfig(
    val codec: MobcamStreamVideoCodec,
    val width: UShort,
    val height: UShort,
    val configurationRecord: ByteArray,
)

fun unpackMobcamStreamVideoConfig(payload: ByteArray): MobcamStreamVideoConfig {
    val reader = ByteReader(payload)
    val codecValue = reader.readUInt8()
    val codec = MobcamStreamVideoCodec.fromRawValue(codecValue)
        ?: throw MobcamStreamProtocolError.UnknownVideoCodec(codecValue)
    val width = reader.readUInt16()
    val height = reader.readUInt16()
    val length = reader.readUInt32().toInt()
    return MobcamStreamVideoConfig(
        codec = codec,
        width = width,
        height = height,
        configurationRecord = reader.readBytes(length),
    )
}

data class MobcamStreamVideoFrame(
    val presentationTimeStamp: ULong,
    val isSync: Boolean,
    val units: ByteArray,
)

fun unpackMobcamStreamVideoFrame(payload: ByteArray): MobcamStreamVideoFrame {
    val reader = ByteReader(payload)
    val presentationTimeStamp = reader.readUInt64()
    val flags = reader.readUInt8()
    return MobcamStreamVideoFrame(
        presentationTimeStamp = presentationTimeStamp,
        isSync = (flags.toInt() and 1) == 1,
        units = reader.readBytes(reader.bytesAvailable),
    )
}

data class MobcamStreamAudioConfig(
    val codec: MobcamStreamAudioCodec,
    val sampleRate: UInt,
    val channels: UByte,
    val configurationRecord: ByteArray,
)

fun unpackMobcamStreamAudioConfig(payload: ByteArray): MobcamStreamAudioConfig {
    val reader = ByteReader(payload)
    val codecValue = reader.readUInt8()
    val codec = MobcamStreamAudioCodec.fromRawValue(codecValue)
        ?: throw MobcamStreamProtocolError.UnknownAudioCodec(codecValue)
    val sampleRate = reader.readUInt32()
    val channels = reader.readUInt8()
    val length = reader.readUInt32().toInt()
    return MobcamStreamAudioConfig(
        codec = codec,
        sampleRate = sampleRate,
        channels = channels,
        configurationRecord = reader.readBytes(length),
    )
}

data class MobcamStreamAudioFrame(
    val presentationTimeStamp: ULong,
    val unit: ByteArray,
)

fun unpackMobcamStreamAudioFrame(payload: ByteArray): MobcamStreamAudioFrame {
    val reader = ByteReader(payload)
    val presentationTimeStamp = reader.readUInt64()
    return MobcamStreamAudioFrame(
        presentationTimeStamp = presentationTimeStamp,
        unit = reader.readBytes(reader.bytesAvailable),
    )
}

fun packMobcamStreamVideoConfig(
    codec: MobcamStreamVideoCodec,
    width: UShort,
    height: UShort,
    configurationRecord: ByteArray,
): ByteArray {
    val writer = packMobcamStreamMessage(
        MobcamStreamMessageType.videoConfig,
        9 + configurationRecord.size,
    )
    writer.writeUInt8(codec.rawValue)
    writer.writeUInt16(width)
    writer.writeUInt16(height)
    writer.writeUInt32(configurationRecord.size.toUInt())
    writer.writeBytes(configurationRecord)
    return writer.data
}

fun packMobcamStreamVideoFrame(
    presentationTimeStamp: ULong,
    isSync: Boolean,
    units: ByteArray,
): ByteArray {
    val writer = packMobcamStreamMessage(MobcamStreamMessageType.videoFrame, 9 + units.size)
    writer.writeUInt64(presentationTimeStamp)
    writer.writeUInt8(if (isSync) 1u else 0u)
    writer.writeBytes(units)
    return writer.data
}

fun packMobcamStreamAudioConfig(
    codec: MobcamStreamAudioCodec,
    sampleRate: UInt,
    channels: UByte,
    configurationRecord: ByteArray,
): ByteArray {
    val writer = packMobcamStreamMessage(
        MobcamStreamMessageType.audioConfig,
        10 + configurationRecord.size,
    )
    writer.writeUInt8(codec.rawValue)
    writer.writeUInt32(sampleRate)
    writer.writeUInt8(channels)
    writer.writeUInt32(configurationRecord.size.toUInt())
    writer.writeBytes(configurationRecord)
    return writer.data
}

fun packMobcamStreamOpusHead(sampleRate: UInt, channels: UByte): ByteArray {
    val writer = ByteWriter(ByteArray(19))
    writer.writeUTF8Bytes("OpusHead")
    writer.writeUInt8(1u)
    writer.writeUInt8(channels)
    writer.writeUInt16Le(0u)
    writer.writeUInt32Le(sampleRate)
    writer.writeUInt16Le(0u)
    writer.writeUInt8(0u)
    return writer.data
}

fun packMobcamStreamAudioFrame(presentationTimeStamp: ULong, unit: ByteArray): ByteArray {
    val writer = packMobcamStreamMessage(MobcamStreamMessageType.audioFrame, 8 + unit.size)
    writer.writeUInt64(presentationTimeStamp)
    writer.writeBytes(unit)
    return writer.data
}

class MobcamStreamMessageReader {
    private var buffer = ByteArray(0)

    fun append(data: ByteArray) {
        buffer += data
    }

    fun read(): Pair<MobcamStreamMessageType, ByteArray>? {
        while (buffer.size >= 5) {
            val reader = ByteReader(buffer)
            val rawType = reader.readUInt8()
            val lengthValue = reader.readUInt32()
            if (lengthValue > mobcamStreamMaximumMessageSize.toUInt()) {
                throw MobcamStreamProtocolError.MessageTooBig(lengthValue.toInt())
            }
            val length = lengthValue.toInt()
            if (reader.bytesAvailable < length) {
                return null
            }
            val payload = reader.readBytes(length)
            buffer = buffer.copyOfRange(reader.position, buffer.size)
            val type = MobcamStreamMessageType.fromRawValue(rawType)
            if (type != null) {
                return type to payload
            }
        }
        return null
    }
}
