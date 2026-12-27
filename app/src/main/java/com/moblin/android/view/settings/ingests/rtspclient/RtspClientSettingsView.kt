package com.moblin.android.view.settings.ingests.rtspclient

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsRtspClient
import com.moblin.android.various.settings.SettingsRtspClientStream
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.CreateNameUrlSheetView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.various.model.reloadRtspClient
import com.moblin.android.various.model.updateRtspVideoSources

private fun status(numberOfEnabledStreams: Int): String {
    return numberOfEnabledStreams.toString()
}

private fun deleteStream(model: Model, rtspClient: SettingsRtspClient, indexes: Set<Int>) {
    rtspClient.streams = rtspClient.streams.filterIndexed { index, _ ->
        !indexes.contains(index)
    }.toMutableList()
    model.reloadRtspClient()
    model.updateRtspVideoSources()
}

@Composable
fun RtspClientSettingsView(
    model: Model = LocalModel.current,
    rtspClient: SettingsRtspClient,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    NavigationLink(
        destination = {
            RtspClientSettingsViewDestination(
                model = model,
                rtspClient = rtspClient,
                onNavigate = onNavigate,
            )
        },
    ) {
        Text(localized("RTSP client"))
        Spacer(Modifier.weight(1f))
        GrayTextView(text = status(rtspClient.streams.count { it.enabled }))
    }
}

@Composable
fun RtspClientSettingsViewDestination(
    model: Model = LocalModel.current,
    rtspClient: SettingsRtspClient,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    Form(title = "RTSP client") {
        Section(
            header = "Streams",
            footerContent = {
                SwipeLeftToDeleteHelpView(kind = localized("a stream"))
            },
        ) {
            ForEach(
                rtspClient.streams,
                id = { it.id },
                onDelete = { offsets ->
                    deleteStream(model, rtspClient, offsets)
                },
            ) { stream ->
                ContextMenuDeleteButton(
                    action = {
                        val offset = rtspClient.streams
                            .indexOfFirst { it.id == stream.id }
                        if (offset >= 0) {
                            deleteStream(model, rtspClient, setOf(offset))
                        }
                    },
                ) {
                    RtspClientStreamSettingsView(
                        model = model,
                        rtspClient = rtspClient,
                        stream = stream,
                    )
                }
            }
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                CreateNameUrlSheetView(
                    title = "Create stream",
                    existingItems = rtspClient.streams,
                    baseName = SettingsRtspClientStream.baseName,
                    placeholder = "rtsp://192.168.1.83/stream1",
                    allowedSchemes = listOf("rtsp"),
                    examples = rtspExamples,
                    presenting = presentingCreate,
                ) { name, url ->
                    val stream = SettingsRtspClientStream()
                    stream.name = name
                    stream.url = url
                    rtspClient.streams = (rtspClient.streams + stream).toMutableList()
                    model.updateRtspVideoSources()
                }
            }
        }
    }
}
