package com.moblin.android.various.model

import com.moblin.android.various.MoblinCloudAuthResult
import com.moblin.android.various.MoblinCloudAuthPlatform
import com.moblin.android.common.various.RgbColor
import com.moblin.android.common.various.noValue
import com.moblin.android.localized
import com.moblin.android.platform.Bundle
import com.moblin.android.platform.webkit.URLRequest
import com.moblin.android.platform.core.CharacterSet
import com.moblin.android.platform.core.addingPercentEncoding
import com.moblin.android.remotecontrol.RemoteControlChatMessage
import com.moblin.android.remotecontrol.RemoteControlEditorOptions
import com.moblin.android.remotecontrol.RemoteControlFilter
import com.moblin.android.remotecontrol.RemoteControlMediaShareEnded
import com.moblin.android.remotecontrol.RemoteControlMediaShareEndedReason
import com.moblin.android.remotecontrol.RemoteControlMediaShareSource
import com.moblin.android.remotecontrol.RemoteControlMediaShareState
import com.moblin.android.remotecontrol.RemoteControlMusicCommand
import com.moblin.android.remotecontrol.RemoteControlReaction
import com.moblin.android.remotecontrol.RemoteControlRemoteSceneData
import com.moblin.android.remotecontrol.RemoteControlRemoteSceneSettings
import com.moblin.android.remotecontrol.RemoteControlResponse
import com.moblin.android.remotecontrol.RemoteControlResult
import com.moblin.android.remotecontrol.RemoteControlScoreboardMatchConfig
import com.moblin.android.remotecontrol.RemoteControlSettings
import com.moblin.android.remotecontrol.RemoteControlSettingsSrt
import com.moblin.android.remotecontrol.RemoteControlStartStatsFilter
import com.moblin.android.remotecontrol.RemoteControlStatusGeneral
import com.moblin.android.remotecontrol.RemoteControlStatusTopLeft
import com.moblin.android.remotecontrol.RemoteControlStatusTopRight
import com.moblin.android.remotecontrol.RemoteControlStreamer
import com.moblin.android.remotecontrol.RemoteControlStreamerDelegate
import com.moblin.android.remotecontrol.RemoteControlTipKind
import com.moblin.android.remotecontrol.RemoteControlVideoSource
import com.moblin.android.remotecontrol.RemoteControlWheelOfLuck
import com.moblin.android.remotecontrol.RemoteControlWheelOfLuckOption
import com.moblin.android.various.AudioPlayer
import com.moblin.android.various.ChatHighlight
import com.moblin.android.various.MainTimer
import com.moblin.android.various.makeChatPostTextSegments
import com.moblin.android.various.settings.SettingsLocation
import com.moblin.android.various.settings.SettingsDisplay
import com.moblin.android.various.settings.SettingsCamera
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAlertsMediaGallery
import com.moblin.android.various.settings.SettingsGimbalMotion
import com.moblin.android.various.settings.SettingsHttpHeader
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetScoreboardPlayer
import com.moblin.android.various.settings.SettingsWidgetType
import com.moblin.android.videoeffects.alerts.AlertsEffectAlert
import com.moblin.android.videoeffects.browser.BrowserEffect
import java.net.URI
import java.time.Instant
import java.util.UUID
import com.moblin.android.various.utils.add
import com.moblin.android.platform.log.Log
import com.moblin.android.platform.codable.DataSerializer
import com.moblin.android.platform.codable.codableJson
import kotlinx.coroutines.CoroutineScope
import com.moblin.android.remotecontrol.RemoteControlState
import com.moblin.android.various.network.NetworkResponse
import com.moblin.android.various.network.httpUrlSession
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.storages.SimpleStringStorage
import com.moblin.android.various.utils.isMac
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlin.coroutines.resume
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import com.moblin.android.platform.devicecheck.DCAppAttestService
import com.moblin.android.platform.devicecheck.DCError
import java.security.MessageDigest
import java.util.Base64
import kotlin.random.Random
import android.location.Location
import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.RemoteControlPlace
import com.moblin.android.remotecontrol.RemoteControlStreamerRequest
import com.moblin.android.remotecontrol.RemoteControlStreamerResponse
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsMacrosMacro
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import android.location.Address
import android.location.Geocoder
import com.moblin.android.AppDelegate
import com.moblin.android.remotecontrol.RemoteControlIngests
import com.moblin.android.remotecontrol.RemoteControlPlatform
import com.moblin.android.remotecontrol.RemoteControlPlatformAction
import com.moblin.android.remotecontrol.RemoteControlPlatformActionResult

private const val TAG = "MoblinCloud"

private val mainScope = CoroutineScope(Dispatchers.Main)

val moblinWebsiteApiUrl: String = ""
val moblinCloudApiUrl: String = ""
private val liveUrl: String = "$moblinWebsiteApiUrl/streamers/live"
private val challengeUrl: String = "$moblinWebsiteApiUrl/streamers/live/challenge"
private val appAttestStorage = SimpleStringStorage(key = "moblinWebsiteAppAttest")

@Serializable
private data class MoblinCloudChannel(val platform: String, val name: String)

@Serializable
private data class MoblinCloudLive(
    val channels: List<MoblinCloudChannel>,
    val challenge: String,
    val keyId: String,
    val attestation: String,
    val attestationChallenge: String,
)

@Serializable
private data class MoblinCloudChallenge(val challenge: String)

@Serializable
private data class MoblinCloudAppAttest(
    val keyId: String,
    @Serializable(with = DataSerializer::class) val challenge: ByteArray,
    @Serializable(with = DataSerializer::class) var attestation: ByteArray? = null,
) {
    fun attestationBase64(): String {
        return Base64.getEncoder().encodeToString(attestation!!)
    }

    fun challengeBase64(): String {
        return Base64.getEncoder().encodeToString(challenge)
    }
}

private sealed class MoblinCloudError : Exception() {
    class NotSupported : MoblinCloudError()
    class KeyRejected(val reason: String) : MoblinCloudError()
    class BadResponse(val reason: String) : MoblinCloudError()
}

private fun makeMoblinCloudMediaShareRequest(
    host: String,
    path: String,
    queryItems: List<Pair<String, String>>,
): Request {
    val url = "https://$host$path".toHttpUrl().newBuilder()
    for ((name, value) in queryItems) {
        url.addQueryParameter(name, value)
    }
    return Request.Builder()
        .url(url.build())
        .header("Referer", "https://cloud.moblin.app/")
        .build()
}

class MoblinCloudTipEffects {
    var queue: ArrayDeque<Triple<String, String, String>> = ArrayDeque()
    var player: AudioPlayer? = null
    val timer = MainTimer()
}

class MoblinCloudMediaShare {
    var widgetId: UUID? = null
    var media: MoblinCloudMediaShareMedia? = null
    var lastEnded: RemoteControlMediaShareEnded? = null
    var started = false
    val timer = MainTimer()
    val endedTimer = MainTimer()
}

class MoblinCloudPlaces {
    val places = MutableStateFlow<List<RemoteControlPlace>>(emptyList())
    val more = MutableStateFlow(false)
    val current = MutableStateFlow<RemoteControlPlace?>(null)
    val loaded = MutableStateFlow(false)
    val loading = MutableStateFlow(false)
    val connected = MutableStateFlow(false)
}

fun moblinCloudPlaceDay(date: Instant, timeZone: ZoneId): String {
    return DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(timeZone).format(date)
}

