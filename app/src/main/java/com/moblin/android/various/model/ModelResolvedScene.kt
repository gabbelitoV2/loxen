package com.moblin.android.various.model

import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import java.util.UUID

data class ResolvedSceneWidget(
    val scene: SettingsScene,
    val sceneWidget: SettingsSceneWidget,
    val widget: SettingsWidget,
    val parentSceneWidget: SettingsSceneWidget?,
    val parentsEnabled: Boolean,
    var front: Boolean = false,
    val remote: Boolean,
) {
    val id: UUID
        get() = sceneWidget.id

    val enabled: Boolean
        get() = parentsEnabled && widget.enabled

    val drawn: Boolean
        get() = front && enabled
}

fun isSceneWidgetShowing(widget: SettingsWidget, scene: SettingsScene): Boolean {
    return widget.type == SettingsWidgetType.scene && widget.scene.sceneId == scene.id
}

data class ResolvedScene(
    val widgets: MutableList<ResolvedSceneWidget> = mutableListOf(),
) {
    fun drawnWidgets(): List<ResolvedSceneWidget> {
        return widgets.filter { it.drawn }
    }

    fun localDrawnWidgets(): List<ResolvedSceneWidget> {
        return widgets.filter { it.drawn && !it.remote }
    }

    fun showsScene(scene: SettingsScene): Boolean {
        return widgets.any { it.enabled && isSceneWidgetShowing(it.widget, scene) }
    }

    fun uniqueSceneWidgets(): List<ResolvedSceneWidget> {
        fun rank(resolved: ResolvedSceneWidget): Int {
            return when {
                resolved.front -> 2
                resolved.parentsEnabled -> 1
                else -> 0
            }
        }
        val bestIndexes: MutableMap<UUID, Int> = mutableMapOf()
        for ((index, resolved) in widgets.withIndex()) {
            val bestIndex = bestIndexes[resolved.sceneWidget.id]
            if (bestIndex != null && rank(widgets[bestIndex]) >= rank(resolved)) {
                continue
            }
            bestIndexes[resolved.sceneWidget.id] = index
        }
        return widgets.indices
            .filter { bestIndexes[widgets[it].sceneWidget.id] == it }
            .map { widgets[it] }
    }

    internal fun markFrontWidgets() {
        val frontIndexes: MutableMap<UUID, Int> = mutableMapOf()
        for ((index, resolved) in widgets.withIndex()) {
            val frontIndex = frontIndexes[resolved.widget.id]
            if (frontIndex != null &&
                widgets[frontIndex].parentsEnabled && !resolved.parentsEnabled
            ) {
                continue
            }
            frontIndexes[resolved.widget.id] = index
        }
        for (index in widgets.indices) {
            widgets[index].front = frontIndexes[widgets[index].widget.id] == index
        }
    }
}

private data class SceneResolveKey(
    val sceneId: UUID,
    val includeRemote: Boolean,
    val includeDisabledSceneWidgets: Boolean,
)

class SceneResolver(
    scenes: List<SettingsScene>,
    private val widgets: List<SettingsWidget>,
    private val remoteWidgetId: UUID? = null,
) {
    private val scenesById: Map<UUID, SettingsScene> = firstById(scenes) { it.id }
    private val widgetsById: Map<UUID, SettingsWidget> = firstById(widgets) { it.id }
    private val resolved: MutableMap<SceneResolveKey, ResolvedScene> = mutableMapOf()

    fun resolve(
        scene: SettingsScene,
        includeRemote: Boolean = false,
        includeDisabledSceneWidgets: Boolean = false,
    ): ResolvedScene {
        val key = SceneResolveKey(scene.id, includeRemote, includeDisabledSceneWidgets)
        resolved[key]?.let { return it }
        val walk = SceneWalk(includeDisabledSceneWidgets)
        walk.visited.add(SceneVisit(scene.id, true, false))
        if (includeRemote) {
            val remoteId = remoteWidgetId
            if (remoteId != null) {
                walk.visit(scene, listOf(SettingsSceneWidget(widgetId = remoteId)), null, true, true, this)
            }
        }
        walk.visit(scene, scene.widgets, null, true, false, this)
        walk.resolved.widgets.reverse()
        walk.resolved.markFrontWidgets()
        resolved[key] = walk.resolved
        return walk.resolved
    }

    fun addableWidgets(scene: SettingsScene): List<SettingsWidget> {
        val widgetIds = scene.widgets.map { it.widgetId }.toSet()
        return widgets
            .filter { !widgetIds.contains(it.id) && !isSceneWidgetShowing(it, scene) }
    }

    internal fun findScene(id: UUID): SettingsScene? {
        return scenesById[id]
    }

    internal fun findWidget(id: UUID): SettingsWidget? {
        return widgetsById[id]
    }
}

private data class SceneVisit(
    val sceneId: UUID,
    val enabled: Boolean,
    val remote: Boolean,
)

private data class SceneWalk(
    private val includeDisabledSceneWidgets: Boolean,
) {
    var resolved: ResolvedScene = ResolvedScene()
    var visited: MutableSet<SceneVisit> = mutableSetOf()

    fun visit(
        scene: SettingsScene,
        sceneWidgets: List<SettingsSceneWidget>,
        parentSceneWidget: SettingsSceneWidget?,
        parentsEnabled: Boolean,
        remote: Boolean,
        resolver: SceneResolver,
    ) {
        for (sceneWidget in sceneWidgets.reversed()) {
            val widget = resolver.findWidget(sceneWidget.widgetId) ?: continue
            val enabled = parentsEnabled && widget.enabled
            if (widget.type == SettingsWidgetType.scene &&
                (widget.enabled || includeDisabledSceneWidgets)
            ) {
                val nestedSceneId = widget.scene.sceneId
                val nestedScene = nestedSceneId?.let { resolver.findScene(it) }
                if (nestedScene != null &&
                    visited.add(SceneVisit(nestedScene.id, enabled, remote))
                ) {
                    visit(nestedScene, nestedScene.widgets, sceneWidget, enabled, remote, resolver)
                }
            }
            resolved.widgets.add(
                ResolvedSceneWidget(
                    scene = scene,
                    sceneWidget = sceneWidget,
                    widget = widget,
                    parentSceneWidget = parentSceneWidget,
                    parentsEnabled = parentsEnabled,
                    remote = remote,
                )
            )
        }
    }
}

private fun <T> firstById(items: List<T>, id: (T) -> UUID): Map<UUID, T> {
    val map = mutableMapOf<UUID, T>()
    for (item in items) {
        map.getOrPut(id(item)) { item }
    }
    return map
}

fun Model.makeSceneResolver(): SceneResolver {
    return SceneResolver(
        scenes = database.scenes + remoteSceneScenes,
        widgets = database.widgets + remoteSceneWidgets,
        remoteWidgetId = remoteSceneWidgets.firstOrNull()?.id,
    )
}

fun Model.resolveScene(
    scene: SettingsScene,
    includeRemote: Boolean = false,
    includeDisabledSceneWidgets: Boolean = false,
): ResolvedScene {
    return makeSceneResolver().resolve(
        scene,
        includeRemote = includeRemote,
        includeDisabledSceneWidgets = includeDisabledSceneWidgets,
    )
}

fun Model.drawnWidgetsInSelectedScene(): List<SettingsWidget> {
    val scene = getSelectedScene() ?: return emptyList()
    return resolveScene(scene).drawnWidgets().map { it.widget }
}

fun Model.addableWidgets(scene: SettingsScene): List<SettingsWidget> {
    return SceneResolver(scenes = database.scenes, widgets = database.widgets).addableWidgets(scene = scene)
}
