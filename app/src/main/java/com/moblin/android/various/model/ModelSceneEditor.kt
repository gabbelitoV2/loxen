package com.moblin.android.various.model

import android.graphics.BitmapFactory
import android.media.ExifInterface
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coregraphics.toCGSize
import com.moblin.android.videoeffects.WidgetShape
import com.moblin.android.videoeffects.layoutPosition
import com.moblin.android.videoeffects.layoutScale
import com.moblin.android.videoeffects.toPixels
import com.moblin.android.videoeffects.vtuber.VTuberLive2DEffect
import com.moblin.android.various.settings.*
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorAlignedLayout
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorCroppedLayout
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorLayout
import com.moblin.android.view.controlbar.quickbutton.sceneeditor.sceneEditorVideoSourceSize
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow

data class WidgetOutline(
    val scene: SettingsScene,
    val sceneWidget: SettingsSceneWidget,
    val widget: SettingsWidget,
    val parentSceneWidgetId: UUID?,
    val rect: CGRect,
    val alignment: SettingsAlignment,
    val sized: Boolean,
    val inScene: Boolean,
    val enabled: Boolean,
    val front: Boolean,
) {
    val id: UUID
        get() = sceneWidget.id
}

data class SceneEditorUndo(
    val sceneWidget: SettingsSceneWidget,
    val layout: SettingsWidgetLayout,
)

class SceneEditor {
    val sceneId = MutableStateFlow<UUID?>(null)
    val undos = MutableStateFlow<List<SceneEditorUndo>>(emptyList())
    var layoutChangeUndo: SceneEditorUndo? = null
    val enabled = MutableStateFlow(false)
    val outlines = MutableStateFlow<List<WidgetOutline>>(emptyList())
    val canvasSize = MutableStateFlow(CGSize(width = 1920.0, height = 1080.0))
    var imageSizes: MutableMap<UUID, CGSize?> = mutableMapOf()
    var videoSourceSizes: MutableMap<UUID, CGSize> = mutableMapOf()
}

fun Model.sceneEditorResetScene() {
    sceneEditor.sceneId.value = if (database.sceneEditorSwitchToScene) null else getSelectedScene()?.id
}

fun Model.sceneEditorPresentationChanged() {
    sceneEditorResetScene()
    sceneEditor.undos.value = emptyList()
    media.setShowCameraPreview(updateShowCameraPreview())
    setSceneEditorWidgetOutlinesEnabled(presentingSceneEditor.value)
    updateWidgetOutlines()
}

fun Model.sceneEditorScene(): SettingsScene? {
    val sceneId = sceneEditor.sceneId.value
    if (sceneId != null) {
        database.findScene(id = sceneId)?.let { return it }
    }
    return getSelectedScene()
}

fun Model.sceneEditorIsSceneLive(scene: SettingsScene): Boolean = scene === getSelectedScene()

fun Model.sceneEditorSelectScene(id: UUID) {
    val scene = database.findScene(id = id) ?: return
    if (scene !== sceneEditorScene()) {
        sceneEditor.undos.value = emptyList()
    }
    if (scene.enabled && database.sceneEditorSwitchToScene) {
        sceneEditor.sceneId.value = null
        selectScene(id = id)
    } else {
        sceneEditor.sceneId.value = id
    }
    updateWidgetOutlines()
}

fun Model.sceneEditorSwitchToSceneChanged() {
    val scene = sceneEditorScene() ?: return
    sceneEditorSelectScene(id = scene.id)
}

fun Model.sceneEditorToggleSceneEnabled(scene: SettingsScene) {
    scene.enabled = !scene.enabled
    scenesChanged()
    sceneEditorSelectScene(id = scene.id)
}

fun Model.sceneEditorLayoutChangeStarted(sceneWidget: SettingsSceneWidget) {
    sceneEditor.layoutChangeUndo = SceneEditorUndo(sceneWidget = sceneWidget, layout = sceneWidget.layout)
}

