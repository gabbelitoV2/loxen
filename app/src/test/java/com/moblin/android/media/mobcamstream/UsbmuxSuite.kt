package com.moblin.android.media.mobcamstream

import com.moblin.android.media.haishinkit.util.ByteReader
import com.moblin.android.media.haishinkit.util.ByteWriter
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun makeDevice(deviceId: Int, serial: String, connectionType: String?): Map<String, Any> {
    val properties = mutableMapOf<String, Any>("SerialNumber" to serial)
    connectionType?.let {
        properties["ConnectionType"] = it
    }
    return mapOf("DeviceID" to deviceId, "Properties" to properties)
}

private fun makeReplyHeader(size: UInt): ByteArray {
    val writer = ByteWriter()
    writer.writeUInt32Le(size)
    writer.writeUInt32Le(1u)
    writer.writeUInt32Le(8u)
    writer.writeUInt32Le(1u)
    return writer.data
}

@RunWith(RobolectricTestRunner::class)
class UsbmuxSuite {
    @Test
    fun packRequestHeader() {
        val request = packUsbmuxRequest(tag = 7u, body = createUsbmuxRequest(messageType = "ListDevices"))
        val reader = ByteReader(data = request)
        assertEquals(request.size.toUInt(), reader.readUInt32Le())
        assertEquals(1u, reader.readUInt32Le())
        assertEquals(8u, reader.readUInt32Le())
        assertEquals(7u, reader.readUInt32Le())
    }

    @Test
    fun packRequestBody() {
        val request = packUsbmuxRequest(tag = 1u, body = createUsbmuxRequest(messageType = "ListDevices"))
        val body = unpackUsbmuxReply(payload = request.copyOfRange(16, request.size))
        assertEquals("ListDevices", body["MessageType"] as? String)
        assertEquals(3, body["kLibUSBMuxVersion"] as? Int)
    }

    @Test
    fun connectRequestPortIsBigEndian() {
        val request = createUsbmuxConnectRequest(deviceId = 5, port = 7790.toUShort())
        assertEquals("Connect", request["MessageType"] as? String)
        assertEquals(5, request["DeviceID"] as? Int)
        assertEquals(0x6E1E, request["PortNumber"] as? Int)
    }

    data class ReplySizeCase(
        val testDescription: String,
        val size: UInt,
        val payloadSize: Int?,
    )

    @Test
    fun replyPayloadSize() {
        val cases = listOf(
            ReplySizeCase(testDescription = "header only", size = 16u, payloadSize = 0),
            ReplySizeCase(testDescription = "with payload", size = 116u, payloadSize = 100),
            ReplySizeCase(testDescription = "smaller than header", size = 15u, payloadSize = null),
            ReplySizeCase(
                testDescription = "too big",
                size = (4 * 1024 * 1024 + 1).toUInt(),
                payloadSize = null,
            ),
        )
        for (testCase in cases) {
            val payloadSize = runCatching {
                unpackUsbmuxReplyPayloadSize(header = makeReplyHeader(size = testCase.size))
            }.getOrNull()
            assertEquals(testCase.payloadSize, payloadSize)
        }
    }

    @Test
    fun deviceListKeepsUsbDevices() {
        val reply: Map<String, Any> = mapOf(
            "DeviceList" to listOf(
                makeDevice(deviceId = 1, serial = "usb", connectionType = "USB"),
                makeDevice(deviceId = 2, serial = "network", connectionType = "Network"),
                makeDevice(deviceId = 3, serial = "unknown", connectionType = null),
                mapOf<String, Any>("DeviceID" to 4),
            ),
        )
        assertEquals(
            listOf(
                UsbmuxDevice(deviceId = 1, serial = "usb"),
                UsbmuxDevice(deviceId = 3, serial = "unknown"),
            ),
            parseUsbmuxDeviceList(reply = reply),
        )
    }

    @Test
    fun deviceListMissing() {
        assertTrue(parseUsbmuxDeviceList(reply = emptyMap()).isEmpty())
    }

    data class ReplySuccessCase(
        val testDescription: String,
        val reply: Map<String, Int>,
        val success: Boolean,
    )

    @Test
    fun replySuccess() {
        val cases = listOf(
            ReplySuccessCase(testDescription = "number zero", reply = mapOf("Number" to 0), success = true),
            ReplySuccessCase(testDescription = "connection refused", reply = mapOf("Number" to 3), success = false),
            ReplySuccessCase(testDescription = "no number", reply = emptyMap(), success = false),
        )
        for (testCase in cases) {
            assertEquals(testCase.success, isUsbmuxReplySuccess(reply = testCase.reply))
        }
    }
}
