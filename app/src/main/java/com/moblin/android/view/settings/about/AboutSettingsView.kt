package com.moblin.android.view.settings.about

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.moblin.android.LocalModel
import com.moblin.android.LocalOnNavigate
import com.moblin.android.common.various.appVersion
import com.moblin.android.localized
import com.moblin.android.various.model.MacUpdate
import com.moblin.android.various.model.MacUpdateState
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.checkForMacUpdate
import com.moblin.android.various.model.installMacUpdate
import com.moblin.android.various.utils.isMac
import com.moblin.android.view.CloseButtonTopRightView
import com.moblin.android.view.utils.ExternalUrlButtonView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextItemLocalizedView
import com.moblin.android.platform.swiftui.*

@Composable
private fun MacUpdateView(model: Model = LocalModel.current, macUpdate: MacUpdate) {
    val release by macUpdate.release.collectAsState()
    val state by macUpdate.state.collectAsState()
    Section(
        footerContent = {
            if (state == MacUpdateState.downloading) {
                Text(text = localized("Downloading the update. The installer opens when it is ready."))
            }
        },
    ) {
        release?.let { release ->
            TextItemLocalizedView(name = "Available version", value = release.version)
            TextButtonView("Install") {
                if (state == MacUpdateState.idle) {
                    model.installMacUpdate()
                }
            }
            ExternalUrlButtonView(url = release.pageUrl.toString()) {
                Text(text = localized("Release notes"))
            }
        }
        TextButtonView("Check for updates") {
            if (state == MacUpdateState.idle) {
                model.checkForMacUpdate(manual = true)
            }
        }
    }
}

@Composable
fun AboutSettingsView(
    model: Model = LocalModel.current,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
) {
    var presentingVersionHistory by remember { mutableStateOf(false) }
    Form(title = "About") {
        com.moblin.android.platform.loxen.LoxenAboutSection()
        Section {
            TextItemLocalizedView(name = "Version", value = appVersion())
            NavigationLink("Attributions") {
                AboutAttributionsSettingsView()
            }
        }
        Section {
            TextButtonView("Version history") {
                presentingVersionHistory = true
            }
        }
        if (isMac()) {
            MacUpdateView(model = model, macUpdate = model.macUpdate)
        }
        ExternalUrlButtonView(url = "https://moblin.app") {
            Text(text = localized("Website"))
        }
        ExternalUrlButtonView(url = com.moblin.android.platform.loxen.Loxen.privacyPolicyUrl) {
            Text(text = localized("Privacy policy"))
        }
        ExternalUrlButtonView(url = "https://www.apple.com/legal/internet-services/itunes/dev/stdeula/") {
            Text(text = localized("End-user license agreement (EULA)"))
        }
    }
    if (presentingVersionHistory) {
        Sheet(onDismissRequest = { presentingVersionHistory = false }) {
            Box {
                AboutVersionHistorySettingsView()
                CloseButtonTopRightView(onClose = { presentingVersionHistory = false })
            }
        }
    }
}
