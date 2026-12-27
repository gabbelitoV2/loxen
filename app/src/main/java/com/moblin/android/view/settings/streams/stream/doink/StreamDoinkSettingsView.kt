package com.moblin.android.view.settings.streams.stream.doink

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.LocalModel
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Alert
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.ButtonRole
import com.moblin.android.platform.swiftui.ConfirmationDialog
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.NavigationStack
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.removing
import com.moblin.android.streamingplatforms.doink.DoinkApi
import com.moblin.android.streamingplatforms.doink.DoinkApiIngest
import com.moblin.android.streamingplatforms.doink.DoinkApiOk
import com.moblin.android.streamingplatforms.doink.DoinkApiRegion
import com.moblin.android.streamingplatforms.doink.DoinkApiResult
import com.moblin.android.streamingplatforms.doink.DoinkApiSettings
import com.moblin.android.streamingplatforms.doink.doinkPing
import com.moblin.android.streamingplatforms.doink.doinkStreamKey
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.SettingsStreamMultiStreamingDestination
import com.moblin.android.various.utils.Named
import com.moblin.android.various.utils.makeUniqueName
import com.moblin.android.view.settings.ingests.rtspclient.UrlSettingsView
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.NameEditView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextEditNavigationView
import com.moblin.android.view.utils.TextItemLocalizedView
import com.moblin.android.various.model.doinkLogin
import com.moblin.android.various.model.doinkLogout
import com.moblin.android.various.model.reloadStreamIfEnabled

@Composable
fun DoinkIngestView(
    ingest: DoinkApiIngest,
    url: MutableState<String>,
    enabled: Boolean = true,
) {
    val pings = remember { mutableStateMapOf<String, Int>() }

    fun label(region: DoinkApiRegion): String {
        val ping = pings[region.region]
        return if (ping != null) {
            "${region.label} · $ping ms"
        } else {
            region.label
        }
    }

    LaunchedEffect(Unit) {
        for (region in ingest.regions) {
            val pingUrl = region.pingUrl
            if (pingUrl != null) {
                doinkPing(url = pingUrl) { ping ->
                    if (ping != null) {
                        pings[region.region] = ping
                    }
                }
            }
        }
    }

    val regionUrls = ingest.regions.map { it.srtlaUrl }
    Picker(
        title = "Region",
        selection = url.value,
        options = regionUrls,
        enabled = enabled,
        text = { selectedUrl ->
            ingest.regions.firstOrNull { it.srtlaUrl == selectedUrl }?.let { label(it) }
                ?: selectedUrl
        },
    ) { selectedUrl ->
        url.value = selectedUrl
    }
}

@Composable
private fun DoinkRegionView(
    ingest: DoinkApiIngest?,
    loadError: String?,
    url: MutableState<String>,
    enabled: Boolean = true,
) {
    if (ingest != null) {
        DoinkIngestView(ingest = ingest, url = url, enabled = enabled)
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(localized("Region"))
            Spacer(Modifier.weight(1f))
            if (loadError != null) {
                Text(loadError)
            } else {
                CircularProgressIndicator(color = formPalette().accent)
            }
        }
    }
}

private val platforms = listOf("twitch", "kick", "custom")

private fun platformName(platform: String): String {
    return when (platform) {
        "twitch" -> localized("Twitch")
        "kick" -> localized("Kick")
        else -> localized("Custom")
    }
}

private data class DoinkTargetName(override val name: String) : Named

