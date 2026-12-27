package com.moblin.android.view.controlbar.quickbutton.sceneeditor

import com.moblin.android.areEqual
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import com.moblin.android.videoeffects.layoutPosition
import com.moblin.android.videoeffects.layoutScale
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val canvasSize = CGSize(width = 1920.0, height = 1080.0)

private fun makeLayout(alignment: SettingsAlignment): SettingsWidgetLayout {
    var layout = SettingsWidgetLayout()
    layout = layout.copy(alignment = alignment)
    return layout
}

private fun isEqual(actual: CGPoint, expected: CGPoint): Boolean =
    areEqual(doubleArrayOf(actual.x, actual.y), doubleArrayOf(expected.x, expected.y), 0.001)

private fun isEqualLayout(actual: SettingsWidgetLayout, expected: SettingsWidgetLayout): Boolean =
    actual.alignment == expected.alignment &&
        areEqual(
            doubleArrayOf(
                actual.x,
                actual.y,
                actual.size,
                actual.crop.x,
                actual.crop.y,
                actual.crop.width,
                actual.crop.height,
            ),
            doubleArrayOf(
                expected.x,
                expected.y,
                expected.size,
                expected.crop.x,
                expected.crop.y,
                expected.crop.width,
                expected.crop.height,
            ),
            0.001,
        )

data class VideoSourceSizeCase(
    val testDescription: String,
    val size: CGSize,
    val rotation: Double = 0.0,
    val expected: CGSize,
)

@RunWith(RobolectricTestRunner::class)
class SceneEditorGeometrySuite {
    @Test
    fun videoSourceSizeFitsLayout() {
        val cases = listOf(
            VideoSourceSizeCase(
                testDescription = "Same aspect ratio as canvas",
                size = CGSize(width = 3840.0, height = 2160.0),
                expected = CGSize(width = 960.0, height = 540.0),
            ),
            VideoSourceSizeCase(
                testDescription = "Narrow window is limited by height",
                size = CGSize(width = 800.0, height = 1200.0),
                expected = CGSize(width = 360.0, height = 540.0),
            ),
            VideoSourceSizeCase(
                testDescription = "Wide window is limited by width",
                size = CGSize(width = 2000.0, height = 500.0),
                expected = CGSize(width = 960.0, height = 240.0),
            ),
            VideoSourceSizeCase(
                testDescription = "Quarter turn swaps width and height",
                size = CGSize(width = 2000.0, height = 500.0),
                rotation = 90.0,
                expected = CGSize(width = 135.0, height = 540.0),
            ),
            VideoSourceSizeCase(
                testDescription = "Quarter turn of canvas sized source is portrait",
                size = CGSize(width = 1920.0, height = 1080.0),
                rotation = 90.0,
                expected = CGSize(width = 303.75, height = 540.0),
            ),
        )
        for (testCase in cases) {
            var layout = SettingsWidgetLayout()
            layout = layout.copy(size = 50.0)
            val actual = sceneEditorVideoSourceSize(testCase.size, testCase.rotation, layout, canvasSize)
            assertEquals(testCase.expected.width, actual.width, 0.001)
            assertEquals(testCase.expected.height, actual.height, 0.001)
        }
    }

