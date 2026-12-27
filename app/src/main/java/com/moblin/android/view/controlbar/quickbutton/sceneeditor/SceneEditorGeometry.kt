package com.moblin.android.view.controlbar.quickbutton.sceneeditor

import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import com.moblin.android.videoeffects.WidgetShape
import com.moblin.android.videoeffects.layoutPosition
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class SceneEditorSnap(var position: Double, var guide: Double? = null)

fun sceneEditorSnapAxis(
    position: Double,
    length: Double,
    total: Double,
    threshold: Double,
    targets: List<Double>,
): SceneEditorSnap {
    val positions: ClosedFloatingPointRange<Double> = -length..total
    val clampedPosition = position.coerceIn(positions)
    val candidates = mutableListOf(
        SceneEditorSnap(position = 0.0),
        SceneEditorSnap(position = total - length),
        SceneEditorSnap(position = (total - length) / 2, guide = total / 2),
    )
    for (target in targets) {
        for (anchor in listOf(0.0, length / 2, length)) {
            candidates.add(SceneEditorSnap(position = target - anchor, guide = target))
        }
    }
    val closest = candidates
        .filter { positions.contains(it.position) }
        .minByOrNull { abs(it.position - clampedPosition) }
    if (closest != null && abs(closest.position - clampedPosition) < threshold) {
        return closest
    }
    return SceneEditorSnap(position = clampedPosition)
}

data class SceneEditorResizeSnap(val factor: Double, val distance: Double, val guide: Double)

fun sceneEditorSnapResizeAxis(
    edges: List<Double>,
    fixed: Double,
    factor: Double,
    factors: ClosedFloatingPointRange<Double>,
    threshold: Double,
    targets: List<Double>,
): SceneEditorResizeSnap? {
    var closest: SceneEditorResizeSnap? = null
    for (edge in edges) {
        if (abs(edge - fixed) <= 1) {
            continue
        }
        for (target in targets) {
            val snapFactor = (target - fixed) / (edge - fixed)
            val distance = abs(snapFactor - factor)
            if (distance < threshold &&
                factors.contains(snapFactor) &&
                distance < (closest?.distance ?: Double.POSITIVE_INFINITY) - 1e-9
            ) {
                closest = SceneEditorResizeSnap(factor = snapFactor, distance = distance, guide = target)
            }
        }
    }
    return closest
}

data class SceneEditorAxisResize(var factor: Double, var guide: Double? = null)

fun sceneEditorResizeAxis(
    start: Double,
    current: Double,
    fixed: Double,
    edges: List<Double>,
    factors: ClosedFloatingPointRange<Double>,
    threshold: Double,
    targets: List<Double>,
): SceneEditorAxisResize {
    val startDistance = abs(start - fixed)
    if (startDistance <= 1) {
        return SceneEditorAxisResize(factor = 1.0)
    }
    val factor = ((current - fixed) / (start - fixed)).coerceIn(factors)
    val snap = sceneEditorSnapResizeAxis(
        edges,
        fixed,
        factor,
        factors,
        threshold / startDistance,
        targets,
    ) ?: return SceneEditorAxisResize(factor = factor)
    return SceneEditorAxisResize(factor = snap.factor, guide = snap.guide)
}

fun sceneEditorHandlePoint(rect: CGRect, alignment: SettingsAlignment): CGPoint {
    return CGPoint(
        x = if (alignment.mirrorPositionHorizontally()) rect.minX else rect.maxX,
        y = if (alignment.mirrorPositionVertically()) rect.minY else rect.maxY,
    )
}

fun sceneEditorFixedPoint(
    rect: CGRect,
    alignment: SettingsAlignment,
    anchor: SettingsAlignment,
): CGPoint {
    return CGPoint(
        x = if (alignment.isHorizontalCenter()) {
            rect.midX
        } else if (anchor.isLeft()) {
            rect.minX
        } else {
            rect.maxX
        },
        y = if (alignment.isVerticalCenter()) {
            rect.midY
        } else if (anchor.isTop()) {
            rect.minY
        } else {
            rect.maxY
        },
    )
}

fun sceneEditorResizedRect(rect: CGRect, fixed: CGPoint, factor: Double): CGRect {
    return sceneEditorResizedRect(rect, fixed, factor, factor)
}

