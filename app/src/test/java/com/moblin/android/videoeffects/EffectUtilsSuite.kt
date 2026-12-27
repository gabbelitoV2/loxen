package com.moblin.android.videoeffects

import com.moblin.android.areEqual
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coreimage.CIColor
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorLayout
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

data class LayoutRectCase(
    val alignment: SettingsAlignment,
    val x: Double,
    val y: Double,
    val rect: CGRect,
) {
    val testDescription: String
        get() = "${alignment.rawValue} x $x y $y"
}

private fun SettingsWidgetLayout.resetCenterOffsets(): SettingsWidgetLayout = when (alignment) {
    SettingsAlignment.topCenter, SettingsAlignment.bottomCenter -> copy(x = 0.0)
    SettingsAlignment.leftCenter, SettingsAlignment.rightCenter -> copy(y = 0.0)
    SettingsAlignment.center -> copy(x = 0.0, y = 0.0)
    else -> this
}

@RunWith(RobolectricTestRunner::class)
class EffectUtilsSuite {
    private val streamSize = CGSize(width = 1920, height = 1080)
    private val size = CGSize(width = 200, height = 100)

    private fun layout(alignment: SettingsAlignment): SettingsWidgetLayout {
        return SettingsWidgetLayout(x = 10.0, y = 20.0, alignment = alignment)
    }

    private fun position(alignment: SettingsAlignment): CGPoint {
        return layoutCenter(layout(alignment), size, streamSize)
    }

    private fun assertPosition(expected: CGPoint, actual: CGPoint) {
        assertEquals(expected.x, actual.x)
        assertEquals(expected.y, actual.y)
    }

    @Test
    fun layoutCenterCorners() {
        assertPosition(CGPoint(x = 292.0, y = 266.0), position(SettingsAlignment.topLeft))
        assertPosition(CGPoint(x = 1628.0, y = 266.0), position(SettingsAlignment.topRight))
        assertPosition(CGPoint(x = 292.0, y = 814.0), position(SettingsAlignment.bottomLeft))
        assertPosition(CGPoint(x = 1628.0, y = 814.0), position(SettingsAlignment.bottomRight))
    }

    @Test
    fun layoutCenterCenters() {
        assertPosition(CGPoint(x = 1152.0, y = 266.0), position(SettingsAlignment.topCenter))
        assertPosition(CGPoint(x = 1152.0, y = 814.0), position(SettingsAlignment.bottomCenter))
        assertPosition(CGPoint(x = 292.0, y = 756.0), position(SettingsAlignment.leftCenter))
        assertPosition(CGPoint(x = 1628.0, y = 756.0), position(SettingsAlignment.rightCenter))
        assertPosition(CGPoint(x = 1152.0, y = 756.0), position(SettingsAlignment.center))
    }

    @Test
    fun layoutCenterZeroCenterOffset() {
        var layout = SettingsWidgetLayout()
        layout = layout.copy(alignment = SettingsAlignment.center)
        assertPosition(CGPoint(x = 960.0, y = 540.0), layoutCenter(layout, size, streamSize))
    }

    @Test
    fun resetCenterOffsets() {
        for ((alignment, x, y) in listOf(
            Triple(SettingsAlignment.topCenter, 0.0, 20.0),
            Triple(SettingsAlignment.leftCenter, 10.0, 0.0),
            Triple(SettingsAlignment.center, 0.0, 0.0),
            Triple(SettingsAlignment.bottomRight, 10.0, 20.0),
        )) {
            var layout = layout(alignment)
            layout = layout.resetCenterOffsets()
            assertEquals(x, layout.x)
            assertEquals(y, layout.y)
        }
    }

    @Test
    fun layoutCenterMatchesCoreImage() {
        for (alignment in SettingsAlignment.entries) {
            val layout = layout(alignment)
            val extent = CIImage.black
                .cropped(to = CGRect(origin = CGPoint.zero, size = size))
                .move(layout, streamSize)
                .extent
            val expected = CGPoint(x = extent.midX, y = streamSize.height - extent.midY)
            val position = position(alignment)
            assertTrue(abs(position.x - expected.x) <= 0.5)
            assertTrue(abs(position.y - expected.y) <= 0.5)
        }
    }