@Composable
private fun DoinkCreateTargetView(
    existingNames: List<DoinkTargetName>,
    name: MutableState<String>,
    platform: MutableState<String>,
    key: MutableState<String>,
    presenting: MutableState<Boolean>,
    create: (String, String, String, String) -> Unit,
) {
    var url by remember { mutableStateOf("") }

    fun createDisabled(): Boolean {
        return key.value.isEmpty() || (platform.value == "custom" && url.isEmpty())
    }

    Form(
        title = localized("Create destination"),
        toolbar = {
            CloseToolbar(
                presenting = presenting.value,
                onPresentingChange = { presenting.value = it },
            )
        },
    ) {
        Section {
            NameEditView(
                name = name.value,
                onNameChange = { name.value = it },
                existingNames = existingNames,
            )
        }
        Section {
            Picker(
                title = "Platform",
                selection = platform.value,
                options = platforms,
                text = { platformName(it) },
            ) { selectedPlatform ->
                platform.value = selectedPlatform
            }
            if (platform.value == "custom") {
                NavigationLink(
                    destination = {
                        UrlSettingsView(
                            disabled = false,
                            url = url,
                            onChangeUrl = { url = it },
                            value = url,
                            placeholder = "rtmp://foobar.org:3321/app",
                            allowedSchemes = listOf("rtmp", "rtmps"),
                            examples = listOf("RTMP server" to "rtmp://foobar.org:3321/app"),
                            onSubmitted = {},
                            onDismiss = {},
                        )
                    },
                ) {
                    TextItemLocalizedView(name = "URL", value = url, sensitive = true)
                }
            }
            TextEditNavigationView(
                title = localized("Stream key"),
                value = key.value,
                onSubmit = { key.value = it },
                sensitive = true,
            )
        }
        Section {
            Box(modifier = Modifier.alpha(if (createDisabled()) 0.4f else 1f)) {
                CreateButtonView {
                    if (!createDisabled()) {
                        create(name.value, platform.value, url, key.value)
                        presenting.value = false
                    }
                }
            }
        }
    }
}

@Composable
fun DoinkTargetsView(
    api: DoinkApi,
    info: MutableState<DoinkApiSettings?>,
    platform: String = "twitch",
    key: String = "",
    onComplete: (DoinkApiResult<DoinkApiOk>) -> Unit,
) {
    val presentingCreate = remember { mutableStateOf(false) }
    val palette = formPalette()

    val targets = info.value?.targets ?: emptyList()
    val enabledLimit = info.value?.enabledTargetLimit ?: 0
    val enabledLimitReached = targets.count { it.enabled != 0 } >= enabledLimit
    val existingNames = targets.map {
        DoinkTargetName(it.name ?: platformName(it.platform))
    }

    Section(
        header = localized("Multi streaming"),
        footerContent = {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (info.value != null) {
                    Text(
                        localized("Up to %d destinations can be enabled at the same time.")
                            .format(enabledLimit),
                    )
                }
                SwipeLeftToDeleteHelpView(kind = localized("a destination"))
            }
        },
    ) {
        ForEach(
            items = targets,
            id = { it.target_id },
            onDelete = { offsets ->
                info.value?.let { settings ->
                    info.value = settings.copy(
                        targets = settings.targets.removing(atOffsets = offsets),
                    )
                }
                for (offset in offsets) {
                    api.deleteTarget(
                        targetId = targets[offset].target_id,
                        onComplete = onComplete,
                    )
                }
            },
        ) { target ->
            Toggle(
                isOn = target.enabled != 0,
                onChange = { enabled ->
                    info.value?.let { settings ->
                        val index = settings.targets.indexOfFirst {
                            it.target_id == target.target_id
                        }
                        if (index >= 0) {
                            info.value = settings.copy(
                                targets = settings.targets.mapIndexed { i, item ->
                                    if (i == index) {
                                        item.copy(enabled = if (enabled) 1 else 0)
                                    } else {
                                        item
                                    }
                                },
                            )
                        }
                    }
                    api.setTargetEnabled(
                        targetId = target.target_id,
                        enabled = enabled,
                        onComplete = onComplete,
                    )
                },
                enabled = !(target.enabled == 0 && enabledLimitReached),
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(target.name ?: platformName(target.platform))
                    Text(
                        target.rtmp_url,
                        fontSize = 13.sp,
                        color = palette.gray,
                    )
                }
            }
        }
        if (targets.size < (info.value?.targetLimit ?: 0)) {
            CreateButtonView {
                presentingCreate.value = true
            }
            Sheet(isPresented = presentingCreate) {
                NavigationStack {
                    DoinkCreateTargetView(
                        existingNames = existingNames,
                        name = remember {
                            mutableStateOf(
                                makeUniqueName(
                                    name = SettingsStreamMultiStreamingDestination.baseName,
                                    existingNames = existingNames,
                                ),
                            )
                        },
                        platform = remember { mutableStateOf(platform) },
                        key = remember { mutableStateOf(key) },
                        presenting = presentingCreate,
                    ) { newName, newPlatform, newUrl, newKey ->
                        api.addTarget(
                            name = newName,
                            platform = newPlatform,
                            url = newUrl,
                            key = newKey,
                            onComplete = onComplete,
                        )
                    }
                }
            }
        }
    }
}

