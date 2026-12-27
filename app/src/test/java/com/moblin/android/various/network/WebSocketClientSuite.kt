package com.moblin.android.various.network

import com.moblin.android.AppDelegate
import com.moblin.android.MessageQueue
import com.moblin.android.platform.core.ContinuousClock
import com.moblin.android.platform.network.NWProtocolWebSocket
import com.moblin.android.runMainTest
import kotlinx.coroutines.delay
import org.junit.Test
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.util.Base64
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private sealed class ClientEvent {
    data object Connected : ClientEvent()
    data object Disconnected : ClientEvent()
    data class Message(val value: String) : ClientEvent()
}

private sealed class ServerEvent {
    data class Text(val value: String) : ServerEvent()
    data class Close(val code: NWProtocolWebSocket.CloseCode) : ServerEvent()
    data object Disconnected : ServerEvent()
}

private class Delegate : WebSocketClientDelegate {
    val events = MessageQueue<ClientEvent>()
    var disconnections = 0
        private set
    var messages: MutableList<String> = mutableListOf()
        private set

    override fun webSocketClientConnected(webSocket: WebSocketClient) {
        events.put(ClientEvent.Connected)
    }

    override fun webSocketClientDisconnected(webSocket: WebSocketClient) {
        disconnections += 1
        events.put(ClientEvent.Disconnected)
    }

    override fun webSocketClientReceiveMessage(webSocket: WebSocketClient, string: String) {
        messages.add(string)
        events.put(ClientEvent.Message(string))
    }
}

private const val textOpcode = 0x1
private const val closeOpcode = 0x8
private const val pingOpcode = 0x9
private const val pongOpcode = 0xA

private class ServerConnection(val socket: Socket) {
    private val input = DataInputStream(socket.getInputStream())
    private val output = socket.getOutputStream()

    @Volatile
    var isClosing = false

    fun handshake() {
        var key = ""
        while (true) {
            val line = readLine()
            if (line.isEmpty()) {
                break
            }
            if (line.startsWith("Sec-WebSocket-Key:", ignoreCase = true)) {
                key = line.substringAfter(':').trim()
            }
        }
        val accept = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1")
                .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray()),
        )
        output.write(
            (
                "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
                    "Sec-WebSocket-Accept: $accept\r\n\r\n"
                ).toByteArray(),
        )
        output.flush()
    }

    private fun readLine(): String {
        val line = StringBuilder()
        while (true) {
            val byte = input.readByte().toInt()
            if (byte == '\n'.code) {
                return line.toString().trimEnd('\r')
            }
            line.append(byte.toChar())
        }
    }

    fun read(): Pair<Int, ByteArray> {
        val opcode = input.readUnsignedByte() and 0x0F
        val second = input.readUnsignedByte()
        var length = second and 0x7F
        if (length == 126) {
            length = input.readUnsignedShort()
        } else if (length == 127) {
            length = input.readLong().toInt()
        }
        val mask = ByteArray(if (second and 0x80 != 0) 4 else 0)
        input.readFully(mask)
        val payload = ByteArray(length)
        input.readFully(payload)
        if (mask.isNotEmpty()) {
            for (index in payload.indices) {
                payload[index] = (payload[index].toInt() xor mask[index % 4].toInt()).toByte()
            }
        }
        return opcode to payload
    }

    @Synchronized
    fun write(opcode: Int, payload: ByteArray) {
        runCatching {
            output.write(byteArrayOf((0x80 or opcode).toByte(), payload.size.toByte()) + payload)
            output.flush()
        }
    }

    fun close() {
        runCatching { socket.close() }
    }
}

private class WebSocketServerMock(port: Int? = null) {
    private val listener = ServerSocket()
    private val connections = MessageQueue<ServerConnection>()
    val events = MessageQueue<ServerEvent>()

    @Volatile
    var connectionCount = 0
        private set
    private var connection: ServerConnection? = null

    init {
        listener.reuseAddress = true
        listener.bind(InetSocketAddress("127.0.0.1", port ?: 0))
        thread(isDaemon = true) {
            while (true) {
                val socket = runCatching { listener.accept() }.getOrNull() ?: break
                thread(isDaemon = true) { serve(ServerConnection(socket)) }
            }
        }
    }

    fun url(): String {
        return "ws://127.0.0.1:${listener.localPort}"
    }

    suspend fun expectEvent(expected: ServerEvent) {
        val event = events.get()
        assertEquals(expected, event)
    }

    suspend fun acceptConnection() {
        connection = connections.get()
    }

    fun disconnect() {
        connection?.close()
        connection = null
    }

