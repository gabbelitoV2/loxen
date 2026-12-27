package com.moblin.android.view.settings.screencapture

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.moblin.android.localized
import com.moblin.android.media.haishinkit.media.MacScreenCaptureApplication
import com.moblin.android.media.haishinkit.media.MacScreenCaptureContent
import com.moblin.android.media.haishinkit.media.MacScreenCaptureDisplay
import com.moblin.android.media.haishinkit.media.MacScreenCaptureWindow
import com.moblin.android.media.haishinkit.media.findMacScreenCaptureWindow
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.listScreenCaptureContent
import com.moblin.android.various.model.screenCaptureSettingsUpdated
import com.moblin.android.various.model.unknownSad
import com.moblin.android.various.model.updateScreenCaptureVideoSources
import com.moblin.android.various.settings.SettingsScreenCapture
import com.moblin.android.various.settings.SettingsScreenCaptureType
import com.moblin.android.various.settings.SettingsScreenCaptures
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.TextButtonView
import kotlinx.coroutines.launch
import com.moblin.android.LocalModel

@Composable
private fun DisplayPickerView(
    model: Model = LocalModel.current,
    screenCapture: SettingsScreenCapture,
    displays: List<MacScreenCaptureDisplay>,
) {
    fun uuids(): List<String> {
        val uuids = displays.map { it.uuid }.toMutableList()
        if (screenCapture.displayUuid.isNotEmpty() && !uuids.contains(screenCapture.displayUuid)) {
            uuids.add(screenCapture.displayUuid)
        }
        return uuids
    }

    fun name(uuid: String): String {
        val index = displays.indexOfFirst { it.uuid == uuid }
        return if (index != -1) {
            localized(
                "Display %d (%dx%d)",
            ).format(
                index + 1,
                displays[index].width,
                displays[index].height,
            )
        } else {
            unknownSad
        }
    }

    fun setDisplayUuid(displayUuid: String) {
        screenCapture.displayUuid = displayUuid
        model.screenCaptureSettingsUpdated(screenCapture.id)
    }

    Picker(
        "Display",
        selection = screenCapture.displayUuid,
        options = listOf("") + uuids(),
        text = { uuid ->
            if (uuid == "") {
                localized("-- None --")
            } else {
                name(uuid)
            }
        },
    ) { displayUuid ->
        setDisplayUuid(displayUuid)
    }
}

@Composable
private fun ApplicationPickerView(
    model: Model = LocalModel.current,
    screenCapture: SettingsScreenCapture,
    applications: List<MacScreenCaptureApplication>,
) {
    fun items(): List<MacScreenCaptureApplication> {
        val items = applications.toMutableList()
        if (screenCapture.bundleIdentifier.isNotEmpty() &&
            items.none { it.bundleIdentifier == screenCapture.bundleIdentifier }
        ) {
            items.add(
                MacScreenCaptureApplication(
                    bundleIdentifier = screenCapture.bundleIdentifier,
                    name = screenCapture.applicationName,
                )
            )
        }
        return items
    }

    fun setBundleIdentifier(bundleIdentifier: String) {
        screenCapture.bundleIdentifier = bundleIdentifier
        screenCapture.applicationName = applications
            .firstOrNull { it.bundleIdentifier == bundleIdentifier }?.name ?: ""
        model.screenCaptureSettingsUpdated(screenCapture.id)
    }

    Picker(
        "Application",
        selection = screenCapture.bundleIdentifier,
        options = listOf("") + items().map { it.bundleIdentifier },
        text = { bundleIdentifier ->
            if (bundleIdentifier == "") {
                localized("-- None --")
            } else {
                items().firstOrNull { it.bundleIdentifier == bundleIdentifier }?.name ?: ""
            }
        },
    ) { bundleIdentifier ->
        setBundleIdentifier(bundleIdentifier)
    }
}

