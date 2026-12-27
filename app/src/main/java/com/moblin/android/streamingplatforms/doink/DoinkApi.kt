package com.moblin.android.streamingplatforms.doink

import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.various.network.httpRequest
import java.io.ByteArrayOutputStream
import java.net.URI
import java.time.Duration
import java.time.Instant
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.JsonObject
import okhttp3.CacheControl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

@Serializable
data class DoinkApiRegion(
    val region: String,
    val label: String,
    val srtlaUrl: String,
    val pingUrl: String? = null,
)

fun doinkPing(url: String, attempts: Int = 2, best: Int? = null, onComplete: (Int?) -> Unit) {
    if (attempts <= 0) {
        onComplete(best)
        return
    }
    val request = Request.Builder()
        .url(url)
        .cacheControl(CacheControl.Builder().noCache().build())
        .build()
    val start = Instant.now()
    httpRequest(request = request) { _, response, _ ->
        var currentBest = best
        if (response != null) {
            currentBest = minOf(
                currentBest ?: Int.MAX_VALUE,
                Duration.between(start, Instant.now()).toMillis().toInt(),
            )
        }
        doinkPing(url = url, attempts = attempts - 1, best = currentBest, onComplete = onComplete)
    }
}

@Serializable
data class DoinkApiIngest(
    val handle: String,
    val srtlaUrl: String,
    val regions: List<DoinkApiRegion>,
)

@Serializable
data class DoinkApiTarget(
    val target_id: String,
    val name: String? = null,
    val platform: String,
    val rtmp_url: String,
    var enabled: Int,
)

@Serializable
data class DoinkApiSettings(
    var title: String,
    var fallbackEnabled: Boolean,
    var fallbackMinutes: Int,
    var targets: List<DoinkApiTarget>,
    val targetLimit: Int,
    val enabledTargetLimit: Int,
)

@Serializable(with = DoinkApiStream.Serializer::class)
data class DoinkApiStream(
    val ingest: DoinkApiIngest,
    val settings: DoinkApiSettings,
) {
    fun encode(): JsonObject = encodeContainer {
        encode("ingest", ingest)
        encode("settings", settings)
    }

    companion object {
        fun decode(container: JsonObject): DoinkApiStream {
            val ingest = codableJson.decodeFromJsonElement(DoinkApiIngest.serializer(), container)
            val settings = codableJson.decodeFromJsonElement(DoinkApiSettings.serializer(), container)
            return DoinkApiStream(ingest = ingest, settings = settings)
        }
    }

    object Serializer : KSerializer<DoinkApiStream> by JsonObjectSerializer(
        "DoinkApiStream",
        { it.encode() },
        { DoinkApiStream.decode(it) },
    )
}

@Serializable
class DoinkApiOk

@Serializable
data class DoinkApiStreamKey(
    val streamKey: String,
)

@Serializable
private data class DoinkApiError(
    val error: String,
)

sealed class DoinkApiResult<out T> {
    data class Success<T>(val value: T) : DoinkApiResult<T>()
    object AuthError : DoinkApiResult<Nothing>()
    data class Error(val message: String?) : DoinkApiResult<Nothing>()
}

fun doinkStreamKey(url: String): String? {
    val components = runCatching { URI(url) }.getOrNull() ?: return null
    if (components.host?.endsWith("ingest.doink.tv") != true) {
        return null
    }
    val streamId = components.rawQuery
        ?.split("&")
        ?.map { it.split("=", limit = 2) }
        ?.firstOrNull { doinkPercentDecode(it[0]) == "streamid" }
        ?.getOrNull(1)
        ?.let { doinkPercentDecode(it) }
        ?: return null
    if (!streamId.startsWith("publish:")) {
        return null
    }
    return streamId.drop("publish:".length)
}

