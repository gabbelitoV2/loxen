package com.moblin.android.view.settings.scenes.widgets.widget.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.moblin.android.AppDelegate
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsWidgetBrowser
import com.moblin.android.videoeffects.browser.importBrowserWebsite
import com.moblin.android.view.utils.DocumentPickerView
import com.moblin.android.view.utils.TextButtonView
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.moblin.android.LocalModel

@Composable
fun WidgetBrowserFilesPickerView(
    model: Model = LocalModel.current,
    browser: SettingsWidgetBrowser,
    onSelected: (() -> Unit)? = null,
) {
    var showPicker by remember { mutableStateOf(false) }

    fun onUrl(url: String) {
        val directory = File(AppDelegate.context.cacheDir, UUID.randomUUID().toString())
        CoroutineScope(Dispatchers.IO).launch {
            val root = try {
                importBrowserWebsite(from = File(url), to = directory)
            } catch (error: Throwable) {
                CoroutineScope(Dispatchers.Main).launch {
                    model.makeErrorToast(
                        title = localized("Failed to load website"),
                        subTitle = error.localizedMessage ?: "",
                    )
                }
                return@launch
            }
            CoroutineScope(Dispatchers.Main).launch {
                if (root == null) {
                    directory.let { it.exists() && it.deleteRecursively() }
                    model.makeErrorToast(title = localized("No index.html found"))
                    return@launch
                }
                browser.fileName = File(url).name
                model.browserStorage.add(id = browser.id, url = root)
                directory.let { it.exists() && it.deleteRecursively() }
                onSelected?.invoke()
            }
        }
    }

    Section(
        header = localized("Website"),
        footer = localized("A single HTML file, or a zip file with an index.html at its root."),
    ) {
        TextButtonView(
            title = if (browser.fileName.isEmpty()) localized("Select website") else browser.fileName,
        ) {
            showPicker = true
            model.onDocumentPickerUrl = { url -> onUrl(url) }
        }
        Sheet(isPresented = showPicker, onDismissRequest = { showPicker = false }) {
            DocumentPickerView(model = model, types = listOf("html", "zip"))
        }
    }
}