fun sceneEditorResizedRect(
    rect: CGRect,
    fixed: CGPoint,
    factorX: Double,
    factorY: Double,
): CGRect {
    return CGRect(
        x = fixed.x + (rect.minX - fixed.x) * factorX,
        y = fixed.y + (rect.minY - fixed.y) * factorY,
        width = rect.width * factorX,
        height = rect.height * factorY,
    )
}

enum class SceneEditorEdge {
    left,
    right,
    top,
    bottom;

    fun isHorizontal(): Boolean {
        return this == left || this == right
    }
}

fun sceneEditorEdgePoint(rect: CGRect, edge: SceneEditorEdge): CGPoint {
    return when (edge) {
        SceneEditorEdge.left -> CGPoint(x = rect.minX, y = rect.midY)
        SceneEditorEdge.right -> CGPoint(x = rect.maxX, y = rect.midY)
        SceneEditorEdge.top -> CGPoint(x = rect.midX, y = rect.minY)
        SceneEditorEdge.bottom -> CGPoint(x = rect.midX, y = rect.maxY)
    }
}

fun sceneEditorEdgeLine(rect: CGRect, edge: SceneEditorEdge): Pair<CGPoint, CGPoint> {
    return when (edge) {
        SceneEditorEdge.left -> Pair(
            CGPoint(x = rect.minX, y = rect.minY),
            CGPoint(x = rect.minX, y = rect.maxY),
        )
        SceneEditorEdge.right -> Pair(
            CGPoint(x = rect.maxX, y = rect.minY),
            CGPoint(x = rect.maxX, y = rect.maxY),
        )
        SceneEditorEdge.top -> Pair(
            CGPoint(x = rect.minX, y = rect.minY),
            CGPoint(x = rect.maxX, y = rect.minY),
        )
        SceneEditorEdge.bottom -> Pair(
            CGPoint(x = rect.minX, y = rect.maxY),
            CGPoint(x = rect.maxX, y = rect.maxY),
        )
    }
}

fun sceneEditorCroppedEdges(crop: SettingsWidgetLayoutCrop): List<SceneEditorEdge> {
    return SceneEditorEdge.entries.filter { edge ->
        when (edge) {
            SceneEditorEdge.left -> crop.x > 0.0001
            SceneEditorEdge.right -> crop.x + crop.width < 0.9999
            SceneEditorEdge.top -> crop.y > 0.0001
            SceneEditorEdge.bottom -> crop.y + crop.height < 0.9999
        }
    }
}

fun sceneEditorUncroppedRect(rect: CGRect, crop: SettingsWidgetLayoutCrop): CGRect {
    val width = rect.width / crop.width
    val height = rect.height / crop.height
    return CGRect(
        x = rect.minX - crop.x * width,
        y = rect.minY - crop.y * height,
        width = width,
        height = height,
    )
}

fun sceneEditorCropEdgeRange(
    rect: CGRect,
    uncroppedRect: CGRect,
    canvasSize: CGSize,
    edge: SceneEditorEdge,
): ClosedFloatingPointRange<Double> {
    val minimumWidth = min(0.05 * uncroppedRect.width, rect.width)
    val minimumHeight = min(0.05 * uncroppedRect.height, rect.height)
    val limits: Pair<Double, Double> = when (edge) {
        SceneEditorEdge.left -> Pair(
            max(uncroppedRect.minX, rect.maxX - canvasSize.width),
            rect.maxX - minimumWidth,
        )
        SceneEditorEdge.right -> Pair(
            rect.minX + minimumWidth,
            min(uncroppedRect.maxX, rect.minX + canvasSize.width),
        )
        SceneEditorEdge.top -> Pair(
            max(uncroppedRect.minY, rect.maxY - canvasSize.height),
            rect.maxY - minimumHeight,
        )
        SceneEditorEdge.bottom -> Pair(
            rect.minY + minimumHeight,
            min(uncroppedRect.maxY, rect.minY + canvasSize.height),
        )
    }
    return min(limits.first, limits.second)..max(limits.first, limits.second)
}

fun sceneEditorSnapEdge(
    position: Double,
    positions: ClosedFloatingPointRange<Double>,
    threshold: Double,
    targets: List<Double>,
): SceneEditorSnap {
    val clampedPosition = position.coerceIn(positions)
    val closest = targets
        .filter { positions.contains(it) }
        .minByOrNull { abs(it - clampedPosition) }
    if (closest != null && abs(closest - clampedPosition) < threshold) {
        return SceneEditorSnap(position = closest, guide = closest)
    }
    return SceneEditorSnap(position = clampedPosition)
}

