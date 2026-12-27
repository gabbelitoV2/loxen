package com.moblin.android.media.mobcamstream

import com.moblin.android.media.haishinkit.util.ByteReader
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun packVideoFrame(presentationTimeStamp: ULong, isSync: Boolean, units: ByteArray): ByteArray {
    return packMobcamStreamVideoFrame(presentationTimeStamp, isSync, units)
}

private fun packAudioFrame(presentationTimeStamp: ULong, unit: ByteArray): ByteArray {
    return packMobcamStreamAudioFrame(presentationTimeStamp, unit)
}

private fun readAll(reader: MobcamStreamMessageReader): List<Pair<MobcamStreamMessageType, ByteArray>> {
    val messages = mutableListOf<Pair<MobcamStreamMessageType, ByteArray>>()
    while (true) {
        val message = reader.read() ?: break
        messages.add(message)
    }
    return messages
}

@RunWith(RobolectricTestRunner::class)
class MobcamStreamSuite {
    @Test
    fun hostHelloRoundTrip() {
        val reader = MobcamStreamMessageReader()
        reader.append(packMobcamStreamHostHello())
        val messages = readAll(reader)
        assertEquals(1, messages.size)
        assertEquals(MobcamStreamMessageType.hostHello, messages[0].first)
        unpackMobcamStreamHostHello(messages[0].second)
    }

    @Test
    fun hostHelloBadVersion() {
        val message = packMobcamStreamHostHello()
        message[message.size - 1] = (mobcamStreamProtocolVersion.toInt() + 1).toByte()
        val reader = MobcamStreamMessageReader()
        reader.append(message)
        val messages = readAll(reader)
        assertFailsWith<MobcamStreamProtocolError> {
            unpackMobcamStreamHostHello(messages[0].second)
        }
    }

    @Test
    fun deviceHello() {
        val reader = MobcamStreamMessageReader()
        reader.append(packMobcamStreamDeviceHello(MobcamStreamDeviceInfo("Erik", "1.2.3")))
        val messages = readAll(reader)
        assertEquals(1, messages.size)
        assertEquals(MobcamStreamMessageType.deviceHello, messages[0].first)
        val payload = ByteReader(messages[0].second)
        assertEquals(mobcamStreamProtocolVersion.toInt(), payload.readUInt8().toInt())
        val length = payload.readUInt32().toInt()
        val info = Json.decodeFromString<MobcamStreamDeviceInfo>(payload.readBytes(length).decodeToString())
        assertEquals("Erik", info.name)
        assertEquals("1.2.3", info.version)
    }

    @Test
    fun videoConfigAndFrame() {
        val reader = MobcamStreamMessageReader()
        reader.append(
            packMobcamStreamVideoConfig(MobcamStreamVideoCodec.hevc,
                                        1920.toUShort(),
                                        1080.toUShort(),
                                        byteArrayOf(1, 2, 3))
        )
        reader.append(packVideoFrame(0x0102_0304_0506_0708uL, true, byteArrayOf(9, 8, 7)))
        val messages = readAll(reader)
        assertEquals(2, messages.size)
        assertEquals(MobcamStreamMessageType.videoConfig, messages[0].first)
        val config = ByteReader(messages[0].second)
        assertEquals(MobcamStreamVideoCodec.hevc.rawValue.toInt(), config.readUInt8().toInt())
        assertEquals(1920, config.readUInt16().toInt())
        assertEquals(1080, config.readUInt16().toInt())
        assertEquals(3, config.readUInt32().toInt())
        assertContentEquals(byteArrayOf(1, 2, 3), config.readBytes(3))
        assertEquals(MobcamStreamMessageType.videoFrame, messages[1].first)
        val frame = ByteReader(messages[1].second)
        assertEquals(0x0102_0304_0506_0708uL.toLong(), frame.readUInt64().toLong())
        assertEquals(1, frame.readUInt8().toInt())
        assertContentEquals(byteArrayOf(9, 8, 7), frame.readBytes(3))
    }

    @Test
    fun audioConfigAndFrame() {
        val reader = MobcamStreamMessageReader()
        reader.append(
            packMobcamStreamAudioConfig(MobcamStreamAudioCodec.aac,
                                        48000u,
                                        2u,
                                        byteArrayOf(0x11, 0x90.toByte()))
        )
        reader.append(packAudioFrame(42uL, byteArrayOf(1, 2)))
        val messages = readAll(reader)
        assertEquals(2, messages.size)
        val config = ByteReader(messages[0].second)
        assertEquals(MobcamStreamAudioCodec.aac.rawValue.toInt(), config.readUInt8().toInt())
        assertEquals(48000, config.readUInt32().toInt())
        assertEquals(2, config.readUInt8().toInt())
        assertEquals(2, config.readUInt32().toInt())
        assertContentEquals(byteArrayOf(0x11, 0x90.toByte()), config.readBytes(2))
        val frame = ByteReader(messages[1].second)
        assertEquals(42L, frame.readUInt64().toLong())
        assertContentEquals(byteArrayOf(1, 2), frame.readBytes(2))
    }

