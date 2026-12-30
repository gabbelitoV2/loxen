package com.moblin.android.videoeffects

import com.moblin.android.videoeffects.browser.findBrowserWebsiteRoot
import com.moblin.android.videoeffects.browser.importBrowserWebsite
import com.moblin.android.videoeffects.browser.loadBrowserFile
import com.moblin.android.videoeffects.browser.resolveBrowserFile
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun makeTemporaryDirectory(): File {
    val directory = File(System.getProperty("java.io.tmpdir")!!, UUID.randomUUID().toString())
    directory.mkdirs()
    return directory.canonicalFile
}

private fun createFiles(directory: File, paths: List<String>) {
    for (path in paths) {
        val file = File(directory, path)
        file.parentFile?.mkdirs()
        file.writeText(path)
    }
}

@RunWith(RobolectricTestRunner::class)
class BrowserEffectFilesSuite {
    class Fixture : AutoCloseable {
        val directory: File = makeTemporaryDirectory()
        val website: File

        init {
            website = File(directory, "website")
            createFiles(directory, listOf("secret.txt"))
            createFiles(website, listOf("index.html", "style.css", "sub/index.html", "empty/app.js"))
            Files.createSymbolicLink(File(website, "link").toPath(), directory.toPath())
        }

        override fun close() {
            runCatching { directory.deleteRecursively() }
        }
    }

    data class ResolveCase(
        val testDescription: String,
        val path: String,
        val expected: String?,
    )

    @Test
    fun resolveFile() {
        val cases = listOf(
            ResolveCase("Root", "/", "index.html"),
            ResolveCase("Index", "/index.html", "index.html"),
            ResolveCase("Style sheet", "/style.css", "style.css"),
            ResolveCase("Folder", "/sub", "sub/index.html"),
            ResolveCase("Folder index", "/sub/index.html", "sub/index.html"),
            ResolveCase("Folder without index", "/empty", null),
            ResolveCase("Missing file", "/missing.js", null),
            ResolveCase("Parent folder", "/../secret.txt", null),
            ResolveCase("Parent of folder", "/sub/../../secret.txt", null),
            ResolveCase("Symbolic link out", "/link/secret.txt", null),
        )
        for (testCase in cases) {
            Fixture().use { fixture ->
                val expected = testCase.expected?.let { File(fixture.website, it).path }
                assertEquals(expected, resolveBrowserFile(fixture.website, testCase.path)?.path)
            }
        }
    }

    data class RootCase(
        val testDescription: String,
        val files: List<String>,
        val expected: String?,
    )

    @Test
    fun findWebsiteRoot() {
        val cases = listOf(
            RootCase("Index at root", listOf("index.html", "site/index.html"), ""),
            RootCase("Single folder", listOf("site/index.html", "site/app.js"), "site"),
            RootCase(
                "Single folder and macOS metadata",
                listOf("site/index.html", "__MACOSX/site/._index.html"),
                "site",
            ),
            RootCase("Two folders", listOf("site/index.html", "other/index.html"), null),
            RootCase("Folder and file", listOf("site/index.html", "app.js"), null),
            RootCase("Folder without index", listOf("site/app.js"), null),
            RootCase("Other HTML file", listOf("page.html"), null),
        )
        for (testCase in cases) {
            Fixture().use { fixture ->
                val directory = File(fixture.directory, "extracted")
                createFiles(directory, testCase.files)
                val expected = testCase.expected?.let { File(directory, it).path }
                assertEquals(expected, findBrowserWebsiteRoot(directory)?.path)
            }
        }
    }

    @Test
    fun singleHtmlFileBecomesIndex() {
        Fixture().use { fixture ->
            val page = File(fixture.directory, "page.html")
            page.writeText("<html></html>")
            val directory = File(fixture.directory, "extracted")
            assertEquals(directory, importBrowserWebsite(from = page, to = directory))
        }
    }

    data class LoadHtmlCase(
        val testDescription: String,
        val path: String,
        val expected: String?,
    )

    @Test
    fun loadHtml() {
        val cases = listOf(
            LoadHtmlCase("Root", "/", "<h1>Hello</h1>"),
            LoadHtmlCase("Index", "/index.html", "<h1>Hello</h1>"),
            LoadHtmlCase("File in files directory", "/style.css", null),
        )
        for (testCase in cases) {
            Fixture().use { fixture ->
                val file = loadBrowserFile(fixture.website, html = "<h1>Hello</h1>", path = testCase.path)
                assertEquals(testCase.expected, file?.data?.toString(Charsets.UTF_8))
            }
        }
    }

    @Test
    fun loadFileWithoutHtml() {
        Fixture().use { fixture ->
            assertEquals("text/css", loadBrowserFile(fixture.website, html = null, path = "/style.css")?.mimeType)
        }
    }
}