    fun send(text: String) {
        connection?.write(textOpcode, text.toByteArray())
    }

    fun close(code: NWProtocolWebSocket.CloseCode) {
        val connection = connection ?: return
        connection.isClosing = true
        connection.write(closeOpcode, byteArrayOf((code.rawValue shr 8).toByte(), code.rawValue.toByte()))
    }

    private fun serve(connection: ServerConnection) {
        runCatching {
            connection.handshake()
            connectionCount += 1
            connections.put(connection)
            while (true) {
                val (opcode, payload) = connection.read()
                when (opcode) {
                    textOpcode -> events.put(ServerEvent.Text(payload.decodeToString()))
                    pingOpcode -> connection.write(pongOpcode, payload)
                    closeOpcode -> {
                        val value = ((payload[0].toInt() and 0xFF) shl 8) or (payload[1].toInt() and 0xFF)
                        events.put(ServerEvent.Close(NWProtocolWebSocket.CloseCode.fromRawValue(value)))
                        if (connection.isClosing) {
                            break
                        }
                    }
                }
            }
        }
        connection.close()
        events.put(ServerEvent.Disconnected)
    }
}

private data class Connection(
    val server: WebSocketServerMock,
    val delegate: Delegate,
    val client: WebSocketClient,
) {
    suspend fun expectClientEvent(expected: ClientEvent) {
        val event = delegate.events.get()
        assertEquals(expected, event)
    }

    suspend fun expectServerEvent(expected: ServerEvent) {
        server.expectEvent(expected)
    }

    companion object {
        suspend fun make(): Connection {
            val server = WebSocketServerMock()
            val delegate = Delegate()
            val client = WebSocketClient(context = AppDelegate.context, url = server.url(), loopback = true)
            client.delegate = delegate
            client.start()
            return Connection(server = server, delegate = delegate, client = client)
        }

        suspend fun makeConnected(): Connection {
            val connection = make()
            connection.server.acceptConnection()
            connection.expectClientEvent(ClientEvent.Connected)
            return connection
        }
    }
}

@RunWith(RobolectricTestRunner::class)
class WebSocketClientSuite {
    @Test
    fun connectSendAndReceive() = runMainTest {
        val connection = Connection.make()
        assertFalse(connection.client.isConnected())
        connection.server.acceptConnection()
        connection.expectClientEvent(ClientEvent.Connected)
        assertTrue(connection.client.isConnected())
        connection.client.send(string = "hello")
        connection.expectServerEvent(ServerEvent.Text("hello"))
        connection.server.send(text = "world")
        connection.expectClientEvent(ClientEvent.Message("world"))
        connection.client.stop()
    }