    @Test
    fun opusAudioConfig() {
        val reader = MobcamStreamMessageReader()
        reader.append(
            packMobcamStreamAudioConfig(
                MobcamStreamAudioCodec.opus,
                48000u,
                2u,
                packMobcamStreamOpusHead(48000u, 2u)
            )
        )
        val messages = readAll(reader)
        assertEquals(1, messages.size)
        val config = ByteReader(messages[0].second)
        assertEquals(MobcamStreamAudioCodec.opus.rawValue.toInt(), config.readUInt8().toInt())
        assertEquals(48000, config.readUInt32().toInt())
        assertEquals(2, config.readUInt8().toInt())
        assertEquals(19, config.readUInt32().toInt())
        assertContentEquals(
            byteArrayOf(
                0x4F, 0x70, 0x75, 0x73, 0x48, 0x65, 0x61, 0x64,
                1,
                2,
                0, 0,
                0x80.toByte(), 0xBB.toByte(), 0x00, 0x00,
                0, 0,
                0,
            ),
            config.readBytes(19)
        )
    }

    @Test
    fun splitOverManyReceives() {
        val message = packVideoFrame(1uL, false, byteArrayOf(1, 2, 3))
        val reader = MobcamStreamMessageReader()
        for (byte in message.dropLast(1)) {
            reader.append(byteArrayOf(byte))
            assertNull(reader.read())
        }
        reader.append(byteArrayOf(message[message.size - 1]))
        val messages = readAll(reader)
        assertEquals(1, messages.size)
        assertEquals(MobcamStreamMessageType.videoFrame, messages[0].first)
    }

    @Test
    fun manyMessagesInOneReceive() {
        var data = ByteArray(0)
        for (index in 0 until 10) {
            data += packAudioFrame(index.toULong(), byteArrayOf(index.toByte()))
        }
        val reader = MobcamStreamMessageReader()
        reader.append(data)
        val messages = readAll(reader)
        assertEquals(10, messages.size)
        for ((index, message) in messages.withIndex()) {
            val frame = ByteReader(message.second)
            assertEquals(index.toLong(), frame.readUInt64().toLong())
            assertEquals(index, frame.readUInt8().toInt())
        }
    }

    @Test
    fun unknownMessageTypeIsSkipped() {
        val reader = MobcamStreamMessageReader()
        reader.append(byteArrayOf(0x7F, 0, 0, 0, 2, 1, 2))
        reader.append(packAudioFrame(42uL, byteArrayOf(1, 2)))
        val messages = readAll(reader)
        assertEquals(1, messages.size)
        assertEquals(MobcamStreamMessageType.audioFrame, messages[0].first)
    }

    class VideoConfigCase(val testDescription: String, val codec: MobcamStreamVideoCodec)

    @Test
    fun unpackVideoConfig() {
        val cases = listOf(
            VideoConfigCase("h264", MobcamStreamVideoCodec.h264),
            VideoConfigCase("hevc", MobcamStreamVideoCodec.hevc),
        )
        for (testCase in cases) {
            val message = packMobcamStreamVideoConfig(testCase.codec,
                                                      1280.toUShort(),
                                                      720.toUShort(),
                                                      byteArrayOf(1, 2, 3))
            val config = unpackMobcamStreamVideoConfig(message.drop(5).toByteArray())
            assertEquals(testCase.codec, config.codec)
            assertEquals(1280, config.width.toInt())
            assertEquals(720, config.height.toInt())
            assertContentEquals(byteArrayOf(1, 2, 3), config.configurationRecord)
        }
    }

    class VideoFrameCase(val testDescription: String, val isSync: Boolean)

    @Test
    fun unpackVideoFrame() {
        val cases = listOf(
            VideoFrameCase("sync", true),
            VideoFrameCase("not sync", false),
        )
        for (testCase in cases) {
            val message = packVideoFrame(0x0102_0304_0506_0708uL, testCase.isSync, byteArrayOf(9, 8, 7))
            val frame = unpackMobcamStreamVideoFrame(message.drop(5).toByteArray())
            assertEquals(0x0102_0304_0506_0708uL.toLong(), frame.presentationTimeStamp.toLong())
            assertEquals(testCase.isSync, frame.isSync)
            assertContentEquals(byteArrayOf(9, 8, 7), frame.units)
        }
    }

    class AudioConfigCase(val testDescription: String, val codec: MobcamStreamAudioCodec, val configurationRecord: ByteArray)