    @Test
    fun layoutRectSnapsToCanvasEdges() {
        for (testCase in listOf(
            LayoutRectCase(
                alignment = SettingsAlignment.topLeft,
                x = 0.0,
                y = 0.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.topLeft,
                x = 72.0,
                y = 72.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.bottomRight,
                x = 0.0,
                y = 0.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.bottomRight,
                x = 72.0,
                y = 72.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.center,
                x = -36.0,
                y = -36.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.center,
                x = 36.0,
                y = 36.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.topRight,
                x = 72.0,
                y = 0.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.bottomLeft,
                x = 72.0,
                y = 0.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.topCenter,
                x = 36.0,
                y = 72.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.bottomCenter,
                x = -36.0,
                y = 72.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.leftCenter,
                x = 72.0,
                y = 36.0,
                rect = CGRect(x = 1382.0, y = 778.0, width = 538.0, height = 302.0),
            ),
            LayoutRectCase(
                alignment = SettingsAlignment.rightCenter,
                x = 72.0,
                y = -36.0,
                rect = CGRect(x = 0.0, y = 0.0, width = 538.0, height = 302.0),
            ),
        )) {
            var layout = SettingsWidgetLayout()
            layout = layout.copy(
                x = testCase.x,
                y = testCase.y,
                alignment = testCase.alignment,
            )
            assertEquals(testCase.rect, layoutRect(layout, CGSize(width = 537.6, height = 302.4), streamSize))
        }
    }

    @Test
    fun layoutRectOfWidgetsSnappedTogetherInSceneEditorShareEdges() {
        for (alignment in SettingsAlignment.entries) {
            val size = CGSize(width = 236.16, height = 132.84)
            var layout = SettingsWidgetLayout()
            layout = layout.copy(alignment = alignment)
            val first = CGRect(origin = CGPoint(x = 585.6, y = 291.6), size = size)
            val second = CGRect(origin = CGPoint(x = first.maxX, y = first.maxY), size = size)
            val firstRect = layoutRect(sceneEditorLayout(layout, first, streamSize), size, streamSize)
            val secondRect = layoutRect(sceneEditorLayout(layout, second, streamSize), size, streamSize)
            assertPosition(CGPoint(x = firstRect.maxX, y = firstRect.maxY), secondRect.origin)
        }
    }

    @Test
    fun layoutScaleFitsInsideLayoutSize() {
        var layout = SettingsWidgetLayout()
        layout = layout.copy(size = 50.0)
        assertEquals(0.5, layoutScale(layout, CGSize(width = 1920.0, height = 1080.0), streamSize))
        assertEquals(0.5, layoutScale(layout, CGSize(width = 480.0, height = 1080.0), streamSize))
        assertEquals(0.5, layoutScale(layout, CGSize(width = 1920.0, height = 270.0), streamSize))
    }

    @Test
    fun widgetShapePlacement() {
        var layout = layout(SettingsAlignment.bottomRight)
        layout = layout.copy(size = 50.0)
        val shape = WidgetShape(contentRegion = CGRect(x = 100.0, y = 50.0, width = 400.0, height = 200.0))
        val placement = shape.placement(layout, streamSize)
        assertEquals(2.4, placement.scale)
        assertEquals(CGSize(width = 960.0, height = 480.0), placement.size)
        assertEquals(0.0, placement.borderWidth)
        assertEquals(placement.size, placement.borderSize)
        assertPosition(CGPoint(x = 1248.0, y = 624.0), placement.center)
    }