fun Model.sceneEditorLayoutChangeEnded() {
    val undo = sceneEditor.layoutChangeUndo ?: return
    sceneEditor.layoutChangeUndo = null
    if (undo.sceneWidget.layout == undo.layout) {
        return
    }
    val undos = sceneEditor.undos.value.toMutableList()
    undos.add(undo)
    if (undos.size > 50) {
        undos.removeAt(0)
    }
    sceneEditor.undos.value = undos
}

fun Model.sceneEditorUndo() {
    val undos = sceneEditor.undos.value.toMutableList()
    if (undos.isEmpty()) {
        return
    }
    val undo = undos.removeAt(undos.size - 1)
    sceneEditor.undos.value = undos
    undo.sceneWidget.layout = undo.layout
    sceneUpdated()
}

fun Model.sceneEditorMoveWidget(sceneWidget: SettingsSceneWidget, rect: CGRect) {
    sceneWidget.layout = sceneEditorLayout(
        sceneWidget.layout,
        rect,
        sceneEditor.canvasSize.value,
    )
    sceneUpdatedThrottled()
}

fun Model.sceneEditorSetWidgetAlignment(
    sceneWidget: SettingsSceneWidget,
    size: CGSize,
    alignment: SettingsAlignment,
) {
    sceneEditorLayoutChangeStarted(sceneWidget = sceneWidget)
    sceneWidget.layout = sceneEditorAlignedLayout(
        sceneWidget.layout,
        alignment,
        size,
        sceneEditor.canvasSize.value,
    )
    sceneEditorLayoutChangeEnded()
    sceneUpdated()
}

fun Model.sceneEditorResizeWidget(sceneWidget: SettingsSceneWidget, size: Double, rect: CGRect) {
    val layout = sceneEditorLayout(
        sceneWidget.layout,
        rect,
        sceneEditor.canvasSize.value,
    ).copy(
        size = size.coerceIn(1.0, 100.0),
    )
    sceneWidget.layout = layout
    sceneUpdatedThrottled()
}

fun Model.sceneEditorResizeWidgetWidthAndHeight(sceneWidget: SettingsSceneWidget, rect: CGRect) {
    val canvasSize = sceneEditor.canvasSize.value
    val layout = sceneEditorLayout(
        sceneWidget.layout,
        rect,
        canvasSize,
    )
    sceneWidget.layout = layout.copy(
        width = (100 * rect.width / layout.crop.width / canvasSize.width)
            .coerceIn(widgetLayoutWidthAndHeightRange),
        height = (100 * rect.height / layout.crop.height / canvasSize.height)
            .coerceIn(widgetLayoutWidthAndHeightRange),
    )
    sceneUpdatedThrottled()
}

fun Model.sceneEditorCropWidget(sceneWidget: SettingsSceneWidget, rect: CGRect, uncroppedRect: CGRect) {
    sceneWidget.layout = sceneEditorCroppedLayout(
        sceneWidget.layout,
        rect,
        uncroppedRect,
        sceneEditor.canvasSize.value,
    )
    sceneUpdatedThrottled()
}

fun Model.sceneEditorToggleWidgetEnabled(widget: SettingsWidget) {
    widget.enabled = !widget.enabled
    reloadSpeechToText()
    sceneUpdated(attachCamera = isCaptureDeviceWidget(widget = widget))
}

fun Model.sceneEditorRemoveWidget(scene: SettingsScene, sceneWidget: SettingsSceneWidget) {
    var attachCamera = false
    if (isSceneShownInSelectedScene(scene = scene)) {
        val widget = findWidget(id = sceneWidget.widgetId)
        if (widget != null) {
            attachCamera = isCaptureDeviceWidget(widget = widget)
        }
    }
    scene.widgets.removeAll { it.id == sceneWidget.id }
    sceneUpdated(attachCamera = attachCamera)
    sceneSettingsPanelSceneId.value += 1
}

