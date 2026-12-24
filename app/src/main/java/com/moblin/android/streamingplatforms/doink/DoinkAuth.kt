package com.moblin.android.streamingplatforms.doink

import android.net.Uri
import com.moblin.android.platform.log.Log
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.platform.uikit.UIWindow
import com.moblin.android.various.Keychain
import com.moblin.android.various.network.httpRequest
import com.moblin.android.various.utils.getWindow
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Base64
import java.util.UUID

private const val authorizeUrl = "https://doink.tv/oauth/authorize"
private const val tokenUrl = "https://doink.tv/oauth/token"
private const val doinkMoblinAppClientId = "moblin"
private const val redirectHost = "mys-lang.org"
private const val redirectPath = "/auth"
private const val redirectUri = "https://$redirectHost$redirectPath"
private const val doinkAuthServer = "doink.tv"

@Serializable
private data class DoinkAuthToken(val access_token: String)

private fun base64Url(data: ByteArray): String =
    Base64.getEncoder().encodeToString(data)
        .replace("+", "-")
        .replace("/", "_")
        .replace("=", "")

private fun percentEncodedQuery(items: List<Pair<String, String>>): String =
    items.joinToString("&") { (name, value) ->
        "${percentEncodeQueryComponent(name)}=${percentEncodeQueryComponent(value)}"
    }

private fun percentEncodeQueryComponent(value: String): String {
    val allowed = "!\$'()*+,-./:;?@_~"
    val hexDigits = "0123456789ABCDEF"
    val builder = StringBuilder()
    for (byte in value.toByteArray(Charsets.UTF_8)) {
        val b = byte.toInt() and 0xFF
        val c = b.toChar()
        val unreserved = (b in 0x41..0x5A) ||
            (b in 0x61..0x7A) ||
            (b in 0x30..0x39) ||
            (b < 0x80 && allowed.indexOf(c) >= 0)
        if (unreserved) {
            builder.append(c)
        } else {
            builder.append('%')
            builder.append(hexDigits[b shr 4])
            builder.append(hexDigits[b and 0x0F])
        }
    }
    return builder.toString()
}

private fun queryItemsOf(url: String): List<Pair<String, String>>? {
    val query = Uri.parse(url).encodedQuery ?: return null
    return query.split("&").filter { it.isNotEmpty() }.map { pair ->
        val eq = pair.indexOf('=')
        if (eq < 0) {
            Uri.decode(pair) to ""
        } else {
            Uri.decode(pair.substring(0, eq)) to Uri.decode(pair.substring(eq + 1))
        }
    }
}

class DoinkAuth {
    private var session: Any? = null
    private var onAccessToken: ((String?) -> Unit)? = null

    fun login(onAccessToken: (String?) -> Unit) {
        Unit
    }

    private fun handleSessionCompleted(url: String?, error: Throwable?, state: String, codeVerifier: String) {
        session = null
        val items = url?.let { queryItemsOf(it) }
        val queryState = items?.firstOrNull { it.first == "state" }?.second
        val code = items?.firstOrNull { it.first == "code" }?.second
        if (items == null || queryState != state || code == null) {
            Log.i(TAG, "doink: auth: Session failed with ${error ?: "nil"}")
            return
        }
        val body = percentEncodedQuery(
            listOf(
                "grant_type" to "authorization_code",
                "client_id" to doinkMoblinAppClientId,
                "redirect_uri" to redirectUri,
                "code" to code,
                "code_verifier" to codeVerifier,
            )
        )
        val request = Request.Builder()
            .url(tokenUrl)
            .post(body.toByteArray(Charsets.UTF_8).toRequestBody("application/x-www-form-urlencoded".toMediaType()))
            .build()
        httpRequest(request = request) { data, _, _ ->
            val token = runCatching {
                codableJson.decodeFromString(
                    DoinkAuthToken.serializer(),
                    String(data ?: ByteArray(0), Charsets.UTF_8),
                )
            }.getOrNull()
            if (token == null) {
                Log.i(TAG, "doink: auth: Token request failed")
                onAccessToken?.invoke(null)
                return@httpRequest
            }
            onAccessToken?.invoke(token.access_token)
        }
    }

    fun presentationAnchor(): UIWindow? {
        return getWindow()
    }

    companion object {
        private const val TAG = "DoinkAuth"
    }
}

fun storeDoinkAccessTokenInKeychain(streamId: UUID, accessToken: String) {
    createKeychain(streamId.uuidString).store(accessToken)
}

fun loadDoinkAccessTokenFromKeychain(streamId: UUID): String? {
    return createKeychain(streamId.uuidString).load()
}

fun removeDoinkAccessTokenInKeychain(streamId: UUID) {
    createKeychain(streamId.uuidString).remove()
}

fun removeUnusedDoinkAccessTokensInKeychain(usedStreamIds: List<UUID>) {
    val usedIds = usedStreamIds.map { it.uuidString }.toSet()
    for (streamId in Keychain.loadStreamIds(server = doinkAuthServer)) {
        if (streamId !in usedIds) {
            createKeychain(streamId).remove()
        }
    }
}

private fun createKeychain(streamId: String): Keychain {
    return Keychain(streamId = streamId, server = doinkAuthServer, logPrefix = "doink: auth")
}
