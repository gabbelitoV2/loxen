package com.moblin.android.view.settings.streams.stream.wizard.platform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.streamingplatforms.doink.DoinkApi
import com.moblin.android.streamingplatforms.doink.DoinkApiIngest
import com.moblin.android.streamingplatforms.doink.DoinkApiResult
import com.moblin.android.various.model.CreateStreamWizard
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.WizardNetworkSetup
import com.moblin.android.various.model.WizardPlatform
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.utils.makeUniqueName
import com.moblin.android.view.settings.streams.stream.CreateStreamWizardToolbar
import com.moblin.android.view.settings.streams.stream.GrayTextView
import com.moblin.android.view.settings.streams.stream.WizardNextButtonView
import com.moblin.android.view.settings.streams.stream.doink.DoinkIngestView
import com.moblin.android.view.settings.streams.stream.wizard.StreamWizardGeneralSettingsView
import com.moblin.android.view.settings.streams.stream.wizard.networksetup.StreamWizardNetworkSetupDoinkTargetsSettingsView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.LocalModel
import com.moblin.android.various.model.doinkLogin
import com.moblin.android.various.model.doinkLogout

@Composable
fun StreamWizardDoinkSettingsView(
    model: Model = LocalModel.current,
    createStreamWizard: CreateStreamWizard,
    stream: SettingsStream,
    platform: String? = null,
) {
    var ingest by remember { mutableStateOf<DoinkApiIngest?>(null) }

    fun loggedIn(): Boolean = stream.doinkAccessToken.isNotEmpty()

    fun loadIngest() {
        ingest = null
        if (!loggedIn()) {
            return
        }
        val accessToken = stream.doinkAccessToken
        DoinkApi(accessToken = accessToken).getStream { result ->
            when (result) {
                is DoinkApiResult.Success -> {
                    val doinkStream = result.value
                    if (accessToken != stream.doinkAccessToken) {
                        return@getStream
                    }
                    ingest = doinkStream.ingest
                    stream.url = doinkStream.ingest.srtlaUrl
                    stream.doinkChannelName = doinkStream.ingest.handle
                }
                else -> {}
            }
        }
    }

    val streamUrl = binding(get = { stream.url }, set = { stream.url = it })

    Form(
        title = localized("doink.tv"),
        toolbar = { CreateStreamWizardToolbar(createStreamWizard = createStreamWizard) },
    ) {
        Section {
            if (loggedIn()) {
                TextButtonView(title = "Logout") {
                    model.doinkLogout(stream = stream)
                    ingest = null
                }
            } else {
                TextButtonView(title = "Login") {
                    model.doinkLogin(stream = stream) { loadIngest() }
                }
            }
        }
        ingest?.let { currentIngest ->
            Section {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(localized("Channel name"), style = formBodyStyle)
                    Spacer(Modifier.weight(1f))
                    GrayTextView(currentIngest.handle)
                }
                DoinkIngestView(ingest = currentIngest, url = streamUrl)
            }
        }
        Section {
            NavigationLink(
                destination = {
                    val p = platform
                    if (p != null) {
                        StreamWizardNetworkSetupDoinkTargetsSettingsView(
                            model = model,
                            createStreamWizard = createStreamWizard,
                            platform = p,
                        )
                    } else {
                        StreamWizardGeneralSettingsView(
                            model = model,
                            createStreamWizard = createStreamWizard,
                        )
                    }
                },
                enabled = ingest != null,
            ) {
                WizardNextButtonView()
            }
        }
    }

    DisposableEffect(Unit) {
        if (platform != null) {
            createStreamWizard.networkSetup = WizardNetworkSetup.doink
        } else {
            createStreamWizard.platform = WizardPlatform.doink
            createStreamWizard.networkSetup = WizardNetworkSetup.doink
            createStreamWizard.name = makeUniqueName(
                name = "doink.tv",
                existingNames = model.database.streams,
            )
        }
        if (ingest == null) {
            loadIngest()
        }
        onDispose {}
    }
}
