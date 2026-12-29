package com.moblin.android.various.model

import androidx.compose.ui.graphics.Color
import com.moblin.android.common.various.RgbColor
import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.isValidRemoteControlDisplayUpdate
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsDisplay
import com.moblin.android.various.settings.SettingsQuickButtons
import com.moblin.android.various.settings.SettingsShow

private fun RgbColor.color(): Color =
    Color(
        red = red.toFloat() / 255f,
        green = green.toFloat() / 255f,
        blue = blue.toFloat() / 255f,
    )

private fun updateQuickButtons(quickButtons: SettingsQuickButtons, new: SettingsQuickButtons) {
    quickButtons.enableScroll.value = new.enableScroll.value
    quickButtons.twoColumns.value = new.twoColumns.value
    quickButtons.bigButtons.value = new.bigButtons.value
    quickButtons.showName.value = new.showName.value
}

private fun updateShow(show: SettingsShow, new: SettingsShow) {
    show.stream = new.stream
    show.cameras = new.cameras
    show.microphone = new.microphone
    show.zoom = new.zoom
    show.obsStatus = new.obsStatus
    show.events = new.events
    show.chat = new.chat
    show.viewers = new.viewers
    show.audioLevel = new.audioLevel
    show.systemMonitor = new.systemMonitor
    show.location = new.location
    show.ingests = new.ingests
    show.moblink = new.moblink
    show.remoteControl = new.remoteControl
    show.moblinCloud = new.moblinCloud
    show.djiDevices = new.djiDevices
    show.gameController = new.gameController
    show.speed = new.speed
    show.uptime = new.uptime
    show.bonding = new.bonding
    show.bondingRtts = new.bondingRtts
    show.catPrinter = new.catPrinter
    show.workoutDevice = new.workoutDevice
    show.zoomPresets = new.zoomPresets
    show.zoomSlider = new.zoomSlider
}

fun Model.remoteControlGetDisplay(): SettingsDisplay {
    return database.display
}

fun Model.remoteControlPatchDisplay(patch: RemoteControlJsonValue): Boolean {
    val patched = remoteControlPatched(database.display, patch) ?: return false
    return remoteControlUpdateDisplay(display = patched)
}

fun Model.remoteControlUpdateDisplay(display: SettingsDisplay): Boolean {
    val new = display
    val display = database.display
    if (!isValidRemoteControlDisplayUpdate(display = display, new = new)) {
        return false
    }
    updateQuickButtons(display.quickButtons, new.quickButtons)
    updateDisplayButtons(display, new)
    if (display.streamButtonColor != new.streamButtonColor) {
        display.streamButtonColor = new.streamButtonColor
        display.streamButtonColorColor = new.streamButtonColor.color()
    }
    updateShow(display.show, new.show)
    display.bigAudioLevelMeter = new.bigAudioLevelMeter
    display.zoomAndSceneButtonsLayout = new.zoomAndSceneButtonsLayout
    display.zoomAndSceneBigButtons = new.zoomAndSceneBigButtons
    updateDisplayGeneral(display, new)
    return true
}

private fun Model.updateDisplayButtons(display: SettingsDisplay, new: SettingsDisplay) {
    val changes = ChangeTracker()
    val buttons = new.buttons.mapNotNull { newButton ->
        val button = display.buttons.firstOrNull { it.id == newButton.id } ?: return@mapNotNull null
        changes.apply({ button.enabled.value }, { button.enabled.value = it }, newButton.enabled.value)
        changes.apply({ button.page.value }, { button.page.value = it }, newButton.page.value)
        if (changes.apply({ button.backgroundColor }, { button.backgroundColor = it }, newButton.backgroundColor)) {
            button.color.value = newButton.backgroundColor.color()
        }
        button
    }
    changes.applyItems(display.buttons, buttons) { it.id }
    display.buttons = buttons.toMutableList()
    if (changes.changed) {
        updateQuickButtonPairs()
    }
}

private fun Model.updateDisplayGeneral(display: SettingsDisplay, new: SettingsDisplay) {
    val changes = ChangeTracker()
    if (changes.apply(
            { display.externalDisplayContent },
            { display.externalDisplayContent = it },
            new.externalDisplayContent,
        )
    ) {
        setExternalDisplayContent()
    }
    val names = ChangeTracker()
    val networkInterfaceNames = new.networkInterfaceNames.mapNotNull { newName ->
        val name = display.networkInterfaceNames.firstOrNull { it.id == newName.id }
        if (name != null) {
            names.apply({ name.name }, { name.name = it }, newName.name)
        }
        name
    }
    names.applyItems(display.networkInterfaceNames, networkInterfaceNames) { it.id }
    display.networkInterfaceNames = networkInterfaceNames.toMutableList()
    if (names.changed) {
        networkInterfaceNamesUpdated()
    }
    display.lowBitrateWarning = new.lowBitrateWarning
    display.startStopRecordingConfirmations = new.startStopRecordingConfirmations
    if (changes.apply({ display.vibrate }, { display.vibrate = it }, new.vibrate)) {
        setAllowHapticsAndSystemSoundsDuringRecording()
    }
    if (changes.apply(
            { display.autoRotateToPortrait },
            { display.autoRotateToPortrait = it },
            new.autoRotateToPortrait,
        )
    ) {
        updateAutoRotateToPortrait()
    }
    if (display.portrait != new.portrait) {
        setDisplayPortrait(portrait = new.portrait)
    }
    if (changes.apply(
            { display.portraitVideoOffsetFromTop },
            { display.portraitVideoOffsetFromTop = it },
            new.portraitVideoOffsetFromTop,
        )
    ) {
        portraitVideoOffsetFromTop.value = new.portraitVideoOffsetFromTop
    }
}
