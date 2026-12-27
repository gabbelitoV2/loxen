package com.moblin.android.various.model

import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlMacroUpdate
import com.moblin.android.remotecontrol.isValidRemoteControlMacrosOrder
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsMacrosAction
import com.moblin.android.various.settings.SettingsMacrosMacro
import com.moblin.android.various.utils.makeUniqueName
import java.util.UUID
import com.moblin.android.various.utils.add

fun updateMacroAction(action: SettingsMacrosAction, new: SettingsMacrosAction) {
    action.function = new.function
    action.sceneId = new.sceneId
    action.sceneIds = new.sceneIds
    action.autoSceneSwitcherId = new.autoSceneSwitcherId
    action.zoomX = new.zoomX
    action.gimbalPresetId = new.gimbalPresetId
    action.chatMessage = new.chatMessage
    action.notificationMessage = new.notificationMessage
    action.soundId = new.soundId
    action.delay = new.delay
    action.macroId = new.macroId
    action.djiDevices = new.djiDevices
    action.filters = new.filters
    action.record = new.record
    action.mute = new.mute
    action.torch = new.torch
    action.reaction = new.reaction
    action.ifValue = new.ifValue
    action.ifComparison = new.ifComparison
    action.ifOtherValue = new.ifOtherValue
    action.ifRunCount = new.ifRunCount
    action.event = new.event
    action.eventMinimumAmount = new.eventMinimumAmount
    action.eventText = new.eventText
    action.eventSceneId = new.eventSceneId
}

fun updateMacro(macro: SettingsMacrosMacro, new: SettingsMacrosMacro) {
    macro.name = new.name
    macro.repeatMode = new.repeatMode
    macro.repeatCount = new.repeatCount
    macro.closePanelOnRun = new.closePanelOnRun
    macro.runAtAppStart = new.runAtAppStart
    macro.actions = new.actions.map { newAction ->
        val action = macro.actions.firstOrNull { it.id == newAction.id }
        if (action == null) {
            newAction
        } else {
            updateMacroAction(action, newAction)
            action
        }
    }.toMutableList()
}

fun Model.remoteControlGetMacros(): List<SettingsMacrosMacro> {
    return database.macros.macros.toList()
}

fun Model.remoteControlCreateMacro(macro: SettingsMacrosMacro): Boolean {
    val macros = database.macros
    if (macros.macros.any { it.id == macro.id }) {
        return false
    }
    if (macro.name.isEmpty()) {
        macro.name = makeUniqueName(
            name = SettingsMacrosMacro.baseName,
            existingNames = macros.macros
        )
    }
    if (!isValidRemoteControlMacroUpdate(
            database = database,
            new = macro,
            macros = macros.macros + listOf(macro)
        )
    ) {
        return false
    }
    macros.macros = macros.macros + listOf(macro)
    macrosTextFormatChanged()
    remoteControlMacrosStateChanged()
    return true
}

fun Model.remoteControlUpdateMacro(macro: SettingsMacrosMacro): Boolean {
    val macros = database.macros.macros.toMutableList()
    val index = macros.indexOfFirst { it.id == macro.id }
    if (index < 0) {
        return false
    }
    val oldMacro = macros[index]
    macros[index] = macro
    if (!isValidRemoteControlMacroUpdate(database = database, new = macro, macros = macros)) {
        return false
    }
    updateMacro(oldMacro, macro)
    macrosTextFormatChanged()
    remoteControlMacrosStateChanged()
    return true
}

fun Model.remoteControlDeleteMacro(id: UUID): Boolean {
    val macro = database.macros.macros.firstOrNull { it.id == id } ?: return false
    stopMacro(macro = macro)
    database.macros.macros = database.macros.macros.filter { it !== macro }
    remoteControlMacrosStateChanged()
    return true
}

fun Model.remoteControlSetMacrosOrder(ids: List<UUID>): Boolean {
    val macros = database.macros.macros
    if (!isValidRemoteControlMacrosOrder(macros = macros, ids = ids)) {
        return false
    }
    database.macros.macros = ids.mapNotNull { id ->
        macros.firstOrNull { it.id == id }
    }.toMutableList()
    remoteControlMacrosStateChanged()
    return true
}

fun Model.remoteControlPatchMacro(id: UUID, patch: RemoteControlJsonValue): Boolean {
    val macro = database.macros.macros.firstOrNull { it.id == id } ?: return false
    val patched = remoteControlPatched(macro, patch) ?: return false
    if (patched.id != id) {
        return false
    }
    return remoteControlUpdateMacro(macro = patched)
}