fun moblinCloudPlaceWithDay(place: RemoteControlPlace, day: String): RemoteControlPlace {
    val date = place.date ?: return place
    val firstDay = minOf(date, day)
    val lastDay = maxOf(place.endDate ?: date, day)
    return RemoteControlPlace(
        id = place.id,
        name = place.name,
        latitude = place.latitude,
        longitude = place.longitude,
        date = firstDay,
        endDate = if (lastDay > firstDay) lastDay else null,
        `public` = place.`public`,
    )
}

fun moblinCloudPlaceHoldsDay(place: RemoteControlPlace, day: String): Boolean {
    val date = place.date ?: return false
    return date <= day && (place.endDate ?: date) >= day
}

sealed class MoblinCloudCheckIn {
    data class Create(val place: RemoteControlPlace, val countryCode: String?) : MoblinCloudCheckIn()
    data class Extend(val place: RemoteControlPlace) : MoblinCloudCheckIn()
    data class Stay(val place: RemoteControlPlace) : MoblinCloudCheckIn()
}

fun moblinCloudCheckInAtCurrentPlace(
    current: RemoteControlPlace?,
    location: Location,
    day: String,
): MoblinCloudCheckIn? {
    if (current == null || !moblinCloudIsSamePlace(place = current, location = location)) {
        return null
    }
    if (moblinCloudPlaceHoldsDay(place = current, day = day)) {
        return MoblinCloudCheckIn.Stay(place = current)
    }
    return MoblinCloudCheckIn.Extend(place = moblinCloudPlaceWithDay(place = current, day = day))
}

fun moblinCloudPlaceName(placemark: Address?): String? {
    return placemark?.locality ?: placemark?.adminArea ?: placemark?.countryName
}

fun moblinCloudIsSamePlace(place: RemoteControlPlace, location: Location): Boolean {
    val placeLocation = Location("").apply {
        latitude = place.latitude
        longitude = place.longitude
    }
    return placeLocation.distanceTo(location).toDouble() < 25000.0
}

fun moblinCloudRoundPlaceLocation(location: Location): Location {
    return Location("").apply {
        latitude = Math.round(location.latitude * 100) / 100.0
        longitude = Math.round(location.longitude * 100) / 100.0
    }
}

data class MoblinCloudMediaShareMedia(
    val requestId: String,
    val source: RemoteControlMediaShareSource,
    val duration: Int,
) {
    fun request(): Request {
        return when (source) {
            is RemoteControlMediaShareSource.YouTube -> {
                val start = maxOf(source.start, 0)
                makeMoblinCloudMediaShareRequest(
                    host = "www.youtube.com",
                    path = "/embed/${source.videoId}",
                    queryItems = listOf(
                        "start" to "$start",
                        "end" to "${start + duration}",
                        "autoplay" to "1",
                        "playsinline" to "1",
                        "controls" to "0",
                        "rel" to "0",
                        "iv_load_policy" to "3",
                        "fs" to "0",
                    ),
                )
            }
            is RemoteControlMediaShareSource.TwitchClip -> {
                makeMoblinCloudMediaShareRequest(
                    host = "clips.twitch.tv",
                    path = "/embed",
                    queryItems = listOf(
                        "clip" to source.slug,
                        "parent" to "cloud.moblin.app",
                        "autoplay" to "true",
                        "muted" to "false",
                    ),
                )
            }
        }
    }
}

private fun describe(response: Response, data: ByteArray): String {
    return "${response.code} ${data.decodeToString()}"
}

private suspend fun performRequest(request: Request): Pair<ByteArray, Response> {
    return withContext(Dispatchers.IO) {
        httpUrlSession().newCall(request).execute().use { response ->
            Pair(response.body?.bytes() ?: ByteArray(0), response)
        }
    }
}

private fun loadAppAttest(): MoblinCloudAppAttest? {
    return runCatching {
        codableJson.decodeFromString(MoblinCloudAppAttest.serializer(), appAttestStorage.get())
    }.getOrNull()
}

private fun storeAppAttest(appAttest: MoblinCloudAppAttest?) {
    val data = if (appAttest != null) {
        runCatching {
            codableJson.encodeToString(MoblinCloudAppAttest.serializer(), appAttest)
        }.getOrNull()
    } else {
        null
    }
    if (data == null) {
        appAttestStorage.set("")
        return
    }
    appAttestStorage.set(data)
}

private suspend fun attestedKey(): MoblinCloudAppAttest {
    val service = DCAppAttestService.shared
    val appAttest: MoblinCloudAppAttest
    val stored = loadAppAttest()
    if (stored != null) {
        if (stored.attestation != null) {
            return stored
        }
        appAttest = stored
    } else {
        val keyId = service.generateKey()
        val challenge = Random.nextBytes(32)
        appAttest = MoblinCloudAppAttest(keyId = keyId, challenge = challenge, attestation = null)
        storeAppAttest(appAttest)
    }
    try {
        val clientDataHash = MessageDigest.getInstance("SHA-256").digest(appAttest.challenge)
        appAttest.attestation = service.attestKey(appAttest.keyId, clientDataHash = clientDataHash)
    } catch (error: Exception) {
        if (!(error is DCError && error.code == DCError.Code.serverUnavailable)) {
            storeAppAttest(null)
        }
        throw error
    }
    storeAppAttest(appAttest)
    return appAttest
}

private suspend fun <T> withAttestedKey(body: suspend (MoblinCloudAppAttest) -> T): T {
    if (!DCAppAttestService.shared.isSupported) {
        throw MoblinCloudError.NotSupported()
    }
    val attestedBefore = loadAppAttest()?.attestation != null
    return try {
        body(attestedKey())
    } catch (error: MoblinCloudError.KeyRejected) {
        if (!attestedBefore) {
            throw error
        }
        Log.i(TAG, "moblin-website: Key rejected (${error.reason}), attesting a new one")
        storeAppAttest(null)
        body(attestedKey())
    }
}

private suspend fun generateAssertion(appAttest: MoblinCloudAppAttest, clientData: ByteArray): ByteArray {
    try {
        return DCAppAttestService.shared.generateAssertion(
            appAttest.keyId,
            clientDataHash = MessageDigest.getInstance("SHA-256").digest(clientData),
        )
    } catch (error: Exception) {
        throw MoblinCloudError.KeyRejected("assertion: $error")
    }
}

private suspend fun fetchChallenge(): String {
    val request = Request.Builder()
        .url(challengeUrl)
        .post(ByteArray(0).toRequestBody(null))
        .build()
    val (data, response) = performRequest(request)
    if (!response.isSuccessful) {
        throw MoblinCloudError.BadResponse("challenge: ${describe(response, data)}")
    }
    return codableJson.decodeFromString(MoblinCloudChallenge.serializer(), data.decodeToString()).challenge
}

private suspend fun postLive(channels: List<MoblinCloudChannel>, appAttest: MoblinCloudAppAttest) {
    val challenge = fetchChallenge()
    val live = MoblinCloudLive(
        channels = channels,
        challenge = challenge,
        keyId = appAttest.keyId,
        attestation = appAttest.attestationBase64(),
        attestationChallenge = appAttest.challengeBase64(),
    )
    val body = codableJson.encodeToString(MoblinCloudLive.serializer(), live).encodeToByteArray()
    val assertion = generateAssertion(appAttest = appAttest, clientData = body)
    val request = Request.Builder()
        .url(liveUrl)
        .header("Content-Type", "application/json")
        .header("Moblin-Assertion", Base64.getEncoder().encodeToString(assertion))
        .post(body.toRequestBody("application/json".toMediaType()))
        .build()
    val (data, response) = performRequest(request)
    if (response.code == 401) {
        throw MoblinCloudError.KeyRejected("live: ${describe(response, data)}")
    }
    if (!response.isSuccessful) {
        throw MoblinCloudError.BadResponse("live: ${describe(response, data)}")
    }
}