    @Test
    fun widgetShapePlacementNoResize() {
        val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = size))
        val placement = shape.placement(layout(SettingsAlignment.topLeft), streamSize, false)
        assertEquals(1.0, placement.scale)
        assertEquals(size, placement.size)
        assertPosition(position(SettingsAlignment.topLeft), placement.center)
    }

    @Test
    fun widgetShapePlacementRotatedWithBorder() {
        var layout = layout(SettingsAlignment.topLeft)
        layout = layout.copy(size = 50.0)
        val shape = WidgetShape(contentRegion = CGRect(x = 0.0, y = 0.0, width = 400.0, height = 200.0), rotation = 90.0)
        shape.borderWidth = 2.0
        val placement = shape.placement(layout, streamSize)
        assertEquals(1.35, placement.scale)
        assertEquals(CGSize(width = 512.0, height = 242.0), placement.size)
        assertEquals(14.0, placement.borderWidth)
        assertEquals(CGSize(width = 540.0, height = 270.0), placement.borderSize)
        assertPosition(CGPoint(x = 327.0, y = 486.0), placement.center)
        assertEquals(CGRect(x = 192.0, y = 216.0, width = 270.0, height = 540.0), placement.rect)
        assertEquals(
            CGRect(
                x = 14 * 400.0 / 540,
                y = 14 * 200.0 / 270,
                width = 400 - 28 * 400.0 / 540,
                height = 200 - 28 * 200.0 / 270,
            ),
            shape.visibleContentRegion(placement),
        )
        assertEquals(0.0f, shape.contentCornerRadiusPixels(placement))
    }

    @Test
    fun widgetShapeContentCornerRadiusGivesUniformBorderWidth() {
        var layout = layout(SettingsAlignment.topLeft)
        layout = layout.copy(size = 50.0)
        val shape = WidgetShape(
            contentRegion = CGRect(x = 0.0, y = 0.0, width = 400.0, height = 200.0),
            cornerRadius = 0.5f,
        )
        shape.borderWidth = 2.0
        val placement = shape.placement(layout, streamSize)
        assertEquals(24.0, placement.borderWidth)
        assertEquals(120.0f, shape.cornerRadiusPixels(placement.borderSize))
        assertEquals(96.0f, shape.contentCornerRadiusPixels(placement))
    }

    @Test
    fun widgetShapeApplySettings() {
        val shape = WidgetShape(contentRegion = CGRect(x = 100.0, y = 50.0, width = 400.0, height = 200.0))
        shape.apply(ShapeEffectSettings(cornerRadius = 0.5f, borderWidth = 2.0))
        assertEquals(CGRect(x = 100.0, y = 50.0, width = 400.0, height = 200.0), shape.contentRegion)
        assertEquals(2.0, shape.borderWidth)
        assertEquals(12.5f, shape.cornerRadiusPixels(CGSize(width = 200.0, height = 50.0)))
    }

    data class CropCase(
        val rotation: Double,
        val mirror: Boolean,
        val expected: CGRect,
    ) {
        val testDescription: String
            get() = "Rotation ${rotation.toInt()}${if (mirror) " mirrored" else ""}"
    }

    @Test
    fun widgetShapeCropIsAsSeenAfterRotationAndMirror() {
        for (testCase in listOf(
            CropCase(
                rotation = 0.0,
                mirror = false,
                expected = CGRect(x = 140.0, y = 150.0, width = 200.0, height = 50.0),
            ),
            CropCase(
                rotation = 0.0,
                mirror = true,
                expected = CGRect(x = 260.0, y = 150.0, width = 200.0, height = 50.0),
            ),
            CropCase(
                rotation = 90.0,
                mirror = false,
                expected = CGRect(x = 300.0, y = 130.0, width = 100.0, height = 100.0),
            ),
            CropCase(
                rotation = 90.0,
                mirror = true,
                expected = CGRect(x = 300.0, y = 70.0, width = 100.0, height = 100.0),
            ),
            CropCase(
                rotation = 180.0,
                mirror = false,
                expected = CGRect(x = 260.0, y = 100.0, width = 200.0, height = 50.0),
            ),
            CropCase(
                rotation = 270.0,
                mirror = false,
                expected = CGRect(x = 200.0, y = 70.0, width = 100.0, height = 100.0),
            ),
        )) {
            val shape = WidgetShape(
                contentRegion = CGRect(x = 100.0, y = 50.0, width = 400.0, height = 200.0),
                rotation = testCase.rotation,
            )
            shape.crop(SettingsWidgetLayoutCrop(x = 0.1, y = 0.5, width = 0.5, height = 0.25), testCase.mirror)
            val region = shape.contentRegion
            val expected = testCase.expected
            assertTrue(
                areEqual(
                    doubleArrayOf(region.minX, region.minY, region.width, region.height),
                    doubleArrayOf(expected.minX, expected.minY, expected.width, expected.height),
                    0.001,
                ),
            )
        }
    }

    @Test
    fun widgetShapePlacementOfCroppedContentFitsLayoutSize() {
        var layout = layout(SettingsAlignment.topLeft)
        layout = layout.copy(size = 40.0)
        val shape = WidgetShape(contentRegion = CGRect(x = 0.0, y = 0.0, width = 960.0, height = 540.0))
        shape.crop(SettingsWidgetLayoutCrop(x = 0.25, y = 0.0, width = 0.5, height = 1.0), false)
        assertEquals(CGRect(x = 192.0, y = 216.0, width = 384.0, height = 432.0), shape.placement(layout, streamSize).rect)
    }

    @Test
    fun coreImageCropKeepsCroppedContentAtOrigin() {
        val image = CIImage(color = CIColor.white).cropped(to = CGRect(x = 0.0, y = 0.0, width = 400.0, height = 200.0))
        val cropped = image.cropped(SettingsWidgetLayoutCrop(x = 0.1, y = 0.5, width = 0.5, height = 0.25), false)
        assertEquals(CGRect(x = 0.0, y = 0.0, width = 200.0, height = 50.0), cropped.extent)
    }

    @Test
    fun coreImageFullCropKeepsImage() {
        val image = CIImage(color = CIColor.white).cropped(to = CGRect(x = 0.0, y = 0.0, width = 400.0, height = 200.0))
        assertEquals(image.extent, image.cropped(SettingsWidgetLayoutCrop(), false).extent)
    }
}
