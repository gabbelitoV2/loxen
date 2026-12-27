package com.moblin.android.view.settings.deeplinkcreator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.move
import com.moblin.android.platform.swiftui.remove
import com.moblin.android.various.settings.DeepLinkCreator
import com.moblin.android.various.settings.DeepLinkCreatorStream
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameUrlSheetView

@Composable
fun DeepLinkCreatorStreamsSettingsView(deepLinkCreator: DeepLinkCreator) {
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = "Streams") {
        Section {
            ForEach(
                deepLinkCreator.streams,
                id = { it.id },
                onDelete = { offsets ->
                    deepLinkCreator.streams.remove(atOffsets = offsets)
                },
                onMove = { froms, to ->
                    deepLinkCreator.streams.move(fromOffsets = froms, toOffset = to)
                },
            ) { stream ->
                ContextMenuDeleteButton(action = {
                    deepLinkCreator.streams.removeAll { it.id == stream.id }
                }) {
                    DeepLinkCreatorStreamSettingsView(
                        deepLinkCreator = deepLinkCreator,
                        stream = stream
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateNameUrlSheetView(
                    title = "Create stream",
                    existingItems = deepLinkCreator.streams,
                    baseName = DeepLinkCreatorStream.baseName,
                    placeholder = deepLinkCreatorStreamUrlPlaceholder,
                    allowedSchemes = null,
                    examples = deepLinkCreatorStreamUrlExamples,
                    presenting = presentingCreate,
                ) { name, url ->
                    val stream = DeepLinkCreatorStream()
                    stream.name = name
                    stream.url = url
                    deepLinkCreator.streams.add(stream)
                }
            }
        }
    }
}