    @Test
    fun unpackAudioConfig() {
        val cases = listOf(
            AudioConfigCase("aac", MobcamStreamAudioCodec.aac, byteArrayOf(0x11, 0x90.toByte())),
            AudioConfigCase("opus", MobcamStreamAudioCodec.opus, packMobcamStreamOpusHead(48000u, 2u)),
        )
        for (testCase in cases) {
            val message = packMobcamStreamAudioConfig(testCase.codec,
                                                      48000u,
                                                      2u,
                                                      testCase.configurationRecord)
            val config = unpackMobcamStreamAudioConfig(message.drop(5).toByteArray())
            assertEquals(testCase.codec, config.codec)
            assertEquals(48000, config.sampleRate.toInt())
            assertEquals(2, config.channels.toInt())
            assertContentEquals(testCase.configurationRecord, config.configurationRecord)
        }
    }

    @Test
    fun unpackAudioFrame() {
        val message = packAudioFrame(42uL, byteArrayOf(1, 2))
        val frame = unpackMobcamStreamAudioFrame(message.drop(5).toByteArray())
        assertEquals(42L, frame.presentationTimeStamp.toLong())
        assertContentEquals(byteArrayOf(1, 2), frame.unit)
    }

    @Test
    fun unpackDeviceHello() {
        val message = packMobcamStreamDeviceHello(MobcamStreamDeviceInfo("Erik", "1.2.3"))
        val info = unpackMobcamStreamDeviceHello(message.drop(5).toByteArray())
        assertEquals("Erik", info.name)
        assertEquals("1.2.3", info.version)
    }

    @Test
    fun unpackDeviceHelloBadVersion() {
        val message = packMobcamStreamDeviceHello(MobcamStreamDeviceInfo("Erik", "1.2.3"))
        message[5] = (mobcamStreamProtocolVersion.toInt() + 1).toByte()
        assertFailsWith<MobcamStreamProtocolError> {
            unpackMobcamStreamDeviceHello(message.drop(5).toByteArray())
        }
    }

    class TruncatedCase(val testDescription: String, val payload: ByteArray)

    @Test
    fun unpackVideoConfigTruncated() {
        val cases = listOf(
            TruncatedCase("empty", ByteArray(0)),
            TruncatedCase("no record length", byteArrayOf(0, 0x05, 0x00, 0x02, 0xD0.toByte())),
            TruncatedCase("record shorter than length",
                          byteArrayOf(0, 0x05, 0x00, 0x02, 0xD0.toByte(), 0, 0, 0, 4, 1, 2)),
        )
        for (testCase in cases) {
            assertFailsWith<Exception> {
                unpackMobcamStreamVideoConfig(testCase.payload)
            }
        }
    }

    @Test
    fun unpackVideoFrameTruncated() {
        val cases = listOf(
            TruncatedCase("empty", ByteArray(0)),
            TruncatedCase("no flags", byteArrayOf(0, 0, 0, 0, 0, 0, 0, 1)),
        )
        for (testCase in cases) {
            assertFailsWith<Exception> {
                unpackMobcamStreamVideoFrame(testCase.payload)
            }
        }
    }

    @Test
    fun unpackAudioConfigTruncated() {
        val cases = listOf(
            TruncatedCase("empty", ByteArray(0)),
            TruncatedCase("record shorter than length",
                          byteArrayOf(0, 0, 0, 0xBB.toByte(), 0x80.toByte(), 2, 0, 0, 0, 2, 0x11)),
        )
        for (testCase in cases) {
            assertFailsWith<Exception> {
                unpackMobcamStreamAudioConfig(testCase.payload)
            }
        }
    }

    @Test
    fun unpackAudioFrameTruncated() {
        assertFailsWith<Exception> {
            unpackMobcamStreamAudioFrame(byteArrayOf(0, 0, 0, 1))
        }
    }

    @Test
    fun unpackVideoConfigUnknownCodec() {
        assertFailsWith<MobcamStreamProtocolError> {
            unpackMobcamStreamVideoConfig(byteArrayOf(7, 0x05, 0x00, 0x02, 0xD0.toByte(), 0, 0, 0, 0))
        }
    }

    @Test
    fun unpackAudioConfigUnknownCodec() {
        assertFailsWith<MobcamStreamProtocolError> {
            unpackMobcamStreamAudioConfig(byteArrayOf(7, 0, 0, 0xBB.toByte(), 0x80.toByte(), 2, 0, 0, 0, 0))
        }
    }

    @Test
    fun messageTooBig() {
        val reader = MobcamStreamMessageReader()
        reader.append(byteArrayOf(MobcamStreamMessageType.videoFrame.rawValue.toByte(), 0x06, 0x40, 0x00, 0x01))
        assertFailsWith<MobcamStreamProtocolError> {
            reader.read()
        }
    }
}