private suspend fun sendLive(channels: List<MoblinCloudChannel>) {
    try {
        withAttestedKey { postLive(channels = channels, appAttest = it) }
    } catch (error: Exception) {
        Log.i(TAG, "moblin-website: Failed to send live: $error")
    }
}

private fun makeMoblinCloudUrl(url: String, key: String): String? {
    val components = runCatching { URI(url) }.getOrNull() ?: return null
    val scheme = when (components.scheme) {
        "https" -> "wss"
        "http" -> "ws"
        else -> return null
    }
    val encodedKey = key.addingPercentEncoding(CharacterSet.urlPathAllowed) ?: return null
    val authority = components.rawAuthority ?: return null
    val path = (components.rawPath ?: "") + "/remote-control/streamer/$encodedKey"
    val query = components.rawQuery?.let { "?$it" } ?: ""
    val fragment = components.rawFragment?.let { "#$it" } ?: ""
    return "$scheme://$authority$path$query$fragment"
}

fun Model.sendLiveToMoblinWebsite(onCompleted: (() -> Unit)? = null) {
    val stream = stream.value
    if (isMac() || !stream.goLiveNotificationMoblinWebsite) {
        onCompleted?.invoke()
        return
    }
    mainScope.launch {
        try {
            val channels = mutableListOf<MoblinCloudChannel>()
            if (stream.twitchLoggedIn) {
                val name = fetchTwitchChannelName(stream = stream)
                if (name != null && name.isNotEmpty()) {
                    channels.add(MoblinCloudChannel(platform = "twitch", name = name))
                }
            }
            if (stream.isYouTubeAuthorized()) {
                val name = fetchYouTubeHandle(stream = stream)
                if (name != null && name.isNotEmpty()) {
                    channels.add(MoblinCloudChannel(platform = "youtube", name = name))
                }
            }
            if (stream.kickLoggedIn) {
                val name = fetchKickChannelName(stream = stream)
                if (name != null && name.isNotEmpty()) {
                    channels.add(MoblinCloudChannel(platform = "kick", name = name))
                }
            }
            if (channels.isEmpty()) {
                return@launch
            }
            sendLive(channels = channels)
        } finally {
            onCompleted?.invoke()
        }
    }
}

fun Model.stopMoblinCloud() {
    moblinCloud?.stop()
    moblinCloud = null
    setLowFpsImage()
}

fun Model.isMoblinCloudPreviewActive(): Boolean {
    return moblinCloud?.isRequestingPreview() ?: false
}

fun Model.sendPreviewToMoblinCloud(preview: ByteArray) {
    moblinCloud?.sendPreview(preview = preview)
}

fun Model.reloadMoblinCloud() {
    stopMoblinCloud()
    val settings = database.moblinCloud
    val key = settings.key.trim()
    if (com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud || !settings.enabled || key.isEmpty()) {
        updateMoblinCloudStatus()
        return
    }
    val url = makeMoblinCloudUrl(url = settings.url, key = key)
    if (url == null) {
        updateMoblinCloudStatus()
        return
    }
    moblinCloud = MoblinCloud(
        model = this,
        url = url,
        streamerId = getRemoteControlStreamerId(),
    )
    moblinCloud?.start()
    updateMoblinCloudStatus()
}

fun Model.moblinCloudLogin(platform: MoblinCloudAuthPlatform) {
    moblinCloudAuth.login(url = database.moblinCloud.url, platform = platform) { result ->
        when (result) {
            is MoblinCloudAuthResult.LoggedIn -> {
                database.moblinCloud.key = result.key
                database.moblinCloud.enabled = true
                reloadMoblinCloud()
            }
            MoblinCloudAuthResult.Canceled -> Unit
            MoblinCloudAuthResult.Banned -> makeErrorToast(
                title = localized("Login failed"),
                subTitle = localized("This account is banned from Moblin Cloud."),
            )
            MoblinCloudAuthResult.Refused -> makeErrorToast(
                title = localized("Login failed"),
                subTitle = localized("This account is not allowed to log in to Moblin Cloud."),
            )
            MoblinCloudAuthResult.Failed -> makeErrorToast(title = localized("Login failed"))
        }
    }
}

fun Model.moblinCloudLogout() {
    database.moblinCloud.key = ""
    database.moblinCloud.enabled = false
    reloadMoblinCloud()
}

fun Model.isShowingStatusMoblinCloud(): Boolean {
    return database.display.show.moblinCloud && database.moblinCloud.enabled && !com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud
}

fun Model.updateMoblinCloudStatus() {
    val ok = moblinCloud?.isConnected() ?: false
    val cloud = moblinCloud
    val status = if (ok) {
        localized("Connected")
    } else if (cloud != null) {
        cloud.connectionErrorMessage()
    } else {
        noValue
    }
    if (status != statusTopRight.moblinCloudStatus.value) {
        statusTopRight.moblinCloudStatus.value = status
    }
    if (ok != statusTopRight.moblinCloudOk.value) {
        statusTopRight.moblinCloudOk.value = ok
    }
    if (ok != moblinCloudPlaces.connected.value) {
        moblinCloudPlaces.connected.value = ok
    }
}

private fun Model.getMoblinCloudWheelOfLuckWidget(): SettingsWidget? {
    val id = database.moblinCloud.wheelOfLuckWidgetId ?: return null
    val widget = database.findWidget(id = id) ?: return null
    if (widget.type != SettingsWidgetType.wheelOfLuck) {
        return null
    }
    return widget
}

fun Model.isMoblinCloudWheelOfLuckWidget(widget: SettingsWidget): Boolean {
    return widget.id == database.moblinCloud.wheelOfLuckWidgetId
}

fun Model.remoteControlSetMoblinCloudAlertsWidget(id: UUID?) {
    if (id != null && !database.widgets.any { it.id == id && it.type == SettingsWidgetType.alerts }) {
        return
    }
    database.moblinCloud.alertsWidgetId = id
}

fun Model.remoteControlSetMoblinCloudWheelOfLuckWidget(id: UUID?) {
    if (id != null && !database.widgets.any { it.id == id && it.type == SettingsWidgetType.wheelOfLuck }) {
        return
    }
    database.moblinCloud.wheelOfLuckWidgetId = id
    moblinCloudSendWheelOfLuck()
}

fun Model.moblinCloudSendWheelOfLuck() {
    val wheel = getMoblinCloudWheelOfLuckWidget()?.let { widget ->
        RemoteControlWheelOfLuck(
            options = widget.wheelOfLuck.options.map {
                RemoteControlWheelOfLuckOption(text = it.text, weight = it.weight)
            },
        )
    }
    moblinCloud?.sendWheelOfLuck(wheel = wheel)
}

fun Model.moblinCloudSendIcon() {
    moblinCloud?.sendIcon(id = database.iconImage)
}

fun Model.moblinCloudSendLive() {
    moblinCloud?.sendLive(on = isLive.value)
}

