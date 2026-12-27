package com.moblin.android.view.settings.streams.stream.wizard.networksetup

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.streamingplatforms.doink.DoinkApi
import com.moblin.android.streamingplatforms.doink.DoinkApiResult
import com.moblin.android.streamingplatforms.doink.DoinkApiSettings
import com.moblin.android.various.model.CreateStreamWizard
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.WizardPlatform
import com.moblin.android.view.settings.streams.stream.CreateStreamWizardToolbar
import com.moblin.android.view.settings.streams.stream.WizardNextButtonView
import com.moblin.android.view.settings.streams.stream.doink.DoinkTargetsView
import com.moblin.android.view.settings.streams.stream.wizard.StreamWizardGeneralSettingsView
import com.moblin.android.LocalModel

@Composable
fun StreamWizardNetworkSetupDoinkTargetsSettingsView(
    model: Model = LocalModel.current,
    createStreamWizard: CreateStreamWizard,
    platform: String,
) {
    val info = remember { mutableStateOf<DoinkApiSettings?>(null) }

    fun api(): DoinkApi {
        return DoinkApi(accessToken = createStreamWizard.doinkStream.doinkAccessToken)
    }

    fun load() {
        api().getStream { result ->
            if (result is DoinkApiResult.Success) {
                info.value = result.value.settings
            }
        }
    }

    fun targetPlatform(): String {
        return when (createStreamWizard.platform) {
            WizardPlatform.twitch -> "twitch"
            WizardPlatform.kick -> "kick"
            else -> "custom"
        }
    }

    fun targetKey(): String {
        return if (createStreamWizard.platform == WizardPlatform.twitch) {
            createStreamWizard.directStreamKey
        } else {
            ""
        }
    }

    LaunchedEffect(Unit) {
        load()
    }

    Form(
        title = "Multi streaming",
        toolbar = {
            CreateStreamWizardToolbar(createStreamWizard = createStreamWizard)
        },
    ) {
        Section {
            Text(
                localized("doink.tv sends your stream to these destinations. Add %s to stream there.").format(platform),
                style = formBodyStyle,
            )
        }
        DoinkTargetsView(
            api = api(),
            info = info,
            platform = targetPlatform(),
            key = targetKey(),
        ) { result ->
            if (result is DoinkApiResult.Error) {
                model.makeErrorToast(
                    title = result.message ?: localized("Failed to update doink.tv"),
                )
            }
            load()
        }
        Section {
            NavigationLink(
                destination = {
                    StreamWizardGeneralSettingsView(
                        model = model,
                        createStreamWizard = createStreamWizard,
                    )
                },
            ) {
                WizardNextButtonView()
            }
        }
    }
}
