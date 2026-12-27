package com.moblin.android.view.utils

import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.moblin.android.platform.DocumentPicker
import com.moblin.android.various.model.Model
import com.moblin.android.LocalModel

@Composable
fun DocumentPickerView(model: Model = LocalModel.current, types: List<String>, asCopy: Boolean = true) {
    if ("folder" in types) {
        val launcher = DocumentPicker.rememberLauncher(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                model.onDocumentPickerUrl?.invoke(uri.toString())
            }
        }
        LaunchedEffect(Unit) {
            launcher.launch(null)
        }
    } else {
        val launcher = DocumentPicker.rememberLauncher(ActivityResultContracts.OpenDocument()) { uri ->
            DocumentPicker.copy(uri) { url ->
                model.onDocumentPickerUrl?.invoke(url)
            }
        }
        LaunchedEffect(Unit) {
            launcher.launch(DocumentPicker.contentTypes(*types.toTypedArray()))
        }
    }
}
