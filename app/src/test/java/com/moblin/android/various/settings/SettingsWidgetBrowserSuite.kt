package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.videoeffects.browser.makeBrowserFilesUrl
import java.net.URI
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsWidgetBrowserSuite {
    data class RequestCase(
        val testDescription: String,
        val source: SettingsWidgetBrowserSource,
        val url: String,
        val fileName: String,
        val html: String = "",
        val expected: (SettingsWidgetBrowser) -> URI?,
    )

    @Test
    fun oldBrowserUsesUrlSource() {
        val browser = codableJson.decodeFromString(
            SettingsWidgetBrowser.Serializer,
            """{"url": "https://example.com"}""",
        )
        assertEquals(SettingsWidgetBrowserSource.url, browser.source)
    }

    @Test
    fun oldBrowserDoesNotMatchSceneSize() {
        val browser = codableJson.decodeFromString(
            SettingsWidgetBrowser.Serializer,
            """{"url": "https://example.com"}""",
        )
        assertFalse(browser.matchSceneSize)
    }

    @Test
    fun matchSceneSizeRoundTrip() {
        val browser = SettingsWidgetBrowser()
        browser.matchSceneSize = true
        val encoded = codableJson.encodeToString(SettingsWidgetBrowser.Serializer, browser)
        val decoded = codableJson.decodeFromString(SettingsWidgetBrowser.Serializer, encoded)
        assertTrue(decoded.matchSceneSize)
    }

    @Test
    fun browserHasSizeByDefault() {
        val widget = SettingsWidget(name = "")
        widget.type = SettingsWidgetType.browser
        assertTrue(widget.hasSize())
        assertFalse(widget.hasWidthAndHeight())
    }

    @Test
    fun browserMatchingSceneSizeHasWidthAndHeight() {
        val widget = SettingsWidget(name = "")
        widget.type = SettingsWidgetType.browser
        widget.browser.matchSceneSize = true
        assertFalse(widget.hasSize())
        assertTrue(widget.hasWidthAndHeight())
    }

    @Test
    fun request() {
        val cases = listOf(
            RequestCase(
                testDescription = "URL",
                source = SettingsWidgetBrowserSource.url,
                url = "https://example.com",
                fileName = "site.zip",
                expected = { _ -> URI.create("https://example.com") },
            ),
            RequestCase(
                testDescription = "Files",
                source = SettingsWidgetBrowserSource.files,
                url = "https://example.com",
                fileName = "site.zip",
                expected = { makeBrowserFilesUrl(it.id) },
            ),
            RequestCase(
                testDescription = "No files picked",
                source = SettingsWidgetBrowserSource.files,
                url = "https://example.com",
                fileName = "",
                expected = { _ -> null },
            ),
            RequestCase(
                testDescription = "HTML",
                source = SettingsWidgetBrowserSource.html,
                url = "https://example.com",
                fileName = "site.zip",
                html = "<html></html>",
                expected = { makeBrowserFilesUrl(id = it.id) },
            ),
            RequestCase(
                testDescription = "No HTML entered",
                source = SettingsWidgetBrowserSource.html,
                url = "https://example.com",
                fileName = "site.zip",
                expected = { _ -> null },
            ),
        )
        for (testCase in cases) {
            val browser = SettingsWidgetBrowser()
            browser.source = testCase.source
            browser.url = testCase.url
            browser.fileName = testCase.fileName
            browser.html = testCase.html
            assertEquals(
                testCase.expected(browser)?.toString(),
                browser.getRequest()?.url?.toString(),
            )
        }
    }

    @Test
    fun oldBrowserHasNoHtml() {
        val browser = codableJson.decodeFromString(
            SettingsWidgetBrowser.Serializer,
            """{"url": "https://example.com"}""",
        )
        assertTrue(browser.html.isEmpty())
    }

    @Test
    fun htmlRoundTrip() {
        val browser = SettingsWidgetBrowser()
        browser.source = SettingsWidgetBrowserSource.html
        browser.html = "<h1>Hello</h1>"
        val encoded = codableJson.encodeToString(SettingsWidgetBrowser.Serializer, browser)
        val decoded = codableJson.decodeFromString(SettingsWidgetBrowser.Serializer, encoded)
        assertEquals(SettingsWidgetBrowserSource.html, decoded.source)
        assertEquals("<h1>Hello</h1>", decoded.html)
    }

    @Test
    fun htmlOnlyUsedByHtmlSource() {
        val browser = SettingsWidgetBrowser()
        browser.html = "<h1>Hello</h1>"
        assertNull(browser.getHtml())
        browser.source = SettingsWidgetBrowserSource.html
        assertEquals("<h1>Hello</h1>", browser.getHtml())
    }
}