private val fallbackMinutes = listOf(1, 2, 3, 5, 10, 15, 20, 30)

@Composable
fun DoinkEndStreamView(model: Model = LocalModel.current, api: DoinkApi) {
    val presentingEndStream = remember { mutableStateOf(false) }

    Section(
        footerContent = {
            Text(localized("Ends the doink.tv fallback."))
        },
    ) {
        TextButtonView(title = "End stream") {
            presentingEndStream.value = true
        }
        ConfirmationDialog(title = "", isPresented = presentingEndStream) {
            Button("End stream", role = ButtonRole.destructive) {
                api.endStream { result ->
                    when (result) {
                        is DoinkApiResult.Success -> {
                            model.makeToast(title = localized("Ended"))
                        }
                        DoinkApiResult.AuthError -> {
                            model.makeErrorToast(title = localized("Failed to update doink.tv"))
                        }
                        is DoinkApiResult.Error -> {
                            model.makeErrorToast(
                                title = result.message
                                    ?: localized("Failed to update doink.tv"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoinkStreamSettingsView(
    model: Model = LocalModel.current,
    stream: SettingsStream,
    api: DoinkApi,
    info: MutableState<DoinkApiSettings?>,
    ingest: DoinkApiIngest?,
    url: MutableState<String>,
    loadError: String?,
    reload: () -> Unit,
    logout: () -> Unit,
) {
    val presentingRotateStreamKey = remember { mutableStateOf(false) }
    val isLive by model.isLive.collectAsState()
    val isRecording by model.isRecording.collectAsState()
    val disabled = isLive || isRecording

    fun <T> handle(result: DoinkApiResult<T>, onSuccess: (T) -> Unit = {}) {
        when (result) {
            is DoinkApiResult.Success -> onSuccess(result.value)
            DoinkApiResult.AuthError -> logout()
            is DoinkApiResult.Error -> {
                model.makeErrorToast(
                    title = result.message ?: localized("Failed to update doink.tv"),
                )
                reload()
            }
        }
    }

    fun update(change: (DoinkApiSettings) -> DoinkApiSettings) {
        val current = info.value ?: return
        val updated = change(current)
        info.value = updated
        api.updateStream(settings = updated) { result ->
            handle(result) { reload() }
        }
    }

    fun rotateStreamKey() {
        api.rotateStreamKey { result ->
            handle(result) { streamKeyResult ->
                val streamKey = doinkStreamKey(url = stream.url)
                if (streamKey != null) {
                    stream.url = stream.url.replace(streamKey, streamKeyResult.streamKey)
                    model.reloadStreamIfEnabled(stream = stream)
                }
                reload()
            }
        }
    }

    Section(header = localized("Stream")) {
        val currentInfo = info.value
        if (currentInfo != null) {
            TextEditNavigationView(
                title = localized("Title"),
                value = currentInfo.title,
                onSubmit = { title -> update { it.copy(title = title) } },
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(localized("Title"))
                Spacer(Modifier.weight(1f))
                if (loadError != null) {
                    Text(loadError)
                } else {
                    CircularProgressIndicator(color = formPalette().accent)
                }
            }
        }
    }
    Section(header = localized("SRT")) {
        DoinkRegionView(
            ingest = ingest,
            loadError = loadError,
            url = url,
            enabled = !disabled,
        )
        Box(modifier = Modifier.alpha(if (disabled) 0.4f else 1f)) {
            TextButtonView(title = "Rotate stream key") {
                if (!disabled) {
                    presentingRotateStreamKey.value = true
                }
            }
        }
        ConfirmationDialog(title = "", isPresented = presentingRotateStreamKey) {
            Button("Rotate stream key", role = ButtonRole.destructive) {
                rotateStreamKey()
            }
        }
    }
    Section(
        header = localized("Fallback"),
        footerContent = {
            Text(localized("Keeps your stream online for this long when you disconnect."))
        },
    ) {
        Toggle(
            title = "Enabled",
            isOn = info.value?.fallbackEnabled ?: false,
            enabled = info.value != null,
        ) { enabled ->
            update { it.copy(fallbackEnabled = enabled) }
        }
        val durationOptions = (
            fallbackMinutes + listOf(info.value?.fallbackMinutes ?: fallbackMinutes[0])
            ).toSet().sorted()
        Picker(
            title = "Duration",
            selection = info.value?.fallbackMinutes ?: fallbackMinutes[0],
            options = durationOptions,
            enabled = info.value != null,
            text = { localized("%d min").format(it) },
        ) { minutes ->
            update { it.copy(fallbackMinutes = minutes) }
        }
    }
    if (info.value?.fallbackEnabled == true) {
        DoinkEndStreamView(model = model, api = api)
    }
    DoinkTargetsView(api = api, info = info) { result ->
        handle(result) { reload() }
    }
}

@Composable
fun StreamDoinkSettingsView(
    model: Model = LocalModel.current,
    stream: SettingsStream,
) {
    val ingest = remember { mutableStateOf<DoinkApiIngest?>(null) }
    val info = remember { mutableStateOf<DoinkApiSettings?>(null) }
    val loadError = remember { mutableStateOf<String?>(null) }
    val urlToConfirm = remember { mutableStateOf<String?>(null) }
    val presentingOverwriteConfirm = remember { mutableStateOf(false) }

    fun loggedIn(): Boolean {
        return stream.doinkAccessToken.isNotEmpty()
    }

    fun setUrl(url: String) {
        urlToConfirm.value = url
        presentingOverwriteConfirm.value = true
    }

    fun applyUrl(url: String) {
        stream.url = url
        model.reloadStreamIfEnabled(stream = stream)
    }

    fun loadIngest(overwriteUrl: Boolean = false) {
        loadError.value = null
        if (!loggedIn()) {
            ingest.value = null
            info.value = null
            return
        }
        DoinkApi(accessToken = stream.doinkAccessToken).getStream { result ->
            when (result) {
                is DoinkApiResult.Success -> {
                    val doinkStream = result.value
                    ingest.value = doinkStream.ingest
                    info.value = doinkStream.settings
                    stream.doinkChannelName = doinkStream.ingest.handle
                    if (overwriteUrl &&
                        doinkStream.ingest.regions.none { it.srtlaUrl == stream.url }
                    ) {
                        setUrl(url = doinkStream.ingest.srtlaUrl)
                    }
                }
                DoinkApiResult.AuthError -> {
                    model.doinkLogout(stream = stream)
                    loadIngest()
                }
                is DoinkApiResult.Error -> {
                    loadError.value = localized("Failed to load")
                }
            }
        }
    }

    fun onLoggedIn() {
        loadIngest(overwriteUrl = true)
    }

    fun logout() {
        model.doinkLogout(stream = stream)
        loadIngest()
    }

    val urlBinding = binding(get = { stream.url }, set = { setUrl(url = it) })
    val isLive by model.isLive.collectAsState()
    val isRecording by model.isRecording.collectAsState()

    Form(title = "doink.tv") {
        Section {
            if (loggedIn()) {
                TextButtonView(title = "Logout") {
                    logout()
                }
            } else {
                Box(modifier = Modifier.alpha(if (isLive || isRecording) 0.4f else 1f)) {
                    TextButtonView(title = "Login") {
                        if (!(isLive || isRecording)) {
                            model.doinkLogin(
                                stream = stream,
                                onComplete = { onLoggedIn() },
                            )
                        }
                    }
                }
            }
        }
        if (loggedIn()) {
            DoinkStreamSettingsView(
                model = model,
                stream = stream,
                api = DoinkApi(accessToken = stream.doinkAccessToken),
                info = info,
                ingest = ingest.value,
                url = urlBinding,
                loadError = loadError.value,
                reload = { loadIngest() },
                logout = { logout() },
            )
        }
    }
    Alert(
        title = "Overwrite Settings → Streams → ${stream.name} → URL?",
        isPresented = presentingOverwriteConfirm,
    ) {
        Button("Yes", role = ButtonRole.destructive) {
            urlToConfirm.value?.let { applyUrl(url = it) }
        }
        Button("No", role = ButtonRole.cancel) {
        }
    }
    LaunchedEffect(Unit) {
        loadIngest()
    }
}