@Composable
private fun WindowPickerView(
    model: Model = LocalModel.current,
    screenCapture: SettingsScreenCapture,
    windows: List<MacScreenCaptureWindow>,
) {
    fun items(): List<MacScreenCaptureWindow> {
        val items = windows.toMutableList()
        val windowId = screenCapture.windowId
        if (windowId != 0u &&
            findMacScreenCaptureWindow(
                items,
                screenCapture.bundleIdentifier,
                windowId.toInt(),
            ) == null
        ) {
            items.removeAll { it.id == windowId.toInt() }
            items.add(
                MacScreenCaptureWindow(
                    id = windowId.toInt(),
                    bundleIdentifier = screenCapture.bundleIdentifier,
                    applicationName = screenCapture.applicationName,
                    title = screenCapture.windowTitle,
                )
            )
        }
        return items
    }

    fun setWindowId(windowId: UInt) {
        val window = windows.firstOrNull { it.id.toUInt() == windowId }
        screenCapture.windowId = windowId
        screenCapture.bundleIdentifier = window?.bundleIdentifier ?: ""
        screenCapture.applicationName = window?.applicationName ?: ""
        screenCapture.windowTitle = window?.title ?: ""
        model.screenCaptureSettingsUpdated(screenCapture.id)
    }

    Picker(
        "Window",
        selection = screenCapture.windowId,
        options = listOf(0u) + items().map { it.id.toUInt() },
        text = { windowId ->
            if (windowId == 0u) {
                localized("-- None --")
            } else {
                items().firstOrNull { it.id.toUInt() == windowId }?.let {
                    "${it.applicationName} — ${it.title}"
                } ?: ""
            }
        },
    ) { windowId ->
        setWindowId(windowId)
    }
}

@Composable
fun ScreenCaptureTargetView(
    model: Model = LocalModel.current,
    screenCapture: SettingsScreenCapture,
) {
    var content by remember { mutableStateOf(MacScreenCaptureContent()) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            content = model.listScreenCaptureContent()
        }
    }

    fun setType(type: SettingsScreenCaptureType) {
        if (type == screenCapture.type) {
            return
        }
        screenCapture.setType(type)
        model.screenCaptureSettingsUpdated(screenCapture.id)
    }

    fun setShowCursor(showCursor: Boolean) {
        screenCapture.showCursor = showCursor
        model.screenCaptureSettingsUpdated(screenCapture.id)
    }

    Section(
        footerContent = if (screenCapture.type == SettingsScreenCaptureType.window) {
            {
                Text(
                    localized(
                        "A window is captured until it is closed. Select a window again to capture another one."
                    )
                )
            }
        } else {
            null
        },
    ) {
        Picker(
            "Type",
            selection = screenCapture.type,
            options = SettingsScreenCaptureType.entries,
            text = { it.toString() },
        ) { type ->
            setType(type)
        }
        LaunchedEffect(Unit) {
            refresh()
        }
        when (screenCapture.type) {
            SettingsScreenCaptureType.display -> DisplayPickerView(
                model = model,
                screenCapture = screenCapture,
                displays = content.displays,
            )
            SettingsScreenCaptureType.application -> ApplicationPickerView(
                model = model,
                screenCapture = screenCapture,
                applications = content.applications,
            )
            SettingsScreenCaptureType.window -> WindowPickerView(
                model = model,
                screenCapture = screenCapture,
                windows = content.windows,
            )
        }
        Toggle(
            "Show cursor",
            isOn = screenCapture.showCursor,
        ) { showCursor ->
            setShowCursor(showCursor)
        }
    }
    Section {
        TextButtonView("Refresh") {
            refresh()
        }
    }
}

@Composable
fun ScreenCaptureSettingsView(
    model: Model = LocalModel.current,
    screenCaptures: SettingsScreenCaptures,
    screenCapture: SettingsScreenCapture,
) {
    NavigationLink(
        destination = {
            Form(title = "Screen capture") {
                Section {
                    val currentName = screenCapture.name
                    var previousName by remember { mutableStateOf(currentName) }
                    LaunchedEffect(currentName) {
                        if (currentName != previousName) {
                            previousName = currentName
                            model.updateScreenCaptureVideoSources()
                        }
                    }
                    NameEditView(
                        name = screenCapture.name,
                        onNameChange = { screenCapture.name = it },
                        existingNames = screenCaptures.captures,
                    )
                }
                ScreenCaptureTargetView(
                    model = model,
                    screenCapture = screenCapture,
                )
            }
        },
    ) {
        Text(screenCapture.name)
    }
}