    @Test
    fun layoutPositionMatchesRect() {
        val rects = listOf(
            CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0),
            CGRect(x = 0.0, y = 780.0, width = 400.0, height = 300.0),
            CGRect(x = 1520.0, y = 0.0, width = 400.0, height = 300.0),
        )
        val alignments = listOf(
            SettingsAlignment.topLeft,
            SettingsAlignment.topRight,
            SettingsAlignment.bottomLeft,
            SettingsAlignment.bottomRight,
        )
        for (alignment in alignments) {
            for (rect in rects) {
                val layout = sceneEditorLayout(makeLayout(alignment), rect, canvasSize)
                assertEquals(alignment, layout.alignment)
                assertTrue(isEqual(layoutPosition(layout, rect.size, canvasSize), rect.origin))
                assertTrue(layout.x in 0.0..100.0)
                assertTrue(layout.y in 0.0..100.0)
            }
        }
    }

    @Test
    fun moveKeepsAlignment() {
        val rect = CGRect(x = 1500.0, y = 780.0, width = 400.0, height = 300.0)
        val layout = sceneEditorLayout(makeLayout(SettingsAlignment.topLeft), rect, canvasSize)
        assertEquals(SettingsAlignment.topLeft, layout.alignment)
        assertTrue(isEqual(layoutPosition(layout, rect.size, canvasSize), rect.origin))
    }

    @Test
    fun moveMatchesRect() {
        val rect = CGRect(x = 100.0, y = 200.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val layout = sceneEditorLayout(makeLayout(alignment), rect, canvasSize)
            assertEquals(alignment, layout.alignment)
            assertTrue(isEqual(layoutPosition(layout, rect.size, canvasSize), rect.origin))
        }
    }

    @Test
    fun moveToCenterGivesZeroCenterOffset() {
        val rect = CGRect(x = 760.0, y = 390.0, width = 400.0, height = 300.0)
        val layout = sceneEditorLayout(makeLayout(SettingsAlignment.center), rect, canvasSize)
        assertEquals(0.0, layout.x, 0.001)
        assertEquals(0.0, layout.y, 0.001)
    }

    @Test
    fun moveRightAndDownGivesPositiveCenterOffset() {
        val rect = CGRect(x = 952.0, y = 498.0, width = 400.0, height = 300.0)
        val layout = sceneEditorLayout(makeLayout(SettingsAlignment.center), rect, canvasSize)
        assertTrue(isEqual(CGPoint(x = layout.x, y = layout.y), CGPoint(x = 10.0, y = 10.0)))
    }

    @Test
    fun alignCenteredWidgetKeepsPosition() {
        val rect = CGRect(x = 760.0, y = 390.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val layout = sceneEditorLayout(makeLayout(SettingsAlignment.topLeft), rect, canvasSize)
            val aligned = sceneEditorAlignedLayout(layout, alignment, rect.size, canvasSize)
            assertEquals(alignment, aligned.alignment)
            assertTrue(aligned.size == layout.size)
            assertTrue(isEqual(layoutPosition(aligned, rect.size, canvasSize), rect.origin))
        }
    }

    @Test
    fun alignOffCenterWidgetKeepsPosition() {
        val rect = CGRect(x = 100.0, y = 150.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val layout = sceneEditorLayout(makeLayout(SettingsAlignment.bottomRight), rect, canvasSize)
            val aligned = sceneEditorAlignedLayout(layout, alignment, rect.size, canvasSize)
            assertEquals(alignment, aligned.alignment)
            assertTrue(isEqual(layoutPosition(aligned, rect.size, canvasSize), rect.origin))
        }
    }

    @Test
    fun alignFromCenterKeepsPosition() {
        val rect = CGRect(x = 100.0, y = 150.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val layout = sceneEditorLayout(makeLayout(SettingsAlignment.center), rect, canvasSize)
            val aligned = sceneEditorAlignedLayout(layout, alignment, rect.size, canvasSize)
            assertTrue(isEqual(layoutPosition(aligned, rect.size, canvasSize), rect.origin))
        }
    }

    @Test
    fun alignCornerWidgetKeepsPosition() {
        val sizes = listOf(CGSize(width = 400.0, height = 300.0), CGSize.zero)
        val alignments = listOf(
            SettingsAlignment.topLeft,
            SettingsAlignment.topRight,
            SettingsAlignment.bottomLeft,
            SettingsAlignment.bottomRight,
        )
        for (alignment in alignments) {
            for (size in sizes) {
                val rect = CGRect(origin = CGPoint(x = 100.0, y = 150.0), size = size)
                val layout = sceneEditorLayout(makeLayout(SettingsAlignment.bottomRight), rect, canvasSize)
                val aligned = sceneEditorAlignedLayout(layout, alignment, size, canvasSize)
                assertTrue(isEqual(layoutPosition(aligned, size, canvasSize), rect.origin))
            }
        }
    }

    @Test
    fun resizeKeepsAlignedPoint() {
        val rect = CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val fixed = sceneEditorFixedPoint(rect, alignment, alignment)
            val resized = sceneEditorResizedRect(rect, fixed, 1.5)
            assertTrue(isEqual(sceneEditorFixedPoint(resized, alignment, alignment), fixed))
            assertTrue(resized.size.width == 600.0 && resized.size.height == 450.0)
        }
    }

    @Test
    fun resizeFixedPointIsOppositeHandleUnlessCentered() {
        val cases = listOf(
            Triple(SettingsAlignment.topLeft, SettingsAlignment.bottomRight, CGPoint(x = 900.0, y = 600.0)),
            Triple(SettingsAlignment.topLeft, SettingsAlignment.topRight, CGPoint(x = 900.0, y = 300.0)),
            Triple(SettingsAlignment.bottomRight, SettingsAlignment.topLeft, CGPoint(x = 500.0, y = 300.0)),
            Triple(SettingsAlignment.topCenter, SettingsAlignment.bottomRight, CGPoint(x = 700.0, y = 600.0)),
            Triple(SettingsAlignment.leftCenter, SettingsAlignment.bottomRight, CGPoint(x = 900.0, y = 450.0)),
            Triple(SettingsAlignment.center, SettingsAlignment.topLeft, CGPoint(x = 700.0, y = 450.0)),
        )
        for ((alignment, anchor, expected) in cases) {
            val rect = CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0)
            assertTrue(isEqual(sceneEditorFixedPoint(rect, alignment, anchor), expected))
        }
    }

    @Test
    fun resizeFromAnyCornerKeepsOppositeCorner() {
        val anchors = listOf(
            SettingsAlignment.topLeft,
            SettingsAlignment.topRight,
            SettingsAlignment.bottomLeft,
            SettingsAlignment.bottomRight,
        )
        for (anchor in anchors) {
            val rect = CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0)
            val fixed = sceneEditorFixedPoint(rect, SettingsAlignment.topLeft, anchor)
            val resized = sceneEditorResizedRect(rect, fixed, 0.5)
            val layout = sceneEditorLayout(makeLayout(SettingsAlignment.topLeft), resized, canvasSize)
            val position = layoutPosition(layout, resized.size, canvasSize)
            val moved = CGRect(origin = position, size = resized.size)
            assertTrue(isEqual(sceneEditorFixedPoint(moved, SettingsAlignment.topLeft, anchor), fixed))
        }
    }

    @Test
    fun resizeWidthAndHeightKeepsAlignedPoint() {
        val rect = CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0)
        for (alignment in SettingsAlignment.entries) {
            val fixed = sceneEditorFixedPoint(rect, alignment, alignment)
            val resized = sceneEditorResizedRect(rect, fixed, 1.5, 0.5)
            assertTrue(isEqual(sceneEditorFixedPoint(resized, alignment, alignment), fixed))
            assertTrue(resized.size.width == 600.0 && resized.size.height == 150.0)
        }
    }

    @Test
    fun resizeAxisFactorFollowsHandleWithinLimits() {
        val cases = listOf(
            1100.0 to 1.5,
            700.0 to 0.5,
            5000.0 to 2.0,
            300.0 to 0.25,
        )
        for ((current, expected) in cases) {
            assertEquals(
                expected,
                sceneEditorResizeAxis(
                    900.0,
                    current,
                    500.0,
                    listOf(500.0, 900.0),
                    0.25..2.0,
                    1.0,
                    emptyList(),
                ).factor,
                0.001,
            )
        }
    }

    @Test
    fun resizeAxisSnapsEdgeToTarget() {
        val resize = sceneEditorResizeAxis(
            900.0,
            1103.0,
            500.0,
            listOf(500.0, 900.0),
            0.25..2.0,
            10.0,
            listOf(1100.0),
        )
        assertEquals(1.5, resize.factor, 0.001)
        assertTrue(resize.guide == 1100.0)
    }

    @Test
    fun handleIsOppositeAlignedCorner() {
        val rect = CGRect(x = 500.0, y = 300.0, width = 400.0, height = 300.0)
        assertTrue(isEqual(sceneEditorHandlePoint(rect, SettingsAlignment.topLeft), CGPoint(x = 900.0, y = 600.0)))
        assertTrue(isEqual(sceneEditorHandlePoint(rect, SettingsAlignment.topRight), CGPoint(x = 500.0, y = 600.0)))
        assertTrue(isEqual(sceneEditorHandlePoint(rect, SettingsAlignment.bottomLeft), CGPoint(x = 900.0, y = 300.0)))
        assertTrue(isEqual(sceneEditorHandlePoint(rect, SettingsAlignment.bottomRight), CGPoint(x = 500.0, y = 300.0)))
        assertTrue(isEqual(sceneEditorHandlePoint(rect, SettingsAlignment.center), CGPoint(x = 900.0, y = 600.0)))
    }

    @Test
    fun snapAxisKeepsWidgetTouchingCanvas() {
        val cases = listOf(
            Triple(-300.0, 400.0, -300.0),
            Triple(-500.0, 400.0, -400.0),
            Triple(1800.0, 400.0, 1800.0),
            Triple(2500.0, 400.0, 1920.0),
            Triple(300.0, 2000.0, 300.0),
        )
        for ((position, length, expected) in cases) {
            assertEquals(
                expected,
                sceneEditorSnapAxis(position, length, 1920.0, 10.0, emptyList()).position,
                0.001,
            )
        }
    }

    @Test
    fun snapAxisBoundsMatchLayoutBounds() {
        val size = CGSize(width = 400.0, height = 300.0)
        val alignments = listOf(
            SettingsAlignment.topLeft,
            SettingsAlignment.topRight,
            SettingsAlignment.bottomLeft,
            SettingsAlignment.bottomRight,
        )
        for (alignment in alignments) {
            val positions = listOf(CGPoint(x = -1000.0, y = -1000.0), CGPoint(x = 3000.0, y = 3000.0))
            for (position in positions) {
                val x = sceneEditorSnapAxis(position.x, size.width, 1920.0, 10.0, emptyList())
                val y = sceneEditorSnapAxis(position.y, size.height, 1080.0, 10.0, emptyList())
                val rect = CGRect(origin = CGPoint(x = x.position, y = y.position), size = size)
                val layout = sceneEditorLayout(makeLayout(alignment), rect, canvasSize)
                assertTrue(layout.x in -100.0..100.0)
                assertTrue(layout.y in -100.0..100.0)
            }
        }
    }

    @Test
    fun snapAxisSnapsToEdgesAndCenter() {
        assertEquals(0.0, sceneEditorSnapAxis(-5.0, 400.0, 1920.0, 10.0, emptyList()).position, 0.001)
        assertEquals(1520.0, sceneEditorSnapAxis(1525.0, 400.0, 1920.0, 10.0, emptyList()).position, 0.001)
        val center = sceneEditorSnapAxis(765.0, 400.0, 1920.0, 10.0, emptyList())
        assertEquals(760.0, center.position, 0.001)
        assertTrue(center.guide == 960.0)
        val unsized = sceneEditorSnapAxis(955.0, 0.0, 1920.0, 10.0, emptyList())
        assertEquals(960.0, unsized.position, 0.001)
        assertTrue(unsized.guide == 960.0)
    }

    @Test
    fun snapAxisSnapsToOtherWidgets() {
        val snap = sceneEditorSnapAxis(1003.0, 400.0, 1920.0, 10.0, listOf(1000.0))
        assertEquals(1000.0, snap.position, 0.001)
        assertTrue(snap.guide == 1000.0)
    }

    @Test
    fun tapSelectsTopWidget() {
        val small = UUID.randomUUID()
        val big = UUID.randomUUID()
        assertEquals(small, sceneEditorTapSelection(listOf(small, big), null, false))
        assertEquals(small, sceneEditorTapSelection(listOf(small, big), big, false))
        assertNull(sceneEditorTapSelection(emptyList(), big, false))
    }

    @Test
    fun tapOnSelectedInFrontDeselects() {
        val small = UUID.randomUUID()
        val big = UUID.randomUUID()
        assertNull(sceneEditorTapSelection(listOf(small, big), small, false))
        assertNull(sceneEditorTapSelection(listOf(big), big, false))
    }

    @Test
    fun tapAtSameLocationCycles() {
        val small = UUID.randomUUID()
        val medium = UUID.randomUUID()
        val big = UUID.randomUUID()
        val hits = listOf(small, medium, big)
        assertEquals(medium, sceneEditorTapSelection(hits, small, true))
        assertEquals(big, sceneEditorTapSelection(hits, medium, true))
        assertNull(sceneEditorTapSelection(hits, big, true))
        assertEquals(small, sceneEditorTapSelection(hits, null, true))
    }

    companion object {
        private val uncroppedRect = CGRect(x = 480.0, y = 270.0, width = 960.0, height = 540.0)
        private val croppedRect = CGRect(x = 720.0, y = 270.0, width = 480.0, height = 540.0)
    }

    @Test
    fun uncroppedRectContainsCroppedRectAtCrop() {
        val crop = SettingsWidgetLayoutCrop(x = 0.25, y = 0.5, width = 0.5, height = 0.25)
        val rect = sceneEditorUncroppedRect(CGRect(x = 200.0, y = 150.0, width = 200.0, height = 50.0), crop)
        assertEquals(100.0, rect.origin.x, 0.001)
        assertEquals(50.0, rect.origin.y, 0.001)
        assertEquals(400.0, rect.size.width, 0.001)
        assertEquals(200.0, rect.size.height, 0.001)
    }

    @Test
    fun croppedLayoutKeepsRemainingContentInPlace() {
        for (alignment in SettingsAlignment.entries) {
            val layout = sceneEditorCroppedLayout(makeLayout(alignment), croppedRect, uncroppedRect, canvasSize)
            assertTrue(isEqual(layoutPosition(layout, croppedRect.size, canvasSize), croppedRect.origin))
        }
    }

    @Test
    fun croppedLayoutKeepsContentScale() {
        val layout = sceneEditorCroppedLayout(makeLayout(SettingsAlignment.topLeft), croppedRect, uncroppedRect, canvasSize)
        assertEquals(
            1.0,
            layoutScale(layout, CGSize(width = 480.0, height = 540.0), canvasSize),
            0.001,
        )
    }

    @Test
    fun croppedLayoutCropIsFractionOfUncroppedRect() {
        val layout = sceneEditorCroppedLayout(makeLayout(SettingsAlignment.topLeft), croppedRect, uncroppedRect, canvasSize)
        assertEquals(SettingsWidgetLayoutCrop(x = 0.25, y = 0.0, width = 0.5, height = 1.0), layout.crop)
    }

    @Test
    fun uncroppingRestoresLayout() {
        for (alignment in SettingsAlignment.entries) {
            var original = makeLayout(alignment)
            original = original.copy(size = 50.0)
            original = sceneEditorLayout(original, uncroppedRect, canvasSize)
            val cropped = sceneEditorCroppedLayout(original, croppedRect, uncroppedRect, canvasSize)
            assertTrue(
                isEqualLayout(
                    sceneEditorCroppedLayout(cropped, uncroppedRect, uncroppedRect, canvasSize),
                    original,
                ),
            )
        }
    }

    @Test
    fun croppedLayoutLargerThanCanvasIsScaledDownToFullSize() {
        val rect = CGRect(x = 0.0, y = 0.0, width = 3840.0, height = 1080.0)
        val layout = sceneEditorCroppedLayout(makeLayout(SettingsAlignment.topLeft), rect, rect, canvasSize)
        assertTrue(layout.size == 100.0)
    }

    @Test
    fun cropEdgeStaysInsideUncroppedRectWithMinimumSize() {
        val cases = listOf(
            SceneEditorEdge.left to (480.0..1152.0),
            SceneEditorEdge.right to (768.0..1440.0),
            SceneEditorEdge.top to (270.0..783.0),
            SceneEditorEdge.bottom to (297.0..810.0),
        )
        for ((edge, expected) in cases) {
            val range = sceneEditorCropEdgeRange(croppedRect, uncroppedRect, canvasSize, edge)
            assertEquals(expected.start, range.start, 0.001)
            assertEquals(expected.endInclusive, range.endInclusive, 0.001)
        }
    }

    @Test
    fun cropEdgeDoesNotMakeWidgetLargerThanCanvas() {
        val rect = CGRect(x = 0.0, y = 0.0, width = 1000.0, height = 540.0)
        val uncroppedRect = CGRect(x = -1000.0, y = 0.0, width = 4000.0, height = 540.0)
        val range = sceneEditorCropEdgeRange(rect, uncroppedRect, canvasSize, SceneEditorEdge.right)
        assertEquals(200.0, range.start, 0.001)
        assertEquals(1920.0, range.endInclusive, 0.001)
    }

    @Test
    fun croppedRectMovesOnlyDraggedEdge() {
        val cases = listOf(
            SceneEditorEdge.left to CGRect(x = 800.0, y = 270.0, width = 400.0, height = 540.0),
            SceneEditorEdge.right to CGRect(x = 720.0, y = 270.0, width = 80.0, height = 540.0),
            SceneEditorEdge.top to CGRect(x = 720.0, y = 800.0, width = 480.0, height = 10.0),
            SceneEditorEdge.bottom to CGRect(x = 720.0, y = 270.0, width = 480.0, height = 530.0),
        )
        for ((edge, expected) in cases) {
            val actual = sceneEditorCroppedRect(croppedRect, edge, 800.0)
            assertTrue(isEqual(actual.origin, expected.origin))
            assertEquals(expected.size.width, actual.size.width, 0.001)
            assertEquals(expected.size.height, actual.size.height, 0.001)
        }
    }

    @Test
    fun cropEdgeSnapsToCloseTarget() {
        val snap = sceneEditorSnapEdge(957.0, 480.0..1152.0, 4.0, listOf(100.0, 960.0))
        assertEquals(960.0, snap.position, 0.001)
        assertTrue(snap.guide == 960.0)
    }

    @Test
    fun cropEdgeDoesNotSnapToTargetOutsideRange() {
        val snap = sceneEditorSnapEdge(1151.0, 480.0..1152.0, 4.0, listOf(1153.0))
        assertEquals(1151.0, snap.position, 0.001)
        assertNull(snap.guide)
    }

    @Test
    fun cropEdgeIsClampedToRange() {
        assertEquals(1152.0, sceneEditorSnapEdge(2000.0, 480.0..1152.0, 4.0, emptyList()).position, 0.001)
    }

    @Test
    fun croppedEdgesAreEdgesInsideContent() {
        val cases = listOf(
            SettingsWidgetLayoutCrop() to emptyList<SceneEditorEdge>(),
            SettingsWidgetLayoutCrop(x = 0.1, y = 0.0, width = 0.9, height = 1.0) to listOf(SceneEditorEdge.left),
            SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 0.9, height = 1.0) to listOf(SceneEditorEdge.right),
            SettingsWidgetLayoutCrop(x = 0.0, y = 0.1, width = 1.0, height = 0.9) to listOf(SceneEditorEdge.top),
            SettingsWidgetLayoutCrop(x = 0.0, y = 0.0, width = 1.0, height = 0.9) to listOf(SceneEditorEdge.bottom),
            SettingsWidgetLayoutCrop(x = 0.1, y = 0.1, width = 0.8, height = 0.8) to listOf(
                SceneEditorEdge.left,
                SceneEditorEdge.right,
                SceneEditorEdge.top,
                SceneEditorEdge.bottom,
            ),
        )
        for ((crop, expected) in cases) {
            assertEquals(expected, sceneEditorCroppedEdges(crop))
        }
    }
}
