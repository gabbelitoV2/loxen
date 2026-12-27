package com.moblin.android.view.settings.ingests.mobcamclient

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.*
import com.moblin.android.various.model.*
import com.moblin.android.various.settings.SettingsMobcamClient
import com.moblin.android.various.settings.SettingsMobcamClientStream
import com.moblin.android.various.utils.makeOffsets
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameSectionView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.makeCreateName
import com.moblin.android.view.utils.nameInUseError
import com.moblin.android.LocalModel

@Composable
private fun CreateMobcamClientStreamView(
    model: Model = LocalModel.current,
    mobcamClient: SettingsMobcamClient,
    presenting: MutableState<Boolean>,
) {
    val existingNames = remember { mutableStateOf<List<String>>(emptyList()) }
    val name = remember { mutableStateOf("") }

    fun create() {
        val stream = SettingsMobcamClientStream()
        stream.name = makeCreateName(
            name = name.value,
            baseName = SettingsMobcamClientStream.baseName,
            existingNames = mobcamClient.streams,
        )
        mobcamClient.streams.add(stream)
        model.updateMobcamVideoSourcesAndMics()
        presenting.value = false
    }

    Form(
        title = "Create stream",
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        CreateNameSectionView(
            name = name,
            baseName = SettingsMobcamClientStream.baseName,
            existingNames = existingNames.value,
        )
        Section {
            TextButtonView(title = "Create") {
                if (nameInUseError(name = name.value.trim(), existingNames = existingNames.value) == null) {
                    create()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        existingNames.value = mobcamClient.streams.map { it.name }
        onDispose {}
    }
}

@Composable
fun MobcamClientSettingsView(
    model: Model = LocalModel.current,
    mobcamClient: SettingsMobcamClient,
) {
    val numberOfEnabledStreams = remember { mutableStateOf(0) }
    val presentingCreate = remember { mutableStateOf(false) }

    fun status(): String = numberOfEnabledStreams.value.toString()

    fun deleteStream(at: IndexSet) {
        mobcamClient.streams.remove(atOffsets = at)
        model.reloadMobcamClient()
        model.updateMobcamVideoSourcesAndMics()
    }

    NavigationLink(
        destination = {
            Form(title = "Mobcam client") {
                Section {
                    Text(
                        localized(
                            "The Mobcam client allows Moblin to receive video and audio from an iPhone or iPad running Moblin, connected to this computer with a USB cable. Set the stream URL to mobcam://localhost:7790 in Moblin on the iPhone or iPad.",
                        ),
                    )
                }
                Section(
                    header = "Streams",
                    footerContent = {
                        SwipeLeftToDeleteHelpView(kind = localized("a stream"))
                    },
                ) {
                    ForEach(
                        items = mobcamClient.streams,
                        id = { it.id },
                        onDelete = { offsets -> deleteStream(at = offsets) },
                    ) { stream ->
                        ContextMenuDeleteButton(
                            disabled = false,
                            action = {
                                val offset = mobcamClient.streams.indexOfFirst { it.id == stream.id }
                                if (offset != -1) {
                                    deleteStream(at = setOf(offset))
                                }
                            },
                        ) {
                            MobcamClientStreamSettingsView(
                                model = model,
                                mobcamClient = mobcamClient,
                                stream = stream,
                            )
                        }
                    }
                    CreateButtonView(action = { presentingCreate.value = true })
                    Sheet(
                        isPresented = presentingCreate.value,
                        onDismissRequest = { presentingCreate.value = false },
                    ) {
                        CreateMobcamClientStreamView(
                            model = model,
                            mobcamClient = mobcamClient,
                            presenting = presentingCreate,
                        )
                    }
                }
            }
        },
    ) {
        Text(localized("Mobcam client"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status())
    }

    DisposableEffect(Unit) {
        numberOfEnabledStreams.value = mobcamClient.streams.count { it.enabled }
        onDispose {}
    }
}