fun Model.moblinCloudPlaceToday(): String {
    return moblinCloudPlaceDay(date = Instant.now(), timeZone = ZoneId.systemDefault())
}

private fun Model.moblinCloudGetPlacesFailed(offset: Int) {
    val places = moblinCloudPlaces
    places.loading.value = false
    if (offset == 0) {
        places.loaded.value = false
    }
    places.more.value = false
}

private fun Model.moblinCloudGetPlaces(loaded: List<RemoteControlPlace>, count: Int) {
    val places = moblinCloudPlaces
    if (places.loading.value) {
        return
    }
    val moblinCloud = moblinCloud
    if (moblinCloud == null) {
        places.loaded.value = false
        return
    }
    places.loading.value = true
    moblinCloud.performRequest(
        data = RemoteControlStreamerRequest.GetPlaces(offset = loaded.size),
        onSuccess = { data ->
            if (data is RemoteControlStreamerResponse.GetPlaces) {
                places.loading.value = false
                val newLoaded = loaded + data.places
                if (data.more && data.places.isNotEmpty() && newLoaded.size < count) {
                    moblinCloudGetPlaces(loaded = newLoaded, count = count)
                } else {
                    places.places.value = newLoaded
                    places.more.value = data.more
                    places.current.value = data.current
                    places.loaded.value = true
                }
            } else {
                moblinCloudGetPlacesFailed(offset = loaded.size)
            }
        },
        onError = { _ ->
            moblinCloudGetPlacesFailed(offset = loaded.size)
        },
    )
}

fun Model.moblinCloudLoadPlaces() {
    moblinCloudGetPlaces(loaded = emptyList(), count = 0)
}

fun Model.moblinCloudLoadMorePlaces() {
    moblinCloudGetPlaces(loaded = moblinCloudPlaces.places.value, count = 0)
}

private fun Model.moblinCloudReloadPlaces() {
    moblinCloudGetPlaces(loaded = emptyList(), count = moblinCloudPlaces.places.value.size)
}

fun Model.moblinCloudPlacesDisconnected() {
    moblinCloudPlaces.loaded.value = false
}

private fun Model.moblinCloudChangePlaces(
    request: RemoteControlStreamerRequest,
    onCompleted: ((Boolean) -> Unit)? = null,
) {
    val moblinCloud = moblinCloud
    if (moblinCloud == null) {
        onCompleted?.invoke(false)
        return
    }
    moblinCloud.performRequest(
        data = request,
        onSuccess = { _ ->
            moblinCloudReloadPlaces()
            onCompleted?.invoke(true)
        },
        onError = { message ->
            makeErrorToast(title = message ?: localized("Moblin Cloud did not answer"))
            onCompleted?.invoke(false)
        },
    )
}

fun Model.moblinCloudUpdatePlace(place: RemoteControlPlace, onCompleted: ((Boolean) -> Unit)? = null) {
    moblinCloudChangePlaces(
        request = RemoteControlStreamerRequest.UpdatePlace(
            id = place.id,
            name = place.name,
            latitude = place.latitude,
            longitude = place.longitude,
            date = place.date,
            endDate = place.endDate,
            `public` = place.`public`,
        ),
        onCompleted = onCompleted,
    )
}

fun Model.moblinCloudDeletePlace(id: String) {
    moblinCloudChangePlaces(request = RemoteControlStreamerRequest.DeletePlace(id = id))
}

fun Model.moblinCloudNewPlaceLocation(): Location? {
    if (!isLocationEnabled()) {
        return null
    }
    val location = locationManager.getLatestKnownLocation() ?: return null
    if (isLocationInPrivacyRegion(location = location)) {
        return null
    }
    return location
}

fun Model.moblinCloudCheckInLocation(): Location? {
    val location = moblinCloudNewPlaceLocation() ?: return null
    val rounded = moblinCloudRoundPlaceLocation(location = location)
    if (isLocationInPrivacyRegion(location = rounded)) {
        return null
    }
    return rounded
}

suspend fun Model.moblinCloudPlanCheckIn(location: Location, current: RemoteControlPlace?): MoblinCloudCheckIn {
    val today = moblinCloudPlaceToday()
    moblinCloudCheckInAtCurrentPlace(current = current, location = location, day = today)?.let { return it }
    val placemark = withContext(Dispatchers.IO) {
        runCatching {
            Geocoder(AppDelegate.context).getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
        }.getOrNull()
    }
    return MoblinCloudCheckIn.Create(
        place = RemoteControlPlace(
            id = "",
            name = moblinCloudPlaceName(placemark = placemark) ?: localized("My place"),
            latitude = location.latitude,
            longitude = location.longitude,
            date = today,
            endDate = null,
            `public` = true,
        ),
        countryCode = placemark?.countryCode,
    )
}

fun Model.moblinCloudPerformCheckIn(plan: MoblinCloudCheckIn, onCompleted: ((Boolean) -> Unit)? = null) {
    when (plan) {
        is MoblinCloudCheckIn.Create -> {
            moblinCloudCreatePlace(
                place = plan.place,
                countryCode = plan.countryCode,
                onCompleted = { ok ->
                    if (ok) {
                        makeToast(title = localized("Added ${plan.place.name} to your map"))
                    }
                    onCompleted?.invoke(ok)
                },
            )
        }
        is MoblinCloudCheckIn.Extend -> {
            moblinCloudUpdatePlace(
                place = plan.place,
                onCompleted = { ok ->
                    if (ok) {
                        makeToast(title = localized("Still in ${plan.place.name}"))
                    }
                    onCompleted?.invoke(ok)
                },
            )
        }
        is MoblinCloudCheckIn.Stay -> {
            makeToast(title = localized("Still in ${plan.place.name}"))
            onCompleted?.invoke(true)
        }
    }
}

fun Model.moblinCloudCheckIn() {
    val moblinCloud = moblinCloud
    if (moblinCloud == null || !moblinCloud.isConnected()) {
        makeErrorToast(title = localized("Not connected to Moblin Cloud."))
        return
    }
    val location = moblinCloudCheckInLocation()
    if (location == null) {
        makeErrorToast(
            title = localized("Can't add a place where you are"),
            subTitle = localized("Create it in the Place quick button instead."),
        )
        return
    }
    moblinCloud.performRequest(
        data = RemoteControlStreamerRequest.GetPlaces(offset = 0),
        onSuccess = { data ->
            if (data is RemoteControlStreamerResponse.GetPlaces) {
                mainScope.launch {
                    val plan = moblinCloudPlanCheckIn(location = location, current = data.current)
                    moblinCloudPerformCheckIn(plan = plan)
                }
            }
        },
        onError = { message ->
            makeErrorToast(title = message ?: localized("Moblin Cloud did not answer"))
        },
    )
}

fun Model.moblinCloudCreatePlace(
    place: RemoteControlPlace,
    countryCode: String?,
    onCompleted: ((Boolean) -> Unit)? = null,
) {
    val location = Location("").apply {
        latitude = place.latitude
        longitude = place.longitude
    }
    if (isLocationInPrivacyRegion(location = location)) {
        onCompleted?.invoke(false)
        return
    }
    moblinCloudChangePlaces(
        request = RemoteControlStreamerRequest.CreatePlace(
            name = place.name,
            latitude = place.latitude,
            longitude = place.longitude,
            date = place.date,
            endDate = place.endDate,
            `public` = place.`public`,
            countryCode = countryCode,
        ),
        onCompleted = onCompleted,
    )
}