private fun Model.sceneEditorDrawOrderTargetIndex(
    scene: SettingsScene,
    sceneWidget: SettingsSceneWidget,
    up: Boolean,
): Int? {
    val index = scene.widgets.indexOfFirst { it.id == sceneWidget.id }
    if (index == -1) {
        return null
    }
    val step = if (up) 1 else -1
    var newIndex = index + step
    while (newIndex in scene.widgets.indices &&
        !hasSceneEditorOutline(widgetId = scene.widgets[newIndex].widgetId)
    ) {
        newIndex += step
    }
    if (newIndex !in scene.widgets.indices) {
        return null
    }
    return newIndex
}

private fun Model.hasSceneEditorOutline(widgetId: UUID): Boolean {
    val widget = findWidget(id = widgetId) ?: return false
    return widget.type == SettingsWidgetType.scene || widget.hasPosition()
}

fun Model.sceneEditorCanMoveWidgetInDrawOrder(
    scene: SettingsScene,
    sceneWidget: SettingsSceneWidget,
    up: Boolean,
): Boolean = sceneEditorDrawOrderTargetIndex(scene = scene, sceneWidget = sceneWidget, up = up) != null

fun Model.sceneEditorMoveWidgetInDrawOrder(
    scene: SettingsScene,
    sceneWidget: SettingsSceneWidget,
    up: Boolean,
) {
    val index = scene.widgets.indexOfFirst { it.id == sceneWidget.id }
    val newIndex = sceneEditorDrawOrderTargetIndex(scene = scene, sceneWidget = sceneWidget, up = up)
    if (index == -1 || newIndex == null) {
        return
    }
    val movedWidget = scene.widgets.removeAt(index)
    scene.widgets.add(newIndex, movedWidget)
    sceneUpdated()
    sceneSettingsPanelSceneId.value += 1
}

private fun Model.setSceneEditorWidgetOutlinesEnabled(enabled: Boolean) {
    if (enabled == sceneEditor.enabled.value) {
        return
    }
    sceneEditor.enabled.value = enabled
    sceneEditor.imageSizes.clear()
    if (enabled) {
        updateWidgetOutlines()
    } else {
        sceneEditor.outlines.value = emptyList()
    }
}

fun Model.updateWidgetOutlines(resolver: SceneResolver? = null) {
    if (!sceneEditor.enabled.value) {
        return
    }
    val scene = sceneEditorScene()
    if (scene == null) {
        sceneEditor.outlines.value = emptyList()
        return
    }
    val canvasSize = media.getCanvasSize().toCGSize()
    if (canvasSize.width != sceneEditor.canvasSize.value.width ||
        canvasSize.height != sceneEditor.canvasSize.value.height
    ) {
        sceneEditor.canvasSize.value = canvasSize
    }
    val outlines = mutableListOf<WidgetOutline>()
    val usedResolver = resolver ?: makeSceneResolver()
    val resolved = usedResolver.resolve(scene, includeRemote = true, includeDisabledSceneWidgets = true)
    val sceneWidgets = resolved.uniqueSceneWidgets()
    for (resolvedWidget in sceneWidgets.filter { it.widget.type == SettingsWidgetType.scene }) {
        outlines.add(
            WidgetOutline(
                scene = resolvedWidget.scene,
                sceneWidget = resolvedWidget.sceneWidget,
                widget = resolvedWidget.widget,
                parentSceneWidgetId = resolvedWidget.parentSceneWidget?.id,
                rect = CGRect(origin = CGPoint.zero, size = canvasSize),
                alignment = resolvedWidget.sceneWidget.layout.alignment,
                sized = true,
                inScene = resolvedWidget.scene === scene,
                enabled = resolvedWidget.enabled,
                front = resolvedWidget.front,
            ),
        )
    }
    for (resolvedWidget in sceneWidgets) {
        val widget = resolvedWidget.widget
        if (!widget.hasPosition()) {
            continue
        }
        val layout = resolvedWidget.sceneWidget.layout
        val size = widgetOutlineSize(widget = widget, layout = layout, canvasSize = canvasSize)
        outlines.add(
            WidgetOutline(
                scene = resolvedWidget.scene,
                sceneWidget = resolvedWidget.sceneWidget,
                widget = widget,
                parentSceneWidgetId = resolvedWidget.parentSceneWidget?.id,
                rect = CGRect(
                    origin = layoutPosition(layout, size ?: CGSize.zero, canvasSize),
                    size = size ?: CGSize.zero,
                ),
                alignment = layout.alignment,
                sized = size != null,
                inScene = resolvedWidget.scene === scene,
                enabled = resolvedWidget.enabled,
                front = resolvedWidget.front,
            ),
        )
    }
    if (!widgetOutlinesEqual(outlines, sceneEditor.outlines.value)) {
        sceneEditor.outlines.value = outlines
    }
}

