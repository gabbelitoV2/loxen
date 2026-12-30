package com.moblin.android.videoeffects.browser

import com.moblin.android.platform.avfoundation.UTType
import com.moblin.android.platform.webkit.HTTPURLResponse
import com.moblin.android.platform.webkit.WKURLSchemeHandler
import com.moblin.android.platform.webkit.WKURLSchemeTask
import com.moblin.android.platform.webkit.WKWebView
import java.io.File
import java.io.IOException
import java.net.URI
import java.util.UUID
import com.moblin.android.platform.core.uuidString

val browserFilesScheme = "moblin-files"

fun makeBrowserFilesUrl(id: UUID): URI {
    return URI("$browserFilesScheme://${id.uuidString.lowercase()}/index.html")
}

fun resolveBrowserFile(directory: File, path: String): File? {
    val root = runCatching { directory.canonicalFile }.getOrNull() ?: return null
    var file = runCatching { File(root, path).canonicalFile }.getOrNull() ?: return null
    if (!(file.path.startsWith(root.path + File.separator) || file.path == root.path)) {
        return null
    }
    if (!file.exists()) {
        return null
    }
    if (file.isDirectory) {
        file = File(file, "index.html")
        if (!file.exists()) {
            return null
        }
    }
    return file
}

fun findBrowserWebsiteRoot(directory: File): File? {
    if (File(directory, "index.html").exists()) {
        return directory
    }
    val entries = directory.listFiles()?.filter { !it.name.startsWith(".") } ?: emptyList()
    val websiteEntries = entries.filter { it.name != "__MACOSX" }
    if (websiteEntries.size != 1) {
        return null
    }
    val folder = websiteEntries.first()
    if (!File(folder, "index.html").exists()) {
        return null
    }
    return folder
}

fun importBrowserWebsite(from: File, to: File): File? {
    if (!to.exists()) {
        if (!to.mkdirs()) {
            throw IOException("Failed to create directory: ${to.path}")
        }
    } else if (!to.isDirectory) {
        throw IOException("Not a directory: ${to.path}")
    }
    when (from.extension.lowercase()) {
        "html", "htm" -> {
            from.copyTo(File(to, "index.html"), overwrite = false)
        }
        else -> {
            Unit
        }
    }
    return findBrowserWebsiteRoot(to)
}

class BrowserFile(val data: ByteArray, val mimeType: String)

fun loadBrowserFile(directory: File, html: String?, path: String): BrowserFile? {
    if (html != null) {
        if (path != "/" && path != "/index.html") {
            return null
        }
        return BrowserFile(html.toByteArray(), "text/html; charset=utf-8")
    }
    val file = resolveBrowserFile(directory = directory, path = path) ?: return null
    val data = runCatching { file.readBytes() }.getOrNull() ?: return null
    val mimeType = UTType(filenameExtension = file.extension).preferredMIMEType ?: "application/octet-stream"
    return BrowserFile(data, mimeType)
}

class BrowserEffectFilesSchemeHandler(private val directory: File, private val html: String?) : WKURLSchemeHandler {
    override fun webViewStart(webView: WKWebView, task: WKURLSchemeTask) {
        val url = runCatching { URI(task.request.url) }.getOrNull()
        if (url == null) {
            task.didFailWithError(IOException("Bad URL"))
            return
        }
        val file = loadBrowserFile(directory = directory, html = html, path = url.path.orEmpty())
        if (file == null) {
            task.didReceive(
                HTTPURLResponse(url = url, statusCode = 404, httpVersion = "HTTP/1.1", headerFields = null)
            )
            task.didFinish()
            return
        }
        val data = file.data
        val mimeType = file.mimeType
        task.didReceive(
            HTTPURLResponse(
                url = url,
                statusCode = 200,
                httpVersion = "HTTP/1.1",
                headerFields = mapOf("Content-Type" to mimeType, "Content-Length" to data.size.toString()),
            )
        )
        task.didReceive(data)
        task.didFinish()
    }

    override fun webViewStop(webView: WKWebView, task: WKURLSchemeTask) {}
}