private fun Model.getMoblinCloudMediaShareEffect(): BrowserEffect? {
    val id = database.moblinCloud.mediaWidgetId ?: return null
    return browserEffects[id]
}

fun Model.remoteControlSetMoblinCloudMediaShareWidget(id: UUID?) {
    if (id != null && !database.widgets.any { it.id == id && it.type == SettingsWidgetType.browser }) {
        return
    }
    database.moblinCloud.mediaWidgetId = id
    moblinCloudMediaShareWidgetUpdated()
}

fun Model.moblinCloudMediaShareEffectsReset() {
    moblinCloudMediaShare.widgetId = null
    moblinCloudMediaShareWidgetUpdated()
}

fun Model.moblinCloudMediaShareWidgetUpdated() {
    val widgetId = database.moblinCloud.mediaWidgetId
    if (widgetId != moblinCloudMediaShare.widgetId) {
        val oldWidgetId = moblinCloudMediaShare.widgetId
        if (oldWidgetId != null) {
            val oldEffect = browserEffects[oldWidgetId]
            if (oldEffect != null) {
                oldEffect.onVideoPlaying = null
                oldEffect.setRequest(request = database.findWidget(id = oldWidgetId)?.browser?.getRequest())
            }
        }
        moblinCloudMediaShare.widgetId = widgetId
        if (widgetId != null) {
            val effect = browserEffects[widgetId]
            if (effect != null) {
                effect.onVideoPlaying = { playing -> moblinCloudMediaShareVideoPlaying(playing = playing) }
                val media = moblinCloudMediaShare.media
                if (media != null) {
                    moblinCloudStartMediaShare(effect = effect, media = media)
                } else {
                    effect.setRequest(request = null)
                }
            }
        }
    }
    moblinCloudSendMediaShare()
}

fun Model.moblinCloudSendMediaShare() {
    if (getMoblinCloudMediaShareEffect() == null) {
        moblinCloud?.sendMediaShare(state = RemoteControlMediaShareState.Unavailable)
    } else {
        val media = moblinCloudMediaShare.media
        if (media != null) {
            moblinCloud?.sendMediaShare(state = RemoteControlMediaShareState.Playing(requestId = media.requestId))
        } else {
            moblinCloud?.sendMediaShare(state = RemoteControlMediaShareState.Idle(lastEnded = moblinCloudMediaShare.lastEnded))
        }
    }
}

private fun Model.moblinCloudStartMediaShare(effect: BrowserEffect, media: MoblinCloudMediaShareMedia) {
    moblinCloudMediaShare.media = media
    moblinCloudMediaShare.started = false
    moblinCloudMediaShare.endedTimer.stop()
    moblinCloudMediaShare.timer.startSingleShot(timeout = 20.0) {
        moblinCloudMediaShareEnded(reason = RemoteControlMediaShareEndedReason.FailedToStart)
    }
    effect.setRequest(request = URLRequest(url = media.request().url.toString()))
}

private fun Model.moblinCloudMediaShareVideoPlaying(playing: Boolean) {
    val media = moblinCloudMediaShare.media ?: return
    if (playing) {
        moblinCloudMediaShare.endedTimer.stop()
        if (!moblinCloudMediaShare.started) {
            moblinCloudMediaShare.started = true
            moblinCloudMediaShare.timer.startSingleShot(timeout = media.duration.toDouble() + 15) {
                moblinCloudMediaShareEnded(reason = RemoteControlMediaShareEndedReason.TimedOut)
            }
        }
    } else if (moblinCloudMediaShare.started) {
        moblinCloudMediaShare.endedTimer.startSingleShot(timeout = 3.0) {
            moblinCloudMediaShareEnded(reason = RemoteControlMediaShareEndedReason.Finished)
        }
    }
}

fun Model.moblinCloudMediaShareEnded(reason: RemoteControlMediaShareEndedReason) {
    val media = moblinCloudMediaShare.media ?: return
    moblinCloudMediaShare.lastEnded = RemoteControlMediaShareEnded(
        requestId = media.requestId,
        reason = reason,
    )
    moblinCloudMediaShare.media = null
    moblinCloudMediaShare.timer.stop()
    moblinCloudMediaShare.endedTimer.stop()
    getMoblinCloudMediaShareEffect()?.setRequest(request = null)
    moblinCloudSendMediaShare()
}

private fun Model.moblinCloudPlayTipAlert(name: String, message: String, amount: String, currency: String) {
    val id = database.moblinCloud.alertsWidgetId ?: return
    val effect = getAlertsEffect(id = id) ?: return
    if (!enabledAlertsEffects.any { it === effect }) {
        return
    }
    effect.play(
        alert = AlertsEffectAlert.MoblinCloudTip(
            name = name,
            message = message,
            amount = amount,
            currency = currency,
        ),
    )
}

fun Model.moblinCloudTip(name: String, message: String, kind: RemoteControlTipKind, requestId: String) {
    if (isRemoteControlRequestAlreadyHandled(requestId = requestId)) {
        return
    }
    when (kind) {
        is RemoteControlTipKind.Message -> moblinCloudShowTipMessage(
            name = name,
            message = message,
            amount = kind.amount,
            currency = kind.currency,
        )
        is RemoteControlTipKind.Effect -> moblinCloudTipEffect(
            name = name,
            message = message,
            sound = kind.sound,
        )
        is RemoteControlTipKind.WheelOfLuck -> moblinCloudTipWheelOfLuck(
            name = name,
            message = message,
            count = kind.count,
        )
        is RemoteControlTipKind.MediaShare -> moblinCloudPlayMediaShare(
            name = name,
            message = message,
            requestId = requestId,
            source = kind.source,
            duration = kind.duration,
        )
    }
}

private fun Model.moblinCloudPlayMediaShare(
    name: String,
    message: String,
    requestId: String,
    source: RemoteControlMediaShareSource,
    duration: Int,
) {
    val media = MoblinCloudMediaShareMedia(
        requestId = requestId,
        source = source,
        duration = duration.coerceIn(1, 600),
    )
    val effect = getMoblinCloudMediaShareEffect() ?: return
    var text = localized("Requested a video")
    if (message.isNotEmpty()) {
        text += ": $message"
    }
    moblinCloudAppendChatMessage(name = name, text = text)
    moblinCloudStartMediaShare(effect = effect, media = media)
    moblinCloudSendMediaShare()
}

private fun Model.moblinCloudShowTipMessage(name: String, message: String, amount: String, currency: String) {
    var text = localized("Tipped $amount $currency")
    if (message.isNotEmpty()) {
        text += ": $message"
    }
    moblinCloudAppendChatMessage(name = name, text = text)
    moblinCloudPlayTipAlert(name = name, message = message, amount = amount, currency = currency)
}

private fun Model.moblinCloudTipEffect(name: String, message: String, sound: String) {
    if (!database.alertsMediaGallery.bundledSounds.any { it.name == sound }) {
        return
    }
    val url = Bundle.url("Alerts.bundle/$sound", "mp3") ?: return
    var text = localized("Played $sound")
    if (message.isNotEmpty()) {
        text += ": $message"
    }
    moblinCloudTipEffects.queue.addLast(Triple(name, text, url))
    moblinCloudTryNextEffect()
}

