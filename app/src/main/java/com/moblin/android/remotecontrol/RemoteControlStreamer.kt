package com.moblin.android.remotecontrol

import android.util.Base64
import com.moblin.android.common.various.RgbColor
import com.moblin.android.platform.log.Log
import com.moblin.android.localized
import com.moblin.android.various.MainTimer
import com.moblin.android.various.network.WebSocketClient
import com.moblin.android.various.network.WebSocketClientDelegate
import com.moblin.android.various.settings.SettingsLocation
import com.moblin.android.various.settings.SettingsDisplay
import com.moblin.android.various.settings.SettingsCamera
import com.moblin.android.various.settings.SettingsAudio
import com.moblin.android.various.settings.SettingsAlertsMediaGallery
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsGimbalMotion
import com.moblin.android.various.settings.SettingsHttpHeader
import com.moblin.android.various.settings.SettingsMacrosMacro
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetScoreboardPlayer
import com.moblin.android.various.storages.SimpleStorageContext
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

private const val TAG = "RemoteControlStreamer"

private val undecodableJson = Json { ignoreUnknownKeys = true }

interface RemoteControlStreamerDelegate {
    fun remoteControlStreamerConnected()
    fun remoteControlStreamerDisconnected()
    fun remoteControlStreamerWrongPassword()
    fun remoteControlStreamerGetStatus(): Triple<RemoteControlStatusGeneral, RemoteControlStatusTopLeft, RemoteControlStatusTopRight>
    fun remoteControlStreamerGetSettings(): RemoteControlSettings
    fun remoteControlStreamerSetStream(id: UUID): Boolean
    fun remoteControlStreamerSetScene(id: UUID): Boolean
    fun remoteControlStreamerSetAutoSceneSwitcher(id: UUID?)
    fun remoteControlStreamerSetMic(id: String): Boolean
    fun remoteControlStreamerSetTalkbackMic(id: String)
    fun remoteControlStreamerSetBitratePreset(id: UUID): Boolean
    fun remoteControlStreamerSetRecord(on: Boolean)
    fun remoteControlStreamerSetLive(on: Boolean)
    fun remoteControlStreamerShowTally(message: String, background: RgbColor, foreground: RgbColor)
    fun remoteControlStreamerHideTally()
    fun remoteControlStreamerSetPreviewStream(on: Boolean)
    fun remoteControlStreamerSetDebugLogging(on: Boolean)
    fun remoteControlStreamerSetZoom(x: Float)
    fun remoteControlStreamerSetZoomPreset(id: UUID)
    fun remoteControlStreamerSetMute(on: Boolean)
    fun remoteControlStreamerSetStealthMode(on: Boolean)
    fun remoteControlStreamerSetTorch(on: Boolean, level: Float?)
    fun remoteControlStreamerReloadBrowserWidgets()
    fun remoteControlStreamerSetSrtConnectionPriority(id: UUID, priority: Int, enabled: Boolean)
    fun remoteControlStreamerSetSrtConnectionPrioritiesEnabled(enabled: Boolean)
    fun remoteControlStreamerTwitchEventSubNotification(message: String)
    fun remoteControlStreamerChatMessages(history: Boolean, messages: List<RemoteControlChatMessage>)
    fun remoteControlStreamerStartPreview()
    fun remoteControlStreamerStopPreview()
    fun remoteControlStreamerSetRemoteSceneSettings(data: RemoteControlRemoteSceneSettings)
    fun remoteControlStreamerSetRemoteSceneData(data: RemoteControlRemoteSceneData)
    fun remoteControlStreamerInstantReplay()
    fun remoteControlStreamerSaveReplay()
    fun remoteControlStreamerStartStatus(interval: Int)
    fun remoteControlStreamerStopStatus()
    fun remoteControlStreamerGetScoreboardSports(): List<String>
    fun remoteControlStreamerSetScoreboardSport(sportId: String)
    fun remoteControlStreamerUpdateScoreboard(config: RemoteControlScoreboardMatchConfig)
    fun remoteControlStreamerToggleScoreboardClock()
    fun remoteControlStreamerSetScoreboardDuration(minutes: Int)
    fun remoteControlStreamerSetScoreboardClock(time: String)
    fun remoteControlStreamerWhip(
        url: String,
        method: String,
        headers: List<SettingsHttpHeader>,
        body: ByteArray,
        onCompleted: (Int, List<SettingsHttpHeader>, ByteArray) -> Unit,
    )
    fun remoteControlStreamerSetFilter(filter: RemoteControlFilter, on: Boolean)
    fun remoteControlStreamerTriggerReaction(reaction: RemoteControlReaction)
    fun remoteControlStreamerMoveToGimbalPreset(id: UUID)
    fun remoteControlStreamerSetGimbalTracking(on: Boolean)
    fun remoteControlStreamerSetGimbalMovement(x: Float, y: Float)
    fun remoteControlStreamerAnimateGimbal(motion: SettingsGimbalMotion)
    fun remoteControlStreamerSaveGimbalPreset()
    fun remoteControlStreamerImportSettings(settings: ByteArray, onCompleted: (Boolean) -> Unit)
    fun remoteControlStreamerGetScenes(): List<SettingsScene>
    fun remoteControlStreamerGetWidgets(secrets: Boolean): List<SettingsWidget>
    fun remoteControlStreamerCreateScene(scene: SettingsScene): Boolean
    fun remoteControlStreamerUpdateScene(scene: SettingsScene): Boolean
    fun remoteControlStreamerPatchScene(id: UUID, patch: RemoteControlJsonValue): Boolean
    fun remoteControlStreamerDeleteScene(id: UUID): Boolean
    fun remoteControlStreamerGetStream(id: UUID, secrets: Boolean): SettingsStream?
    fun remoteControlStreamerCreateStream(stream: SettingsStream, secrets: Boolean): Boolean
    fun remoteControlStreamerUpdateStream(stream: SettingsStream, secrets: Boolean): Boolean
    fun remoteControlStreamerPatchStream(id: UUID, patch: RemoteControlJsonValue, secrets: Boolean): Boolean
    fun remoteControlStreamerDeleteStream(id: UUID): Boolean
    fun remoteControlStreamerGetChat(secrets: Boolean): SettingsChat?
    fun remoteControlStreamerUpdateChat(chat: SettingsChat, secrets: Boolean): Boolean
    fun remoteControlStreamerPatchChat(patch: RemoteControlJsonValue, secrets: Boolean): Boolean
    fun remoteControlStreamerGetMacros(): List<SettingsMacrosMacro>?
    fun remoteControlStreamerCreateMacro(macro: SettingsMacrosMacro): Boolean
    fun remoteControlStreamerUpdateMacro(macro: SettingsMacrosMacro): Boolean
    fun remoteControlStreamerDeleteMacro(id: UUID): Boolean
    fun remoteControlStreamerSetMacrosOrder(ids: List<UUID>): Boolean
    fun remoteControlStreamerPatchMacro(id: UUID, patch: RemoteControlJsonValue): Boolean
    fun remoteControlStreamerGetAudio(): SettingsAudio?
    fun remoteControlStreamerUpdateAudio(audio: SettingsAudio): Boolean
    fun remoteControlStreamerPatchAudio(patch: RemoteControlJsonValue): Boolean
    fun remoteControlStreamerGetDisplay(): SettingsDisplay?
    fun remoteControlStreamerUpdateDisplay(display: SettingsDisplay): Boolean
    fun remoteControlStreamerPatchDisplay(patch: RemoteControlJsonValue): Boolean
    fun remoteControlStreamerGetCamera(): SettingsCamera?
    fun remoteControlStreamerUpdateCamera(camera: SettingsCamera): Boolean
    fun remoteControlStreamerPatchCamera(patch: RemoteControlJsonValue): Boolean
    fun remoteControlStreamerGetLocation(secrets: Boolean): SettingsLocation?
    fun remoteControlStreamerUpdateLocation(location: SettingsLocation, secrets: Boolean): Boolean
    fun remoteControlStreamerPatchLocation(patch: RemoteControlJsonValue, secrets: Boolean): Boolean
    fun remoteControlStreamerResetLocationData(split: Boolean)
    fun remoteControlStreamerGetIngests(secrets: Boolean): RemoteControlIngests?
    fun remoteControlStreamerUpdateIngests(ingests: RemoteControlIngests, secrets: Boolean): Boolean
    fun remoteControlStreamerPatchIngests(patch: RemoteControlJsonValue, secrets: Boolean): Boolean
    fun remoteControlStreamerCreateWidget(widget: SettingsWidget, sceneIds: List<UUID>, secrets: Boolean): Boolean
    fun remoteControlStreamerUpdateWidget(widget: SettingsWidget, secrets: Boolean): Boolean
    fun remoteControlStreamerPatchWidget(id: UUID, patch: RemoteControlJsonValue, secrets: Boolean): Boolean
    fun remoteControlStreamerDeleteWidget(id: UUID): Boolean
    fun remoteControlStreamerGetAlertsMediaGallery(): SettingsAlertsMediaGallery
    fun remoteControlStreamerGetVideoSources(): List<RemoteControlVideoSource>
    fun remoteControlStreamerGetEditorOptions(): RemoteControlEditorOptions
    fun remoteControlStreamerSetScoreboardPlayers(players: List<SettingsWidgetScoreboardPlayer>): Boolean
    fun remoteControlStreamerGetVideoSourceSnapshot(id: UUID, onCompleted: (ByteArray?) -> Unit)
    fun remoteControlStreamerSetMoblinCloudAlertsWidget(id: UUID?)
    fun remoteControlStreamerSetMoblinCloudWheelOfLuckWidget(id: UUID?)
    fun remoteControlStreamerSetMoblinCloudMediaShareWidget(id: UUID?)
    fun remoteControlStreamerSkipMoblinCloudMediaShare()
    fun remoteControlStreamerStartStats(filter: RemoteControlStartStatsFilter?)
    fun remoteControlStreamerStopStats()
    fun remoteControlStreamerStartMacro(id: UUID): Boolean
    fun remoteControlStreamerStopMacro(id: UUID): Boolean
    fun remoteControlStreamerSendMessage(name: String?, text: String)
    fun remoteControlStreamerPlatformAction(
        platform: RemoteControlPlatform,
        action: RemoteControlPlatformAction,
        onCompleted: (RemoteControlPlatformActionResult) -> Unit,
    )
    fun remoteControlStreamerMusic(
        command: RemoteControlMusicCommand,
        onCompleted: (RemoteControlResult, RemoteControlResponse?) -> Unit,
    )
    fun remoteControlStreamerTip(
        name: String,
        message: String,
        kind: RemoteControlTipKind,
        requestId: String,
    )
}

