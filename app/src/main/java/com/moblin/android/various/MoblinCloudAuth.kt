package com.moblin.android.various

import com.moblin.android.common.various.setContentType
import com.moblin.android.common.various.utf8Data
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.cryptokit.SHA256
import com.moblin.android.platform.log.Log
import com.moblin.android.various.network.httpRequest
import com.moblin.android.various.utils.base64Url
import com.moblin.android.various.utils.randomBytes
import java.net.URI
import java.net.URLDecoder
import kotlinx.serialization.Serializable
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private const val TAG = "MoblinCloudAuth"
private const val callbackScheme = "moblin-cloud"
private const val callbackHost = "sign-in"

enum class MoblinCloudAuthPlatform(val rawValue: String) {
    twitch("twitch"),
    kick("kick"),
    google("google"),
}

sealed class MoblinCloudAuthCallback {
    data class Code(val value: String) : MoblinCloudAuthCallback()
    data object Banned : MoblinCloudAuthCallback()
    data object Refused : MoblinCloudAuthCallback()
    data object Failed : MoblinCloudAuthCallback()
}

sealed class MoblinCloudAuthResult {
    data class LoggedIn(val key: String) : MoblinCloudAuthResult()
    data object Canceled : MoblinCloudAuthResult()
    data object Banned : MoblinCloudAuthResult()
    data object Refused : MoblinCloudAuthResult()
    data object Failed : MoblinCloudAuthResult()
}

@Serializable
private data class MoblinCloudAuthKeyRequest(val code: String, val verifier: String)

@Serializable
private data class MoblinCloudAuthKeyResponse(val key: String)

private fun makeMoblinCloudAuthUrl(url: String, path: String): String? {
    val components = runCatching { URI(url) }.getOrNull() ?: return null
    if (components.scheme != "https" && components.scheme != "http") {
        return null
    }
    val authority = components.rawAuthority ?: return null
    return "${components.scheme}://$authority${components.rawPath.orEmpty()}$path"
}

fun makeMoblinCloudAuthChallenge(verifier: String): String {
    return base64Url(data = SHA256.hash(data = verifier.utf8Data).toByteArray())
}

fun makeMoblinCloudAuthLoginUrl(url: String, platform: MoblinCloudAuthPlatform, challenge: String): URI? {
    val components = makeMoblinCloudAuthUrl(url = url, path = "/auth/${platform.rawValue}/login") ?: return null
    return runCatching { URI("$components?app=moblin&challenge=$challenge") }.getOrNull()
}

fun makeMoblinCloudAuthKeyUrl(url: String): URI? {
    val components = makeMoblinCloudAuthUrl(url = url, path = "/auth/moblin") ?: return null
    return runCatching { URI(components) }.getOrNull()
}

private fun percentDecoded(value: String): String {
    return runCatching { URLDecoder.decode(value.replace("+", "%2B"), "UTF-8") }.getOrDefault(value)
}

fun parseMoblinCloudAuthCallback(url: URI): MoblinCloudAuthCallback {
    val item = url.rawQuery?.split("&")?.firstOrNull()
    if (url.scheme != callbackScheme || url.host != callbackHost || item == null) {
        return MoblinCloudAuthCallback.Failed
    }
    val name = percentDecoded(item.substringBefore("="))
    val value = if (item.contains("=")) percentDecoded(item.substringAfter("=")) else null
    return when (name) {
        "code" -> if (value.isNullOrEmpty()) {
            MoblinCloudAuthCallback.Failed
        } else {
            MoblinCloudAuthCallback.Code(value)
        }
        "signInBanned" -> MoblinCloudAuthCallback.Banned
        "signInRefused" -> MoblinCloudAuthCallback.Refused
        else -> MoblinCloudAuthCallback.Failed
    }
}

class MoblinCloudAuth {
    private var onCompleted: ((MoblinCloudAuthResult) -> Unit)? = null
    private var loginId = 0

    fun login(url: String, platform: MoblinCloudAuthPlatform, onCompleted: (MoblinCloudAuthResult) -> Unit) {
        loginId += 1
        val loginId = loginId
        this.onCompleted = onCompleted
        val verifier = base64Url(data = randomBytes(32))
        val loginUrl = makeMoblinCloudAuthLoginUrl(
            url = url,
            platform = platform,
            challenge = makeMoblinCloudAuthChallenge(verifier = verifier),
        )
        val keyUrl = makeMoblinCloudAuthKeyUrl(url = url)
        if (loginUrl == null || keyUrl == null) {
            completed(loginId = loginId, result = MoblinCloudAuthResult.Failed)
            return
        }
        Log.i(TAG, "moblin-cloud: auth: Web authentication sessions are not available")
        completed(loginId = loginId, result = MoblinCloudAuthResult.Failed)
    }

    private fun completed(loginId: Int, result: MoblinCloudAuthResult) {
        if (loginId != this.loginId) {
            return
        }
        onCompleted?.invoke(result)
        onCompleted = null
    }

    private fun handleSessionCompleted(loginId: Int, url: URI?, error: Throwable?, keyUrl: URI, verifier: String) {
        if (loginId != this.loginId) {
            return
        }
        if (url == null) {
            Log.i(TAG, "moblin-cloud: auth: Session failed with $error")
            completed(loginId = loginId, result = MoblinCloudAuthResult.Failed)
            return
        }
        when (val callback = parseMoblinCloudAuthCallback(url = url)) {
            is MoblinCloudAuthCallback.Code ->
                fetchKey(loginId = loginId, keyUrl = keyUrl, code = callback.value, verifier = verifier)
            MoblinCloudAuthCallback.Banned -> completed(loginId = loginId, result = MoblinCloudAuthResult.Banned)
            MoblinCloudAuthCallback.Refused -> completed(loginId = loginId, result = MoblinCloudAuthResult.Refused)
            MoblinCloudAuthCallback.Failed -> completed(loginId = loginId, result = MoblinCloudAuthResult.Failed)
        }
    }

    private fun fetchKey(loginId: Int, keyUrl: URI, code: String, verifier: String) {
        val body = codableJson.encodeToString(
            MoblinCloudAuthKeyRequest.serializer(),
            MoblinCloudAuthKeyRequest(code = code, verifier = verifier),
        )
        val request = Request.Builder()
            .url(keyUrl.toString())
            .post(body.utf8Data.toRequestBody())
        request.setContentType("application/json")
        httpRequest(request = request.build()) { data, response, _ ->
            val key = if (response?.isSuccessful == true) {
                runCatching {
                    codableJson.decodeFromString(
                        MoblinCloudAuthKeyResponse.serializer(),
                        String(data ?: ByteArray(0), Charsets.UTF_8),
                    )
                }.getOrNull()
            } else {
                null
            }
            if (key == null) {
                Log.i(TAG, "moblin-cloud: auth: Key request failed")
                completed(loginId = loginId, result = MoblinCloudAuthResult.Failed)
                return@httpRequest
            }
            completed(loginId = loginId, result = MoblinCloudAuthResult.LoggedIn(key = key.key))
        }
    }
}