private fun doinkPercentDecode(value: String): String {
    if (!value.contains('%')) {
        return value
    }
    val out = ByteArrayOutputStream()
    var index = 0
    while (index < value.length) {
        val c = value[index]
        if (c == '%' && index + 2 < value.length) {
            val decoded = value.substring(index + 1, index + 3).toIntOrNull(16)
            if (decoded != null) {
                out.write(decoded)
                index += 3
                continue
            }
        }
        out.write(c.toString().toByteArray(Charsets.UTF_8))
        index += 1
    }
    return String(out.toByteArray(), Charsets.UTF_8)
}

open class DoinkApi(accessToken: String) {
    private val accessToken: String = accessToken

    open fun getStream(onComplete: (DoinkApiResult<DoinkApiStream>) -> Unit) {
        doRequest<DoinkApiStream>(onComplete = onComplete)
    }

    open fun updateStream(
        settings: DoinkApiSettings,
        onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit,
    ) {
        doRequest<DoinkApiOk>(
            method = "PATCH",
            body = mapOf(
                "title" to settings.title,
                "fallbackEnabled" to settings.fallbackEnabled,
                "fallbackMinutes" to settings.fallbackMinutes,
            ),
            onComplete = onComplete,
        )
    }

    open fun rotateStreamKey(onComplete: (DoinkApiResult<DoinkApiStreamKey>) -> Unit) {
        doRequest<DoinkApiStreamKey>(
            method = "POST",
            subPath = "/rotate-key",
            onComplete = onComplete,
        )
    }

    open fun endStream(onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit) {
        doRequest<DoinkApiOk>(
            method = "POST",
            subPath = "/end",
            onComplete = onComplete,
        )
    }

    open fun addTarget(
        name: String,
        platform: String,
        url: String,
        key: String,
        onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit,
    ) {
        val body = mapOf("name" to name, "platform" to platform, "url" to url, "key" to key)
        doRequest<DoinkApiOk>(
            method = "POST",
            subPath = "/targets",
            body = body,
            onComplete = onComplete,
        )
    }

    open fun setTargetEnabled(
        targetId: String,
        enabled: Boolean,
        onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit,
    ) {
        doRequest<DoinkApiOk>(
            method = "PATCH",
            subPath = "/targets/$targetId",
            body = mapOf("enabled" to enabled),
            onComplete = onComplete,
        )
    }

    open fun deleteTarget(targetId: String, onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit) {
        doRequest<DoinkApiOk>(
            method = "DELETE",
            subPath = "/targets/$targetId",
            onComplete = onComplete,
        )
    }

    private inline fun <reified T> doRequest(
        method: String = "GET",
        subPath: String = "",
        body: Map<String, Any?>? = null,
        noinline onComplete: (DoinkApiResult<T>) -> Unit,
    ) {
        val jsonBody = body?.let { JSONObject(it).toString() }
        val requestBody: RequestBody? = when {
            jsonBody != null -> jsonBody.toRequestBody("application/json".toMediaType())
            method == "POST" || method == "PUT" || method == "PATCH" -> ByteArray(0).toRequestBody(null)
            else -> null
        }
        val builder = Request.Builder()
            .url("https://doink.tv/api/app/stream$subPath")
            .method(method, requestBody)
            .header("Authorization", "Bearer $accessToken")
        if (jsonBody != null) {
            builder.header("Content-Type", "application/json")
        }
        val request = builder.build()
        httpRequest(request = request) { data, response, _ ->
            if (response?.isSuccessful == true) {
                val value = runCatching {
                    codableJson.decodeFromString<T>(String(data ?: ByteArray(0), Charsets.UTF_8))
                }.getOrNull()
                if (value != null) {
                    onComplete(DoinkApiResult.Success(value))
                    return@httpRequest
                }
            }
            if (response?.code == 401) {
                onComplete(DoinkApiResult.AuthError)
            } else {
                val message = runCatching {
                    codableJson.decodeFromString<DoinkApiError>(
                        String(data ?: ByteArray(0), Charsets.UTF_8),
                    )
                }.getOrNull()
                onComplete(DoinkApiResult.Error(message?.error))
            }
        }
    }
}