private fun Model.moblinCloudTryNextEffect() {
    if (moblinCloudTipEffects.player != null) {
        return
    }
    val effect = moblinCloudTipEffects.queue.removeFirstOrNull() ?: return
    val (name, text, url) = effect
    moblinCloudAppendChatMessage(name = name, text = text)
    moblinCloudTipEffects.player = runCatching { AudioPlayer(contentsOf = url) }.getOrNull()
    moblinCloudTipEffects.player?.play()
    val timeUntilNextEffect = (moblinCloudTipEffects.player?.duration() ?: 0.0) + 3
    moblinCloudTipEffects.timer.startSingleShot(timeout = timeUntilNextEffect) {
        moblinCloudTipEffects.player = null
        moblinCloudTryNextEffect()
    }
}

private fun Model.moblinCloudTipWheelOfLuck(name: String, message: String, count: Int) {
    val widget = getMoblinCloudWheelOfLuckWidget() ?: return
    getWheelOfLuckEffect(id = widget.id)?.spin(
        name = name,
        message = message,
        count = count.coerceIn(1, 10),
    )
}

private fun Model.moblinCloudAppendChatMessage(name: String, text: String) {
    appendChatMessage(
        platform = null,
        messageId = null,
        displayName = name,
        user = name,
        userId = null,
        userColor = RgbColor(red = 0x2F, green = 0xF5, blue = 0x2C),
        userBadges = emptyList(),
        segments = makeChatPostTextSegments(text = text),
        timestamp = statusOther.digitalClock.value,
        timestampTime = Instant.now(),
        isAction = false,
        isSubscriber = false,
        isModerator = false,
        isOwner = false,
        bits = null,
        highlight = ChatHighlight.makeRemoteControlAssistant(),
        live = true,
    )
}

private suspend fun Model.fetchTwitchChannelName(stream: SettingsStream): String? {
    return suspendCancellableCoroutine { continuation ->
        createTwitchApi(stream = stream).getUserInfo { info ->
            continuation.resume(info?.login?.trim())
        }
    }
}

private suspend fun Model.fetchYouTubeHandle(stream: SettingsStream): String? {
    return suspendCancellableCoroutine { continuation ->
        getYouTubeApi(stream = stream) { youTubeApi ->
            if (youTubeApi == null) {
                continuation.resume(null)
                return@getYouTubeApi
            }
            youTubeApi.listChannels { result ->
                val handle = (result as? NetworkResponse.Success)?.value?.items?.firstOrNull()?.snippet?.customUrl
                    ?.trim()
                    ?.removePrefix("@")
                continuation.resume(handle)
            }
        }
    }
}

private suspend fun Model.fetchKickChannelName(stream: SettingsStream): String? {
    return suspendCancellableCoroutine { continuation ->
        createKickApi(stream = stream).getUser { user ->
            continuation.resume(user?.username?.trim())
        }
    }
}

open class MoblinCloud(model: Model, url: String, streamerId: String) : RemoteControlStreamerDelegate {
    private var model: Model? = model
    private var streamer: RemoteControlStreamer? = RemoteControlStreamer(
        clientUrl = url,
        password = "",
        streamerId = streamerId,
        delegate = this,
    )
    private var requestingStatus = false
    private var requestingPreview = false

    open fun start() {
        streamer?.start()
    }

    open fun stop() {
        streamer?.stop()
        streamer = null
    }

    open fun isConnected(): Boolean {
        return streamer?.isConnected() ?: false
    }

    open fun connectionErrorMessage(): String {
        return streamer?.connectionErrorMessage ?: ""
    }

    open fun sendWheelOfLuck(wheel: RemoteControlWheelOfLuck?) {
        streamer?.sendWheelOfLuck(wheel = wheel)
    }

    open fun sendIcon(id: String) {
        streamer?.sendIcon(id = id)
    }

    open fun sendMediaShare(state: RemoteControlMediaShareState) {
        streamer?.sendMediaShare(state = state)
    }

    open fun sendLive(on: Boolean) {
        streamer?.sendLive(on = on)
    }

    open fun performRequest(
        data: RemoteControlStreamerRequest,
        onSuccess: (RemoteControlStreamerResponse?) -> Unit,
        onError: (String?) -> Unit,
    ) {
        val streamer = streamer
        if (streamer == null) {
            onError(null)
            return
        }
        streamer.performRequest(data = data, onSuccess = onSuccess, onError = onError)
    }

    open fun stateChanged(state: RemoteControlState) {
        if (!requestingStatus) {
            return
        }
        streamer?.stateChanged(state = state)
    }

    open fun isRequestingPreview(): Boolean {
        return requestingPreview
    }

    open fun sendPreview(preview: ByteArray) {
        val streamer = streamer
        if (!requestingPreview || streamer == null || !streamer.isConnected()) {
            return
        }
        streamer.sendPreview(preview = preview)
    }

    open fun sendPeriodicStatus() {
        val streamer = streamer
        val model = model
        if (!requestingStatus || streamer == null || !streamer.isConnected() || model == null) {
            return
        }
        val (general, topLeft, topRight) = model.remoteControlGetStatus()
        streamer.sendStatus(general = general, topLeft = topLeft, topRight = topRight)
    }

    private fun setRequestingStatus(on: Boolean) {
        requestingStatus = on
    }

    private fun setRequestingPreview(on: Boolean) {
        requestingPreview = on
        model?.setLowFpsImage()
    }

    override fun remoteControlStreamerConnected() {
        setRequestingStatus(on = false)
        setRequestingPreview(on = false)
        model?.updateMoblinCloudStatus()
        model?.moblinCloudSendWheelOfLuck()
        model?.moblinCloudSendIcon()
        model?.moblinCloudSendMediaShare()
        model?.moblinCloudSendLive()
    }

    override fun remoteControlStreamerDisconnected() {
        setRequestingStatus(on = false)
        setRequestingPreview(on = false)
        model?.moblinCloudPlacesDisconnected()
        model?.tally?.hide()
        model?.updateMoblinCloudStatus()
    }

    override fun remoteControlStreamerWrongPassword() {
    }

    override fun remoteControlStreamerGetStatus(): Triple<RemoteControlStatusGeneral, RemoteControlStatusTopLeft, RemoteControlStatusTopRight> {
        return model?.remoteControlGetStatus() ?: Triple(
            RemoteControlStatusGeneral(),
            RemoteControlStatusTopLeft(),
            RemoteControlStatusTopRight(),
        )
    }

    override fun remoteControlStreamerGetSettings(): RemoteControlSettings {
        return model?.remoteControlGetSettings() ?: RemoteControlSettings(
            streams = emptyList(),
            scenes = emptyList(),
            autoSceneSwitchers = null,
            bitratePresets = emptyList(),
            mics = emptyList(),
            srt = RemoteControlSettingsSrt(
                connectionPrioritiesEnabled = false,
                connectionPriorities = emptyList(),
            ),
        )
    }

    override fun remoteControlStreamerSetStream(id: UUID): Boolean {
        return model?.remoteControlSetStream(id = id) ?: false
    }

    override fun remoteControlStreamerSetScene(id: UUID): Boolean {
        return model?.remoteControlSetScene(id = id) ?: false
    }

    override fun remoteControlStreamerSetAutoSceneSwitcher(id: UUID?) {
        model?.setAutoSceneSwitcher(id = id)
    }

    override fun remoteControlStreamerSetMic(id: String): Boolean {
        return model?.remoteControlSetMic(id = id) ?: false
    }

    override fun remoteControlStreamerSetTalkbackMic(id: String) {
    }

    override fun remoteControlStreamerSetBitratePreset(id: UUID): Boolean {
        return model?.remoteControlSetBitratePreset(id = id) ?: false
    }

