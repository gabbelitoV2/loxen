package com.moblin.android.various.settings

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.videoeffects.browser.makeBrowserFilesUrl
import java.net.URI
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
        )
        for (testCase in cases) {
            val browser = SettingsWidgetBrowser()
            browser.source = testCase.source
            browser.url = testCase.url
            browser.fileName = testCase.fileName
            assertEquals(
                testCase.expected(browser)?.toString(),
                browser.getRequest()?.url?.toString(),
            )
        }
    }
}