private data class RemoteControlStreamerRequestResponse(
    val onSuccess: (RemoteControlStreamerResponse?) -> Unit,
    val onError: (String?) -> Unit,
)

class RemoteControlStreamer(
    private var clientUrl: String,
    private var password: String,
    private val streamerId: String,
    delegate: RemoteControlStreamerDelegate,
) : WebSocketClientDelegate {
    private var delegate: RemoteControlStreamerDelegate? = delegate
    private var webSocket: WebSocketClient
    var connectionErrorMessage: String = ""
    private var connected = false
    private var encryption: RemoteControlEncryption
    private val keepAliveTimer = MainTimer()
    private var gotPong = true
    private var wrongPassword = false
    private val mainScope = CoroutineScope(Dispatchers.Main)
    private var nextId: Int = 0
    private var requests: MutableMap<Int, RemoteControlStreamerRequestResponse> = mutableMapOf()
    private var lastSentGeneral: RemoteControlStatusGeneral? = null
    private var lastSentTopLeft: RemoteControlStatusTopLeft? = null

    init {
        encryption = RemoteControlEncryption(password)
        webSocket = WebSocketClient(SimpleStorageContext.applicationContext, clientUrl)
    }

    fun start() {
        Log.d(TAG, "remote-control-streamer: start")
        wrongPassword = false
        startInternal()
    }

    fun stop() {
        Log.d(TAG, "remote-control-streamer: stop")
        stopInternal()
    }

    private fun startInternal() {
        stopInternal()
        gotPong = true
        webSocket = WebSocketClient(SimpleStorageContext.applicationContext, clientUrl, clientUrl.isLoopback())
        webSocket.delegate = this
        webSocket.start()
    }

    private fun stopInternal() {
        webSocket.delegate = null
        webSocket.stop()
        handleDisconnected()
    }

    private fun handleDisconnected() {
        stopKeepAlive()
        val wasConnected = connected
        connected = false
        failRequests()
        if (!wrongPassword) {
            connectionErrorMessage = localized("Disconnected")
        }
        if (wasConnected) {
            delegate?.remoteControlStreamerDisconnected()
        }
    }

    fun isConnected(): Boolean {
        return connected
    }

    fun stateChanged(state: RemoteControlState) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.State(state)))
    }

    fun log(entry: String) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.Log(entry)))
    }

    fun sendScoreboardUpdate(config: RemoteControlScoreboardMatchConfig) {
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.Scoreboard(config)))
    }

    fun sendStats(data: RemoteControlStats) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.Stats(data)))
    }

    fun sendWheelOfLuck(wheel: RemoteControlWheelOfLuck?) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.WheelOfLuck(wheel)))
    }

    fun sendIcon(id: String) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.Icon(id)))
    }

    fun sendMediaShare(state: RemoteControlMediaShareState) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.MediaShare(state)))
    }

    fun sendLive(on: Boolean) {
        if (!connected) {
            return
        }
        send(RemoteControlMessageToAssistant.Event(RemoteControlEvent.Live(on)))
    }

    fun performRequest(
        data: RemoteControlStreamerRequest,
        onSuccess: (RemoteControlStreamerResponse?) -> Unit,
        onError: (String?) -> Unit,
    ) {
        if (!connected) {
            onError(null)
            return
        }
        val id = getNextId()
        requests[id] = RemoteControlStreamerRequestResponse(onSuccess, onError)
        send(RemoteControlMessageToAssistant.Request(id, data))
        mainScope.launch {
            delay(10_000)
            requests.remove(id)?.onError(null)
        }
    }

    private fun getNextId(): Int {
        nextId += 1
        return nextId
    }

    private fun failRequests() {
        val requests = requests
        this.requests = mutableMapOf()
        for (request in requests.values) {
            request.onError(null)
        }
    }

    private fun handleResponse(
        id: Int,
        result: RemoteControlResult,
        data: RemoteControlStreamerResponse?,
    ) {
        val request = requests.remove(id) ?: return
        if (data is RemoteControlStreamerResponse.Error) {
            request.onError(data.message)
        } else if (result == remoteControlResult("ok")) {
            request.onSuccess(data)
        } else {
            request.onError(null)
        }
    }

    fun sendPreview(preview: ByteArray) {
        send(RemoteControlMessageToAssistant.Preview(preview))
    }

    fun sendStatus(
        general: RemoteControlStatusGeneral,
        topLeft: RemoteControlStatusTopLeft,
        topRight: RemoteControlStatusTopRight,
    ) {
        var changedGeneral: RemoteControlStatusGeneral? = null
        var changedTopLeft: RemoteControlStatusTopLeft? = null
        if (general != lastSentGeneral) {
            lastSentGeneral = general
            changedGeneral = general
        }
        if (topLeft != lastSentTopLeft) {
            lastSentTopLeft = topLeft
            changedTopLeft = topLeft
        }
        send(
            RemoteControlMessageToAssistant.Event(
                RemoteControlEvent.Status(changedGeneral, changedTopLeft, topRight),
            ),
        )
    }

    fun twitchStart(channelName: String?, channelId: String, accessToken: String) {
        if (!connected) {
            return
        }
        val accessToken = encryption.encrypt(accessToken.toByteArray(Charsets.UTF_8))
            ?.let { Base64.encodeToString(it, Base64.NO_WRAP) }
            ?: return
        send(RemoteControlMessageToAssistant.TwitchStart(channelName, channelId, accessToken))
    }

    private fun startKeepAlive() {
        keepAliveTimer.startPeriodic(30.0) {
            if (gotPong) {
                gotPong = false
                send(RemoteControlMessageToAssistant.Ping)
            } else {
                Log.i(TAG, "remote-control-streamer: Pong not received")
                startInternal()
            }
        }
    }

    private fun stopKeepAlive() {
        keepAliveTimer.stop()
    }

    private fun send(message: RemoteControlMessageToAssistant) {
        try {
            val message = message.toJson()
            webSocket.send(message)
        } catch (error: Exception) {
            Log.i(TAG, "remote-control-streamer: Encode failed")
        }
    }

    private fun handleMessage(message: String) {
        try {
            when (val message = RemoteControlMessageToStreamer.fromJson(message)) {
                is RemoteControlMessageToStreamer.Hello ->
                    handleHello(message.apiVersion, message.authentication)
                is RemoteControlMessageToStreamer.Identified -> {
                    if (!handleIdentified(message.result)) {
                        Log.d(TAG, "remote-control-streamer: Failed to identify")
                        return
                    }
                }
                is RemoteControlMessageToStreamer.Request ->
                    handleRequest(message.id, message.data)
                is RemoteControlMessageToStreamer.Response ->
                    handleResponse(message.id, message.result, message.data)
                is RemoteControlMessageToStreamer.Pong ->
                    gotPong = true
            }
        } catch (error: Exception) {
            Log.i(TAG, "remote-control-streamer: Decode failed")
            connectionErrorMessage = error.message ?: ""
            undecodableRequestId(message)?.let { id ->
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("unknownRequest"),
                        null,
                    ),
                )
            }
        }
    }

    private fun undecodableRequestId(message: String): Int? {
        val json = runCatching {
            undecodableJson.parseToJsonElement(message).jsonObject
        }.getOrNull() ?: return null
        val request = json["request"] as? JsonObject ?: return null
        return (request["id"] as? JsonPrimitive)?.intOrNull
    }

    private fun handleHello(apiVersion: String, authentication: RemoteControlAuthentication) {
        val hash = remoteControlHashPassword(
            authentication.challenge,
            authentication.salt,
            password,
        )
        send(RemoteControlMessageToAssistant.Identify(streamerId, hash))
    }

    private fun handleIdentified(result: RemoteControlResult): Boolean {
        when (result) {
            remoteControlResult("ok") -> {
                connected = true
                wrongPassword = false
                delegate?.remoteControlStreamerConnected()
                return true
            }
            remoteControlResult("wrongPassword") -> {
                connectionErrorMessage = localized("Wrong password")
                if (!wrongPassword) {
                    wrongPassword = true
                    delegate?.remoteControlStreamerWrongPassword()
                }
            }
            else -> {
                connectionErrorMessage = localized("Failed to identify")
            }
        }
        return false
    }

    private fun handleRequest(id: Int, data: RemoteControlRequest) {
        val delegate = this.delegate ?: return
        when (data) {
            is RemoteControlRequest.GetStatus -> {
                val (general, topLeft, topRight) = delegate.remoteControlStreamerGetStatus()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetStatus(general, topLeft, topRight),
                    ),
                )
            }
            is RemoteControlRequest.GetSettings -> {
                val settings = delegate.remoteControlStreamerGetSettings()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetSettings(settings),
                    ),
                )
            }
            is RemoteControlRequest.SetStream -> {
                val ok = delegate.remoteControlStreamerSetStream(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.SetScene -> {
                val ok = delegate.remoteControlStreamerSetScene(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.SetAutoSceneSwitcher -> {
                delegate.remoteControlStreamerSetAutoSceneSwitcher(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetMic -> {
                val ok = delegate.remoteControlStreamerSetMic(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.SetTalkbackMic -> {
                delegate.remoteControlStreamerSetTalkbackMic(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetBitratePreset -> {
                val ok = delegate.remoteControlStreamerSetBitratePreset(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.SetRecord -> {
                delegate.remoteControlStreamerSetRecord(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetLive -> {
                delegate.remoteControlStreamerSetLive(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.ShowTally -> {
                delegate.remoteControlStreamerShowTally(
                    data.message,
                    data.background,
                    data.foreground,
                )
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.HideTally -> {
                delegate.remoteControlStreamerHideTally()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetPreviewStream -> {
                delegate.remoteControlStreamerSetPreviewStream(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetZoom -> {
                delegate.remoteControlStreamerSetZoom(data.x)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetZoomPreset -> {
                delegate.remoteControlStreamerSetZoomPreset(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetMute -> {
                delegate.remoteControlStreamerSetMute(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetStealthMode -> {
                delegate.remoteControlStreamerSetStealthMode(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetTorch -> {
                delegate.remoteControlStreamerSetTorch(data.on, data.level)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.ReloadBrowserWidgets -> {
                delegate.remoteControlStreamerReloadBrowserWidgets()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetSrtConnectionPriority -> {
                delegate.remoteControlStreamerSetSrtConnectionPriority(
                    data.id,
                    data.priority,
                    data.enabled,
                )
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetSrtConnectionPrioritiesEnabled -> {
                delegate.remoteControlStreamerSetSrtConnectionPrioritiesEnabled(data.enabled)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetMoblinCloudAlertsWidget -> {
                delegate.remoteControlStreamerSetMoblinCloudAlertsWidget(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetTipsAlertsWidget -> {
                delegate.remoteControlStreamerSetMoblinCloudAlertsWidget(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetMoblinCloudWheelOfLuckWidget -> {
                delegate.remoteControlStreamerSetMoblinCloudWheelOfLuckWidget(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetTipsWheelOfLuckWidget -> {
                delegate.remoteControlStreamerSetMoblinCloudWheelOfLuckWidget(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetTipsMediaShareWidget -> {
                delegate.remoteControlStreamerSetMoblinCloudMediaShareWidget(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SkipMediaShare -> {
                delegate.remoteControlStreamerSkipMoblinCloudMediaShare()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.TwitchEventSubNotification -> {
                delegate.remoteControlStreamerTwitchEventSubNotification(data.message)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.ChatMessages -> {
                delegate.remoteControlStreamerChatMessages(data.history, data.messages)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StartPreview -> {
                delegate.remoteControlStreamerStartPreview()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StopPreview -> {
                delegate.remoteControlStreamerStopPreview()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetDebugLogging -> {
                delegate.remoteControlStreamerSetDebugLogging(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetRemoteSceneSettings -> {
                delegate.remoteControlStreamerSetRemoteSceneSettings(data.data)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetRemoteSceneData -> {
                delegate.remoteControlStreamerSetRemoteSceneData(data.data)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.InstantReplay -> {
                delegate.remoteControlStreamerInstantReplay()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SaveReplay -> {
                delegate.remoteControlStreamerSaveReplay()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StartStatus -> {
                lastSentGeneral = null
                lastSentTopLeft = null
                delegate.remoteControlStreamerStartStatus(data.interval)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StopStatus -> {
                delegate.remoteControlStreamerStopStatus()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.GetScoreboardSports -> {
                val sports = delegate.remoteControlStreamerGetScoreboardSports()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetScoreboardSports(sports),
                    ),
                )
            }
            is RemoteControlRequest.SetScoreboardSport -> {
                delegate.remoteControlStreamerSetScoreboardSport(data.sportId)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.UpdateScoreboard -> {
                delegate.remoteControlStreamerUpdateScoreboard(data.config)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.ToggleScoreboardClock -> {
                delegate.remoteControlStreamerToggleScoreboardClock()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetScoreboardDuration -> {
                delegate.remoteControlStreamerSetScoreboardDuration(data.minutes)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetScoreboardClock -> {
                delegate.remoteControlStreamerSetScoreboardClock(data.time)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.Whip -> {
                delegate.remoteControlStreamerWhip(
                    data.url,
                    data.method,
                    data.headers,
                    data.body,
                ) { status, headers, body ->
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.Whip(status, headers, body),
                        ),
                    )
                }
            }
            is RemoteControlRequest.SetFilter -> {
                delegate.remoteControlStreamerSetFilter(data.filter, data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.TriggerReaction -> {
                delegate.remoteControlStreamerTriggerReaction(data.reaction)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.MoveToGimbalPreset -> {
                delegate.remoteControlStreamerMoveToGimbalPreset(data.id)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetGimbalTracking -> {
                delegate.remoteControlStreamerSetGimbalTracking(data.on)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SetGimbalMovement -> {
                delegate.remoteControlStreamerSetGimbalMovement(data.x, data.y)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.AnimateGimbal -> {
                delegate.remoteControlStreamerAnimateGimbal(data.motion)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.SaveGimbalPreset -> {
                delegate.remoteControlStreamerSaveGimbalPreset()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.GetGolfScoreboard -> {
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.UpdateGolfScoreboard -> {
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.ImportSettings -> {
                delegate.remoteControlStreamerImportSettings(data.data) { succeeded ->
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            if (succeeded) remoteControlResult("ok") else remoteControlResult("error"),
                            null,
                        ),
                    )
                }
            }
            is RemoteControlRequest.StartStats -> {
                delegate.remoteControlStreamerStartStats(data.filter)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StopStats -> {
                delegate.remoteControlStreamerStopStats()
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.StartMacro -> {
                val ok = delegate.remoteControlStreamerStartMacro(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.StopMacro -> {
                val ok = delegate.remoteControlStreamerStopMacro(data.id)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.SendMessage -> {
                delegate.remoteControlStreamerSendMessage(data.name, data.text)
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.Music -> {
                delegate.remoteControlStreamerMusic(data.command) { result, response ->
                    send(RemoteControlMessageToAssistant.Response(id, result, response))
                }
            }
            is RemoteControlRequest.Tip -> {
                delegate.remoteControlStreamerTip(
                    data.name,
                    data.message,
                    data.kind,
                    data.requestId,
                )
                sendEmptyOkResponse(id)
            }
            is RemoteControlRequest.GetScenes -> {
                val scenes = delegate.remoteControlStreamerGetScenes()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetScenes(scenes),
                    ),
                )
            }
            is RemoteControlRequest.GetWidgets -> {
                val widgets = delegate.remoteControlStreamerGetWidgets(data.secrets)
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetWidgets(widgets),
                    ),
                )
            }
            is RemoteControlRequest.CreateScene -> {
                sendResultResponse(id, delegate.remoteControlStreamerCreateScene(data.scene))
            }
            is RemoteControlRequest.UpdateScene -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateScene(data.scene))
            }
            is RemoteControlRequest.PatchScene -> {
                val ok = delegate.remoteControlStreamerPatchScene(data.id, data.patch)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.DeleteScene -> {
                sendResultResponse(id, delegate.remoteControlStreamerDeleteScene(data.id))
            }
            is RemoteControlRequest.CreateWidget -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerCreateWidget(data.widget, data.sceneIds, data.secrets),
                )
            }
            is RemoteControlRequest.UpdateWidget -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerUpdateWidget(data.widget, data.secrets),
                )
            }
            is RemoteControlRequest.PatchWidget -> {
                val ok = delegate.remoteControlStreamerPatchWidget(data.id, data.patch, data.secrets)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.DeleteWidget -> {
                sendResultResponse(id, delegate.remoteControlStreamerDeleteWidget(data.id))
            }
            is RemoteControlRequest.GetStream -> {
                val stream = delegate.remoteControlStreamerGetStream(data.id, data.secrets)
                if (stream != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetStream(stream),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.CreateStream -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerCreateStream(data.stream, data.secrets),
                )
            }
            is RemoteControlRequest.UpdateStream -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerUpdateStream(data.stream, data.secrets),
                )
            }
            is RemoteControlRequest.PatchStream -> {
                val ok = delegate.remoteControlStreamerPatchStream(data.id, data.patch, data.secrets)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.DeleteStream -> {
                sendResultResponse(id, delegate.remoteControlStreamerDeleteStream(data.id))
            }
            is RemoteControlRequest.GetChat -> {
                val chat = delegate.remoteControlStreamerGetChat(data.secrets)
                if (chat != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetChat(chat),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateChat -> {
                val ok = delegate.remoteControlStreamerUpdateChat(data.chat, data.secrets)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.PatchChat -> {
                val ok = delegate.remoteControlStreamerPatchChat(data.patch, data.secrets)
                sendResultResponse(id, ok)
            }
            is RemoteControlRequest.GetMacros -> {
                val macros = delegate.remoteControlStreamerGetMacros()
                if (macros != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetMacros(macros),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.CreateMacro -> {
                sendResultResponse(id, delegate.remoteControlStreamerCreateMacro(data.macro))
            }
            is RemoteControlRequest.UpdateMacro -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateMacro(data.macro))
            }
            is RemoteControlRequest.DeleteMacro -> {
                sendResultResponse(id, delegate.remoteControlStreamerDeleteMacro(data.id))
            }
            is RemoteControlRequest.SetMacrosOrder -> {
                sendResultResponse(id, delegate.remoteControlStreamerSetMacrosOrder(data.ids))
            }
            is RemoteControlRequest.PatchMacro -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerPatchMacro(data.id, data.patch),
                )
            }
            is RemoteControlRequest.GetAudio -> {
                val audio = delegate.remoteControlStreamerGetAudio()
                if (audio != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetAudio(audio),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateAudio -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateAudio(data.audio))
            }
            is RemoteControlRequest.PatchAudio -> {
                sendResultResponse(id, delegate.remoteControlStreamerPatchAudio(data.patch))
            }
            is RemoteControlRequest.GetDisplay -> {
                val display = delegate.remoteControlStreamerGetDisplay()
                if (display != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetDisplay(display),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateDisplay -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateDisplay(data.display))
            }
            is RemoteControlRequest.PatchDisplay -> {
                sendResultResponse(id, delegate.remoteControlStreamerPatchDisplay(data.patch))
            }
            is RemoteControlRequest.GetCamera -> {
                val camera = delegate.remoteControlStreamerGetCamera()
                if (camera != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetCamera(camera),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateCamera -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateCamera(data.camera))
            }
            is RemoteControlRequest.PatchCamera -> {
                sendResultResponse(id, delegate.remoteControlStreamerPatchCamera(data.patch))
            }
            is RemoteControlRequest.GetLocation -> {
                val location = delegate.remoteControlStreamerGetLocation(data.secrets)
                if (location != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetLocation(location),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateLocation -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateLocation(data.location, data.secrets))
            }
            is RemoteControlRequest.PatchLocation -> {
                sendResultResponse(id, delegate.remoteControlStreamerPatchLocation(data.patch, data.secrets))
            }
            is RemoteControlRequest.ResetLocationData -> {
                delegate.remoteControlStreamerResetLocationData(data.split)
                sendResultResponse(id, true)
            }
            is RemoteControlRequest.GetIngests -> {
                val ingests = delegate.remoteControlStreamerGetIngests(data.secrets)
                if (ingests != null) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetIngests(ingests),
                        ),
                    )
                } else {
                    sendResultResponse(id, false)
                }
            }
            is RemoteControlRequest.UpdateIngests -> {
                sendResultResponse(id, delegate.remoteControlStreamerUpdateIngests(data.ingests, data.secrets))
            }
            is RemoteControlRequest.PatchIngests -> {
                sendResultResponse(id, delegate.remoteControlStreamerPatchIngests(data.patch, data.secrets))
            }
            is RemoteControlRequest.PlatformAction -> {
                delegate.remoteControlStreamerPlatformAction(data.platform, data.action) {
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.PlatformAction(it),
                        ),
                    )
                }
            }
            is RemoteControlRequest.GetAlertsMediaGallery -> {
                val gallery = delegate.remoteControlStreamerGetAlertsMediaGallery()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetAlertsMediaGallery(gallery),
                    ),
                )
            }
            is RemoteControlRequest.GetVideoSources -> {
                val videoSources = delegate.remoteControlStreamerGetVideoSources()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetVideoSources(videoSources),
                    ),
                )
            }
            is RemoteControlRequest.GetEditorOptions -> {
                val options = delegate.remoteControlStreamerGetEditorOptions()
                send(
                    RemoteControlMessageToAssistant.Response(
                        id,
                        remoteControlResult("ok"),
                        RemoteControlResponse.GetEditorOptions(options),
                    ),
                )
            }
            is RemoteControlRequest.SetScoreboardPlayers -> {
                sendResultResponse(
                    id,
                    delegate.remoteControlStreamerSetScoreboardPlayers(data.players),
                )
            }
            is RemoteControlRequest.GetVideoSourceSnapshot -> {
                delegate.remoteControlStreamerGetVideoSourceSnapshot(data.id) { image ->
                    send(
                        RemoteControlMessageToAssistant.Response(
                            id,
                            remoteControlResult("ok"),
                            RemoteControlResponse.GetVideoSourceSnapshot(image),
                        ),
                    )
                }
            }
        }
    }

    private fun sendEmptyOkResponse(id: Int) {
        send(RemoteControlMessageToAssistant.Response(id, remoteControlResult("ok"), null))
    }

    private fun sendResultResponse(id: Int, ok: Boolean) {
        send(
            RemoteControlMessageToAssistant.Response(
                id,
                if (ok) remoteControlResult("ok") else remoteControlResult("error"),
                null,
            ),
        )
    }

    override fun webSocketClientConnected(client: WebSocketClient) {
        mainScope.launch {
            Log.i(TAG, "remote-control-streamer: Connected")
            startKeepAlive()
        }
    }

    override fun webSocketClientDisconnected(client: WebSocketClient) {
        mainScope.launch {
            Log.i(TAG, "remote-control-streamer: Disconnected")
            handleDisconnected()
        }
    }

    override fun webSocketClientReceiveMessage(client: WebSocketClient, string: String) {
        mainScope.launch {
            runCatching { handleMessage(string) }
        }
    }
}

private fun remoteControlResult(name: String): RemoteControlResult {
    val normalized = name.replace("_", "").lowercase()
    val constants = RemoteControlResult::class.java.enumConstants
    return constants?.firstOrNull {
        ((it as? Enum<*>)?.name ?: it.toString()).replace("_", "").lowercase() == normalized
    } ?: TODO("RemoteControlResult $name")
}

private fun String.isLoopback(): Boolean {
    val host = runCatching { URI(this).host }.getOrNull() ?: return false
    return host == "127.0.0.1" || host == "localhost" || host == "::1"
}