fun Model.sceneEditorWidgetWidth(
    widget: SettingsWidget,
    layout: SettingsWidgetLayout,
    size: Double,
    canvasSize: CGSize,
): Double {
    val resizedLayout = layout.copy(size = size)
    val outlineSize = widgetOutlineSize(widget = widget, layout = resizedLayout, canvasSize = canvasSize)
        ?: return toPixels(size, canvasSize.width)
    return outlineSize.width
}

private fun Model.widgetOutlineSize(
    widget: SettingsWidget,
    layout: SettingsWidgetLayout,
    canvasSize: CGSize,
): CGSize? {
    if (!widget.hasCrop() || layout.crop.isFull()) {
        return widgetContentOutlineSize(widget = widget, layout = layout, canvasSize = canvasSize)
    }
    if (widget.hasWidthAndHeight()) {
        return CGSize(
            width = layout.crop.width * toPixels(layout.width, canvasSize.width),
            height = layout.crop.height * toPixels(layout.height, canvasSize.height),
        )
    }
    val fullSizeLayout = layout.copy(size = 100.0)
    val size = widgetContentOutlineSize(widget = widget, layout = fullSizeLayout, canvasSize = canvasSize)
        ?: return null
    val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = size))
    shape.crop(layout.crop, false)
    return shape.unsnappedSize(layout, canvasSize)
}

private fun Model.widgetContentOutlineSize(
    widget: SettingsWidget,
    layout: SettingsWidgetLayout,
    canvasSize: CGSize,
): CGSize? {
    val box = CGSize(
        width = toPixels(layout.size, canvasSize.width),
        height = toPixels(layout.size, canvasSize.height),
    )
    val side = toPixels(layout.size, canvasSize.minimum())
    return when (widget.type) {
        SettingsWidgetType.map, SettingsWidgetType.qrCode -> CGSize(width = side, height = side)
        SettingsWidgetType.bingoCard -> CGSize(width = side + 10, height = side + 10)
        SettingsWidgetType.browser -> {
            if (widget.browser.matchSceneSize) {
                CGSize(
                    width = toPixels(layout.width, canvasSize.width),
                    height = toPixels(layout.height, canvasSize.height),
                )
            } else {
                fitInLayout(
                    CGSize(
                        width = widget.browser.width.toDouble(),
                        height = widget.browser.height.toDouble(),
                    ),
                    layout,
                    canvasSize,
                ) ?: box
            }
        }
        SettingsWidgetType.image -> {
            val imageSize = widgetImageSize(widget = widget)
            if (imageSize == null) {
                box
            } else {
                fitInLayout(imageSize, layout, canvasSize) ?: box
            }
        }
        SettingsWidgetType.chatEmoteCombo -> CGSize(width = 2 * side, height = side)
        SettingsWidgetType.wheelOfLuck -> CGSize(width = side + 0.3 * side / 12, height = side)
        SettingsWidgetType.chat, SettingsWidgetType.pomodoroTimer -> CGSize(
            width = toPixels(layout.width, canvasSize.width),
            height = toPixels(layout.height, canvasSize.height),
        )
        SettingsWidgetType.vTuber -> when (widget.vTuber.type) {
            SettingsWidgetVTuberType.vrm -> CGSize(width = side, height = side)
            SettingsWidgetVTuberType.live2D -> {
                val image = (vTuberEffects[widget.id] as? VTuberLive2DEffect)
                    ?.renderModel(time = 0.0, size = canvasSize)
                val contentSize = if (image != null) image.getCiImage().extent.size else null
                if (contentSize == null) {
                    null
                } else {
                    fitInLayout(contentSize, layout, canvasSize) ?: box
                }
            }
            else -> null
        }
        SettingsWidgetType.pngTuber -> {
            val contentSize = pngTuberEffects[widget.id]?.contentSize
            if (contentSize == null) {
                box
            } else {
                fitInLayout(contentSize, layout, canvasSize) ?: box
            }
        }
        SettingsWidgetType.videoSource -> videoSourceWidgetOutlineSize(widget.videoSource, layout, canvasSize) ?: box
        SettingsWidgetType.snapshot, SettingsWidgetType.slideshow -> box
        SettingsWidgetType.text,
        SettingsWidgetType.alerts,
        SettingsWidgetType.scoreboard,
        SettingsWidgetType.scene,
        -> null
        else -> null
    }
}

