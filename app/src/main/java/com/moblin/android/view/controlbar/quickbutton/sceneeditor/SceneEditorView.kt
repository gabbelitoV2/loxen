package com.moblin.android.view.controlbar.quickbutton.sceneeditor

import com.moblin.android.various.settings.SettingsCamera
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.localized
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.ButtonRole
import com.moblin.android.platform.swiftui.ConfirmationDialog
import com.moblin.android.platform.swiftui.LocalTint
import com.moblin.android.platform.swiftui.NavigationStack
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Visibility
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.view.CloseButtonView
import com.moblin.android.view.settings.scenes.scene.SceneSettingsView
import com.moblin.android.view.settings.scenes.scene.SceneWidgetSettingsView
import com.moblin.android.view.settings.scenes.scene.SceneWizardSheetView
import com.moblin.android.view.settings.scenes.widgets.widget.WidgetWizardSheetView
import com.moblin.android.view.settings.settingsHalfWidth
import com.moblin.android.view.stream.StreamPreviewView
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.moblin.android.view.utils.IconAndTextView
import com.moblin.android.view.utils.DraggableItemPrefixView
import com.moblin.android.platform.swiftui.ReorderableList
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.move
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.Orientation
import com.moblin.android.various.model.SceneEditor
import com.moblin.android.various.model.SceneSelector
import com.moblin.android.various.model.StreamOverlay
import com.moblin.android.various.model.WidgetOutline
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneCameraPosition
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.flow.MutableStateFlow
import com.moblin.android.LocalModel
import com.moblin.android.various.model.addableWidgets
import com.moblin.android.various.model.appendWidgetToScene
import com.moblin.android.various.model.deleteScene
import com.moblin.android.various.model.deleteWidget
import com.moblin.android.various.model.isLastEnabledScene
import com.moblin.android.various.model.sceneEditorIsSceneLive
import com.moblin.android.various.model.sceneEditorSwitchToSceneChanged
import com.moblin.android.various.model.scenesChanged
import com.moblin.android.various.model.sceneEditorCanMoveWidgetInDrawOrder
import com.moblin.android.various.model.sceneEditorCropWidget
import com.moblin.android.various.model.sceneEditorLayoutChangeEnded
import com.moblin.android.various.model.sceneEditorLayoutChangeStarted
import com.moblin.android.various.model.sceneEditorMoveWidget
import com.moblin.android.various.model.sceneEditorMoveWidgetInDrawOrder
import com.moblin.android.various.model.sceneEditorPresentationChanged
import com.moblin.android.various.model.sceneEditorRemoveWidget
import com.moblin.android.various.model.sceneEditorResizeWidget
import com.moblin.android.various.model.sceneEditorResizeWidgetWidthAndHeight
import com.moblin.android.various.model.sceneEditorScene
import com.moblin.android.various.model.sceneEditorSelectScene
import com.moblin.android.various.model.sceneEditorToggleSceneEnabled
import com.moblin.android.various.model.sceneEditorToggleWidgetEnabled
import com.moblin.android.various.model.sceneEditorUndo
import com.moblin.android.various.settings.SettingsMirrorFrontCamera
import com.moblin.android.various.settings.widgetLayoutWidthAndHeightRange
import com.moblin.android.videoeffects.toPixels

private fun widgetOutlineViewRect(rect: CGRect, canvasSize: CGSize, mirror: Boolean, size: CGSize): CGRect {
    val scale = canvasSize.width / size.width
    val x = if (mirror) canvasSize.width - rect.maxX else rect.minX
    return CGRect(
        x = x / scale,
        y = rect.minY / scale,
        width = rect.width / scale,
        height = rect.height / scale,
    )
}

@Composable
private fun KeepInsideLayout(position: CGPoint, size: CGSize, content: @Composable () -> Unit) {
    Layout(
        content = content,
        modifier = Modifier.size(size.width.dp, size.height.dp),
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val px = position.x.dp.roundToPx()
        val py = position.y.dp.roundToPx()
        layout(width, height) {
            placeables.forEach { placeable ->
                val maxX = max(width - placeable.width, 0)
                val maxY = max(height - placeable.height, 0)
                placeable.place(px.coerceIn(0, maxX), py.coerceIn(0, maxY))
            }
        }
    }
}