    override fun remoteControlStreamerSetRecord(on: Boolean) {
        model?.remoteControlSetRecord(on = on)
    }

    override fun remoteControlStreamerSetLive(on: Boolean) {
        model?.remoteControlSetLive(on = on)
    }

    override fun remoteControlStreamerShowTally(message: String, background: RgbColor, foreground: RgbColor) {
        model?.tally?.show(message = message, background = background, foreground = foreground)
    }

    override fun remoteControlStreamerHideTally() {
        model?.tally?.hide()
    }

    override fun remoteControlStreamerSetPreviewStream(on: Boolean) {
        model?.remoteControlSetPreviewStream(on = on)
    }

    override fun remoteControlStreamerSetDebugLogging(on: Boolean) {
    }

    override fun remoteControlStreamerSetZoom(x: Float) {
        model?.remoteControlSetZoom(x = x)
    }

    override fun remoteControlStreamerSetZoomPreset(id: UUID) {
        model?.setZoomPreset(id = id)
    }

    override fun remoteControlStreamerSetMute(on: Boolean) {
        model?.setMuteOn(value = on)
    }

    override fun remoteControlStreamerSetStealthMode(on: Boolean) {
        model?.setStealthMode(on = on)
    }

    override fun remoteControlStreamerSetTorch(on: Boolean, level: Float?) {
        model?.remoteControlSetTorch(on = on, level = level)
    }

    override fun remoteControlStreamerReloadBrowserWidgets() {
        model?.reloadBrowserWidgets()
    }

    override fun remoteControlStreamerSetSrtConnectionPriority(id: UUID, priority: Int, enabled: Boolean) {
        model?.remoteControlSetSrtConnectionPriority(id = id, priority = priority, enabled = enabled)
    }

    override fun remoteControlStreamerSetSrtConnectionPrioritiesEnabled(enabled: Boolean) {
        model?.remoteControlSetSrtConnectionPrioritiesEnabled(enabled = enabled)
    }

    override fun remoteControlStreamerSetMoblinCloudAlertsWidget(id: UUID?) {
        model?.remoteControlSetMoblinCloudAlertsWidget(id = id)
    }

    override fun remoteControlStreamerSetMoblinCloudWheelOfLuckWidget(id: UUID?) {
        model?.remoteControlSetMoblinCloudWheelOfLuckWidget(id = id)
    }

    override fun remoteControlStreamerSetMoblinCloudMediaShareWidget(id: UUID?) {
        model?.remoteControlSetMoblinCloudMediaShareWidget(id = id)
    }

    override fun remoteControlStreamerSkipMoblinCloudMediaShare() {
        model?.moblinCloudMediaShareEnded(reason = RemoteControlMediaShareEndedReason.Skipped)
    }

    override fun remoteControlStreamerTwitchEventSubNotification(message: String) {
    }

    override fun remoteControlStreamerChatMessages(history: Boolean, messages: List<RemoteControlChatMessage>) {
    }

    override fun remoteControlStreamerStartPreview() {
        setRequestingPreview(on = true)
    }

    override fun remoteControlStreamerStopPreview() {
        setRequestingPreview(on = false)
    }

    override fun remoteControlStreamerSetRemoteSceneSettings(data: RemoteControlRemoteSceneSettings) {
    }

    override fun remoteControlStreamerSetRemoteSceneData(data: RemoteControlRemoteSceneData) {
    }

    override fun remoteControlStreamerInstantReplay() {
        model?.instantReplay()
    }

    override fun remoteControlStreamerSaveReplay() {
        model?.saveReplay()
    }

    override fun remoteControlStreamerStartStatus(interval: Int) {
        setRequestingStatus(on = true)
        val model = model
        if (model != null) {
            streamer?.stateChanged(state = model.createRemoteControlStateChanged())
        }
        sendPeriodicStatus()
    }

    override fun remoteControlStreamerStopStatus() {
        setRequestingStatus(on = false)
    }

    override fun remoteControlStreamerGetScoreboardSports(): List<String> {
        return emptyList()
    }

    override fun remoteControlStreamerSetScoreboardSport(sportId: String) {
    }

    override fun remoteControlStreamerUpdateScoreboard(config: RemoteControlScoreboardMatchConfig) {
    }

    override fun remoteControlStreamerToggleScoreboardClock() {
    }

    override fun remoteControlStreamerSetScoreboardDuration(minutes: Int) {
    }

    override fun remoteControlStreamerSetScoreboardClock(time: String) {
    }

    override fun remoteControlStreamerWhip(
        url: String,
        method: String,
        headers: List<SettingsHttpHeader>,
        body: ByteArray,
        onCompleted: (Int, List<SettingsHttpHeader>, ByteArray) -> Unit,
    ) {
        onCompleted(404, emptyList(), ByteArray(0))
    }

    override fun remoteControlStreamerSetFilter(filter: RemoteControlFilter, on: Boolean) {
        model?.remoteControlSetFilter(filter = filter, on = on)
    }

    override fun remoteControlStreamerTriggerReaction(reaction: RemoteControlReaction) {
        model?.handleRemoteControlTriggerReaction(reaction = reaction)
    }

    override fun remoteControlStreamerMoveToGimbalPreset(id: UUID) {
    }

    override fun remoteControlStreamerSetGimbalTracking(on: Boolean) {
        model?.setGimbalTracking(on = on)
    }

    override fun remoteControlStreamerSetGimbalMovement(x: Float, y: Float) {
    }

    override fun remoteControlStreamerAnimateGimbal(motion: SettingsGimbalMotion) {
    }

    override fun remoteControlStreamerSaveGimbalPreset() {
    }

    override fun remoteControlStreamerImportSettings(settings: ByteArray, onCompleted: (Boolean) -> Unit) {
        onCompleted(false)
    }

    override fun remoteControlStreamerStartStats(filter: RemoteControlStartStatsFilter?) {
    }

    override fun remoteControlStreamerStopStats() {
    }

    override fun remoteControlStreamerStartMacro(id: UUID): Boolean {
        return model?.remoteControlStartMacro(id = id) ?: false
    }

    override fun remoteControlStreamerStopMacro(id: UUID): Boolean {
        return model?.remoteControlStopMacro(id = id) ?: false
    }

    override fun remoteControlStreamerSendMessage(name: String?, text: String) {
        model?.remoteControlSendMessage(name = name, text = text)
    }

    override fun remoteControlStreamerMusic(
        command: RemoteControlMusicCommand,
        onCompleted: (RemoteControlResult, RemoteControlResponse?) -> Unit,
    ) {
        val model = model
        if (model == null) {
            onCompleted(TODO("RemoteControlResult.error"), null)
            return
        }
        model.remoteControlMusic(command = command, onCompleted = onCompleted)
    }

    override fun remoteControlStreamerTip(
        name: String,
        message: String,
        kind: RemoteControlTipKind,
        requestId: String,
    ) {
        model?.moblinCloudTip(
            name = name,
            message = message,
            kind = kind,
            requestId = requestId,
        )
    }

    override fun remoteControlStreamerGetScenes(): List<SettingsScene> {
        return model?.remoteControlGetScenes() ?: emptyList()
    }

    override fun remoteControlStreamerGetWidgets(secrets: Boolean): List<SettingsWidget> {
        return model?.remoteControlGetWidgets(secrets = secrets) ?: emptyList()
    }

