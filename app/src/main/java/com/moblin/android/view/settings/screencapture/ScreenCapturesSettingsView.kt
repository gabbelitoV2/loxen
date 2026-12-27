package com.moblin.android.view.settings.screencapture

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.moblin.android.LocalModel
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.remove
import com.moblin.android.various.model.*
import com.moblin.android.various.settings.SettingsScreenCapture
import com.moblin.android.various.settings.SettingsScreenCaptures
import com.moblin.android.various.utils.makeOffsets
import com.moblin.android.various.utils.makeUniqueName
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView

private fun deleteScreenCapture(
    model: Model,
    screenCaptures: SettingsScreenCaptures,
    offsets: Set<Int>,
) {
    val ids = offsets.map { screenCaptures.captures[it].id }
    screenCaptures.captures.remove(atOffsets = offsets)
    model.updateScreenCaptureVideoSources()
    for (id in ids) {
        model.screenCaptureSettingsUpdated(id = id)
    }
}

@Composable
fun ScreenCapturesSettingsView(
    model: Model = LocalModel.current,
    screenCaptures: SettingsScreenCaptures,
) {
    Form(title = "Screen captures") {
        Section {
            Text(localized("Use a display, an application or a window as video source and mic."))
        }
        Section(
            footerContent = {
                SwipeLeftToDeleteHelpView(kind = localized("a screen capture"))
            }
        ) {
            ForEach(
                items = screenCaptures.captures,
                id = { it.id },
                onDelete = { offsets ->
                    deleteScreenCapture(model, screenCaptures, offsets)
                }
            ) { screenCapture ->
                ContextMenuDeleteButton(action = {
                    makeOffsets(screenCaptures.captures, screenCapture.id)?.let { offset ->
                        deleteScreenCapture(model, screenCaptures, setOf(offset))
                    }
                }) {
                    ScreenCaptureSettingsView(
                        model = model,
                        screenCaptures = screenCaptures,
                        screenCapture = screenCapture,
                    )
                }
            }
            CreateButtonView {
                val screenCapture = SettingsScreenCapture()
                screenCapture.name = makeUniqueName(
                    name = SettingsScreenCapture.baseName,
                    existingNames = screenCaptures.captures,
                )
                screenCaptures.captures.add(screenCapture)
                model.updateScreenCaptureVideoSources()
            }
        }
    }
}