@Composable
private fun WidgetOutlineLabelView(widget: SettingsWidget, selected: Boolean = false, color: Color? = null) {
    val backgroundColor = if (selected) {
        formPalette().accent
    } else {
        color?.copy(alpha = 0.8f) ?: Color.Black.copy(alpha = 0.6f)
    }
    Row(
        modifier = Modifier
            .wrapContentSize(unbounded = true)
            .clip(RoundedCornerShape(3.dp))
            .background(backgroundColor)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SystemImage(name = widget.image(), fontSize = 13.sp)
        Text(
            text = widget.name,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun sceneEditorSceneWidgetColors(outlines: List<WidgetOutline>, database: Database): Map<UUID, Color> {
    val palette = listOf(
        Color(0xFF34C759),
        Color(0xFFFF2D55),
        Color(0xFFAF52DE),
        Color(0xFF00C7BE),
        Color(0xFFA2845E),
        Color(0xFF5856D6),
    )
    val sceneIndexes = mutableMapOf<UUID, Int>()
    database.scenes.forEachIndexed { index, scene ->
        if (sceneIndexes[scene.id] == null) {
            sceneIndexes[scene.id] = index
        }
    }
    val widgetIndexes = mutableMapOf<UUID, Int>()
    database.widgets.forEachIndexed { index, widget ->
        if (widgetIndexes[widget.id] == null) {
            widgetIndexes[widget.id] = index
        }
    }
    fun order(outline: WidgetOutline): Pair<Int, Int> = Pair(
        sceneIndexes[outline.scene.id] ?: Int.MAX_VALUE,
        widgetIndexes[outline.widget.id] ?: Int.MAX_VALUE,
    )
    val sceneWidgetOutlines = outlines
        .filter { it.widget.type == SettingsWidgetType.scene }
        .sortedWith(compareBy({ order(it).first }, { order(it).second }))
    val colors = mutableMapOf<UUID, Color>()
    sceneWidgetOutlines.forEachIndexed { index, outline ->
        colors[outline.sceneWidget.id] = palette[index % palette.size]
    }
    return colors
}

private fun sceneEditorSceneWidgetColor(outline: WidgetOutline, colors: Map<UUID, Color>): Color? {
    if (outline.widget.type == SettingsWidgetType.scene) {
        return colors[outline.sceneWidget.id]
    }
    return outline.parentSceneWidgetId?.let { colors[it] }
}

private data class SceneWidgetLabelRow(val row: Int, val depth: Int)

private fun sceneWidgetLabelRows(outlines: List<WidgetOutline>): Map<UUID, SceneWidgetLabelRow> {
    val sceneWidgetOutlines = outlines.filter { it.widget.type == SettingsWidgetType.scene }
    val rows = mutableMapOf<UUID, SceneWidgetLabelRow>()
    fun addRows(outlines: List<WidgetOutline>, depth: Int) {
        for (outline in outlines.reversed()) {
            if (rows[outline.id] == null) {
                rows[outline.id] = SceneWidgetLabelRow(row = rows.size, depth = depth)
                addRows(
                    sceneWidgetOutlines.filter { it.parentSceneWidgetId == outline.sceneWidget.id },
                    depth + 1,
                )
            }
        }
    }
    addRows(sceneWidgetOutlines.filter { it.parentSceneWidgetId == null }, 0)
    addRows(sceneWidgetOutlines, 0)
    return rows
}

private enum class SceneEditorEditMode {
    move,
    resize,
    crop,
}

private data class SceneEditorEdit(
    val outline: WidgetOutline,
    val mode: SceneEditorEditMode,
    val anchor: SettingsAlignment,
    val startSize: Double,
    val rect: CGRect,
    val guideX: Double? = null,
    val guideY: Double? = null,
    val edge: SceneEditorEdge = SceneEditorEdge.left,
    val uncroppedRect: CGRect = CGRect.zero,
    val startTranslation: CGSize? = null,
)

private class SceneEditorSelection {
    val showingSettings = MutableStateFlow(false)
    val sceneWidgetIdFlow = MutableStateFlow<UUID?>(null)

    var sceneWidgetId: UUID?
        get() = sceneWidgetIdFlow.value
        set(value) {
            sceneWidgetIdFlow.value = value
        }
}

private fun distance(first: CGPoint, second: CGPoint): Double =
    hypot(first.x - second.x, first.y - second.y)

@Composable
private fun SceneEditorCanvasView(
    model: Model = LocalModel.current,
    sceneEditor: SceneEditor,
    mirror: Boolean,
    size: CGSize,
    selection: SceneEditorSelection,
) {
    val palette = formPalette()
    val allOutlines by sceneEditor.outlines.collectAsState()
    val canvasSize by sceneEditor.canvasSize.collectAsState()
    val selectedId by selection.sceneWidgetIdFlow.collectAsState()
    var edit by remember { mutableStateOf<SceneEditorEdit?>(null) }
    var lastTapLocation by remember { mutableStateOf<CGPoint?>(null) }

    val scale = if (size.width != 0.0) canvasSize.width / size.width else 1.0
    val snapThreshold = 4 * scale
    val selectedOutline = allOutlines.firstOrNull { it.id == selectedId }
    val selectedFill = palette.accent.copy(alpha = 0.25f)
    val sceneColors = sceneEditorSceneWidgetColors(allOutlines, model.database)
    val labelRows = sceneWidgetLabelRows(allOutlines)

    fun viewRect(rect: CGRect): CGRect = widgetOutlineViewRect(rect, canvasSize, mirror, size)

    fun viewPoint(point: CGPoint): CGPoint = viewRect(CGRect(point.x, point.y, 0.0, 0.0)).origin

    fun canvasDelta(translation: CGSize): CGSize = CGSize(
        width = translation.width * scale * (if (mirror) -1 else 1),
        height = translation.height * scale,
    )

    fun editDelta(currentEdit: SceneEditorEdit, translation: CGSize): Pair<CGSize, SceneEditorEdit> {
        var updated = currentEdit
        if (updated.startTranslation == null && (translation.width != 0.0 || translation.height != 0.0)) {
            updated = updated.copy(startTranslation = translation)
        }
        val start = updated.startTranslation ?: translation
        return canvasDelta(
            CGSize(
                width = translation.width - start.width,
                height = translation.height - start.height,
            ),
        ) to updated
    }

    fun currentRect(outline: WidgetOutline): CGRect {
        val currentEdit = edit
        if (currentEdit != null && currentEdit.outline.id == outline.id) {
            return currentEdit.rect
        }
        return outline.rect
    }

    fun hitRect(outline: WidgetOutline): CGRect {
        val rect = viewRect(outline.rect)
        if (outline.sized) {
            return rect.insetBy(
                dx = min(0.0, (rect.width - 44) / 2),
                dy = min(0.0, (rect.height - 44) / 2),
            )
        }
        val alignment = outline.alignment
        val width = 120.0
        val height = 60.0
        val x = if (alignment.isHorizontalCenter()) {
            rect.minX - width / 2
        } else if (alignment.isLeft() != mirror) {
            rect.minX - 22
        } else {
            rect.minX - width + 22
        }
        val y = if (alignment.isVerticalCenter()) {
            rect.minY - height / 2
        } else if (alignment.isTop()) {
            rect.minY - 22
        } else {
            rect.minY - height + 22
        }
        return CGRect(x = x, y = y, width = width, height = height)
    }

    fun outlinesAt(location: CGPoint): List<WidgetOutline> {
        val rows = labelRows
        val outlines = allOutlines
        return outlines
            .mapIndexed { index, outline ->
                Triple(outline, hitRect(outline), rows[outline.id]?.row ?: (outlines.size - index))
            }
            .filter { it.second.contains(location) }
            .sortedWith(compareBy({ it.second.width * it.second.height }, { it.third }))
            .map { it.first }
    }

    fun selectOutline(location: CGPoint) {
        val sameLocation = lastTapLocation?.let { distance(it, location) < 10 } ?: false
        lastTapLocation = location
        selection.sceneWidgetId = sceneEditorTapSelection(
            hitIds = outlinesAt(location).map { it.id },
            selectedId = selectedId,
            sameLocation = sameLocation,
        )
    }

    fun isResizable(outline: WidgetOutline): Boolean =
        outline.sized && (outline.widget.hasSize() || outline.widget.hasWidthAndHeight())

    fun startEdit(outline: WidgetOutline, mode: SceneEditorEditMode, anchor: SettingsAlignment) {
        edit = SceneEditorEdit(
            outline = outline,
            mode = mode,
            anchor = anchor,
            startSize = outline.sceneWidget.layout.size,
            rect = outline.rect,
        )
        model.sceneEditorLayoutChangeStarted(sceneWidget = outline.sceneWidget)
    }

    fun endEdit() {
        model.sceneEditorLayoutChangeEnded()
        edit = null
    }

    fun snapTargetsX(outline: WidgetOutline): List<Double> =
        if (outline.sized) listOf(outline.rect.minX, outline.rect.midX, outline.rect.maxX) else listOf(outline.rect.minX)

    fun snapTargetsY(outline: WidgetOutline): List<Double> =
        if (outline.sized) listOf(outline.rect.minY, outline.rect.midY, outline.rect.maxY) else listOf(outline.rect.minY)

    fun isTap(translation: CGSize): Boolean = hypot(translation.width, translation.height) < 2

    fun moveChanged(translation: CGSize) {
        if (edit == null) {
            if (isTap(translation)) {
                return
            }
            val outline = selectedOutline ?: return
            if (!outline.widget.hasPosition()) {
                return
            }
            startEdit(outline, SceneEditorEditMode.move, outline.alignment)
        }
        var currentEdit = edit ?: return
        if (currentEdit.mode != SceneEditorEditMode.move) {
            return
        }
        val (delta, updatedEdit) = editDelta(currentEdit, translation)
        currentEdit = updatedEdit
        val rect = currentEdit.outline.rect
        val position = CGPoint(x = rect.minX + delta.width, y = rect.minY + delta.height)
        val others = allOutlines.filter { it.id != currentEdit.outline.id }
        val x = sceneEditorSnapAxis(
            position = position.x,
            length = rect.width,
            total = canvasSize.width,
            threshold = snapThreshold,
            targets = others.flatMap { snapTargetsX(it) },
        )
        val y = sceneEditorSnapAxis(
            position = position.y,
            length = rect.height,
            total = canvasSize.height,
            threshold = snapThreshold,
            targets = others.flatMap { snapTargetsY(it) },
        )
        currentEdit = currentEdit.copy(
            rect = currentEdit.rect.copy(x = x.position, y = y.position),
            guideX = x.guide,
            guideY = y.guide,
        )
        edit = currentEdit
        model.sceneEditorMoveWidget(sceneWidget = currentEdit.outline.sceneWidget, rect = currentEdit.rect)
    }

    fun resize(factor: Double) {
        var currentEdit = edit ?: return
        if (currentEdit.mode != SceneEditorEditMode.resize) {
            return
        }
        val rect = currentEdit.outline.rect
        val fixed = sceneEditorFixedPoint(rect, currentEdit.outline.alignment, currentEdit.anchor)
        val factors = (1 / currentEdit.startSize)..(100 / currentEdit.startSize)
        var newFactor = factor.coerceIn(factors)
        val others = allOutlines.filter { it.id != currentEdit.outline.id }
        val threshold = snapThreshold / distance(sceneEditorHandlePoint(rect, currentEdit.anchor), fixed)
        val x = sceneEditorSnapResizeAxis(
            edges = listOf(rect.minX, rect.maxX, rect.midX),
            fixed = fixed.x,
            factor = newFactor,
            factors = factors,
            threshold = threshold,
            targets = listOf(0.0, canvasSize.width / 2, canvasSize.width) + others.flatMap { snapTargetsX(it) },
        )
        val y = sceneEditorSnapResizeAxis(
            edges = listOf(rect.minY, rect.maxY, rect.midY),
            fixed = fixed.y,
            factor = newFactor,
            factors = factors,
            threshold = threshold,
            targets = listOf(0.0, canvasSize.height / 2, canvasSize.height) + others.flatMap { snapTargetsY(it) },
        )
        currentEdit = currentEdit.copy(guideX = null, guideY = null)
        if (x != null && x.distance < (y?.distance ?: Double.POSITIVE_INFINITY)) {
            newFactor = x.factor
            currentEdit = currentEdit.copy(guideX = x.guide)
        } else if (y != null) {
            newFactor = y.factor
            currentEdit = currentEdit.copy(guideY = y.guide)
        }
        currentEdit = currentEdit.copy(rect = sceneEditorResizedRect(rect, fixed, newFactor))
        edit = currentEdit
        model.sceneEditorResizeWidget(
            sceneWidget = currentEdit.outline.sceneWidget,
            size = currentEdit.startSize * newFactor,
            rect = currentEdit.rect,
        )
    }

    fun widthAndHeightFactors(length: Double, total: Double): ClosedFloatingPointRange<Double> {
        val range = widgetLayoutWidthAndHeightRange
        return (toPixels(range.start, total) / length)..(toPixels(range.endInclusive, total) / length)
    }

    fun resizeWidthAndHeight(start: CGPoint, current: CGPoint) {
        var currentEdit = edit ?: return
        if (currentEdit.mode != SceneEditorEditMode.resize) {
            return
        }
        val rect = currentEdit.outline.rect
        if (!(rect.width > 0 && rect.height > 0)) {
            return
        }
        val fixed = sceneEditorFixedPoint(rect, currentEdit.outline.alignment, currentEdit.anchor)
        val others = allOutlines.filter { it.id != currentEdit.outline.id }
        val x = sceneEditorResizeAxis(
            start = start.x,
            current = current.x,
            fixed = fixed.x,
            edges = listOf(rect.minX, rect.maxX, rect.midX),
            factors = widthAndHeightFactors(rect.width, canvasSize.width),
            threshold = snapThreshold,
            targets = listOf(0.0, canvasSize.width / 2, canvasSize.width) + others.flatMap { snapTargetsX(it) },
        )
        val y = sceneEditorResizeAxis(
            start = start.y,
            current = current.y,
            fixed = fixed.y,
            edges = listOf(rect.minY, rect.maxY, rect.midY),
            factors = widthAndHeightFactors(rect.height, canvasSize.height),
            threshold = snapThreshold,
            targets = listOf(0.0, canvasSize.height / 2, canvasSize.height) + others.flatMap { snapTargetsY(it) },
        )
        currentEdit = currentEdit.copy(
            rect = sceneEditorResizedRect(rect, fixed, x.factor, y.factor),
            guideX = x.guide,
            guideY = y.guide,
        )
        edit = currentEdit
        model.sceneEditorResizeWidgetWidthAndHeight(
            sceneWidget = currentEdit.outline.sceneWidget,
            rect = currentEdit.rect,
        )
    }

    fun handleChanged(outline: WidgetOutline, anchor: SettingsAlignment, translation: CGSize) {
        if (edit == null) {
            startEdit(outline, SceneEditorEditMode.resize, anchor)
        }
        var currentEdit = edit ?: return
        val editedOutline = currentEdit.outline
        val fixed = sceneEditorFixedPoint(editedOutline.rect, editedOutline.alignment, currentEdit.anchor)
        val start = sceneEditorHandlePoint(editedOutline.rect, currentEdit.anchor)
        val (delta, updatedEdit) = editDelta(currentEdit, translation)
        currentEdit = updatedEdit
        edit = currentEdit
        val current = CGPoint(x = start.x + delta.width, y = start.y + delta.height)
        if (editedOutline.widget.hasWidthAndHeight()) {
            resizeWidthAndHeight(start, current)
            return
        }
        val startDistance = distance(start, fixed)
        if (startDistance <= 0) {
            return
        }
        resize(distance(current, fixed) / startDistance)
    }

    fun isCroppable(outline: WidgetOutline): Boolean = outline.sized && outline.widget.hasCrop()

    fun cropEdges(outline: WidgetOutline): List<SceneEditorEdge> {
        val rect = viewRect(currentRect(outline))
        return SceneEditorEdge.entries.filter { edge ->
            (edit?.mode == SceneEditorEditMode.crop && edit?.edge == edge) ||
                (if (edge.isHorizontal()) rect.height else rect.width) >= 76
        }
    }

    fun cropHandleChanged(outline: WidgetOutline, edge: SceneEditorEdge, translation: CGSize) {
        if (edit == null) {
            edit = SceneEditorEdit(
                outline = outline,
                mode = SceneEditorEditMode.crop,
                anchor = outline.alignment,
                startSize = outline.sceneWidget.layout.size,
                rect = outline.rect,
                edge = edge,
                uncroppedRect = sceneEditorUncroppedRect(outline.rect, outline.sceneWidget.layout.crop),
            )
            model.sceneEditorLayoutChangeStarted(sceneWidget = outline.sceneWidget)
        }
        var currentEdit = edit ?: return
        if (currentEdit.mode != SceneEditorEditMode.crop) {
            return
        }
        val currentEdge = currentEdit.edge
        val rect = currentEdit.outline.rect
        val (delta, updatedEdit) = editDelta(currentEdit, translation)
        currentEdit = updatedEdit
        val start = sceneEditorEdgePoint(rect, currentEdge)
        val others = allOutlines.filter { it.id != currentEdit.outline.id }
        val positions = sceneEditorCropEdgeRange(rect, currentEdit.uncroppedRect, canvasSize, currentEdge)
        val snap = if (currentEdge.isHorizontal()) {
            sceneEditorSnapEdge(
                position = start.x + delta.width,
                positions = positions,
                threshold = snapThreshold,
                targets = listOf(0.0, canvasSize.width / 2, canvasSize.width) + others.flatMap { snapTargetsX(it) },
            )
        } else {
            sceneEditorSnapEdge(
                position = start.y + delta.height,
                positions = positions,
                threshold = snapThreshold,
                targets = listOf(0.0, canvasSize.height / 2, canvasSize.height) + others.flatMap { snapTargetsY(it) },
            )
        }
        currentEdit = currentEdit.copy(
            rect = sceneEditorCroppedRect(rect, currentEdge, snap.position),
            guideX = if (currentEdge.isHorizontal()) snap.guide else null,
            guideY = if (currentEdge.isHorizontal()) null else snap.guide,
        )
        edit = currentEdit
        model.sceneEditorCropWidget(
            sceneWidget = currentEdit.outline.sceneWidget,
            rect = currentEdit.rect,
            uncroppedRect = currentEdit.uncroppedRect,
        )
    }

    fun croppedEdges(outline: WidgetOutline): List<SceneEditorEdge> {
        if (!isCroppable(outline)) {
            return emptyList()
        }
        return sceneEditorCroppedEdges(outline.sceneWidget.layout.crop)
    }

    val onCanvasTap by rememberUpdatedState(newValue = { location: CGPoint ->
        if (edit == null) {
            selectOutline(location)
        }
        endEdit()
    })
    val onMoveDrag by rememberUpdatedState(newValue = { translation: CGSize ->
        moveChanged(translation)
    })
    val onMoveDragEnd by rememberUpdatedState(newValue = {
        endEdit()
    })
    val onHandleDrag by rememberUpdatedState(newValue = { outline: WidgetOutline, anchor: SettingsAlignment, translation: CGSize ->
        handleChanged(outline, anchor, translation)
    })
    val onHandleDragEnd by rememberUpdatedState(newValue = {
        endEdit()
    })
    val onCropDrag by rememberUpdatedState(newValue = { outline: WidgetOutline, edge: SceneEditorEdge, translation: CGSize ->
        cropHandleChanged(outline, edge, translation)
    })
    val onCropDragEnd by rememberUpdatedState(newValue = {
        endEdit()
    })

    Box(
        modifier = Modifier
            .size(size.width.dp, size.height.dp)
            .clipToBounds()
            .pointerInput(Unit) {
                var translation = Offset.Zero
                detectDragGestures(
                    onDragStart = { translation = Offset.Zero },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        translation += dragAmount
                        onMoveDrag(
                            CGSize(
                                width = translation.x.toDp().value.toDouble(),
                                height = translation.y.toDp().value.toDouble(),
                            ),
                        )
                    },
                    onDragEnd = { onMoveDragEnd() },
                    onDragCancel = { onMoveDragEnd() },
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { point ->
                    onCanvasTap(
                        CGPoint(
                            x = point.x.toDp().value.toDouble(),
                            y = point.y.toDp().value.toDouble(),
                        ),
                    )
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            fun drawOutline(outline: WidgetOutline) {
                val selected = outline.id == selectedId
                val rect = viewRect(currentRect(outline))
                val sceneColor = sceneEditorSceneWidgetColor(outline, sceneColors)
                val color = if (selected) {
                    palette.accent
                } else {
                    sceneColor ?: (if (outline.inScene) Color.White else palette.gray)
                }
                val dash = if (outline.inScene && outline.enabled && outline.front) null else floatArrayOf(4f, 4f)
                val strokeWidth = if (selected) 2.dp.toPx() else 1.dp.toPx()
                val pathEffect = dash?.let { values ->
                    PathEffect.dashPathEffect(values.map { it.dp.toPx() }.toFloatArray())
                }
                if (outline.sized) {
                    val topLeft = Offset(rect.minX.dp.toPx(), rect.minY.dp.toPx())
                    val rectSize = Size(rect.width.dp.toPx(), rect.height.dp.toPx())
                    if (selected) {
                        drawRect(color = selectedFill, topLeft = topLeft, size = rectSize)
                    }
                    drawRect(
                        color = color,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = strokeWidth, pathEffect = pathEffect),
                    )
                    if (selected) {
                        for (edge in croppedEdges(outline)) {
                            val (start, end) = sceneEditorEdgeLine(currentRect(outline), edge)
                            val a = viewPoint(start)
                            val b = viewPoint(end)
                            drawLine(
                                color = Color(0xFFFF9500),
                                start = Offset(a.x.dp.toPx(), a.y.dp.toPx()),
                                end = Offset(b.x.dp.toPx(), b.y.dp.toPx()),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = pathEffect,
                            )
                        }
                    }
                } else {
                    val center = Offset(rect.minX.dp.toPx(), rect.minY.dp.toPx())
                    val radius = 16.dp.toPx()
                    if (selected) {
                        drawCircle(color = selectedFill, radius = radius, center = center)
                    }
                    drawCircle(
                        color = color,
                        radius = radius,
                        center = center,
                        style = Stroke(width = strokeWidth, pathEffect = pathEffect),
                    )
                    drawCircle(
                        color = color,
                        radius = (if (selected) 12.dp.toPx() else 8.dp.toPx()) / 2,
                        center = center,
                    )
                }
            }
            for (outline in allOutlines.filter { it.id != selectedId }) {
                drawOutline(outline)
            }
            allOutlines.firstOrNull { it.id == selectedId }?.let { drawOutline(it) }
            val currentEdit = edit
            if (currentEdit != null) {
                if (currentEdit.mode == SceneEditorEditMode.crop) {
                    val uncroppedRect = viewRect(currentEdit.uncroppedRect)
                    drawRect(
                        color = palette.accent,
                        topLeft = Offset(uncroppedRect.minX.dp.toPx(), uncroppedRect.minY.dp.toPx()),
                        size = Size(uncroppedRect.width.dp.toPx(), uncroppedRect.height.dp.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                            ),
                        ),
                    )
                }
                val guideX = currentEdit.guideX
                if (guideX != null) {
                    val a = viewPoint(CGPoint(guideX, 0.0))
                    val b = viewPoint(CGPoint(guideX, canvasSize.height))
                    drawLine(
                        color = Color.Yellow,
                        start = Offset(a.x.dp.toPx(), a.y.dp.toPx()),
                        end = Offset(b.x.dp.toPx(), b.y.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                val guideY = currentEdit.guideY
                if (guideY != null) {
                    val a = viewPoint(CGPoint(0.0, guideY))
                    val b = viewPoint(CGPoint(canvasSize.width, guideY))
                    drawLine(
                        color = Color.Yellow,
                        start = Offset(a.x.dp.toPx(), a.y.dp.toPx()),
                        end = Offset(b.x.dp.toPx(), b.y.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
        }
        val outlineLabel: @Composable (WidgetOutline) -> Unit = { outline ->
            val rect = viewRect(currentRect(outline))
            val labelRow = labelRows[outline.id] ?: SceneWidgetLabelRow(row = 0, depth = 0)
            KeepInsideLayout(
                position = CGPoint(
                    x = rect.minX + 4 + 16 * labelRow.depth,
                    y = if (rect.minY > 24 && !outline.sized) {
                        rect.minY - 24
                    } else {
                        rect.minY + 4 + 24 * labelRow.row
                    },
                ),
                size = size,
            ) {
                WidgetOutlineLabelView(
                    widget = outline.widget,
                    selected = outline.id == selectedId,
                    color = sceneEditorSceneWidgetColor(outline, sceneColors),
                )
            }
        }
        for (outline in allOutlines.filter { it.id != selectedId }) {
            key(outline.id) {
                outlineLabel(outline)
            }
        }
        allOutlines.firstOrNull { it.id == selectedId }?.let { outline ->
            key(outline.id) {
                outlineLabel(outline)
            }
        }
        if (selectedOutline != null && isCroppable(selectedOutline) && edit?.mode != SceneEditorEditMode.move) {
            val outline = selectedOutline
            for (edge in cropEdges(outline)) {
                key(edge) {
                    val point = viewPoint(sceneEditorEdgePoint(currentRect(outline), edge))
                    val horizontal = edge.isHorizontal()
                    val cropped = croppedEdges(outline).contains(edge)
                    val outerWidth = if (horizontal) 44.0 else 32.0
                    val outerHeight = if (horizontal) 32.0 else 44.0
                    val innerWidth = if (horizontal) 10.0 else 24.0
                    val innerHeight = if (horizontal) 24.0 else 10.0
                    val latestOutline = rememberUpdatedState(newValue = outline)
                    Box(
                        modifier = Modifier
                            .offset(x = (point.x - outerWidth / 2).dp, y = (point.y - outerHeight / 2).dp)
                            .size(outerWidth.dp, outerHeight.dp)
                            .pointerInput(outline.id, edge) {
                                var translation = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { translation = Offset.Zero },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        translation += dragAmount
                                        onCropDrag(
                                            latestOutline.value,
                                            edge,
                                            CGSize(
                                                width = translation.x.toDp().value.toDouble(),
                                                height = translation.y.toDp().value.toDouble(),
                                            ),
                                        )
                                    },
                                    onDragEnd = { onCropDragEnd() },
                                    onDragCancel = { onCropDragEnd() },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(innerWidth.dp, innerHeight.dp)) {
                            val radius = min(this.size.width, this.size.height) / 2
                            drawRoundRect(
                                color = if (cropped) Color(0xFFFF9500) else palette.accent,
                                cornerRadius = CornerRadius(radius, radius),
                            )
                            drawRoundRect(
                                color = Color.White,
                                cornerRadius = CornerRadius(radius, radius),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                    }
                }
            }
        }
        if (selectedOutline != null && isResizable(selectedOutline) && edit?.mode != SceneEditorEditMode.move) {
            val outline = selectedOutline
            for (anchor in listOf(
                SettingsAlignment.topLeft,
                SettingsAlignment.topRight,
                SettingsAlignment.bottomLeft,
                SettingsAlignment.bottomRight,
            )) {
                key(anchor) {
                    val point = viewPoint(sceneEditorHandlePoint(currentRect(outline), anchor))
                    val latestOutline = rememberUpdatedState(newValue = outline)
                    Box(
                        modifier = Modifier
                            .offset(x = (point.x - 22).dp, y = (point.y - 22).dp)
                            .size(44.dp)
                            .pointerInput(outline.id, anchor) {
                                var translation = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { translation = Offset.Zero },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        translation += dragAmount
                                        onHandleDrag(
                                            latestOutline.value,
                                            anchor,
                                            CGSize(
                                                width = translation.x.toDp().value.toDouble(),
                                                height = translation.y.toDp().value.toDouble(),
                                            ),
                                        )
                                    },
                                    onDragEnd = { onHandleDragEnd() },
                                    onDragCancel = { onHandleDragEnd() },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            drawCircle(color = Color.White, radius = min(this.size.width, this.size.height) / 2)
                            drawCircle(color = palette.accent, radius = min(this.size.width, this.size.height) / 2 - 2.dp.toPx())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneEditorButtonView(
    image: String,
    role: ButtonRole? = null,
    disabled: Boolean = false,
    action: () -> Unit,
) {
    Button(action = action, role = role, enabled = !disabled) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            SystemImage(name = image, fontSize = 20.sp)
        }
    }
}

@Composable
private fun SceneEditorButtonGroupView(
    vertical: Boolean,
    content: @Composable () -> Unit,
) {
    if (vertical) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content()
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    }
}

@Composable
private fun SceneEditorEnableButtonView(model: Model = LocalModel.current, widget: SettingsWidget) {
    val enabled = widget.enabled
    SceneEditorButtonView(image = if (enabled) "eye" else "eye.slash") {
        model.sceneEditorToggleWidgetEnabled(widget = widget)
    }
}

@Composable
private fun SceneEditorDrawOrderButtonsView(
    model: Model = LocalModel.current,
    scene: SettingsScene,
    sceneWidget: SettingsSceneWidget,
) {
    SceneEditorButtonView(
        image = "square.2.layers.3d.top.filled",
        disabled = !model.sceneEditorCanMoveWidgetInDrawOrder(
            scene = scene,
            sceneWidget = sceneWidget,
            up = true,
        ),
    ) {
        model.sceneEditorMoveWidgetInDrawOrder(scene = scene, sceneWidget = sceneWidget, up = true)
    }
    SceneEditorButtonView(
        image = "square.2.layers.3d.bottom.filled",
        disabled = !model.sceneEditorCanMoveWidgetInDrawOrder(
            scene = scene,
            sceneWidget = sceneWidget,
            up = false,
        ),
    ) {
        model.sceneEditorMoveWidgetInDrawOrder(scene = scene, sceneWidget = sceneWidget, up = false)
    }
}

@Composable
private fun SceneEditorPopoverRowView(
    image: String,
    text: String,
    checked: Boolean = false,
    draggable: Boolean = false,
    onDelete: (() -> Unit)? = null,
    action: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Box(modifier = Modifier.weight(1f).padding(11.dp)) {
            Button(action = { action() }) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (draggable) {
                        DraggableItemPrefixView(modifier = Modifier.padding(end = 8.dp))
                    }
                    IconAndTextView(image = image, text = text)
                    Spacer(modifier = Modifier.weight(1f))
                    if (checked) {
                        SystemImage(name = "checkmark", fontSize = 17.sp, tint = formPalette().accent)
                    }
                }
            }
        }
        if (onDelete != null) {
            CompositionLocalProvider(LocalTint provides formPalette().red) {
                Button(action = onDelete, role = ButtonRole.destructive) {
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        SystemImage(name = "trash", fontSize = 17.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneEditorPopoverTitleView(text: String) {
    Text(
        text = text.uppercase(),
        color = formPalette().secondaryLabel,
        fontSize = 12.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 4.dp),
    )
}

@Composable
private fun SceneEditorPopoverSectionTitleView(text: String, color: Color?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp)
            .padding(top = 12.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (color != null) {
            Canvas(modifier = Modifier.size(8.dp)) {
                drawCircle(color = color)
            }
        }
        Text(
            text = text,
            color = formPalette().secondaryLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SceneEditorPopoverCreateRowView(text: String, action: () -> Unit) {
    Box(modifier = Modifier.padding(horizontal = 5.dp)) {
        SceneEditorPopoverRowView(image = "plus", text = text, action = action)
    }
}

@Composable
private fun SceneEditorPopoverListView(
    title: String,
    footer: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(min = 220.dp)
            .padding(bottom = 5.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        SceneEditorPopoverTitleView(text = title)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 5.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            content()
        }
        footer()
    }
}

@Composable
private fun SceneEditorSwitchToSceneToggleView(model: Model = LocalModel.current, database: Database) {
    Toggle(title = "Switch to scene", isOn = database.sceneEditorSwitchToScene) { value ->
        database.sceneEditorSwitchToScene = value
        model.sceneEditorSwitchToSceneChanged()
    }
}

@Composable
private fun SceneEditorScenesButtonView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene?,
    selection: SceneEditorSelection,
) {
    var presentingScenes by remember { mutableStateOf(false) }
    var presentingCreateWizard by remember { mutableStateOf(false) }
    SceneEditorButtonView(image = "photo.on.rectangle") {
        presentingScenes = true
    }
    Sheet(isPresented = presentingScenes, onDismissRequest = { presentingScenes = false }) {
        Column(
            modifier = Modifier
                .widthIn(min = 220.dp)
                .padding(bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            SceneEditorPopoverTitleView(text = localized("Scene"))
            Box(modifier = Modifier.padding(horizontal = 5.dp)) {
                SceneEditorSwitchToSceneToggleView(model = model, database = database)
            }
            ReorderableList(
                items = database.scenes,
                id = { it.id },
                onMove = { froms, to ->
                    database.scenes.move(fromOffsets = froms, toOffset = to)
                    model.scenesChanged()
                },
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(max = 430.dp)
                    .padding(horizontal = 5.dp),
            ) { itemScene ->
                CompositionLocalProvider(LocalTint provides formPalette().label) {
                    SceneEditorPopoverRowView(
                        image = if (itemScene.enabled) "photo.on.rectangle" else "eye.slash",
                        text = itemScene.name,
                        checked = itemScene === scene,
                        draggable = true,
                    ) {
                        val widgetId = model.sceneEditor.outlines.value
                            .firstOrNull { it.id == selection.sceneWidgetId }?.widget?.id
                        model.sceneEditorSelectScene(id = itemScene.id)
                        selection.sceneWidgetId = model.sceneEditor.outlines.value
                            .firstOrNull { it.widget.id == widgetId && it.front }?.id
                        presentingScenes = false
                    }
                }
            }
            SceneEditorPopoverCreateRowView(text = localized("Create scene")) {
                presentingScenes = false
                model.createSceneWizard.reset()
                presentingCreateWizard = true
            }
        }
    }
    Sheet(isPresented = presentingCreateWizard, onDismissRequest = { presentingCreateWizard = false }) {
        SceneWizardSheetView(
            database = database,
            presentingCreateWizard = presentingCreateWizard,
            onPresentingCreateWizardChange = { presentingCreateWizard = it },
            onCreated = { createdScene ->
                selection.sceneWidgetId = null
                model.sceneEditorSelectScene(id = createdScene.id)
            },
            model = model,
        )
    }
}

@Composable
private fun SceneEditorUndoButtonView(model: Model = LocalModel.current, sceneEditor: SceneEditor) {
    val undos by sceneEditor.undos.collectAsState()
    SceneEditorButtonView(image = "arrow.uturn.backward", disabled = undos.isEmpty()) {
        model.sceneEditorUndo()
    }
}

@Composable
private fun SceneEditorEnableSceneButtonView(model: Model = LocalModel.current, scene: SettingsScene) {
    val enabled = scene.enabled
    SceneEditorButtonView(
        image = if (enabled) "eye" else "eye.slash",
        disabled = model.isLastEnabledScene(scene = scene),
    ) {
        model.sceneEditorToggleSceneEnabled(scene = scene)
    }
}

@Composable
private fun SceneEditorDeleteSceneButtonView(
    model: Model = LocalModel.current,
    scene: SettingsScene,
    selection: SceneEditorSelection,
) {
    var presentingDeleteSceneConfirmation by remember { mutableStateOf(false) }
    CompositionLocalProvider(LocalTint provides formPalette().red) {
        SceneEditorButtonView(
            image = "trash",
            role = ButtonRole.destructive,
            disabled = model.isLastEnabledScene(scene = scene),
        ) {
            presentingDeleteSceneConfirmation = true
        }
    }
    ConfirmationDialog(
        title = localized("Delete scene ${scene.name}?"),
        isPresented = presentingDeleteSceneConfirmation,
        onDismissRequest = { presentingDeleteSceneConfirmation = false },
        titleVisibility = Visibility.visible,
    ) {
        Button(title = "Delete", role = ButtonRole.destructive) {
            selection.sceneWidgetId = null
            model.deleteScene(scene = scene)
        }
    }
}

private data class SceneEditorWidgetSection(
    val id: UUID?,
    val title: String?,
    val color: Color?,
    val outlines: List<WidgetOutline>,
)

@Composable
private fun SceneEditorSelectWidgetButtonView(
    database: Database,
    sceneEditor: SceneEditor,
    selection: SceneEditorSelection,
) {
    var presentingWidgets by remember { mutableStateOf(false) }
    val outlines by sceneEditor.outlines.collectAsState()

    fun sections(outlines: List<WidgetOutline>): List<SceneEditorWidgetSection> {
        val colors = sceneEditorSceneWidgetColors(outlines, database)
        val parentIds = mutableListOf<UUID?>(null)
        val outlinesByParentId = mutableMapOf<UUID?, MutableList<WidgetOutline>>()
        for (outline in outlines) {
            if (outlinesByParentId[outline.parentSceneWidgetId] == null && outline.parentSceneWidgetId != null) {
                parentIds.add(outline.parentSceneWidgetId)
            }
            outlinesByParentId.getOrPut(outline.parentSceneWidgetId) { mutableListOf() }.add(outline)
        }
        return parentIds.mapNotNull { parentId ->
            val parentOutlines = outlinesByParentId[parentId] ?: return@mapNotNull null
            if (parentId == null) {
                return@mapNotNull SceneEditorWidgetSection(
                    id = null,
                    title = null,
                    color = null,
                    outlines = parentOutlines,
                )
            }
            val parent = outlines.firstOrNull { it.sceneWidget.id == parentId }
            SceneEditorWidgetSection(
                id = parentId,
                title = parent?.widget?.name ?: parentOutlines[0].scene.name,
                color = colors[parentId],
                outlines = parentOutlines,
            )
        }
    }

    SceneEditorButtonView(image = "list.bullet", disabled = outlines.isEmpty()) {
        presentingWidgets = true
    }
    Sheet(isPresented = presentingWidgets, onDismissRequest = { presentingWidgets = false }) {
        SceneEditorPopoverListView(title = localized("Select widget")) {
            sections(outlines).forEach { section ->
                key(section.id) {
                    val title = section.title
                    if (title != null) {
                        SceneEditorPopoverSectionTitleView(text = title, color = section.color)
                    }
                    section.outlines.forEach { outline ->
                        key(outline.id) {
                            CompositionLocalProvider(LocalTint provides formPalette().label) {
                                SceneEditorPopoverRowView(
                                    image = outline.widget.image(),
                                    text = outline.widget.name,
                                ) {
                                    selection.sceneWidgetId = outline.id
                                    presentingWidgets = false
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneEditorAddWidgetButtonView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene,
    title: String,
    selection: SceneEditorSelection,
) {
    var presentingAddWidget by remember { mutableStateOf(false) }
    var presentingCreateWizard by remember { mutableStateOf(false) }
    var createWidgetWhenAddWidgetDismissed by remember { mutableStateOf(false) }
    var presentingDeleteWidgetConfirmation by remember { mutableStateOf(false) }
    var widgetToDelete by remember { mutableStateOf<SettingsWidget?>(null) }

    fun selectCreatedWidget() {
        val widgetId = model.createWidgetWizard.widget.id
        val sceneWidget = scene.widgets.firstOrNull { it.widgetId == widgetId }
        if (sceneWidget != null) {
            selection.sceneWidgetId = sceneWidget.id
        }
    }

    SceneEditorButtonView(image = "plus") {
        presentingAddWidget = true
    }
    Sheet(isPresented = presentingAddWidget, onDismissRequest = { presentingAddWidget = false }) {
        SceneEditorPopoverListView(
            title = title,
            footer = {
                SceneEditorPopoverCreateRowView(text = localized("Create widget")) {
                    createWidgetWhenAddWidgetDismissed = true
                    presentingAddWidget = false
                }
            },
        ) {
            val widgets = model.addableWidgets(scene = scene)
            if (widgets.isEmpty()) {
                Text(
                    text = localized("No widgets to add."),
                    color = formPalette().secondaryLabel,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(11.dp).fillMaxWidth(),
                )
            }
            widgets.forEach { widget ->
                key(widget.id) {
                    CompositionLocalProvider(LocalTint provides formPalette().label) {
                        SceneEditorPopoverRowView(
                            image = widget.image(),
                            text = widget.name,
                            onDelete = {
                                widgetToDelete = widget
                                presentingDeleteWidgetConfirmation = true
                            },
                        ) {
                            model.appendWidgetToScene(scene = scene, widget = widget)
                            model.sceneSettingsPanelSceneId.value += 1
                            selection.sceneWidgetId = scene.widgets.lastOrNull()?.id
                            presentingAddWidget = false
                        }
                    }
                }
            }
        }
        ConfirmationDialog(
            title = widgetToDelete?.name ?: "",
            isPresented = presentingDeleteWidgetConfirmation,
            onDismissRequest = { presentingDeleteWidgetConfirmation = false },
            titleVisibility = Visibility.visible,
        ) {
            val widget = widgetToDelete
            if (widget != null) {
                Button(title = "Delete widget", role = ButtonRole.destructive) {
                    model.deleteWidget(widget = widget)
                }
            }
        }
        DisposableEffect(Unit) {
            onDispose {
                if (createWidgetWhenAddWidgetDismissed) {
                    createWidgetWhenAddWidgetDismissed = false
                    model.createWidgetWizard.reset(scene = scene)
                    presentingCreateWizard = true
                }
            }
        }
    }
    Sheet(isPresented = presentingCreateWizard, onDismissRequest = { presentingCreateWizard = false }) {
        DisposableEffect(Unit) {
            onDispose {
                selectCreatedWidget()
            }
        }
        WidgetWizardSheetView(
            model = model,
            database = database,
            presentingCreateWizard = presentingCreateWizard,
            onPresentingCreateWizardChange = { presentingCreateWizard = it },
        )
    }
}

@Composable
private fun SceneEditorToolbarSeparator(vertical: Boolean) {
    val palette = formPalette()
    Box(
        modifier = Modifier
            .then(if (vertical) Modifier.width(32.dp).height(1.dp) else Modifier.width(1.dp).height(32.dp))
            .background(palette.gray),
    )
}

@Composable
private fun SceneEditorToolbarView(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene?,
    selected: WidgetOutline?,
    selection: SceneEditorSelection,
    vertical: Boolean,
) {
    var presentingRemoveWidgetConfirmation by remember { mutableStateOf(false) }
    val palette = formPalette()

    val widgetButtons: @Composable (WidgetOutline) -> Unit = { selectedOutline ->
        val sceneOfWidget = selectedOutline.scene
        val sceneWidget = selectedOutline.sceneWidget
        val widget = selectedOutline.widget
        SceneEditorEnableButtonView(model = model, widget = widget)
        SceneEditorDrawOrderButtonsView(model = model, scene = sceneOfWidget, sceneWidget = sceneWidget)
        if (widget.type == SettingsWidgetType.scene) {
            val sceneId = widget.scene.sceneId
            val nestedScene = if (sceneId != null) database.findScene(id = sceneId) else null
            if (nestedScene != null) {
                SceneEditorAddWidgetButtonView(
                    model = model,
                    database = database,
                    scene = nestedScene,
                    title = localized("Add widget to ${nestedScene.name}"),
                    selection = selection,
                )
            }
        }
        SceneEditorButtonView(image = "slider.horizontal.3") {
            selection.showingSettings.value = !selection.showingSettings.value
        }
        CompositionLocalProvider(LocalTint provides palette.red) {
            SceneEditorButtonView(image = "trash", role = ButtonRole.destructive) {
                presentingRemoveWidgetConfirmation = true
            }
        }
        ConfirmationDialog(
            title = widget.name,
            isPresented = presentingRemoveWidgetConfirmation,
            onDismissRequest = { presentingRemoveWidgetConfirmation = false },
            titleVisibility = Visibility.visible,
        ) {
            Button(title = "Remove widget from scene", role = ButtonRole.destructive) {
                model.sceneEditorRemoveWidget(scene = sceneOfWidget, sceneWidget = sceneWidget)
                selection.sceneWidgetId = null
            }
            Button(title = "Delete widget", role = ButtonRole.destructive) {
                selection.sceneWidgetId = null
                model.deleteWidget(widget = widget)
            }
        }
    }

    val closeButton: @Composable () -> Unit = {
        Box(modifier = Modifier.padding(4.dp)) {
            SceneEditorButtonGroupView(vertical = vertical) {
                SceneEditorButtonView(image = "xmark") {
                    model.presentingSceneEditor.value = false
                }
            }
        }
    }

    val buttons: @Composable () -> Unit = {
        SceneEditorButtonGroupView(vertical = vertical) {
            SceneEditorScenesButtonView(model = model, database = database, scene = scene, selection = selection)
            SceneEditorUndoButtonView(model = model, sceneEditor = model.sceneEditor)
        }
        val currentScene = scene
        val currentSelected = selected
        if (currentSelected != null) {
            SceneEditorToolbarSeparator(vertical = vertical)
            SceneEditorButtonGroupView(vertical = vertical) {
                widgetButtons(currentSelected)
            }
        } else if (currentScene != null) {
            SceneEditorButtonGroupView(vertical = vertical) {
                SceneEditorEnableSceneButtonView(model = model, scene = currentScene)
                SceneEditorAddWidgetButtonView(
                    model = model,
                    database = database,
                    scene = currentScene,
                    title = localized("Add widget to scene"),
                    selection = selection,
                )
                SceneEditorSelectWidgetButtonView(
                    database = database,
                    sceneEditor = model.sceneEditor,
                    selection = selection,
                )
                SceneEditorButtonView(image = "slider.horizontal.3") {
                    selection.showingSettings.value = !selection.showingSettings.value
                }
                SceneEditorDeleteSceneButtonView(model = model, scene = currentScene, selection = selection)
            }
        }
    }

    if (vertical) {
        Column(
            modifier = Modifier
                .width(52.dp)
                .fillMaxHeight()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            closeButton()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                buttons()
            }
        }
    } else {
        Row(
            modifier = Modifier
                .height(52.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                buttons()
            }
            closeButton()
        }
    }
}

@Composable
private fun videoArea(
    model: Model = LocalModel.current,
    sceneEditor: SceneEditor,
    scene: SettingsScene?,
    selection: SceneEditorSelection,
    mirror: Boolean,
) {
    val palette = formPalette()
    val canvasSize by sceneEditor.canvasSize.collectAsState()

    fun fitSize(available: CGSize): CGSize {
        if (available.width <= 0 || available.height <= 0 || canvasSize.width <= 0 || canvasSize.height <= 0) {
            return CGSize.zero
        }
        val scale = min(available.width / canvasSize.width, available.height / canvasSize.height)
        return CGSize(width = canvasSize.width * scale, height = canvasSize.height * scale)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val availableWidth = maxWidth.value.toDouble()
        val availableHeight = maxHeight.value.toDouble()
        val size = fitSize(CGSize(width = availableWidth - 16, height = availableHeight - 16))
        Box(
            modifier = Modifier
                .size(size.width.dp, size.height.dp)
                .border(1.dp, palette.gray.copy(alpha = 0.5f)),
        ) {
            val preview = remember { StreamPreviewView(model = model) }
            preview.sceneEditor = true
            preview.body()
            if (scene != null && !model.sceneEditorIsSceneLive(scene = scene)) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
                    Text(
                        text = if (scene.enabled) localized("Scene not live") else localized("Disabled scene"),
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }
            SceneEditorCanvasView(
                model = model,
                sceneEditor = sceneEditor,
                mirror = mirror,
                size = size,
                selection = selection,
            )
        }
    }
}

@Composable
private fun settingsPanel(
    model: Model = LocalModel.current,
    database: Database,
    scene: SettingsScene?,
    selected: WidgetOutline?,
    selection: SceneEditorSelection,
) {
    Box(contentAlignment = Alignment.TopEnd) {
        key(selected?.sceneWidget?.id ?: scene?.id) {
            NavigationStack {
                if (selected != null) {
                    SceneWidgetSettingsView(
                        model = model,
                        database = database,
                        sceneWidget = selected.sceneWidget,
                        widget = selected.widget,
                        size = selected.rect.size,
                    )
                } else if (scene != null) {
                    SceneSettingsView(database = database, scene = scene)
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = localized("No scene selected"),
                            color = formPalette().secondaryLabel,
                        )
                    }
                }
            }
        }
        CloseButtonView {
            selection.showingSettings.value = false
        }
    }
}

@Composable
fun SceneEditorView(
    model: Model = LocalModel.current,
    database: Database,
    camera: SettingsCamera,
    sceneSelector: SceneSelector,
    streamOverlay: StreamOverlay,
    sceneEditor: SceneEditor,
    orientation: Orientation,
) {
    val selection = remember { SceneEditorSelection() }
    val showingSettings by selection.showingSettings.collectAsState()
    val selectedSceneWidgetId by selection.sceneWidgetIdFlow.collectAsState()
    val isFrontCameraSelected by streamOverlay.isFrontCameraSelected.collectAsState()
    val allOutlines by sceneEditor.outlines.collectAsState()
    val isPortrait by orientation.isPortrait.collectAsState()
    val editorSceneId by sceneEditor.sceneId.collectAsState()
    val sceneIndex by sceneSelector.sceneIndex.collectAsState()

    fun mirror(scene: SettingsScene?): Boolean {
        if (camera.mirrorFrontCamera != SettingsMirrorFrontCamera.screenOnly) {
            return false
        }
        if (scene != null && !model.sceneEditorIsSceneLive(scene = scene)) {
            return scene.videoSource.cameraPosition == SettingsSceneCameraPosition.front
        }
        return isFrontCameraSelected
    }

    fun selectedOutline(): WidgetOutline? =
        allOutlines.firstOrNull { it.id == selectedSceneWidgetId }

    val scene = key(editorSceneId, sceneIndex) { model.sceneEditorScene() }
    val selected = selectedOutline()

    LaunchedEffect(Unit) {
        model.sceneEditorPresentationChanged()
    }
    if (isPortrait) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                videoArea(
                    model = model,
                    sceneEditor = sceneEditor,
                    scene = scene,
                    selection = selection,
                    mirror = mirror(scene),
                )
            }
            if (showingSettings) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    settingsPanel(
                        model = model,
                        database = database,
                        scene = scene,
                        selected = selected,
                        selection = selection,
                    )
                }
            }
            SceneEditorToolbarView(
                model = model,
                database = database,
                scene = scene,
                selected = selected,
                selection = selection,
                vertical = false,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                videoArea(
                    model = model,
                    sceneEditor = sceneEditor,
                    scene = scene,
                    selection = selection,
                    mirror = mirror(scene),
                )
            }
            if (showingSettings) {
                Box(modifier = Modifier.width(settingsHalfWidth.dp)) {
                    settingsPanel(
                        model = model,
                        database = database,
                        scene = scene,
                        selected = selected,
                        selection = selection,
                    )
                }
            }
            SceneEditorToolbarView(
                model = model,
                database = database,
                scene = scene,
                selected = selected,
                selection = selection,
                vertical = true,
            )
        }
    }
}