    override fun remoteControlStreamerCreateScene(scene: SettingsScene): Boolean {
        return model?.remoteControlCreateScene(scene = scene) ?: false
    }

    override fun remoteControlStreamerUpdateScene(scene: SettingsScene): Boolean {
        return model?.remoteControlUpdateScene(scene = scene) ?: false
    }

    override fun remoteControlStreamerPatchScene(id: UUID, patch: RemoteControlJsonValue): Boolean {
        return model?.remoteControlPatchScene(id = id, patch = patch) ?: false
    }

    override fun remoteControlStreamerDeleteScene(id: UUID): Boolean {
        return model?.remoteControlDeleteScene(id = id) ?: false
    }

    override fun remoteControlStreamerGetStream(id: UUID, secrets: Boolean): SettingsStream? {
        return model?.remoteControlGetStream(id = id, secrets = secrets)
    }

    override fun remoteControlStreamerCreateStream(stream: SettingsStream, secrets: Boolean): Boolean {
        return model?.remoteControlCreateStream(stream = stream, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerUpdateStream(stream: SettingsStream, secrets: Boolean): Boolean {
        return model?.remoteControlUpdateStream(stream = stream, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPatchStream(id: UUID, patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
        return model?.remoteControlPatchStream(id = id, patch = patch, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerDeleteStream(id: UUID): Boolean {
        return model?.remoteControlDeleteStream(id = id) ?: false
    }

    override fun remoteControlStreamerGetChat(secrets: Boolean): SettingsChat? {
        return model?.remoteControlGetChat(secrets = secrets)
    }

    override fun remoteControlStreamerUpdateChat(chat: SettingsChat, secrets: Boolean): Boolean {
        return model?.remoteControlUpdateChat(chat = chat, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPatchChat(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
        return model?.remoteControlPatchChat(patch = patch, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPlatformAction(
        platform: RemoteControlPlatform,
        action: RemoteControlPlatformAction,
        onCompleted: (RemoteControlPlatformActionResult) -> Unit,
    ) {
        val model = model
        if (model == null) {
            onCompleted(RemoteControlPlatformActionResult.refused)
            return
        }
        model.remoteControlPlatformAction(platform = platform, action = action, onCompleted = onCompleted)
    }

    override fun remoteControlStreamerGetMacros(): List<SettingsMacrosMacro>? {
        return model?.remoteControlGetMacros()
    }

    override fun remoteControlStreamerCreateMacro(macro: SettingsMacrosMacro): Boolean {
        return model?.remoteControlCreateMacro(macro = macro) ?: false
    }

    override fun remoteControlStreamerUpdateMacro(macro: SettingsMacrosMacro): Boolean {
        return model?.remoteControlUpdateMacro(macro = macro) ?: false
    }

    override fun remoteControlStreamerDeleteMacro(id: UUID): Boolean {
        return model?.remoteControlDeleteMacro(id = id) ?: false
    }

    override fun remoteControlStreamerSetMacrosOrder(ids: List<UUID>): Boolean {
        return model?.remoteControlSetMacrosOrder(ids = ids) ?: false
    }

    override fun remoteControlStreamerPatchMacro(id: UUID, patch: RemoteControlJsonValue): Boolean {
        return model?.remoteControlPatchMacro(id = id, patch = patch) ?: false
    }

    override fun remoteControlStreamerGetAudio(): SettingsAudio? {
        return model?.remoteControlGetAudio()
    }

    override fun remoteControlStreamerUpdateAudio(audio: SettingsAudio): Boolean {
        return model?.remoteControlUpdateAudio(audio = audio) ?: false
    }

    override fun remoteControlStreamerPatchAudio(patch: RemoteControlJsonValue): Boolean {
        return model?.remoteControlPatchAudio(patch = patch) ?: false
    }

    override fun remoteControlStreamerGetDisplay(): SettingsDisplay? {
        return model?.remoteControlGetDisplay()
    }

    override fun remoteControlStreamerUpdateDisplay(display: SettingsDisplay): Boolean {
        return model?.remoteControlUpdateDisplay(display = display) ?: false
    }

    override fun remoteControlStreamerPatchDisplay(patch: RemoteControlJsonValue): Boolean {
        return model?.remoteControlPatchDisplay(patch = patch) ?: false
    }

    override fun remoteControlStreamerGetCamera(): SettingsCamera? {
        return model?.remoteControlGetCamera()
    }

    override fun remoteControlStreamerUpdateCamera(camera: SettingsCamera): Boolean {
        return model?.remoteControlUpdateCamera(camera = camera) ?: false
    }

    override fun remoteControlStreamerPatchCamera(patch: RemoteControlJsonValue): Boolean {
        return model?.remoteControlPatchCamera(patch = patch) ?: false
    }

    override fun remoteControlStreamerGetLocation(secrets: Boolean): SettingsLocation? {
        return model?.remoteControlGetLocation(secrets = secrets)
    }

    override fun remoteControlStreamerUpdateLocation(location: SettingsLocation, secrets: Boolean): Boolean {
        return model?.remoteControlUpdateLocation(location = location, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPatchLocation(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
        return model?.remoteControlPatchLocation(patch = patch, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerResetLocationData(split: Boolean) {
        model?.remoteControlResetLocationData(split = split)
    }

    override fun remoteControlStreamerGetIngests(secrets: Boolean): RemoteControlIngests? {
        return model?.remoteControlGetIngests(secrets = secrets)
    }

    override fun remoteControlStreamerUpdateIngests(ingests: RemoteControlIngests, secrets: Boolean): Boolean {
        return model?.remoteControlUpdateIngests(ingests = ingests, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPatchIngests(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
        return model?.remoteControlPatchIngests(patch = patch, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerCreateWidget(widget: SettingsWidget, sceneIds: List<UUID>, secrets: Boolean): Boolean {
        return model?.remoteControlCreateWidget(widget = widget, sceneIds = sceneIds, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerUpdateWidget(widget: SettingsWidget, secrets: Boolean): Boolean {
        return model?.remoteControlUpdateWidget(widget = widget, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerPatchWidget(id: UUID, patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
        return model?.remoteControlPatchWidget(id = id, patch = patch, secrets = secrets) ?: false
    }

    override fun remoteControlStreamerDeleteWidget(id: UUID): Boolean {
        return model?.remoteControlDeleteWidget(id = id) ?: false
    }

    override fun remoteControlStreamerGetAlertsMediaGallery(): SettingsAlertsMediaGallery {
        return model?.remoteControlGetAlertsMediaGallery() ?: SettingsAlertsMediaGallery()
    }

    override fun remoteControlStreamerGetVideoSources(): List<RemoteControlVideoSource> {
        return model?.remoteControlGetVideoSources() ?: emptyList()
    }

    override fun remoteControlStreamerGetEditorOptions(): RemoteControlEditorOptions {
        return model?.remoteControlGetEditorOptions() ?: emptyRemoteControlEditorOptions()
    }

    override fun remoteControlStreamerSetScoreboardPlayers(players: List<SettingsWidgetScoreboardPlayer>): Boolean {
        return model?.remoteControlSetScoreboardPlayers(players = players) ?: false
    }

    override fun remoteControlStreamerGetVideoSourceSnapshot(id: UUID, onCompleted: (ByteArray?) -> Unit) {
        val model = model
        if (model == null) {
            onCompleted(null)
            return
        }
        model.remoteControlGetVideoSourceSnapshot(id = id, onCompleted = onCompleted)
    }
}
