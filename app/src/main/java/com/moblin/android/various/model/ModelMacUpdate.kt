package com.moblin.android.various.model

import com.moblin.android.AppDelegate
import com.moblin.android.common.various.appVersion
import com.moblin.android.localized
import com.moblin.android.platform.uikit.UIApplication
import com.moblin.android.platform.uikit.open
import com.moblin.android.various.MacUpdateRelease
import com.moblin.android.various.findMacUpdateRelease
import com.moblin.android.various.network.httpGet
import com.moblin.android.various.utils.isMac
import java.io.File
import java.net.URI
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val macUpdateReleasesUrl =
    URI("https://api.github.com/repos/eerimoq/moblin/releases?per_page=100")

enum class MacUpdateState {
    idle,
    checking,
    downloading,
}

class MacUpdate {
    val release = MutableStateFlow<MacUpdateRelease?>(null)
    val state = MutableStateFlow(MacUpdateState.idle)
}

fun Model.setupMacUpdate() {
    if (!isMac()) {
        return
    }
    checkForMacUpdate(manual = false)
}

fun Model.checkForMacUpdate(manual: Boolean) {
    if (macUpdate.state.value != MacUpdateState.idle) {
        return
    }
    macUpdate.state.value = MacUpdateState.checking
    CoroutineScope(Dispatchers.Main).launch {
        val response = runCatching { httpGet(from = macUpdateReleasesUrl) }.getOrNull()
        macUpdate.state.value = MacUpdateState.idle
        if (response == null || !response.second.isSuccessful) {
            if (manual) {
                makeErrorToast(title = localized("Failed to check for updates"))
            }
            return@launch
        }
        handleMacUpdateChecked(
            release = findMacUpdateRelease(releases = response.first, currentVersion = appVersion()),
            manual = manual,
        )
    }
}

fun Model.installMacUpdate() {
    val release = macUpdate.release.value ?: return
    if (macUpdate.state.value != MacUpdateState.idle) {
        return
    }
    macUpdate.state.value = MacUpdateState.downloading
    CoroutineScope(Dispatchers.Main).launch {
        val packageUrl = runCatching { downloadMacUpdate(release = release) }.getOrNull()
        macUpdate.state.value = MacUpdateState.idle
        if (packageUrl == null) {
            failedToInstallMacUpdate(release = release)
            return@launch
        }
        UIApplication.shared.open(packageUrl) { success ->
            if (!success) {
                failedToInstallMacUpdate(release = release)
            }
        }
    }
}

private fun Model.handleMacUpdateChecked(release: MacUpdateRelease?, manual: Boolean) {
    val isNew = release != macUpdate.release.value
    macUpdate.release.value = release
    if (release != null) {
        if (isNew || manual) {
            makeToast(
                title = localized("Moblin ${release.version} is available"),
                subTitle = localized("Click here to install it."),
            ) {
                installMacUpdate()
            }
        }
    } else if (manual) {
        makeToast(title = localized("Moblin is up to date"))
    }
}

private suspend fun Model.downloadMacUpdate(release: MacUpdateRelease): URI {
    val (data, response) = httpGet(from = release.packageUrl)
    if (!response.isSuccessful) {
        throw IllegalStateException("Download failed")
    }
    val packageUrl = File(AppDelegate.context.cacheDir, "Moblin.pkg")
    withContext(Dispatchers.IO) {
        packageUrl.delete()
        packageUrl.writeBytes(data)
    }
    return packageUrl.toURI()
}

private fun Model.failedToInstallMacUpdate(release: MacUpdateRelease) {
    makeErrorToast(
        title = localized("Failed to install update"),
        subTitle = localized("Download it from the releases page instead"),
    )
    UIApplication.shared.open(release.pageUrl)
}
