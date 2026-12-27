package com.moblin.android.media.mobcamstream

import com.moblin.android.media.haishinkit.util.ByteReader
import com.moblin.android.media.haishinkit.util.ByteWriter
import com.moblin.android.platform.codable.PropertyListSerialization
import com.moblin.android.platform.network.NWConnection
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

private const val usbmuxdPath = "/var/run/usbmuxd"
private const val usbmuxHeaderSize = 16
private const val usbmuxMaximumReplySize = 4 * 1024 * 1024
private val usbmuxVersionPlist: UInt = 1u
private val usbmuxTypePlist: UInt = 8u

data class UsbmuxDevice(
    val deviceId: Int,
    val serial: String,
)

sealed class UsbmuxError(message: String) : Exception(message) {
    object encode : UsbmuxError("encode")
    object decode : UsbmuxError("decode")
    class replyTooBig(val size: Long) : UsbmuxError("replyTooBig($size)")
}

fun createUsbmuxRequest(messageType: String): Map<String, Any> {
    return mapOf<String, Any>(
        "ClientVersionString" to "moblin",
        "ProgName" to "moblin",
        "kLibUSBMuxVersion" to 3,
        "MessageType" to messageType,
    )
}

fun createUsbmuxConnectRequest(deviceId: Int, port: UShort): Map<String, Any> {
    val request = createUsbmuxRequest(messageType = "Connect").toMutableMap()
    request["DeviceID"] = deviceId
    val portNumber = ((port.toInt() and 0xFF) shl 8) or ((port.toInt() shr 8) and 0xFF)
    request["PortNumber"] = portNumber
    return request
}

fun packUsbmuxRequest(tag: UInt, body: Map<String, Any>): ByteArray {
    val plist = runCatching {
        PropertyListSerialization.data(fromPropertyList = body)
    }.getOrNull() ?: throw UsbmuxError.encode
    val writer = ByteWriter()
    writer.writeUInt32Le((usbmuxHeaderSize + plist.size).toUInt())
    writer.writeUInt32Le(usbmuxVersionPlist)
    writer.writeUInt32Le(usbmuxTypePlist)
    writer.writeUInt32Le(tag)
    writer.writeBytes(plist)
    return writer.data
}

fun unpackUsbmuxReplyPayloadSize(header: ByteArray): Int {
    val size = ByteReader(header).readUInt32Le().toLong()
    if (size < usbmuxHeaderSize.toLong()) {
        throw UsbmuxError.decode
    }
    if (size > usbmuxMaximumReplySize.toLong()) {
        throw UsbmuxError.replyTooBig(size)
    }
    return (size - usbmuxHeaderSize.toLong()).toInt()
}

@Suppress("UNCHECKED_CAST")
fun unpackUsbmuxReply(payload: ByteArray): Map<String, Any> {
    val reply = runCatching {
        PropertyListSerialization.propertyList(from = payload)
    }.getOrNull()
    return (reply as? Map<String, Any>) ?: throw UsbmuxError.decode
}

fun parseUsbmuxDeviceList(reply: Map<String, Any>): List<UsbmuxDevice> {
    val devices = reply["DeviceList"] as? List<*> ?: return emptyList()
    return devices.mapNotNull { item ->
        val device = item as? Map<*, *> ?: return@mapNotNull null
        val deviceId = device["DeviceID"] as? Int ?: return@mapNotNull null
        val properties = device["Properties"] as? Map<*, *> ?: return@mapNotNull null
        val serial = properties["SerialNumber"] as? String ?: return@mapNotNull null
        val connectionType = properties["ConnectionType"] as? String
        if (connectionType != null && connectionType != "USB") {
            return@mapNotNull null
        }
        UsbmuxDevice(deviceId = deviceId, serial = serial)
    }
}

fun isUsbmuxReplySuccess(reply: Map<String, Any>): Boolean {
    return (reply["Number"] as? Int) == 0
}

open class UsbmuxClient(private val queue: CoroutineDispatcher) {
    private val connection: NWConnection = TODO("no Android counterpart for NWEndpoint.unix")
    private var nextTag: UInt = 0u
    private var onFailed: (() -> Unit)? = null

    open fun start(onReady: () -> Unit, onFailed: () -> Unit) {
        this.onFailed = onFailed
        connection.stateUpdateHandler = { state ->
            when (state) {
                NWConnection.State.ready -> onReady()
                is NWConnection.State.waiting, is NWConnection.State.failed -> failed()
                else -> {}
            }
        }
        connection.start(queue = queue)
    }

    open fun cancel() {
        onFailed = null
        connection.stateUpdateHandler = null
        connection.cancel()
    }

    open fun request(body: Map<String, Any>, onReply: (Map<String, Any>) -> Unit) {
        nextTag += 1u
        val request = runCatching {
            packUsbmuxRequest(tag = nextTag, body = body)
        }.getOrNull()
        if (request == null) {
            failed()
            return
        }
        connection.send(content = request, completion = NWConnection.SendCompletion.idempotent)
        receive(size = usbmuxHeaderSize) outer@{ header ->
            val payloadSize = runCatching {
                unpackUsbmuxReplyPayloadSize(header = header)
            }.getOrNull()
            if (payloadSize == null) {
                failed()
                return@outer
            }
            receive(size = payloadSize) inner@{ payload ->
                val reply = runCatching {
                    unpackUsbmuxReply(payload = payload)
                }.getOrNull()
                if (reply == null) {
                    failed()
                    return@inner
                }
                onReply(reply)
            }
        }
    }

    open fun takeConnection(): NWConnection {
        onFailed = null
        connection.stateUpdateHandler = null
        return connection
    }

    private fun receive(size: Int, onComplete: (ByteArray) -> Unit) {
        connection.receive(minimumIncompleteLength = size, maximumLength = size) { data, _, _, _ ->
            if (data == null || data.size != size) {
                failed()
                return@receive
            }
            onComplete(data)
        }
    }

    private fun failed() {
        val onFailed = this.onFailed
        cancel()
        onFailed?.invoke()
    }
}

fun listUsbmuxDevices(onCompleted: (List<UsbmuxDevice>) -> Unit) {
    val queue: CoroutineDispatcher = Dispatchers.Main
    val client = UsbmuxClient(queue = queue)
    client.start(onReady = {
        client.request(createUsbmuxRequest(messageType = "ListDevices")) { reply ->
            client.cancel()
            onCompleted(parseUsbmuxDeviceList(reply = reply))
        }
    }, onFailed = {
        onCompleted(emptyList())
    })
}