fun sceneEditorCroppedRect(rect: CGRect, edge: SceneEditorEdge, position: Double): CGRect {
    return when (edge) {
        SceneEditorEdge.left -> CGRect(
            x = position,
            y = rect.minY,
            width = rect.maxX - position,
            height = rect.height,
        )
        SceneEditorEdge.right -> CGRect(
            x = rect.minX,
            y = rect.minY,
            width = position - rect.minX,
            height = rect.height,
        )
        SceneEditorEdge.top -> CGRect(
            x = rect.minX,
            y = position,
            width = rect.width,
            height = rect.maxY - position,
        )
        SceneEditorEdge.bottom -> CGRect(
            x = rect.minX,
            y = rect.minY,
            width = rect.width,
            height = position - rect.minY,
        )
    }
}

private fun layoutOffsetFromPosition(
    position: Double,
    size: Double,
    streamSize: Double,
    isCenter: Boolean,
    isNear: Boolean,
): Double {
    return if (isCenter) {
        (position + size / 2 - streamSize / 2) * 100 / streamSize
    } else if (isNear) {
        position * 100 / streamSize
    } else {
        (streamSize - position - size) * 100 / streamSize
    }
}

fun sceneEditorLayout(
    layout: SettingsWidgetLayout,
    rect: CGRect,
    canvasSize: CGSize,
): SettingsWidgetLayout {
    val alignment = layout.alignment
    return layout.copy(
        x = layoutOffsetFromPosition(
            rect.minX,
            rect.width,
            canvasSize.width,
            alignment.isHorizontalCenter(),
            alignment.isLeft(),
        ),
        y = layoutOffsetFromPosition(
            rect.minY,
            rect.height,
            canvasSize.height,
            alignment.isVerticalCenter(),
            alignment.isTop(),
        ),
    )
}

fun sceneEditorCroppedLayout(
    layout: SettingsWidgetLayout,
    rect: CGRect,
    uncroppedRect: CGRect,
    canvasSize: CGSize,
): SettingsWidgetLayout {
    val x = ((rect.minX - uncroppedRect.minX) / uncroppedRect.width).coerceIn(0.0, 1.0)
    val y = ((rect.minY - uncroppedRect.minY) / uncroppedRect.height).coerceIn(0.0, 1.0)
    val size = 100 * max(rect.width / canvasSize.width, rect.height / canvasSize.height)
    val newLayout = layout.copy(
        crop = SettingsWidgetLayoutCrop(
            x = x,
            y = y,
            width = min(rect.width / uncroppedRect.width, 1 - x),
            height = min(rect.height / uncroppedRect.height, 1 - y),
        ),
        size = size.coerceIn(1.0, 100.0),
    )
    val fixed = sceneEditorFixedPoint(rect, newLayout.alignment, newLayout.alignment)
    return sceneEditorLayout(rect = rect, layout = newLayout, canvasSize = canvasSize)
        .let { sceneEditorLayout(newLayout, sceneEditorResizedRect(rect, fixed, newLayout.size / size), canvasSize) }
}

fun sceneEditorAlignedLayout(
    layout: SettingsWidgetLayout,
    alignment: SettingsAlignment,
    size: CGSize,
    canvasSize: CGSize,
): SettingsWidgetLayout {
    val rect = CGRect(
        origin = layoutPosition(layout = layout, size = size, streamSize = canvasSize),
        size = size,
    )
    val newLayout = layout.copy(alignment = alignment)
    return sceneEditorLayout(newLayout, rect, canvasSize)
}

fun sceneEditorVideoSourceSize(
    size: CGSize,
    rotation: Double,
    layout: SettingsWidgetLayout,
    canvasSize: CGSize,
): CGSize {
    val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = size))
    shape.rotation = rotation
    return shape.unsnappedSize(layout = layout, streamSize = canvasSize)
}

fun sceneEditorTapSelection(hitIds: List<UUID>, selectedId: UUID?, sameLocation: Boolean): UUID? {
    val index = hitIds.indexOfFirst { it == selectedId }
    if (index < 0) {
        return hitIds.firstOrNull()
    }
    return if (sameLocation) {
        if (index + 1 < hitIds.size) hitIds[index + 1] else null
    } else {
        if (index == 0) null else hitIds.firstOrNull()
    }
}
