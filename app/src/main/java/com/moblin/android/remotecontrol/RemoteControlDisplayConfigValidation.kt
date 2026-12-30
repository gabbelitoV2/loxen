package com.moblin.android.remotecontrol

import com.moblin.android.various.settings.SettingsDisplay
import com.moblin.android.various.settings.SettingsNetworkInterfaceName
import com.moblin.android.various.settings.SettingsQuickButton

fun isValidRemoteControlDisplayUpdate(display: SettingsDisplay, new: SettingsDisplay): Boolean {
    return isValidChange(display.portraitVideoOffsetFromTop, new.portraitVideoOffsetFromTop) {
        it in 0.0..1.0
    } &&
        new.buttons.size == display.buttons.size &&
        hasUniqueRemoteControlIds(new.buttons) &&
        new.buttons.all { isValidButton(display, it) } &&
        hasUniqueRemoteControlIds(new.networkInterfaceNames) &&
        new.networkInterfaceNames.all { isValidNetworkInterfaceName(display, it) }
}

private fun isValidButton(display: SettingsDisplay, new: SettingsQuickButton): Boolean {
    val button = display.buttons.firstOrNull { it.id == new.id } ?: return false
    return isValidChange(button.page.value, new.page.value) { SettingsQuickButton.isValidPage(page = it) } &&
        isValidChange(button.enabled.value, new.enabled.value) { it || !button.isOn.value }
}

private fun isValidNetworkInterfaceName(display: SettingsDisplay, new: SettingsNetworkInterfaceName): Boolean {
    return display.networkInterfaceNames.any { it.id == new.id && it.interfaceName == new.interfaceName }
}