private fun Model.fitInLayout(
    size: CGSize,
    layout: SettingsWidgetLayout,
    canvasSize: CGSize,
): CGSize? {
    if (size.width <= 0 || size.height <= 0) {
        return null
    }
    val scale = layoutScale(layout = layout, size = size, streamSize = canvasSize)
    return CGSize(width = size.width * scale, height = size.height * scale)
}

fun Model.sceneEditorVideoSourceSizeChanged(videoSourceId: UUID, size: CGSize?) {
    if (size == null) {
        sceneEditor.videoSourceSizes.remove(videoSourceId)
    } else {
        sceneEditor.videoSourceSizes[videoSourceId] = size
    }
    updateWidgetOutlines()
}

private fun Model.videoSourceWidgetOutlineSize(
    widget: SettingsWidgetVideoSource,
    layout: SettingsWidgetLayout,
    canvasSize: CGSize,
): CGSize? {
    if (widget.trackFaceEnabled) {
        val side = toPixels(layout.size, canvasSize.minimum())
        return CGSize(width = side, height = side)
    }
    val videoSourceId = getVideoSourceId(cameraId = widget.toCameraId())
    val size = videoSourceId?.let { sceneEditor.videoSourceSizes[it] }
    if (videoSourceId == null || size == null) {
        return sceneEditorVideoSourceSize(canvasSize, widget.rotation, layout, canvasSize)
    }
    return sceneEditorVideoSourceSize(size, widget.rotation, layout, canvasSize)
}

fun Model.imageWidgetUpdated(id: UUID) {
    sceneEditor.imageSizes.remove(id)
    updateWidgetOutlines()
}

private fun Model.widgetImageSize(widget: SettingsWidget): CGSize? {
    if (sceneEditor.imageSizes.containsKey(widget.id)) {
        return sceneEditor.imageSizes[widget.id]
    }
    val size = readImageSize(url = imageStorage.makePath(id = widget.id).toString())
    sceneEditor.imageSizes[widget.id] = size
    return size
}

private fun Model.readImageSize(url: String): CGSize? {
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    BitmapFactory.decodeFile(url, options)
    val width = options.outWidth
    val height = options.outHeight
    if (width <= 0 || height <= 0) {
        return null
    }
    val orientation = runCatching {
        ExifInterface(url).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
        )
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    return if (orientation >= 5) {
        CGSize(width = height.toDouble(), height = width.toDouble())
    } else {
        CGSize(width = width.toDouble(), height = height.toDouble())
    }
}

private fun Model.widgetOutlinesEqual(
    first: List<WidgetOutline>,
    second: List<WidgetOutline>,
): Boolean {
    if (first.size != second.size) {
        return false
    }
    return first.zip(second).all { (a, b) ->
        a.scene === b.scene &&
            a.sceneWidget === b.sceneWidget &&
            a.widget === b.widget &&
            a.parentSceneWidgetId == b.parentSceneWidgetId &&
            a.rect.origin.x == b.rect.origin.x &&
            a.rect.origin.y == b.rect.origin.y &&
            a.rect.size.width == b.rect.size.width &&
            a.rect.size.height == b.rect.size.height &&
            a.alignment == b.alignment &&
            a.sized == b.sized &&
            a.inScene == b.inScene &&
            a.enabled == b.enabled &&
            a.front == b.front
    }
}
