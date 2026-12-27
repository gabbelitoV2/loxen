package com.moblin.android.videoeffects

import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import com.moblin.android.videoeffects.browser.browserMatchSceneSizeLayout
import com.moblin.android.videoeffects.browser.browserUnscaledLayout
import com.moblin.android.videoeffects.browser.browserWebViewSize
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

data class BrowserLayoutCase(
    val testDescription: String,
    val width: Double = 100.0,
    val height: Double = 100.0,
    val size: Double = 100.0,
    val crop: SettingsWidgetLayoutCrop = SettingsWidgetLayoutCrop(),
    val canvasSize: CGSize = CGSize(width = 1920, height = 1080),
    val browserSize: CGSize = CGSize(width = 500, height = 500),
    val expected: CGSize,
) {
    fun layout(): SettingsWidgetLayout {
        return SettingsWidgetLayout(
            width = width,
            height = height,
            size = size,
            crop = crop,
        )
    }

    override fun toString(): String = testDescription
}

@RunWith(RobolectricTestRunner::class)
class BrowserEffectSuite {
    @Test
    fun webViewSize() {
        val cases = listOf(
            BrowserLayoutCase(
                testDescription = "Full canvas",
                expected = CGSize(width = 1920, height = 1080),
            ),
            BrowserLayoutCase(
                testDescription = "Width and height are independent",
                width = 50.0,
                height = 25.0,
                expected = CGSize(width = 960, height = 270),
            ),
            BrowserLayoutCase(
                testDescription = "Rounded to whole pixels",
                width = 33.0,
                height = 33.0,
                expected = CGSize(width = 634, height = 356),
            ),
            BrowserLayoutCase(
                testDescription = "Portrait canvas",
                width = 50.0,
                height = 25.0,
                canvasSize = CGSize(width = 1080, height = 1920),
                expected = CGSize(width = 540, height = 480),
            ),
            BrowserLayoutCase(
                testDescription = "Crop does not change the size",
                width = 50.0,
                height = 50.0,
                crop = SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 0.5, height = 1.0),
                expected = CGSize(width = 960, height = 540),
            ),
        )
        for (testCase in cases) {
            assertEquals(testCase.expected, browserWebViewSize(testCase.layout(), testCase.canvasSize), testCase.testDescription)
        }
    }

    @Test
    fun unscaledLayoutIsDrawnInBrowserSize() {
        val cases = listOf(
            BrowserLayoutCase(
                testDescription = "Wide",
                browserSize = CGSize(width = 960, height = 270),
                expected = CGSize(width = 960, height = 270),
            ),
            BrowserLayoutCase(
                testDescription = "Tall",
                browserSize = CGSize(width = 200, height = 1080),
                expected = CGSize(width = 200, height = 1080),
            ),
            BrowserLayoutCase(
                testDescription = "Cropped to left half",
                crop = SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 0.5, height = 1.0),
                browserSize = CGSize(width = 960, height = 540),
                expected = CGSize(width = 480, height = 540),
            ),
        )
        for (testCase in cases) {
            val layout = browserUnscaledLayout(testCase.layout(), testCase.browserSize, testCase.canvasSize)
            val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = testCase.browserSize))
            shape.crop(layout.crop, false)
            assertEquals(testCase.expected, shape.placement(layout, testCase.canvasSize).rect.size, testCase.testDescription)
        }
    }

    @Test
    fun matchSceneSizeLayoutKeepsSizeInScene() {
        val cases = listOf(
            BrowserLayoutCase(
                testDescription = "Square limited by height",
                size = 50.0,
                expected = CGSize(width = 28.125, height = 50),
            ),
            BrowserLayoutCase(
                testDescription = "Wide limited by width",
                size = 50.0,
                browserSize = CGSize(width = 1000, height = 100),
                expected = CGSize(width = 50, height = 8.888889),
            ),
            BrowserLayoutCase(
                testDescription = "Cropped to left half",
                size = 50.0,
                crop = SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 0.5, height = 1.0),
                browserSize = CGSize(width = 1000, height = 500),
                expected = CGSize(width = 56.25, height = 50),
            ),
            BrowserLayoutCase(
                testDescription = "Limited to the canvas",
                crop = SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 0.5, height = 0.5),
                expected = CGSize(width = 100, height = 100),
            ),
        )
        for (testCase in cases) {
            val layout = browserMatchSceneSizeLayout(testCase.layout(), testCase.browserSize, testCase.canvasSize)
            assertTrue(abs(layout.width - testCase.expected.width) < 0.0001, testCase.testDescription)
            assertTrue(abs(layout.height - testCase.expected.height) < 0.0001, testCase.testDescription)
        }
    }
}
