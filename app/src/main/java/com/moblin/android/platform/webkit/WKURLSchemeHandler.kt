package com.moblin.android.platform.webkit

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.URI
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private const val taskTimeoutSeconds = 10L
private const val virtualHostSuffix = ".invalid"

interface WKURLSchemeHandler {
    fun webViewStart(webView: WKWebView, task: WKURLSchemeTask)

    fun webViewStop(webView: WKWebView, task: WKURLSchemeTask)
}

class HTTPURLResponse(
    val url: URI,
    val statusCode: Int,
    val httpVersion: String?,
    val headerFields: Map<String, String>?,
)

class WKURLSchemeTask internal constructor(val request: URLRequest) {
    private var response: HTTPURLResponse? = null
    private val body = ByteArrayOutputStream()
    private var error: Throwable? = null
    private val done = CountDownLatch(1)

    @Synchronized
    fun didReceive(response: HTTPURLResponse) {
        this.response = response
    }

    @Synchronized
    fun didReceive(data: ByteArray) {
        body.write(data)
    }

    fun didFinish() {
        done.countDown()
    }

    fun didFailWithError(error: Throwable) {
        synchronized(this) {
            this.error = error
        }
        done.countDown()
    }

    internal fun await(): Boolean = done.await(taskTimeoutSeconds, TimeUnit.SECONDS)

    @Synchronized
    internal fun resourceResponse(): WebResourceResponse {
        val response = response
        if (error != null || response == null) {
            return failedResourceResponse()
        }
        val headers = response.headerFields ?: emptyMap()
        val contentType = headers.entries.firstOrNull { it.key.equals("Content-Type", ignoreCase = true) }?.value
        val mimeType = contentType?.substringBefore(';')?.trim() ?: "application/octet-stream"
        val charset = contentType?.substringAfter("charset=", "")?.trim()?.ifEmpty { null }
        return WebResourceResponse(
            mimeType,
            charset,
            response.statusCode,
            if (response.statusCode in 200..299) "OK" else "Error",
            headers,
            ByteArrayInputStream(body.toByteArray()),
        )
    }
}

private fun failedResourceResponse(): WebResourceResponse {
    return WebResourceResponse(
        "text/plain",
        null,
        500,
        "Load Failed",
        emptyMap(),
        ByteArrayInputStream(ByteArray(0)),
    )
}

internal fun webViewUrl(url: String, schemes: Set<String>): String {
    val uri = Uri.parse(url)
    val scheme = uri.scheme ?: return url
    if (scheme !in schemes) {
        return url
    }
    return uri.buildUpon()
        .scheme("https")
        .encodedAuthority("${uri.encodedAuthority.orEmpty()}.$scheme$virtualHostSuffix")
        .build()
        .toString()
}

internal fun schemeUrl(url: String, schemes: Set<String>): String {
    val uri = Uri.parse(url)
    if (uri.scheme != "https") {
        return url
    }
    val authority = uri.encodedAuthority ?: return url
    for (scheme in schemes) {
        val suffix = ".$scheme$virtualHostSuffix"
        if (authority.endsWith(suffix)) {
            return uri.buildUpon()
                .scheme(scheme)
                .encodedAuthority(authority.removeSuffix(suffix))
                .build()
                .toString()
        }
    }
    return url
}

internal fun loadSchemeTask(webView: WKWebView, url: String): WebResourceResponse? {
    val handlers = webView.configuration.urlSchemeHandlers
    val original = schemeUrl(url, handlers.keys)
    val handler = Uri.parse(original).scheme?.let { handlers[it] } ?: return null
    val task = WKURLSchemeTask(URLRequest(url = original))
    return try {
        handler.webViewStart(webView, task)
        if (task.await()) {
            task.resourceResponse()
        } else {
            handler.webViewStop(webView, task)
            failedResourceResponse()
        }
    } catch (error: Throwable) {
        WebKitLog.once("schemeTask:$error", "URL scheme handler failed: $error")
        failedResourceResponse()
    }
}
