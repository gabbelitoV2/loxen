package com.moblin.android.remotecontrol

import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsMacrosAction
import com.moblin.android.various.settings.SettingsMacrosMacro
import com.moblin.android.various.settings.SettingsQuickButtonType
import com.moblin.android.various.settings.minZoomX
import java.util.UUID

private fun <T> isValidChange(old: T, new: T, isValid: (T) -> Boolean): Boolean {
    return old == new || isValid(new)
}

private fun isValidReference(old: UUID?, new: UUID?, ids: Set<UUID>): Boolean {
    return isValidChange(old, new) { value ->
        value?.let { ids.contains(it) } ?: true
    }
}

private fun <T> isValidReferences(old: Set<T>, new: Set<T>, ids: Set<T>): Boolean {
    return (new - old).all { it in ids }
}

private fun isValidMacroName(
    item: SettingsMacrosMacro,
    items: List<SettingsMacrosMacro>,
    oldItems: List<SettingsMacrosMacro>,
): Boolean {
    val oldItem = oldItems.firstOrNull { it.id == item.id }
    if (oldItem != null && oldItem.name == item.name) {
        return true
    }
    val name = item.name.trim()
    if (name.isEmpty()) {
        return false
    }
    return items.none {
        it.id != item.id && it.name.trim().equals(name, ignoreCase = true)
    }
}

private fun hasUniqueMacroActionIds(actions: List<SettingsMacrosAction>): Boolean {
    return actions.map { it.id }.toSet().size == actions.size
}

private fun isValidActionUpdate(
    action: SettingsMacrosAction,
    new: SettingsMacrosAction,
    database: Database,
    macroIds: Set<UUID>,
): Boolean {
    val sceneIds = database.scenes.map { it.id }.toSet()
    return isValidChange(action.zoomX, new.zoomX) { it.isFinite() && it >= minZoomX } &&
        isValidChange(action.delay, new.delay) { it in 1.0..60.0 } &&
        isValidChange(action.ifRunCount, new.ifRunCount) { it in 1..10 } &&
        isValidReference(action.sceneId, new.sceneId, sceneIds) &&
        isValidReference(action.eventSceneId, new.eventSceneId, sceneIds) &&
        isValidReferences(action.sceneIds, new.sceneIds, sceneIds) &&
        isValidReference(
            action.autoSceneSwitcherId,
            new.autoSceneSwitcherId,
            database.autoSceneSwitchers.switchers.map { it.id }.toSet(),
        ) &&
        isValidReference(
            action.gimbalPresetId,
            new.gimbalPresetId,
            database.gimbal.presets.map { it.id }.toSet(),
        ) &&
        isValidReference(
            action.soundId,
            new.soundId,
            database.alertsMediaGallery.allSounds().map { it.id }.toSet(),
        ) &&
        isValidReference(action.macroId, new.macroId, macroIds) &&
        isValidReferences(
            action.djiDevices,
            new.djiDevices,
            database.djiDevices.devices.map { it.id }.toSet(),
        ) &&
        isValidReferences(
            action.filters,
            new.filters,
            SettingsQuickButtonType.filters().toSet(),
        )
}

fun isValidRemoteControlMacroUpdate(
    database: Database,
    new: SettingsMacrosMacro,
    macros: List<SettingsMacrosMacro>,
): Boolean {
    val macro = database.macros.macros.firstOrNull { it.id == new.id } ?: SettingsMacrosMacro()
    val macroIds = macros.map { it.id }.toSet()
    return isValidMacroName(new, macros, database.macros.macros) &&
        isValidChange(macro.repeatCount, new.repeatCount) { it in 1..1_000_000 } &&
        hasUniqueMacroActionIds(new.actions) &&
        new.actions.all { newAction ->
            isValidActionUpdate(
                macro.actions.firstOrNull { it.id == newAction.id } ?: SettingsMacrosAction(),
                newAction,
                database,
                macroIds,
            )
        }
}

fun isValidRemoteControlMacrosOrder(macros: List<SettingsMacrosMacro>, ids: List<UUID>): Boolean {
    return ids.size == macros.size && ids.toSet() == macros.map { it.id }.toSet()
}