    @Test
    fun closeWithHandshake() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop(closeCode = NWProtocolWebSocket.CloseCode.privateCode(4001))
        assertFalse(connection.client.isConnected())
        connection.expectServerEvent(ServerEvent.Close(NWProtocolWebSocket.CloseCode.privateCode(4001)))
        connection.server.close(code = NWProtocolWebSocket.CloseCode.privateCode(4001))
        connection.expectServerEvent(ServerEvent.Disconnected)
        delay(1000)
        assertEquals(0, connection.delegate.disconnections)
        assertEquals(1, connection.server.connectionCount)
    }

    @Test
    fun closeWithDefaultCloseCode() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop()
        connection.expectServerEvent(
            ServerEvent.Close(
                NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
            ),
        )
        connection.server.close(
            code = NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
        )
        connection.expectServerEvent(ServerEvent.Disconnected)
    }

    @Test
    fun closeWithoutPeerResponse() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop(closeCode = NWProtocolWebSocket.CloseCode.privateCode(4002))
        connection.expectServerEvent(ServerEvent.Close(NWProtocolWebSocket.CloseCode.privateCode(4002)))
        connection.expectServerEvent(ServerEvent.Disconnected)
        assertEquals(0, connection.delegate.disconnections)
    }

    @Test
    fun messagesAreDroppedWhileClosing() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop()
        connection.server.send(text = "late")
        connection.expectServerEvent(
            ServerEvent.Close(
                NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
            ),
        )
        connection.server.close(
            code = NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
        )
        connection.expectServerEvent(ServerEvent.Disconnected)
        assertTrue(connection.delegate.messages.isEmpty())
    }

    @Test
    fun closeWhenClientIsDeallocated() = runMainTest {
        val server = WebSocketServerMock()
        val delegate = Delegate()
        var client: WebSocketClient? = WebSocketClient(
            context = AppDelegate.context,
            url = server.url(),
            loopback = true,
        )
        client?.delegate = delegate
        client?.start()
        server.acceptConnection()
        val event = delegate.events.get()
        assertEquals(ClientEvent.Connected, event)
        client?.stop(closeCode = NWProtocolWebSocket.CloseCode.privateCode(4003))
        client = null
        server.expectEvent(ServerEvent.Close(NWProtocolWebSocket.CloseCode.privateCode(4003)))
        server.close(code = NWProtocolWebSocket.CloseCode.privateCode(4003))
        server.expectEvent(ServerEvent.Disconnected)
    }

    @Test
    fun closeWithoutPeerResponseWhenClientIsDeallocated() = runMainTest {
        val server = WebSocketServerMock()
        val delegate = Delegate()
        var client: WebSocketClient? = WebSocketClient(
            context = AppDelegate.context,
            url = server.url(),
            loopback = true,
        )
        client?.delegate = delegate
        client?.start()
        server.acceptConnection()
        val event = delegate.events.get()
        assertEquals(ClientEvent.Connected, event)
        client?.stop(closeCode = NWProtocolWebSocket.CloseCode.privateCode(4004))
        client = null
        server.expectEvent(ServerEvent.Close(NWProtocolWebSocket.CloseCode.privateCode(4004)))
        server.expectEvent(ServerEvent.Disconnected)
    }

    @Test
    fun closeWhenClientIsDeallocatedWhileReceiving() = runMainTest {
        val server = WebSocketServerMock()
        val delegate = Delegate()
        var client: WebSocketClient? = WebSocketClient(
            context = AppDelegate.context,
            url = server.url(),
            loopback = true,
        )
        client?.delegate = delegate
        client?.start()
        server.acceptConnection()
        val event = delegate.events.get()
        assertEquals(ClientEvent.Connected, event)
        server.send(text = "late")
        client?.stop(closeCode = NWProtocolWebSocket.CloseCode.privateCode(4005))
        client = null
        server.expectEvent(ServerEvent.Close(NWProtocolWebSocket.CloseCode.privateCode(4005)))
        server.close(code = NWProtocolWebSocket.CloseCode.privateCode(4005))
        server.expectEvent(ServerEvent.Disconnected)
    }

    @Test
    fun sendIsIgnoredWhileClosing() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop()
        connection.client.send(string = "ignored")
        connection.expectServerEvent(
            ServerEvent.Close(
                NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
            ),
        )
        connection.server.close(
            code = NWProtocolWebSocket.CloseCode.protocolCode(NWProtocolWebSocket.CloseCode.Defined.normalClosure),
        )
        connection.expectServerEvent(ServerEvent.Disconnected)
    }

    @Test
    fun reconnectAfterServerClose() = runMainTest {
        val connection = Connection.makeConnected()
        connection.server.close(code = NWProtocolWebSocket.CloseCode.privateCode(4000))
        connection.expectClientEvent(ClientEvent.Disconnected)
        assertFalse(connection.client.isConnected())
        connection.server.acceptConnection()
        connection.expectClientEvent(ClientEvent.Connected)
        assertTrue(connection.client.isConnected())
        connection.client.stop()
    }

    @Test
    fun reconnectAfterServerDisconnect() = runMainTest {
        val connection = Connection.makeConnected()
        val disconnectTime = ContinuousClock.now
        connection.server.disconnect()
        connection.expectClientEvent(ClientEvent.Disconnected)
        connection.server.acceptConnection()
        connection.expectClientEvent(ClientEvent.Connected)
        assertTrue(disconnectTime.duration(to = ContinuousClock.now) >= 400.milliseconds)
        connection.client.stop()
    }

    @Test
    fun reconnectWhenServerStartsLater() = runMainTest {
        val delegate = Delegate()
        val client = WebSocketClient(
            context = AppDelegate.context,
            url = "ws://127.0.0.1:24680",
            loopback = true,
        )
        client.delegate = delegate
        client.start()
        delay(700)
        assertFalse(client.isConnected())
        val server = WebSocketServerMock(port = 24680)
        server.url()
        server.acceptConnection()
        val event = delegate.events.get()
        assertEquals(ClientEvent.Connected, event)
        assertTrue(client.isConnected())
        client.stop()
    }

    @Test
    fun restart() = runMainTest {
        val connection = Connection.makeConnected()
        connection.client.stop()
        assertFalse(connection.client.isConnected())
        connection.client.start()
        connection.server.acceptConnection()
        connection.expectClientEvent(ClientEvent.Connected)
        assertTrue(connection.client.isConnected())
        connection.client.stop()
    }
}
