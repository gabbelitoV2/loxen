package com.moblin.android.various.settings

import com.moblin.android.platform.video.CVPixelBuffer as Image
import android.os.Build
import com.moblin.android.platform.log.Log
import androidx.compose.ui.graphics.Color
import com.moblin.android.common.various.RgbColor
import com.moblin.android.common.various.clamped
import com.moblin.android.common.various.formatOneDecimal
import com.moblin.android.common.various.mediaPlayerCamera
import com.moblin.android.localized
import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.UUIDSerializer
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.decodeIfPresent
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.swiftui.Published
import com.moblin.android.platform.swiftui.PublishedList
import com.moblin.android.remotecontrol.remoteControlAllAlerts
import com.moblin.android.streamingplatforms.kick.loadKickAccessTokenFromKeychain
import com.moblin.android.streamingplatforms.twitch.loadTwitchAccessTokenFromKeychain
import com.moblin.android.various.model.CameraId
import com.moblin.android.various.model.controlBarBackgroundImagePath
import com.moblin.android.various.model.defaultScoreboardSize
import com.moblin.android.various.model.faceBackgroundImagePath
import com.moblin.android.various.model.moblinCloudApiUrl
import com.moblin.android.various.model.plainIcon
import com.moblin.android.various.model.stealthModeImagePath
import com.moblin.android.various.storages.SimpleStringStorage
import com.moblin.android.various.storages.alertsStorageDirectory
import com.moblin.android.various.storages.browserStorageDirectory
import com.moblin.android.various.storages.createAlertVideosDirectory
import com.moblin.android.various.storages.imagesStorageDirectory
import com.moblin.android.various.storages.mediaPlayerStorageDirectory
import com.moblin.android.various.storages.pngTuberStorageDirectory
import com.moblin.android.various.storages.replayTransitionsStorageDirectory
import com.moblin.android.various.storages.vTuberStorageDirectory
import com.moblin.android.various.utils.Named
import com.moblin.android.various.utils.bestBackCameraId
import com.moblin.android.various.utils.bestFrontCameraId
import com.moblin.android.various.utils.createAndGetDirectory
import com.moblin.android.various.utils.defaultBackCameraPosition
import com.moblin.android.various.utils.formatFilenameDateAndTime
import com.moblin.android.various.utils.hasUltraWideBackCamera
import com.moblin.android.various.utils.isMac
import com.moblin.android.various.utils.isPhone
import com.moblin.android.various.utils.widestBackCameraId
import com.moblin.android.videoeffects.FaceEffectPrivacyMode
import com.moblin.android.videoeffects.FaceEffectSettings
import com.moblin.android.videoeffects.toPixels
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import com.moblin.android.platform.Cameras
import com.moblin.android.various.utils.Identifiable

val defaultStreamUrl = "srt://my_public_ip:4000"
val defaultRtmpStreamUrl = "rtmp://my_public_ip:1935/live/foobar"
val defaultQuickButtonColor = RgbColor(red = 255 / 4, green = 255 / 4, blue = 255 / 4)
val defaultStreamButtonColor = RgbColor(red = 255, green = 59, blue = 48)
val defaultSegmentedPickerSelectedColor =
    RgbColor(red = 142, green = 142, blue = 147, opacity = 0.6)
val defaultSrtLatency: Int = 3000
val minZoomX: Float = 0.5f

sealed class SettingsCameraId {
    data class Back(val id: CameraId) : SettingsCameraId()
    data class Front(val id: CameraId) : SettingsCameraId()
    data class Rtmp(val id: UUID) : SettingsCameraId()
    data class Srtla(val id: UUID) : SettingsCameraId()
    data class Srt(val id: UUID) : SettingsCameraId()
    data class Rist(val id: UUID) : SettingsCameraId()
    data class Rtsp(val id: UUID) : SettingsCameraId()
    data class Whip(val id: UUID) : SettingsCameraId()
    data class Whep(val id: UUID) : SettingsCameraId()
    data class Mobcam(val id: UUID) : SettingsCameraId()
    data class MediaPlayer(val id: UUID) : SettingsCameraId()
    data class External(val id: CameraId, val name: String) : SettingsCameraId()
    data class ScreenCapture(val id: UUID) : SettingsCameraId()
    data object None : SettingsCameraId()
    data object BackTripleLowEnergy : SettingsCameraId()
    data object BackDualLowEnergy : SettingsCameraId()
    data object BackWideDualLowEnergy : SettingsCameraId()
}

@Serializable
enum class SettingsColorLutType(val rawValue: String) {
    bundled("bundled"),
    disk("disk"),
    diskCube("diskCube");

    companion object {
        fun fromRawValue(value: String): SettingsColorLutType? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable(with = SettingsColorLut.Serializer::class)
class SettingsColorLut(
    override var id: UUID = UUID.randomUUID(),
    type: SettingsColorLutType = SettingsColorLutType.bundled,
    name: String = "",
    enabled: Boolean = false,
) : Identifiable<UUID> {
    var type: SettingsColorLutType by Published(type)
    var name: String by Published(name)
    var enabled: Boolean by Published(enabled)

    fun clone(): SettingsColorLut {
        val new = SettingsColorLut(type = type, name = name)
        new.id = id
        new.enabled = enabled
        return new
    }

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("type", type)
        encode("name", name)
        encode("enabled", enabled)
    }

    companion object {
        fun decode(container: JsonObject): SettingsColorLut {
            val lut = SettingsColorLut()
            lut.id = container.decode("id", UUID.randomUUID())
            lut.type = container.decode("type", SettingsColorLutType.bundled)
            lut.name = container.decode("name", "")
            lut.enabled = container.decode("enabled", false)
            return lut
        }
    }

    object Serializer : KSerializer<SettingsColorLut> by JsonObjectSerializer(
        "SettingsColorLut",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsColorSpace(val rawValue: String) {
    @SerialName("Standard RGB")
    srgb("Standard RGB"),

    @SerialName("P3 D65")
    p3D65("P3 D65"),

    @SerialName("HLG BT2020")
    hlgBt2020("HLG BT2020"),

    @SerialName("Apple Log")
    appleLog("Apple Log"),

    @SerialName("Apple Log 2")
    appleLog2("Apple Log 2");

    fun isAppleLog(): Boolean {
        return when (this) {
            appleLog, appleLog2 -> true
            else -> false
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsColorSpace? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

private val allBundledLuts = listOf(
    SettingsColorLut(type = SettingsColorLutType.bundled, name = "Apple Log To Rec 709"),
    SettingsColorLut(type = SettingsColorLutType.bundled, name = "Moblin Meme"),
)

@Serializable(with = SettingsColor.Serializer::class)
class SettingsColor(
    space: SettingsColorSpace = SettingsColorSpace.srgb,
    lutEnabled: Boolean = true,
    lut: UUID = UUID.randomUUID(),
    var bundledLuts: List<SettingsColorLut> = allBundledLuts,
    diskLuts: List<SettingsColorLut> = emptyList(),
    diskLutsPng: List<SettingsColorLut> = emptyList(),
    diskLutsCube: List<SettingsColorLut> = emptyList(),
) {
    var space: SettingsColorSpace by Published(space)
    var lutEnabled: Boolean by Published(lutEnabled)
    var lut: UUID by Published(lut)
    internal var diskLuts: List<SettingsColorLut> by Published(diskLuts)
    var diskLutsPng: List<SettingsColorLut> by Published(diskLutsPng)
    var diskLutsCube: List<SettingsColorLut> by Published(diskLutsCube)

    fun allLuts(): List<SettingsColorLut> {
        return bundledLuts + diskLutsCube + diskLutsPng
    }

    fun encode(): JsonObject = encodeContainer {
        encode("space", space)
        encode("lutEnabled", lutEnabled)
        encode("lut", lut)
        encode("bundledLuts", bundledLuts, ListSerializer(SettingsColorLut.serializer()))
        encode("diskLuts", diskLuts, ListSerializer(SettingsColorLut.serializer()))
        encode("diskLutsPng", diskLutsPng, ListSerializer(SettingsColorLut.serializer()))
        encode("diskLutsCube", diskLutsCube, ListSerializer(SettingsColorLut.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsColor {
            val color = SettingsColor()
            color.space = container.decode("space", SettingsColorSpace.srgb)
            color.lutEnabled = container.decode("lutEnabled", true)
            color.lut = container.decode("lut", UUID.randomUUID())
            color.bundledLuts = container.decode("bundledLuts", ListSerializer(SettingsColorLut.serializer()), emptyList())
            color.diskLuts = container.decode("diskLuts", ListSerializer(SettingsColorLut.serializer()), emptyList())
            color.diskLutsPng = container.decode("diskLutsPng", ListSerializer(SettingsColorLut.serializer()), emptyList())
            color.diskLutsCube = container.decode(
                "diskLutsCube",
                ListSerializer(SettingsColorLut.serializer()),
                emptyList(),
            )
            return color
        }
    }

    object Serializer : KSerializer<SettingsColor> by JsonObjectSerializer(
        "SettingsColor",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsShow.Serializer::class)
class SettingsShow(
    chat: Boolean = true,
    viewers: Boolean = true,
    uptime: Boolean = true,
    stream: Boolean = false,
    speed: Boolean = true,
    audioLevel: Boolean = true,
    zoom: Boolean = false,
    zoomPresets: Boolean = true,
    zoomSlider: Boolean = false,
    microphone: Boolean = false,
    audioBar: Boolean = true,
    cameras: Boolean = false,
    obsStatus: Boolean = true,
    ingests: Boolean = true,
    gameController: Boolean = true,
    location: Boolean = false,
    remoteControl: Boolean = true,
    moblinCloud: Boolean = true,
    bonding: Boolean = true,
    events: Boolean = true,
    djiDevices: Boolean = true,
    bondingRtts: Boolean = false,
    moblink: Boolean = true,
    catPrinter: Boolean = true,
    workoutDevice: Boolean = true,
    systemMonitor: Boolean = false,
) {
    var chat: Boolean by Published(chat)
    var viewers: Boolean by Published(viewers)
    var uptime: Boolean by Published(uptime)
    var stream: Boolean by Published(stream)
    var speed: Boolean by Published(speed)
    var audioLevel: Boolean by Published(audioLevel)
    var zoom: Boolean by Published(zoom)
    var zoomPresets: Boolean by Published(zoomPresets)
    var zoomSlider: Boolean by Published(zoomSlider)
    var microphone: Boolean by Published(microphone)
    private var audioBar: Boolean by Published(audioBar)
    var cameras: Boolean by Published(cameras)
    var obsStatus: Boolean by Published(obsStatus)
    var ingests: Boolean by Published(ingests)
    var gameController: Boolean by Published(gameController)
    var location: Boolean by Published(location)
    var remoteControl: Boolean by Published(remoteControl)
    var moblinCloud: Boolean by Published(moblinCloud)
    var bonding: Boolean by Published(bonding)
    var events: Boolean by Published(events)
    var djiDevices: Boolean by Published(djiDevices)
    var bondingRtts: Boolean by Published(bondingRtts)
    var moblink: Boolean by Published(moblink)
    var catPrinter: Boolean by Published(catPrinter)
    var workoutDevice: Boolean by Published(workoutDevice)
    var systemMonitor: Boolean by Published(systemMonitor)

    fun encode(): JsonObject = encodeContainer {
        encode("chat", chat)
        encode("viewers", viewers)
        encode("uptime", uptime)
        encode("stream", stream)
        encode("speed", speed)
        encode("audioLevel", audioLevel)
        encode("zoom", zoom)
        encode("zoomPresets", zoomPresets)
        encode("zoomSlider", zoomSlider)
        encode("microphone", microphone)
        encode("audioBar", audioBar)
        encode("cameras", cameras)
        encode("obsStatus", obsStatus)
        encode("rtmpSpeed", ingests)
        encode("gameController", gameController)
        encode("location", location)
        encode("remoteControl", remoteControl)
        encode("moblinCloud", moblinCloud)
        encode("bonding", bonding)
        encode("events", events)
        encode("djiDevices", djiDevices)
        encode("bondingRtts", bondingRtts)
        encode("moblink", moblink)
        encode("catPrinter", catPrinter)
        encode("heartRateDevice", workoutDevice)
        encode("cpu", systemMonitor)
    }

    companion object {
        fun decode(container: JsonObject): SettingsShow {
            val show = SettingsShow()
            show.chat = container.decode("chat", true)
            show.viewers = container.decode("viewers", true)
            show.uptime = container.decode("uptime", true)
            show.stream = container.decode("stream", false)
            show.speed = container.decode("speed", true)
            show.audioLevel = container.decode("audioLevel", true)
            show.zoom = container.decode("zoom", false)
            show.zoomPresets = container.decode("zoomPresets", true)
            show.zoomSlider = container.decode("zoomSlider", false)
            show.microphone = container.decode("microphone", false)
            show.audioBar = container.decode("audioBar", true)
            show.cameras = container.decode("cameras", false)
            show.obsStatus = container.decode("obsStatus", true)
            show.ingests = container.decode("rtmpSpeed", true)
            show.gameController = container.decode("gameController", true)
            show.location = container.decode("location", false)
            show.remoteControl = container.decode("remoteControl", true)
            show.moblinCloud = container.decode("moblinCloud", true)
            show.bonding = container.decode("bonding", true)
            show.events = container.decode("events", true)
            show.djiDevices = container.decode("djiDevices", true)
            show.bondingRtts = container.decode("bondingRtts", false)
            show.moblink = container.decode("moblink", true)
            show.catPrinter = container.decode("catPrinter", true)
            show.workoutDevice = container.decode("heartRateDevice", true)
            show.systemMonitor = container.decode("cpu", false)
            return show
        }
    }

    object Serializer : KSerializer<SettingsShow> by JsonObjectSerializer(
        "SettingsShow",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsZoomPreset.Serializer::class)
class SettingsZoomPreset(
    override var id: UUID = UUID.randomUUID(),
    name: String = "",
    x: Float = 1.0f,
) : Identifiable<UUID> {
    var name: String by Published(name)
    var x: Float by Published(x)

    override fun equals(other: Any?): Boolean {
        return other is SettingsZoomPreset && other.id == id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("x", x)
    }

    companion object {
        fun decode(container: JsonObject): SettingsZoomPreset {
            val preset = SettingsZoomPreset()
            preset.id = container.decode("id", UUID.randomUUID())
            preset.name = container.decode("name", "")
            preset.x = container.decode("x", 1.0f)
            return preset
        }
    }

    object Serializer : KSerializer<SettingsZoomPreset> by JsonObjectSerializer(
        "SettingsZoomPreset",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsZoomSwitchTo.Serializer::class)
class SettingsZoomSwitchTo(
    level: Float = 1.0f,
    x: Float = 1.0f,
    enabled: Boolean = false,
) {
    var level: Float by Published(level)
    var x: Float by Published(x)
    var enabled: Boolean by Published(enabled)

    fun encode(): JsonObject = encodeContainer {
        encode("level", level)
        encode("x", x)
        encode("enabled", enabled)
    }

    companion object {
        fun decode(container: JsonObject): SettingsZoomSwitchTo {
            val switchTo = SettingsZoomSwitchTo()
            switchTo.level = container.decode("level", 1.0f)
            switchTo.x = container.decode("x", 1.0f)
            switchTo.enabled = container.decode("enabled", false)
            return switchTo
        }
    }

    object Serializer : KSerializer<SettingsZoomSwitchTo> by JsonObjectSerializer(
        "SettingsZoomSwitchTo",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsZoom.Serializer::class)
class SettingsZoom(
    back: MutableList<SettingsZoomPreset> = mutableListOf(),
    front: MutableList<SettingsZoomPreset> = mutableListOf(),
    switchToBack: SettingsZoomSwitchTo = SettingsZoomSwitchTo(),
    switchToFront: SettingsZoomSwitchTo = SettingsZoomSwitchTo(),
    speed: Float = 5.0f,
    var backgroundColor: RgbColor = defaultSegmentedPickerSelectedColor,
) {
    var back: MutableList<SettingsZoomPreset> by PublishedList(back)
    var front: MutableList<SettingsZoomPreset> by PublishedList(front)
    var switchToBack: SettingsZoomSwitchTo by Published(switchToBack)
    var switchToFront: SettingsZoomSwitchTo by Published(switchToFront)
    var speed: Float by Published(speed)
    var backgroundColorColor: Color by Published(backgroundColor.color())

    fun encode(): JsonObject = encodeContainer {
        encode("back", back, ListSerializer(SettingsZoomPreset.serializer()))
        encode("front", front, ListSerializer(SettingsZoomPreset.serializer()))
        encode("switchToBack", switchToBack, SettingsZoomSwitchTo.serializer())
        encode("switchToFront", switchToFront, SettingsZoomSwitchTo.serializer())
        encode("speed", speed)
        encode("backgroundColor", backgroundColor)
    }

    companion object {
        fun decode(container: JsonObject): SettingsZoom {
            val zoom = SettingsZoom()
            zoom.back = container.decode("back", ListSerializer(SettingsZoomPreset.serializer()), emptyList())
                .toMutableList()
            zoom.front = container.decode("front", ListSerializer(SettingsZoomPreset.serializer()), emptyList())
                .toMutableList()
            zoom.switchToBack = container.decode(
                "switchToBack",
                SettingsZoomSwitchTo.serializer(),
                SettingsZoomSwitchTo(),
            )
            zoom.switchToFront = container.decode(
                "switchToFront",
                SettingsZoomSwitchTo.serializer(),
                SettingsZoomSwitchTo(),
            )
            zoom.speed = container.decode("speed", 5.0f)
            zoom.backgroundColor = container.decode(
                "backgroundColor",
                defaultSegmentedPickerSelectedColor,
            )
            zoom.backgroundColorColor = zoom.backgroundColor.color()
            return zoom
        }
    }

    object Serializer : KSerializer<SettingsZoom> by JsonObjectSerializer(
        "SettingsZoom",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsBitratePreset.Serializer::class)
class SettingsBitratePreset(
    var id: UUID = UUID.randomUUID(),
    bitrate: Int = 5_000_000,
) {
    var bitrate: Int by Published(bitrate)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("bitrate", bitrate)
    }

    companion object {
        fun decode(container: JsonObject): SettingsBitratePreset {
            val preset = SettingsBitratePreset()
            preset.id = container.decode("id", UUID.randomUUID())
            preset.bitrate = container.decode("bitrate", 5_000_000) { it >= 0 }
            return preset
        }
    }

    object Serializer : KSerializer<SettingsBitratePreset> by JsonObjectSerializer(
        "SettingsBitratePreset",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsVideoStabilizationMode(val rawValue: String) {
    @SerialName("Off")
    off("Off"),

    @SerialName("Standard")
    standard("Standard"),

    @SerialName("Cinematic")
    cinematic("Cinematic"),

    @SerialName("Cinematic extended enhanced")
    cinematicExtendedEnhanced("Cinematic extended enhanced");

    override fun toString(): String {
        return when (this) {
            off -> localized("Off")
            standard -> localized("Standard")
            cinematic -> localized("Cinematic")
            cinematicExtendedEnhanced -> localized("Cinematic extended enhanced")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsVideoStabilizationMode? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable
enum class SettingsMirrorFrontCamera(val rawValue: String) {
    @SerialName("Stream and screen")
    streamAndScreen("Stream and screen"),

    @SerialName("Screen only")
    screenOnly("Screen only"),

    @SerialName("Off")
    off("Off");

    override fun toString(): String {
        return when (this) {
            streamAndScreen -> localized("Stream and screen")
            screenOnly -> localized("Screen only")
            off -> localized("Off")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsMirrorFrontCamera? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

val videoStabilizationModes = SettingsVideoStabilizationMode.entries.toList()

@Serializable(with = SettingsTesla.Serializer::class)
class SettingsTesla(
    var vin: String = "",
    var privateKey: String = "",
    var enabled: Boolean = true,
    bluetoothPeripheralName: String? = null,
    bluetoothPeripheralId: UUID? = null,
) {
    var bluetoothPeripheralName: String? by Published(bluetoothPeripheralName)
    var bluetoothPeripheralId: UUID? by Published(bluetoothPeripheralId)

    fun encode(): JsonObject = encodeContainer {
        encode("vin", vin)
        encode("privateKey", privateKey)
        encode("enabled", enabled)
        encode("bluetoothPeripheralName", bluetoothPeripheralName)
        encode("bluetoothPeripheralId", bluetoothPeripheralId)
    }

    companion object {
        fun decode(container: JsonObject): SettingsTesla {
            val tesla = SettingsTesla()
            tesla.vin = container.decode("vin", "")
            tesla.privateKey = container.decode("privateKey", "")
            tesla.enabled = container.decode("enabled", true)
            tesla.bluetoothPeripheralName = container.decode<String?>("bluetoothPeripheralName", null)
            tesla.bluetoothPeripheralId = container.decode<UUID?>("bluetoothPeripheralId", null)
            return tesla
        }
    }

    object Serializer : KSerializer<SettingsTesla> by JsonObjectSerializer(
        "SettingsTesla",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsDnsLookupStrategy(val rawValue: String) {
    @SerialName("System")
    system("System"),

    @SerialName("IPv4")
    ipv4("IPv4"),

    @SerialName("IPv6")
    ipv6("IPv6"),

    @SerialName("IPv4 and IPv6")
    ipv4AndIpv6("IPv4 and IPv6");

    companion object {
        fun fromRawValue(value: String): SettingsDnsLookupStrategy? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable(with = SettingsMediaPlayerFile.Serializer::class)
class SettingsMediaPlayerFile(
    var id: UUID = UUID.randomUUID(),
    name: String = "My video",
) {
    var name: String by Published(name)

    fun clone(): SettingsMediaPlayerFile {
        val new = SettingsMediaPlayerFile()
        new.id = id
        new.name = name
        return new
    }

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
    }

    companion object {
        fun decode(container: JsonObject): SettingsMediaPlayerFile {
            val file = SettingsMediaPlayerFile()
            file.id = container.decode("id", UUID.randomUUID())
            file.name = container.decode("name", "My video")
            return file
        }
    }

    object Serializer : KSerializer<SettingsMediaPlayerFile> by JsonObjectSerializer(
        "SettingsMediaPlayerFile",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsMediaPlayer.Serializer::class)
class SettingsMediaPlayer(
    var id: UUID = UUID.randomUUID(),
    name: String = baseName,
    playerId: String = "",
    autoSelectMic: Boolean = true,
    playlist: MutableList<SettingsMediaPlayerFile> = mutableListOf(),
) : Named {
    override var name: String by Published(name)
    var playerId: String by Published(playerId)
    var autoSelectMic: Boolean by Published(autoSelectMic)
    var playlist: MutableList<SettingsMediaPlayerFile> by PublishedList(playlist)

    fun camera(): String {
        return mediaPlayerCamera(name)
    }

    fun clone(): SettingsMediaPlayer {
        val new = SettingsMediaPlayer()
        new.id = id
        new.name = name
        new.playerId = playerId
        new.autoSelectMic = autoSelectMic
        for (file in playlist) {
            new.playlist.add(file.clone())
        }
        return new
    }

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("playerId", playerId)
        encode("autoSelectMic", autoSelectMic)
        encode("playlist", playlist, ListSerializer(SettingsMediaPlayerFile.serializer()))
    }

    companion object {
        val baseName: String = localized("My player")

        fun decode(container: JsonObject): SettingsMediaPlayer {
            val player = SettingsMediaPlayer()
            player.id = container.decode("id", UUID.randomUUID())
            player.name = container.decode("name", baseName)
            player.playerId = container.decode("playerId", "")
            player.autoSelectMic = container.decode("autoSelectMic", true)
            player.playlist = container.decode(
                "playlist",
                ListSerializer(SettingsMediaPlayerFile.serializer()),
                emptyList(),
            ).toMutableList()
            return player
        }
    }

    object Serializer : KSerializer<SettingsMediaPlayer> by JsonObjectSerializer(
        "SettingsMediaPlayer",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsMediaPlayers.Serializer::class)
class SettingsMediaPlayers(
    players: List<SettingsMediaPlayer> = emptyList(),
) {
    var players: List<SettingsMediaPlayer> by Published(players)

    fun encode(): JsonObject = encodeContainer {
        encode("players", players, ListSerializer(SettingsMediaPlayer.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsMediaPlayers {
            val mediaPlayers = SettingsMediaPlayers()
            mediaPlayers.players = container.decode(
                "players",
                ListSerializer(SettingsMediaPlayer.serializer()),
                emptyList(),
            )
            return mediaPlayers
        }
    }

    object Serializer : KSerializer<SettingsMediaPlayers> by JsonObjectSerializer(
        "SettingsMediaPlayers",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsReplaySpeed(val rawValue: String) {
    @SerialName("0.5x")
    oneHalf("0.5x"),

    @SerialName("1x")
    one("1x");

    fun toNumber(): Double {
        return when (this) {
            oneHalf -> 0.5
            one -> 1.0
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsReplaySpeed? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable(with = SettingsReplay.Serializer::class)
class SettingsReplay(
    start: Double = 20.0,
    stop: Double = SettingsReplay.stop,
    speed: SettingsReplaySpeed = SettingsReplaySpeed.one,
) {
    var start: Double by Published(start)
    var stop: Double by Published(stop)
    var speed: SettingsReplaySpeed by Published(speed)

    fun encode(): JsonObject = encodeContainer {
        encode("start", start)
        encode("stop", stop)
        encode("speed", speed)
    }

    companion object {
        const val stop: Double = 30.0

        fun decode(container: JsonObject): SettingsReplay {
            val replay = SettingsReplay()
            replay.start = container.decode("start", 20.0)
            replay.stop = container.decode("stop", SettingsReplay.stop)
            replay.speed = container.decode("speed", SettingsReplaySpeed.one)
            return replay
        }
    }

    object Serializer : KSerializer<SettingsReplay> by JsonObjectSerializer(
        "SettingsReplay",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsCyclingPowerDevice.Serializer::class)
class SettingsCyclingPowerDevice(
    var id: UUID = UUID.randomUUID(),
    name: String = "",
    enabled: Boolean = false,
    bluetoothPeripheralName: String? = null,
    bluetoothPeripheralId: UUID? = null,
) : Named {
    override var name: String by Published(name)
    var enabled: Boolean by Published(enabled)
    var bluetoothPeripheralName: String? by Published(bluetoothPeripheralName)
    var bluetoothPeripheralId: UUID? by Published(bluetoothPeripheralId)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("enabled", enabled)
        encode("bluetoothPeripheralName", bluetoothPeripheralName)
        encode("bluetoothPeripheralId", bluetoothPeripheralId)
    }

    companion object {
        val baseName: String = localized("My device")

        fun decode(container: JsonObject): SettingsCyclingPowerDevice {
            val device = SettingsCyclingPowerDevice()
            device.id = container.decode("id", UUID.randomUUID())
            device.name = container.decode("name", baseName)
            device.enabled = container.decode("enabled", false)
            device.bluetoothPeripheralName = container.decodeIfPresent<String>("bluetoothPeripheralName")
            device.bluetoothPeripheralId = container.decodeIfPresent<UUID>("bluetoothPeripheralId")
            return device
        }
    }

    object Serializer : KSerializer<SettingsCyclingPowerDevice> by JsonObjectSerializer(
        "SettingsCyclingPowerDevice",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsCyclingPowerDevices.Serializer::class)
class SettingsCyclingPowerDevices(
    devices: MutableList<SettingsCyclingPowerDevice> = mutableListOf(),
) {
    var devices: MutableList<SettingsCyclingPowerDevice> by PublishedList(devices)

    fun encode(): JsonObject = encodeContainer {
        encode("devices", devices, ListSerializer(SettingsCyclingPowerDevice.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsCyclingPowerDevices {
            val devices = SettingsCyclingPowerDevices()
            devices.devices = container.decode(
                "devices",
                ListSerializer(SettingsCyclingPowerDevice.serializer()),
                emptyList(),
            ).toMutableList()
            return devices
        }
    }

    object Serializer : KSerializer<SettingsCyclingPowerDevices> by JsonObjectSerializer(
        "SettingsCyclingPowerDevices",
        { it.encode() },
        { decode(it) },
    )
}

internal val defaultWheelCircumference = 2105

@Serializable(with = SettingsWorkoutDevice.Serializer::class)
class SettingsWorkoutDevice(
    var id: UUID = UUID.randomUUID(),
    name: String = baseName,
    enabled: Boolean = false,
    bluetoothPeripheralName: String? = null,
    bluetoothPeripheralId: UUID? = null,
    wheelCircumference: Int = defaultWheelCircumference,
) : Named {
    override var name: String by Published(name)
    var enabled: Boolean by Published(enabled)
    var bluetoothPeripheralName: String? by Published(bluetoothPeripheralName)
    var bluetoothPeripheralId: UUID? by Published(bluetoothPeripheralId)
    var wheelCircumference: Int by Published(wheelCircumference)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("enabled", enabled)
        encode("bluetoothPeripheralName", bluetoothPeripheralName)
        encode("bluetoothPeripheralId", bluetoothPeripheralId)
        encode("wheelCircumference", wheelCircumference)
    }

    companion object {
        val baseName: String = localized("My device")

        fun decode(container: JsonObject): SettingsWorkoutDevice {
            val device = SettingsWorkoutDevice()
            device.id = container.decode("id", UUID.randomUUID())
            device.name = container.decode("name", baseName)
            device.enabled = container.decode("enabled", false)
            device.bluetoothPeripheralName = container.decodeIfPresent<String>("bluetoothPeripheralName")
            device.bluetoothPeripheralId = container.decodeIfPresent<UUID>("bluetoothPeripheralId")
            device.wheelCircumference = container.decode("wheelCircumference", defaultWheelCircumference)
            return device
        }
    }

    object Serializer : KSerializer<SettingsWorkoutDevice> by JsonObjectSerializer(
        "SettingsWorkoutDevice",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsWorkoutDevices.Serializer::class)
class SettingsWorkoutDevices(
    devices: MutableList<SettingsWorkoutDevice> = mutableListOf(),
) {
    var devices: MutableList<SettingsWorkoutDevice> by PublishedList(devices)

    fun encode(): JsonObject = encodeContainer {
        encode("devices", devices, ListSerializer(SettingsWorkoutDevice.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsWorkoutDevices {
            val devices = SettingsWorkoutDevices()
            devices.devices = container.decode(
                "devices",
                ListSerializer(SettingsWorkoutDevice.serializer()),
                emptyList(),
            ).toMutableList()
            return devices
        }
    }

    object Serializer : KSerializer<SettingsWorkoutDevices> by JsonObjectSerializer(
        "SettingsWorkoutDevices",
        { it.encode() },
        { decode(it) },
    )
}

private val defaultRgbLightColor = RgbColor(red = 0, green = 255, blue = 0)

@Serializable(with = SettingsBlackSharkCoolerDevice.Serializer::class)
class SettingsBlackSharkCoolerDevice(
    var id: UUID = UUID.randomUUID(),
    name: String = baseName,
    enabled: Boolean = false,
    bluetoothPeripheralName: String? = null,
    bluetoothPeripheralId: UUID? = null,
    rgbLightEnabled: Boolean = false,
    var rgbLightColor: RgbColor = defaultRgbLightColor,
    rgbLightBrightness: Double = 100.0,
) : Named {
    override var name: String by Published(name)
    var enabled: Boolean by Published(enabled)
    var bluetoothPeripheralName: String? by Published(bluetoothPeripheralName)
    var bluetoothPeripheralId: UUID? by Published(bluetoothPeripheralId)
    var rgbLightEnabled: Boolean by Published(rgbLightEnabled)
    var rgbLightColorColor: Color by Published(rgbLightColor.color())
    var rgbLightBrightness: Double by Published(rgbLightBrightness)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
        encode("enabled", enabled)
        encode("bluetoothPeripheralName", bluetoothPeripheralName)
        encode("bluetoothPeripheralId", bluetoothPeripheralId)
        encode("rgbLightEnabled", rgbLightEnabled)
        encode("rgbLightColor", rgbLightColor)
        encode("rgbLightBrightness", rgbLightBrightness)
    }

    companion object {
        val baseName: String = localized("My cooler")

        fun decode(container: JsonObject): SettingsBlackSharkCoolerDevice {
            val device = SettingsBlackSharkCoolerDevice()
            device.id = container.decode("id", UUID.randomUUID())
            device.name = container.decode("name", baseName)
            device.enabled = container.decode("enabled", false)
            device.bluetoothPeripheralName = container.decodeIfPresent<String>("bluetoothPeripheralName")
            device.bluetoothPeripheralId = container.decodeIfPresent<UUID>("bluetoothPeripheralId")
            device.rgbLightEnabled = container.decode("rgbLightEnabled", false)
            device.rgbLightColor = container.decode("rgbLightColor", defaultRgbLightColor)
            device.rgbLightColorColor = device.rgbLightColor.color()
            device.rgbLightBrightness = container.decode("rgbLightBrightness", 100.0)
            return device
        }
    }

    object Serializer : KSerializer<SettingsBlackSharkCoolerDevice> by JsonObjectSerializer(
        "SettingsBlackSharkCoolerDevice",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsBlackSharkCoolerDevices.Serializer::class)
class SettingsBlackSharkCoolerDevices(
    devices: List<SettingsBlackSharkCoolerDevice> = emptyList(),
) {
    var devices: List<SettingsBlackSharkCoolerDevice> by Published(devices)

    fun encode(): JsonObject = encodeContainer {
        encode("devices", devices, ListSerializer(SettingsBlackSharkCoolerDevice.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsBlackSharkCoolerDevices {
            val devices = SettingsBlackSharkCoolerDevices()
            devices.devices = container.decode(
                "devices",
                ListSerializer(SettingsBlackSharkCoolerDevice.serializer()),
                emptyList(),
            )
            return devices
        }
    }

    object Serializer : KSerializer<SettingsBlackSharkCoolerDevices> by JsonObjectSerializer(
        "SettingsBlackSharkCoolerDevices",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsNetworkInterfaceName.Serializer::class)
class SettingsNetworkInterfaceName(
    override var id: UUID = UUID.randomUUID(),
    var interfaceName: String = "",
    var name: String = "",
) : Identifiable<UUID> {
    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("interfaceName", interfaceName)
        encode("name", name)
    }

    companion object {
        fun decode(container: JsonObject): SettingsNetworkInterfaceName {
            val networkInterfaceName = SettingsNetworkInterfaceName()
            networkInterfaceName.id = codableJson.decodeFromJsonElement(UUIDSerializer, container.getValue("id"))
            networkInterfaceName.interfaceName = codableJson.decodeFromJsonElement(
                String.serializer(),
                container.getValue("interfaceName"),
            )
            networkInterfaceName.name = codableJson.decodeFromJsonElement(String.serializer(), container.getValue("name"))
            return networkInterfaceName
        }
    }

    object Serializer : KSerializer<SettingsNetworkInterfaceName> by JsonObjectSerializer(
        "SettingsNetworkInterfaceName",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsExternalDisplayContent(val rawValue: String) {
    @SerialName("Stream")
    stream("Stream"),

    @SerialName("Clean stream")
    cleanStream("Clean stream"),

    @SerialName("Chat")
    chat("Chat"),

    @SerialName("Mirror")
    mirror("Mirror");

    override fun toString(): String {
        return when (this) {
            stream -> localized("Stream")
            cleanStream -> localized("Clean stream")
            chat -> localized("Chat")
            mirror -> localized("Mirror")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsExternalDisplayContent? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable
enum class SettingsZoomAndSceneButtonsLayout(val rawValue: String) {
    @SerialName("Stacked")
    stacked("Stacked"),

    @SerialName("One row")
    oneRow("One row"),

    @SerialName("Vertical zoom")
    verticalZoom("Vertical zoom"),

    @SerialName("Vertical scenes")
    verticalScenes("Vertical scenes"),

    @SerialName("Vertical")
    vertical("Vertical");

    override fun toString(): String {
        return when (this) {
            stacked -> localized("Stacked")
            oneRow -> localized("One row")
            verticalZoom -> localized("Vertical zoom")
            verticalScenes -> localized("Vertical scenes")
            vertical -> localized("Vertical")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsZoomAndSceneButtonsLayout? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable
enum class SettingsAppMode(val rawValue: String) {
    streaming("streaming"),
    chatPhone("chatPhone");

    override fun toString(): String {
        return when (this) {
            streaming -> localized("Streaming")
            chatPhone -> localized("Chat phone")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsAppMode? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable(with = WebBrowserBookmarkSettings.Serializer::class)
class WebBrowserBookmarkSettings(
    url: String = "https://google.com",
) {
    var id: UUID = UUID.randomUUID()
    var url: String by Published(url)

    fun encode(): JsonObject = encodeContainer {
        encode("url", url)
    }

    companion object {
        fun decode(container: JsonObject): WebBrowserBookmarkSettings {
            val bookmark = WebBrowserBookmarkSettings()
            bookmark.url = container.decode("url", "https://google.com")
            return bookmark
        }
    }

    object Serializer : KSerializer<WebBrowserBookmarkSettings> by JsonObjectSerializer(
        "WebBrowserBookmarkSettings",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = WebBrowserSettings.Serializer::class)
class WebBrowserSettings(
    home: String = "https://google.com",
    bookmarks: List<WebBrowserBookmarkSettings> = emptyList(),
) {
    var home: String by Published(home)
    var bookmarks: List<WebBrowserBookmarkSettings> by Published(bookmarks)

    fun encode(): JsonObject = encodeContainer {
        encode("home", home)
        encode("bookmarks", bookmarks, ListSerializer(WebBrowserBookmarkSettings.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): WebBrowserSettings {
            val webBrowser = WebBrowserSettings()
            webBrowser.home = container.decode("home", "https://google.com")
            webBrowser.bookmarks = container.decode(
                "bookmarks",
                ListSerializer(WebBrowserBookmarkSettings.serializer()),
                emptyList(),
            )
            return webBrowser
        }
    }

    object Serializer : KSerializer<WebBrowserSettings> by JsonObjectSerializer(
        "WebBrowserSettings",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsAlertsMediaGalleryItem.Serializer::class)
class SettingsAlertsMediaGalleryItem(
    var id: UUID = UUID.randomUUID(),
    name: String = "",
) {
    var name: String by Published(name)

    fun encode(): JsonObject = encodeContainer {
        encode("id", id)
        encode("name", name)
    }

    companion object {
        fun decode(container: JsonObject): SettingsAlertsMediaGalleryItem {
            val item = SettingsAlertsMediaGalleryItem()
            item.id = container.decode("id", UUID.randomUUID())
            item.name = container.decode("name", "")
            return item
        }
    }

    object Serializer : KSerializer<SettingsAlertsMediaGalleryItem> by JsonObjectSerializer(
        "SettingsAlertsMediaGalleryItem",
        { it.encode() },
        { decode(it) },
    )
}

private val allBundledAlertsMediaGalleryImages = listOf(
    SettingsAlertsMediaGalleryItem(name = "Moblin pixels"),
    SettingsAlertsMediaGalleryItem(name = "Moblin party"),
    SettingsAlertsMediaGalleryItem(name = "Moblin trillionaire"),
    SettingsAlertsMediaGalleryItem(name = "White star"),
    SettingsAlertsMediaGalleryItem(name = "Angry"),
    SettingsAlertsMediaGalleryItem(name = "Sunglasses"),
    SettingsAlertsMediaGalleryItem(name = "Salty"),
    SettingsAlertsMediaGalleryItem(name = "-100"),
)

private val allBundledAlertsMediaGallerySounds = listOf(
    SettingsAlertsMediaGalleryItem(name = "Notification 2"),
    SettingsAlertsMediaGalleryItem(name = "Boing"),
    SettingsAlertsMediaGalleryItem(name = "Cash register"),
    SettingsAlertsMediaGalleryItem(name = "Dingaling"),
    SettingsAlertsMediaGalleryItem(name = "Level up"),
    SettingsAlertsMediaGalleryItem(name = "Notification"),
    SettingsAlertsMediaGalleryItem(name = "SFX magic"),
    SettingsAlertsMediaGalleryItem(name = "Whoosh"),
    SettingsAlertsMediaGalleryItem(name = "Coin dropping"),
    SettingsAlertsMediaGalleryItem(name = "Fart"),
    SettingsAlertsMediaGalleryItem(name = "Fart 2"),
    SettingsAlertsMediaGalleryItem(name = "Bad chili fart"),
    SettingsAlertsMediaGalleryItem(name = "Perfect fart"),
)

@Serializable(with = SettingsAlertsMediaGallery.Serializer::class)
class SettingsAlertsMediaGallery(
    var bundledImages: List<SettingsAlertsMediaGalleryItem> = allBundledAlertsMediaGalleryImages,
    customImages: List<SettingsAlertsMediaGalleryItem> = emptyList(),
    var bundledSounds: List<SettingsAlertsMediaGalleryItem> = allBundledAlertsMediaGallerySounds,
    customSounds: List<SettingsAlertsMediaGalleryItem> = emptyList(),
) {
    var customImages: List<SettingsAlertsMediaGalleryItem> by Published(customImages)
    var customSounds: List<SettingsAlertsMediaGalleryItem> by Published(customSounds)

    fun allImages(): List<SettingsAlertsMediaGalleryItem> {
        return bundledImages + customImages
    }

    fun allSounds() : List<SettingsAlertsMediaGalleryItem> {
        return bundledSounds + customSounds
    }

    fun encode(): JsonObject = encodeContainer {
        encode("bundledImages", bundledImages, ListSerializer(SettingsAlertsMediaGalleryItem.serializer()))
        encode("customImages", customImages, ListSerializer(SettingsAlertsMediaGalleryItem.serializer()))
        encode("bundledSounds", bundledSounds, ListSerializer(SettingsAlertsMediaGalleryItem.serializer()))
        encode("customSounds", customSounds, ListSerializer(SettingsAlertsMediaGalleryItem.serializer()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsAlertsMediaGallery {
            val gallery = SettingsAlertsMediaGallery()
            gallery.bundledImages = container.decode(
                "bundledImages",
                ListSerializer(SettingsAlertsMediaGalleryItem.serializer()),
                allBundledAlertsMediaGalleryImages,
            )
            gallery.customImages = container.decode(
                "customImages",
                ListSerializer(SettingsAlertsMediaGalleryItem.serializer()),
                emptyList(),
            )
            gallery.bundledSounds = container.decode(
                "bundledSounds",
                ListSerializer(SettingsAlertsMediaGalleryItem.serializer()),
                allBundledAlertsMediaGallerySounds,
            )
            gallery.customSounds = container.decode(
                "customSounds",
                ListSerializer(SettingsAlertsMediaGalleryItem.serializer()),
                emptyList(),
            )
            return gallery
        }
    }

    object Serializer : KSerializer<SettingsAlertsMediaGallery> by JsonObjectSerializer(
        "SettingsAlertsMediaGallery",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsDisconnectProtection.Serializer::class)
class SettingsDisconnectProtection(
    liveSceneId: UUID? = null,
    fallbackSceneId: UUID? = null,
) {
    var liveSceneId: UUID? by Published(liveSceneId)
    var fallbackSceneId: UUID? by Published(fallbackSceneId)

    fun encode(): JsonObject = encodeContainer {
        encode("liveSceneId", liveSceneId)
        encode("fallbackSceneId", fallbackSceneId)
    }

    companion object {
        fun decode(container: JsonObject): SettingsDisconnectProtection {
            val protection = SettingsDisconnectProtection()
            protection.liveSceneId = if (container["liveSceneId"] is JsonNull) {
                null
            } else {
                container.decode<UUID?>("liveSceneId", UUID.randomUUID())
            }
            protection.fallbackSceneId = if (container["fallbackSceneId"] is JsonNull) {
                null
            } else {
                container.decode<UUID?>("fallbackSceneId", UUID.randomUUID())
            }
            return protection
        }
    }

    object Serializer : KSerializer<SettingsDisconnectProtection> by JsonObjectSerializer(
        "SettingsDisconnectProtection",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsWiFiAwareRole.Serializer::class)
enum class SettingsWiFiAwareRole {
    sender,
    receiver;

    override fun toString(): String {
        return when (this) {
            sender -> "Sender"
            receiver -> "Receiver"
        }
    }

    fun encode(): JsonObject = encodeContainer {
        encode(name, JsonObject(emptyMap()))
    }

    companion object {
        fun decode(container: JsonObject): SettingsWiFiAwareRole {
            val roles = container.keys.mapNotNull { key -> entries.firstOrNull { it.name == key } }
            if (roles.size != 1) {
                throw SerializationException("Invalid number of keys found, expected one")
            }
            val role = roles[0]
            if (container[role.name] !is JsonObject) {
                throw SerializationException("Expected an object for case '${role.name}'")
            }
            return role
        }
    }

    object Serializer : KSerializer<SettingsWiFiAwareRole> by JsonObjectSerializer(
        "SettingsWiFiAwareRole",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsWiFiAware.Serializer::class)
class SettingsWiFiAware(
    enabled: Boolean = false,
    role: SettingsWiFiAwareRole = SettingsWiFiAwareRole.sender,
) {
    var enabled: Boolean by Published(enabled)
    var role: SettingsWiFiAwareRole by Published(role)

    fun encode(): JsonObject = encodeContainer {
        encode("enabled", enabled)
        encode("role", role)
    }

    companion object {
        fun decode(container: JsonObject): SettingsWiFiAware {
            val wiFiAware = SettingsWiFiAware()
            wiFiAware.enabled = container.decode("enabled", false)
            wiFiAware.role = container.decode("role", SettingsWiFiAwareRole.sender)
            return wiFiAware
        }
    }

    object Serializer : KSerializer<SettingsWiFiAware> by JsonObjectSerializer(
        "SettingsWiFiAware",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
enum class SettingsFacePrivacyMode(val rawValue: String) {
    blur("blur"),
    pixellate("pixellate"),
    backgroundImage("backgroundImage"),
    icon("icon");

    override fun toString(): String {
        return when (this) {
            blur -> localized("Blur")
            pixellate -> localized("Pixellate")
            backgroundImage -> localized("Background image")
            icon -> localized("Icon")
        }
    }

    companion object {
        fun fromRawValue(value: String): SettingsFacePrivacyMode? {
            return entries.firstOrNull { it.rawValue == value }
        }
    }
}

@Serializable(with = SettingsFace.Serializer::class)
class SettingsFace(
    blurFaces: Boolean = false,
    blurText: Boolean = false,
    blurBackground: Boolean = false,
    showMoblin: Boolean = false,
    privacyMode: SettingsFacePrivacyMode = SettingsFacePrivacyMode.blur,
    blurStrength: Float = 0.8f,
    pixellateStrength: Float = 0.3f,
) {
    var blurFaces: Boolean by Published(blurFaces)
    var blurText: Boolean by Published(blurText)
    var blurBackground: Boolean by Published(blurBackground)
    var showMoblin: Boolean by Published(showMoblin)
    var privacyMode: SettingsFacePrivacyMode by Published(privacyMode)
    var blurStrength: Float by Published(blurStrength)
    var pixellateStrength: Float by Published(pixellateStrength)

    fun toEffectSettings(backgroundImage: com.moblin.android.platform.coreimage.CIImage?, iconImage: android.graphics.Bitmap?): FaceEffectSettings {
        val faceEffectPrivacyMode: FaceEffectPrivacyMode = when (privacyMode) {
            SettingsFacePrivacyMode.blur -> FaceEffectPrivacyMode.Blur(blurStrength)
            SettingsFacePrivacyMode.pixellate -> FaceEffectPrivacyMode.Pixellate(pixellateStrength)
            SettingsFacePrivacyMode.backgroundImage ->
                FaceEffectPrivacyMode.BackgroundImage(backgroundImage)
            SettingsFacePrivacyMode.icon -> FaceEffectPrivacyMode.Icon(iconImage)
        }
        return FaceEffectSettings(
            blurFaces = blurFaces,
            blurText = blurText,
            blurBackground = blurBackground,
            showMouth = showMoblin,
            privacyMode = faceEffectPrivacyMode,
        )
    }

    fun encode(): JsonObject = encodeContainer {
        encode("privacyMode", privacyMode)
        encode("blurStrength", blurStrength)
        encode("pixellateStrength", pixellateStrength)
    }

    companion object {
        fun decode(container: JsonObject): SettingsFace {
            val face = SettingsFace()
            face.blurFaces = false
            face.blurText = false
            face.blurBackground = false
            face.showMoblin = false
            face.privacyMode = container.decode("privacyMode", SettingsFacePrivacyMode.blur)
            face.blurStrength = container.decode("blurStrength", 0.8f)
            face.pixellateStrength = container.decode("pixellateStrength", 0.3f)
            return face
        }
    }

    object Serializer : KSerializer<SettingsFace> by JsonObjectSerializer(
        "SettingsFace",
        { it.encode() },
        { decode(it) },
    )
}

enum class SettingsBeautySettings {
    smoothness,
    shape;

    override fun toString(): String {
        return when (this) {
            smoothness -> localized("Smoothness")
            shape -> localized("Shape")
        }
    }
}

@Serializable(with = SettingsBeauty.Serializer::class)
class SettingsBeauty(
    enabled: Boolean = false,
    smoothnessRadius: Float = 10.0f,
    smoothnessStrength: Float = 0.65f,
    shapePosition: Float = 0.5f,
    shapeRadius: Float = 0.5f,
    shapeStrength: Float = 0.5f,
) {
    var enabled: Boolean by Published(enabled)
    var smoothnessRadius: Float by Published(smoothnessRadius)
    var smoothnessStrength: Float by Published(smoothnessStrength)
    var shapePosition: Float by Published(shapePosition)
    var shapeRadius: Float by Published(shapeRadius)
    var shapeStrength: Float by Published(shapeStrength)
    var settings: SettingsBeautySettings by Published(SettingsBeautySettings.smoothness)

    fun encode(): JsonObject = encodeContainer {
        encode("enabled", enabled)
        encode("smoothRadius", smoothnessRadius)
        encode("smoothStrength", smoothnessStrength)
        encode("shapePosition", shapePosition)
        encode("shapeRadius", shapeRadius)
        encode("shapeStrength", shapeStrength)
    }

    companion object {
        fun decode(container: JsonObject): SettingsBeauty {
            val beauty = SettingsBeauty()
            beauty.enabled = container.decode("enabled", false)
            beauty.smoothnessRadius = container.decode("smoothRadius", 10.0f)
            beauty.smoothnessStrength = container.decode("smoothStrength", 0.65f)
            beauty.shapePosition = container.decode("shapePosition", 0.5f)
            beauty.shapeRadius = container.decode("shapeRadius", 0.5f)
            beauty.shapeStrength = container.decode("shapeStrength", 0.5f)
            return beauty
        }
    }

    object Serializer : KSerializer<SettingsBeauty> by JsonObjectSerializer(
        "SettingsBeauty",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsWiFi.Serializer::class)
class SettingsWiFi(
    var ssid: String = "",
    var password: String = "",
) {
    val id: String
        get() = ssid

    fun encode(): JsonObject = encodeContainer {
        encode("ssid", ssid)
        encode("password", password)
    }

    companion object {
        fun decode(container: JsonObject): SettingsWiFi {
            val wiFi = SettingsWiFi()
            wiFi.ssid = container.decode("ssid", "")
            wiFi.password = container.decode("password", "")
            return wiFi
        }
    }

    object Serializer : KSerializer<SettingsWiFi> by JsonObjectSerializer(
        "SettingsWiFi",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable(with = SettingsMoblinCloud.Serializer::class)
class SettingsMoblinCloud(
    enabled: Boolean = false,
    key: String = "",
    wheelOfLuckWidgetId: UUID? = null,
    alertsWidgetId: UUID? = null,
    mediaWidgetId: UUID? = null,
    url: String = moblinCloudApiUrl,
    addPlaceWhenGoingLive: Boolean = false,
) {
    var enabled: Boolean by Published(enabled)
    var key: String by Published(key)
    var wheelOfLuckWidgetId: UUID? by Published(wheelOfLuckWidgetId)
    var alertsWidgetId: UUID? by Published(alertsWidgetId)
    var mediaWidgetId: UUID? by Published(mediaWidgetId)
    var url: String by Published(url)
    var addPlaceWhenGoingLive: Boolean by Published(addPlaceWhenGoingLive)

    fun encode(): JsonObject = encodeContainer {
        encode("enabled", enabled)
        encode("key", key)
        encode("wheelOfLuckWidgetId", wheelOfLuckWidgetId)
        encode("alertsWidgetId", alertsWidgetId)
        encode("mediaWidgetId", mediaWidgetId)
        encode("url", url)
        encode("addPlaceWhenGoingLive", addPlaceWhenGoingLive)
    }

    companion object {
        fun decode(container: JsonObject): SettingsMoblinCloud {
            val moblinCloud = SettingsMoblinCloud()
            moblinCloud.enabled = container.decode("enabled", false)
            moblinCloud.key = container.decode("key", "")
            moblinCloud.wheelOfLuckWidgetId = container.decode<UUID?>("wheelOfLuckWidgetId", null)
            moblinCloud.alertsWidgetId = container.decode<UUID?>("alertsWidgetId", null)
            moblinCloud.mediaWidgetId = container.decode<UUID?>("mediaWidgetId", null)
            moblinCloud.url = container.decode("url", moblinCloudApiUrl)
            moblinCloud.addPlaceWhenGoingLive = container.decode("addPlaceWhenGoingLive", false)
            return moblinCloud
        }
    }

    object Serializer : KSerializer<SettingsMoblinCloud> by JsonObjectSerializer(
        "SettingsMoblinCloud",
        { it.encode() },
        { decode(it) },
    )
}

@Serializable
private data class RemovedWidget(
    @Serializable(with = UUIDSerializer::class) val id: UUID,
    val type: String,
)

private fun normalizeWatchSettingsChat(container: JsonObject): JsonObject = encodeContainer {
    encode("fontSize", container.decode("fontSize", 17.0f))
    encode("timestampEnabled", container.decode("timestampEnabled", true))
    encode("notificationOnMessage", container.decode("notificationOnMessage", false))
    encode("notificationRate", container.decode("notificationRate", 30))
    encode("badges", container.decode("badges", true))
}

private fun normalizeWatchSettingsShow(container: JsonObject): JsonObject = encodeContainer {
    encode("thermalState", container.decode("thermalState", true))
    encode("audioLevel", container.decode("audioLevel", true))
    encode("speed", container.decode("speed", true))
}

private fun normalizeWatchSettings(container: JsonObject): JsonObject = encodeContainer {
    encode("chat", normalizeWatchSettingsChat(container.decode("chat", JsonObject(emptyMap()))))
    encode("show", normalizeWatchSettingsShow(container.decode("show", JsonObject(emptyMap()))))
    encode("viaRemoteControl", container.decode("viaRemoteControl", false))
}

@Serializable(with = Database.Serializer::class)
class Database(
    streams: MutableList<SettingsStream> = mutableListOf(),
    scenes: MutableList<SettingsScene> = mutableListOf(),
    widgets: MutableList<SettingsWidget> = mutableListOf(),
    bitratePresets: MutableList<SettingsBitratePreset> = mutableListOf(),
    var iconImage: String = plainIcon.image(),
    var chat: SettingsChat = SettingsChat(),
    var display: SettingsDisplay = SettingsDisplay(),
    var displayMigrated: Boolean = true,
    var camera: SettingsCamera = SettingsCamera(),
    var cameraMigrated: Boolean = true,
    var mic: SettingsMic = getDefaultMic(),
    var mics: SettingsMics = SettingsMics(),
    var debug: SettingsDebug = SettingsDebug(),
    var rtmpServer: SettingsRtmpServer = SettingsRtmpServer(),
    gameControllers: MutableList<SettingsGameController> =
        mutableListOf(SettingsGameController()),
    var remoteControl: SettingsRemoteControl = SettingsRemoteControl(),
    var moblinCloud: SettingsMoblinCloud = SettingsMoblinCloud(),
    var location: SettingsLocation = SettingsLocation(),
    var watch: JsonObject = JsonObject(emptyMap()),
    var audio: SettingsAudio = SettingsAudio(),
    var macros: SettingsMacros = SettingsMacros(),
    var webBrowser: WebBrowserSettings = WebBrowserSettings(),
    var deepLinkCreator: DeepLinkCreator = DeepLinkCreator(),
    var srtlaServer: SettingsSrtlaServer = SettingsSrtlaServer(),
    var mediaPlayers: SettingsMediaPlayers = SettingsMediaPlayers(),
    var screenCaptures: SettingsScreenCaptures = SettingsScreenCaptures(),
    var djiDevices: SettingsDjiDevices = SettingsDjiDevices(),
    var alertsMediaGallery: SettingsAlertsMediaGallery = SettingsAlertsMediaGallery(),
    var catPrinters: SettingsCatPrinters = SettingsCatPrinters(),
    verboseStatuses: Boolean = false,
    scoreboardPlayers: MutableList<SettingsWidgetScoreboardPlayer> = mutableListOf(),
    var keyboard: SettingsKeyboard = SettingsKeyboard(),
    var tesla: SettingsTesla = SettingsTesla(),
    internal var srtlaRelay: SettingsMoblink = SettingsMoblink(),
    pixellateStrength: Float = 0.3f,
    var moblink: SettingsMoblink = SettingsMoblink(),
    sceneSwitchTransition: SettingsSceneSwitchTransition =
        SettingsSceneSwitchTransition.blur,
    forceSceneSwitchTransition: Boolean = false,
    sceneEditorSwitchToScene: Boolean = true,
    photoShootFlash: Boolean = false,
    photoShootInterval: Int = 1,
    private var cyclingPowerDevices: SettingsCyclingPowerDevices = SettingsCyclingPowerDevices(),
    internal var cyclingPowerDevicesMigrated: Boolean = false,
    var workoutDevices: SettingsWorkoutDevices = SettingsWorkoutDevices(),
    var blackSharkCoolerDevices: SettingsBlackSharkCoolerDevices =
        SettingsBlackSharkCoolerDevices(),
    var remoteSceneId: UUID? = null,
    savedWifiNetworks: List<SettingsWiFi> = emptyList(),
    var goPro: SettingsGoPro = SettingsGoPro(),
    var replay: SettingsReplay = SettingsReplay(),
    var autoSceneSwitchers: SettingsAutoSceneSwitchers = SettingsAutoSceneSwitchers(),
    whirlpoolAngle: Float = (PI / 2).toFloat(),
    pinchScale: Float = 0.5f,
    var selfieStick: SettingsSelfieStick = SettingsSelfieStick(),
    var ristServer: SettingsRistServer = SettingsRistServer(),
    var disconnectProtection: SettingsDisconnectProtection = SettingsDisconnectProtection(),
    var rtspClient: SettingsRtspClient = SettingsRtspClient(),
    var srtClient: SettingsSrtClient = SettingsSrtClient(),
    var whipServer: SettingsWhipServer = SettingsWhipServer(),
    var whepClient: SettingsWhepClient = SettingsWhepClient(),
    var mobcamClient: SettingsMobcamClient = SettingsMobcamClient(),
    var navigation: SettingsNavigation = SettingsNavigation(),
    var wiFiAware: SettingsWiFiAware = SettingsWiFiAware(),
    var face: SettingsFace = SettingsFace(),
    var beauty: SettingsBeauty = SettingsBeauty(),
    var talkback: SettingsTalkback = SettingsTalkback(),
    var gimbal: SettingsGimbal = SettingsGimbal(),
    var streamDecks: SettingsStreamDecks = SettingsStreamDecks(),
    graphicsImplementation: SettingsGraphicsImplementation =
        SettingsGraphicsImplementation.coreImage,
    graphicsHighQualityDownsampling: Boolean = false,
    ingestsSoftwareVideoDecoding: Boolean = false,
    torchLevel: Float = 1.0f,
    appMode: SettingsAppMode = SettingsAppMode.streaming,
    var httpProxy: SettingsHttpProxy = SettingsHttpProxy(),
) {
    private var showToBeRemoved: SettingsShow = SettingsShow()
    private var zoomToBeRemoved: SettingsZoom = SettingsZoom()
    private var tapToFocusToBeRemoved: Boolean = false
    private var videoStabilizationModeToBeRemoved: SettingsVideoStabilizationMode =
        SettingsVideoStabilizationMode.off
    private var quickButtonsGeneralToBeRemoved: SettingsQuickButtons = SettingsQuickButtons()
    private var quickButtonsToBeRemoved: MutableList<SettingsQuickButton> = mutableListOf()
    private var networkInterfaceNamesToBeRemoved: MutableList<SettingsNetworkInterfaceName> = mutableListOf()
    private var lowBitrateWarningToBeRemoved: Boolean = true
    private var vibrateToBeRemoved: Boolean = false
    private var startStopRecordingConfirmationsToBeRemoved: Boolean = true
    private var colorToBeRemoved: SettingsColor = SettingsColor()
    private var mirrorFrontCameraToBeRemoved: SettingsMirrorFrontCamera = SettingsMirrorFrontCamera.streamAndScreen
    private var streamButtonColorToBeRemoved: RgbColor = defaultStreamButtonColor
    private var portraitToBeRemoved: Boolean = false
    private var autoRotateToPortraitToBeRemoved: Boolean = false
    private var alwaysAttachCameraPreviewToBeRemoved: Boolean = false
    private var alwaysAttachPhotoShootToBeRemoved: Boolean = false
    private var cameraControlsEnabledToBeRemoved: Boolean = false
    private var externalDisplayContentToBeRemoved: SettingsExternalDisplayContent =
        SettingsExternalDisplayContent.stream
    private var portraitVideoOffsetFromTopToBeRemoved: Double = 0.0
    private var fixedHorizonToBeRemoved: Boolean = false
    private var bigButtonsToBeRemoved: Boolean = false
    private var zoomAndSceneButtonsLayoutToBeRemoved: SettingsZoomAndSceneButtonsLayout =
        SettingsZoomAndSceneButtonsLayout.stacked
    private var bigAudioLevelMeterToBeRemoved: Boolean = false
    var streams: MutableList<SettingsStream> by PublishedList(streams)
    var scenes: MutableList<SettingsScene> by PublishedList(scenes)
    var widgets: MutableList<SettingsWidget> by PublishedList(widgets)
    var bitratePresets: MutableList<SettingsBitratePreset> by PublishedList(bitratePresets)
    var gameControllers: MutableList<SettingsGameController> by PublishedList(gameControllers)
    var verboseStatuses: Boolean by Published(verboseStatuses)
    var scoreboardPlayers: MutableList<SettingsWidgetScoreboardPlayer> by PublishedList(scoreboardPlayers)
    var pixellateStrength: Float by Published(pixellateStrength)
    var sceneSwitchTransition: SettingsSceneSwitchTransition by Published(sceneSwitchTransition)
    var forceSceneSwitchTransition: Boolean by Published(forceSceneSwitchTransition)
    var sceneEditorSwitchToScene: Boolean by Published(sceneEditorSwitchToScene)
    var photoShootFlash: Boolean by Published(photoShootFlash)
    var photoShootInterval: Int by Published(photoShootInterval)
    var savedWifiNetworks: List<SettingsWiFi> by Published(savedWifiNetworks)
    var whirlpoolAngle: Float by Published(whirlpoolAngle)
    var pinchScale: Float by Published(pinchScale)
    var graphicsImplementation: SettingsGraphicsImplementation by Published(graphicsImplementation)
    var graphicsHighQualityDownsampling: Boolean by Published(graphicsHighQualityDownsampling)
    var ingestsSoftwareVideoDecoding: Boolean by Published(ingestsSoftwareVideoDecoding)
    var torchLevel: Float by Published(torchLevel)
    var appMode: SettingsAppMode by Published(appMode)

    fun getSavedWiFiNetwork(ssid: String): SettingsWiFi? {
        return savedWifiNetworks.firstOrNull { it.ssid == ssid }
    }

    fun getHighestBitratePreset(): Int {
        return bitratePresets.sortedByDescending { it.bitrate }.firstOrNull()?.bitrate ?: 5_000_000
    }

    fun toJsonString(): String {
        return codableJson.encodeToString(Serializer, this)
    }

    fun encode(): JsonObject = encodeContainer {
        encode("streams", streams, ListSerializer(SettingsStream.serializer()))
        encode("scenes", scenes, ListSerializer(SettingsScene.serializer()))
        encode("widgets", widgets, ListSerializer(SettingsWidget.serializer()))
        encode("bitratePresets", bitratePresets, ListSerializer(SettingsBitratePreset.serializer()))
        encode("iconImage", iconImage)
        encode("chat", chat, SettingsChat.serializer())
        encode("display", display, SettingsDisplay.serializer())
        encode("displayMigrated", displayMigrated)
        encode("camera", camera, SettingsCamera.serializer())
        encode("cameraMigrated", cameraMigrated)
        encode("mic", mic)
        encode("mics", mics, SettingsMics.serializer())
        encode("debug", debug, SettingsDebug.serializer())
        encode("rtmpServer", rtmpServer, SettingsRtmpServer.serializer())
        encode("gameControllers", gameControllers, ListSerializer(SettingsGameController.serializer()))
        encode("remoteControl", remoteControl, SettingsRemoteControl.serializer())
        encode("moblinCloud", moblinCloud, SettingsMoblinCloud.serializer())
        encode("location", location, SettingsLocation.serializer())
        encode("watch", normalizeWatchSettings(watch))
        encode("audio", audio, SettingsAudio.serializer())
        encode("macros", macros, SettingsMacros.serializer())
        encode("webBrowser", webBrowser, WebBrowserSettings.serializer())
        encode("deepLinkCreator", deepLinkCreator, DeepLinkCreator.serializer())
        encode("srtlaServer", srtlaServer, SettingsSrtlaServer.serializer())
        encode("mediaPlayers", mediaPlayers, SettingsMediaPlayers.serializer())
        encode("screenCaptures", screenCaptures, SettingsScreenCaptures.serializer())
        encode("djiDevices", djiDevices, SettingsDjiDevices.serializer())
        encode("alertsMediaGallery", alertsMediaGallery, SettingsAlertsMediaGallery.serializer())
        encode("catPrinters", catPrinters, SettingsCatPrinters.serializer())
        encode("verboseStatuses", verboseStatuses)
        encode("scoreboardPlayers", scoreboardPlayers, ListSerializer(SettingsWidgetScoreboardPlayer.serializer()))
        encode("keyboard", keyboard, SettingsKeyboard.serializer())
        encode("tesla", tesla, SettingsTesla.serializer())
        encode("srtlaRelay", srtlaRelay, SettingsMoblink.serializer())
        encode("pixellateStrength", pixellateStrength)
        encode("moblink", moblink, SettingsMoblink.serializer())
        encode("sceneSwitchTransition", sceneSwitchTransition)
        encode("forceSceneSwitchTransition", forceSceneSwitchTransition)
        encode("sceneEditorSwitchToScene", sceneEditorSwitchToScene)
        encode("photoShootFlash", photoShootFlash)
        encode("photoShootInterval", photoShootInterval)
        encode("cyclingPowerDevices", cyclingPowerDevices, SettingsCyclingPowerDevices.serializer())
        encode("cyclingPowerDevicesMigrated", cyclingPowerDevicesMigrated)
        encode("heartRateDevices", workoutDevices, SettingsWorkoutDevices.serializer())
        encode("phoneCoolerDevices", blackSharkCoolerDevices, SettingsBlackSharkCoolerDevices.serializer())
        encode("remoteSceneId", remoteSceneId)
        encode("goPro", goPro, SettingsGoPro.serializer())
        encode("replay", replay, SettingsReplay.serializer())
        encode("autoSceneSwitchers", autoSceneSwitchers, SettingsAutoSceneSwitchers.serializer())
        encode("whirlpoolAngle", whirlpoolAngle)
        encode("pinchScale", pinchScale)
        encode("selfieStick", selfieStick, SettingsSelfieStick.serializer())
        encode("ristServer", ristServer, SettingsRistServer.serializer())
        encode("disconnectProtection", disconnectProtection, SettingsDisconnectProtection.serializer())
        encode("rtspClient", rtspClient, SettingsRtspClient.serializer())
        encode("srtClient", srtClient, SettingsSrtClient.serializer())
        encode("whipServer", whipServer, SettingsWhipServer.serializer())
        encode("whepClient", whepClient, SettingsWhepClient.serializer())
        encode("mobcamClient", mobcamClient, SettingsMobcamClient.serializer())
        encode("navigation", navigation, SettingsNavigation.serializer())
        encode("wiFiAware", wiFiAware, SettingsWiFiAware.serializer())
        encode("face", face, SettingsFace.serializer())
        encode("beauty", beauty, SettingsBeauty.serializer())
        encode("talkBack", talkback, SettingsTalkback.serializer())
        encode("gimbal", gimbal, SettingsGimbal.serializer())
        encode("savedWifiNetworks", savedWifiNetworks, ListSerializer(SettingsWiFi.serializer()))
        encode("streamDecks", streamDecks, SettingsStreamDecks.serializer())
        encode("graphicsImplementation", graphicsImplementation)
        encode("graphicsHighQualityDownsampling", graphicsHighQualityDownsampling)
        encode("ingestsSoftwareVideoDecoding", ingestsSoftwareVideoDecoding)
        encode("torchLevel", torchLevel)
        encode("appMode", appMode)
        encode("httpProxy", httpProxy, SettingsHttpProxy.serializer())
    }

    companion object {
        fun decode(container: JsonObject): Database {
            val database = Database()
            database.streams = container.decode("streams", ListSerializer(SettingsStream.serializer()), emptyList())
                .toMutableList()
            database.scenes = container.decode("scenes", ListSerializer(SettingsScene.serializer()), emptyList())
                .toMutableList()
            database.widgets = container.decode("widgets", ListSerializer(SettingsWidget.serializer()), emptyList())
                .toMutableList()
            val removedWidgetIds = container.decode(
                "widgets",
                ListSerializer(RemovedWidget.serializer()),
                emptyList(),
            ).filter { it.type == "Crop" }.map { it.id }
            database.widgets.removeAll { removedWidgetIds.contains(it.id) }
            for (scene in database.scenes) {
                scene.widgets.removeAll { removedWidgetIds.contains(it.widgetId) }
            }
            database.showToBeRemoved = container.decode("show", SettingsShow.serializer(), SettingsShow())
            database.zoomToBeRemoved = container.decode("zoom", SettingsZoom.serializer(), SettingsZoom())
            database.tapToFocusToBeRemoved = container.decode("tapToFocus", false)
            database.bitratePresets = container.decode(
                "bitratePresets",
                ListSerializer(SettingsBitratePreset.serializer()),
                emptyList(),
            ).toMutableList()
            database.iconImage = container.decode("iconImage", plainIcon.image())
            database.videoStabilizationModeToBeRemoved = container.decode(
                "videoStabilizationMode",
                SettingsVideoStabilizationMode.off,
            )
            database.chat = container.decode("chat", SettingsChat.serializer(), SettingsChat())
            database.display = container.decode("display", SettingsDisplay.serializer(), SettingsDisplay())
            database.displayMigrated = container.decode("displayMigrated", false)
            database.camera = container.decode("camera", SettingsCamera.serializer(), SettingsCamera())
            database.cameraMigrated = container.decode("cameraMigrated", false)
            database.mic = container.decode("mic", getDefaultMic())
            database.mics = container.decode("mics", SettingsMics.serializer(), SettingsMics())
            database.debug = container.decode("debug", SettingsDebug.serializer(), SettingsDebug())
            database.quickButtonsGeneralToBeRemoved = container.decode(
                "quickButtons",
                SettingsQuickButtons.serializer(),
                SettingsQuickButtons(),
            )
            database.quickButtonsToBeRemoved = container.decode(
                "globalButtons",
                ListSerializer(SettingsQuickButton.serializer()),
                emptyList(),
            ).toMutableList()
            database.rtmpServer = container.decode("rtmpServer", SettingsRtmpServer.serializer(), SettingsRtmpServer())
            database.networkInterfaceNamesToBeRemoved = container.decode(
                "networkInterfaceNames",
                ListSerializer(SettingsNetworkInterfaceName.serializer()),
                emptyList(),
            ).toMutableList()
            database.lowBitrateWarningToBeRemoved = container.decode("lowBitrateWarning", true)
            database.vibrateToBeRemoved = container.decode("vibrate", false)
            database.gameControllers = container.decode(
                "gameControllers",
                ListSerializer(SettingsGameController.serializer()),
                listOf(SettingsGameController()),
            ).toMutableList()
            database.remoteControl = container.decode(
                "remoteControl",
                SettingsRemoteControl.serializer(),
                SettingsRemoteControl(),
            )
            database.moblinCloud = container.decode(
                "moblinCloud",
                SettingsMoblinCloud.serializer(),
                SettingsMoblinCloud(),
            )
            database.startStopRecordingConfirmationsToBeRemoved = container.decode("startStopRecordingConfirmations", true)
            database.colorToBeRemoved = container.decode("color", SettingsColor.serializer(), SettingsColor())
            val mirrorFrontCameraOnStream = container.decode("mirrorFrontCameraOnStream", true)
            database.mirrorFrontCameraToBeRemoved = container.decode(
                "mirrorFrontCamera",
                if (mirrorFrontCameraOnStream) {
                    SettingsMirrorFrontCamera.streamAndScreen
                } else {
                    SettingsMirrorFrontCamera.screenOnly
                },
            )
            database.streamButtonColorToBeRemoved = container.decode("streamButtonColor", defaultStreamButtonColor)
            database.location = container.decode("location", SettingsLocation.serializer(), SettingsLocation())
            database.watch = normalizeWatchSettings(container.decode("watch", JsonObject(emptyMap())))
            database.audio = container.decode("audio", SettingsAudio.serializer(), SettingsAudio())
            database.macros = container.decode("macros", SettingsMacros.serializer(), SettingsMacros())
            database.webBrowser = container.decode("webBrowser", WebBrowserSettings.serializer(), WebBrowserSettings())
            database.deepLinkCreator = container.decode(
                "deepLinkCreator",
                DeepLinkCreator.serializer(),
                DeepLinkCreator(),
            )
            database.srtlaServer = container.decode(
                "srtlaServer",
                SettingsSrtlaServer.serializer(),
                SettingsSrtlaServer(),
            )
            database.mediaPlayers = container.decode(
                "mediaPlayers",
                SettingsMediaPlayers.serializer(),
                SettingsMediaPlayers(),
            )
            database.screenCaptures = container.decode(
                "screenCaptures",
                SettingsScreenCaptures.serializer(),
                SettingsScreenCaptures(),
            )
            database.portraitToBeRemoved = container.decode("portrait", false)
            database.autoRotateToPortraitToBeRemoved = container.decode("autoRotateToPortrait", false)
            database.djiDevices = container.decode("djiDevices", SettingsDjiDevices.serializer(), SettingsDjiDevices())
            database.alertsMediaGallery = container.decode(
                "alertsMediaGallery",
                SettingsAlertsMediaGallery.serializer(),
                SettingsAlertsMediaGallery(),
            )
            database.catPrinters = container.decode(
                "catPrinters",
                SettingsCatPrinters.serializer(),
                SettingsCatPrinters(),
            )
            database.verboseStatuses = container.decode("verboseStatuses", false)
            database.scoreboardPlayers = container.decode(
                "scoreboardPlayers",
                ListSerializer(SettingsWidgetScoreboardPlayer.serializer()),
                emptyList(),
            ).toMutableList()
            database.keyboard = container.decode("keyboard", SettingsKeyboard.serializer(), SettingsKeyboard())
            database.tesla = container.decode("tesla", SettingsTesla.serializer(), SettingsTesla())
            database.srtlaRelay = container.decode("srtlaRelay", SettingsMoblink.serializer(), SettingsMoblink())
            database.pixellateStrength = container.decode("pixellateStrength", 0.3f)
            database.moblink = container.decode("moblink", SettingsMoblink.serializer(), database.srtlaRelay)
            database.sceneSwitchTransition = container.decode(
                "sceneSwitchTransition",
                SettingsSceneSwitchTransition.blur,
            )
            database.forceSceneSwitchTransition = container.decode("forceSceneSwitchTransition", false)
            database.sceneEditorSwitchToScene = container.decode("sceneEditorSwitchToScene", true)
            database.alwaysAttachCameraPreviewToBeRemoved = container.decode("alwaysAttachCameraPreview", false)
            database.alwaysAttachPhotoShootToBeRemoved = container.decode("alwaysAttachPhotoShoot", false)
            database.photoShootFlash = container.decode("photoShootFlash", false)
            database.photoShootInterval = container.decode("photoShootInterval", 1)
            database.cameraControlsEnabledToBeRemoved = container.decode("cameraControlsEnabled", false)
            database.externalDisplayContentToBeRemoved = container.decode(
                "externalDisplayContent",
                SettingsExternalDisplayContent.stream,
            )
            database.cyclingPowerDevices = container.decode(
                "cyclingPowerDevices",
                SettingsCyclingPowerDevices.serializer(),
                SettingsCyclingPowerDevices(),
            )
            database.cyclingPowerDevicesMigrated = container.decode("cyclingPowerDevicesMigrated", false)
            database.workoutDevices = container.decode(
                "heartRateDevices",
                SettingsWorkoutDevices.serializer(),
                SettingsWorkoutDevices(),
            )
            if (!database.cyclingPowerDevicesMigrated) {
                for (cyclingPowerDevice in database.cyclingPowerDevices.devices) {
                    val alreadyThere = database.workoutDevices.devices.any {
                        it.bluetoothPeripheralId == cyclingPowerDevice.bluetoothPeripheralId
                    }
                    if (alreadyThere) {
                        continue
                    }
                    val workoutDevice = SettingsWorkoutDevice()
                    workoutDevice.id = cyclingPowerDevice.id
                    workoutDevice.name = cyclingPowerDevice.name
                    workoutDevice.enabled = cyclingPowerDevice.enabled
                    workoutDevice.bluetoothPeripheralName = cyclingPowerDevice.bluetoothPeripheralName
                    workoutDevice.bluetoothPeripheralId = cyclingPowerDevice.bluetoothPeripheralId
                    database.workoutDevices.devices.add(workoutDevice)
                }
                database.cyclingPowerDevicesMigrated = true
            }
            database.blackSharkCoolerDevices = container.decode(
                "phoneCoolerDevices",
                SettingsBlackSharkCoolerDevices.serializer(),
                SettingsBlackSharkCoolerDevices(),
            )
            database.remoteSceneId = container.decodeIfPresent<UUID>("remoteSceneId")
            database.goPro = container.decode("goPro", SettingsGoPro.serializer(), SettingsGoPro())
            database.replay = container.decode("replay", SettingsReplay.serializer(), SettingsReplay())
            database.portraitVideoOffsetFromTopToBeRemoved = container.decode("portraitVideoOffsetFromTop", 0.0)
            database.autoSceneSwitchers = container.decode(
                "autoSceneSwitchers",
                SettingsAutoSceneSwitchers.serializer(),
                SettingsAutoSceneSwitchers(),
            )
            database.fixedHorizonToBeRemoved = container.decode("fixedHorizon", false)
            database.whirlpoolAngle = container.decode("whirlpoolAngle", (PI / 2).toFloat())
            database.pinchScale = container.decode("pinchScale", 0.5f)
            database.selfieStick = container.decode(
                "selfieStick",
                SettingsSelfieStick.serializer(),
                SettingsSelfieStick(),
            )
            database.bigButtonsToBeRemoved = container.decode("bigButtons", false)
            database.zoomAndSceneButtonsLayoutToBeRemoved = container.decode(
                "zoomAndSceneButtonsLayout",
                if (container.decode("verticalButtons", false)) {
                    SettingsZoomAndSceneButtonsLayout.vertical
                } else {
                    SettingsZoomAndSceneButtonsLayout.stacked
                },
            )
            database.bigAudioLevelMeterToBeRemoved = container.decode("bigAudioLevelMeter", false)
            database.ristServer = container.decode("ristServer", SettingsRistServer.serializer(), SettingsRistServer())
            database.disconnectProtection = container.decode(
                "disconnectProtection",
                SettingsDisconnectProtection.serializer(),
                SettingsDisconnectProtection(),
            )
            database.rtspClient = container.decode("rtspClient", SettingsRtspClient.serializer(), SettingsRtspClient())
            database.srtClient = container.decode("srtClient", SettingsSrtClient.serializer(), SettingsSrtClient())
            database.whipServer = container.decode("whipServer", SettingsWhipServer.serializer(), SettingsWhipServer())
            database.whepClient = container.decode("whepClient", SettingsWhepClient.serializer(), SettingsWhepClient())
            database.mobcamClient = container.decode(
                "mobcamClient",
                SettingsMobcamClient.serializer(),
                SettingsMobcamClient(),
            )
            database.navigation = container.decode(
                "navigation",
                SettingsNavigation.serializer(),
                SettingsNavigation(),
            )
            database.wiFiAware = container.decode("wiFiAware", SettingsWiFiAware.serializer(), SettingsWiFiAware())
            database.face = container.decode("face", SettingsFace.serializer(), SettingsFace())
            database.beauty = container.decode("beauty", SettingsBeauty.serializer(), SettingsBeauty())
            database.talkback = container.decode("talkBack", SettingsTalkback.serializer(), SettingsTalkback())
            database.gimbal = container.decode("gimbal", SettingsGimbal.serializer(), SettingsGimbal())
            database.savedWifiNetworks = container.decode(
                "savedWifiNetworks",
                ListSerializer(SettingsWiFi.serializer()),
                emptyList(),
            )
            database.streamDecks = container.decode(
                "streamDecks",
                SettingsStreamDecks.serializer(),
                SettingsStreamDecks(),
            )
            database.graphicsImplementation = container.decode(
                "graphicsImplementation",
                SettingsGraphicsImplementation.coreImage,
            )
            database.graphicsHighQualityDownsampling = container.decode(
                "graphicsHighQualityDownsampling",
                database.debug.highQualityDownsamplingToBeRemoved,
            )
            database.ingestsSoftwareVideoDecoding = container.decode("ingestsSoftwareVideoDecoding", false)
            database.torchLevel = container.decode("torchLevel", 1.0f)
            database.appMode = container.decode("appMode", SettingsAppMode.streaming)
            val httpProxyDefault = SettingsHttpProxy()
            httpProxyDefault.enabled.value = database.debug.httpProxyToBeRemoved
            database.httpProxy = container.decode("httpProxy", SettingsHttpProxy.serializer(), httpProxyDefault)
            database.migrateShapeEffectCropsToLayouts()
            database.migrateChatWidgetSizesToLayouts()
            database.migratePomodoroTimerWidthsToLayouts()
            database.migrateWheelOfLuckSizesToLayouts()
            database.migrateDebugAudioSettingsToAudio()
            database.migrateDisplaySettingsToDisplay()
            database.migrateCameraSettingsToCamera()
            return database
        }

        fun fromString(settings: String): Database {
            val database = codableJson.decodeFromString(Serializer, settings)
            if (database.camera.zoom.back.isEmpty()) {
                addDefaultBackZoomPresets(database)
            }
            if (database.camera.zoom.front.isEmpty()) {
                addDefaultFrontZoomPresets(database)
            }
            if (database.bitratePresets.isEmpty()) {
                addDefaultBitratePresets(database)
            }
            addMissingQuickButtons(database)
            addMissingDeepLinkQuickButtons(database)
            addMissingBundledLuts(database)
            addMissingGoPro(database)
            return database
        }
    }

    fun findScene(id: UUID): SettingsScene? {
        return scenes.firstOrNull { it.id == id }
    }

    fun findWidget(id: UUID): SettingsWidget? {
        return widgets.firstOrNull { it.id == id }
    }

    fun migrateDebugAudioSettingsToAudio() {
        if (!audio.bluetoothOutputOnlyMigrated) {
            audio._bluetoothOutputOnly.value = debug.bluetoothOutputOnlyToBeRemoved
            audio.bluetoothOutputOnlyMigrated = true
        }
    }

    fun migrateCameraSettingsToCamera() {
        if (cameraMigrated) {
            return
        }
        camera.zoom = zoomToBeRemoved
        camera.tapToFocus = tapToFocusToBeRemoved
        camera.videoStabilizationMode = videoStabilizationModeToBeRemoved
        camera.color = colorToBeRemoved
        camera.mirrorFrontCamera = mirrorFrontCameraToBeRemoved
        camera.alwaysAttachCameraPreview = alwaysAttachCameraPreviewToBeRemoved
        camera.alwaysAttachPhotoShoot = alwaysAttachPhotoShootToBeRemoved
        camera.controlsEnabled = cameraControlsEnabledToBeRemoved
        camera.fixedHorizon = fixedHorizonToBeRemoved
        cameraMigrated = true
    }

    fun migrateDisplaySettingsToDisplay() {
        if (displayMigrated) {
            return
        }
        display.quickButtons = quickButtonsGeneralToBeRemoved
        display.buttons = quickButtonsToBeRemoved
        display.streamButtonColor = streamButtonColorToBeRemoved
        display.streamButtonColorColor = streamButtonColorToBeRemoved.color()
        display.show = showToBeRemoved
        display.bigAudioLevelMeter = bigAudioLevelMeterToBeRemoved
        display.zoomAndSceneButtonsLayout = zoomAndSceneButtonsLayoutToBeRemoved
        display.zoomAndSceneBigButtons = bigButtonsToBeRemoved
        display.externalDisplayContent = externalDisplayContentToBeRemoved
        display.networkInterfaceNames = networkInterfaceNamesToBeRemoved
        display.lowBitrateWarning = lowBitrateWarningToBeRemoved
        display.startStopRecordingConfirmations = startStopRecordingConfirmationsToBeRemoved
        display.vibrate = vibrateToBeRemoved
        display.autoRotateToPortrait = autoRotateToPortraitToBeRemoved
        display.portrait = portraitToBeRemoved
        display.portraitVideoOffsetFromTop = portraitVideoOffsetFromTopToBeRemoved
        displayMigrated = true
    }

    private fun migrationCanvasSize(): CGSize {
        val stream = streams.firstOrNull { it.enabled } ?: streams.firstOrNull()
        val dimensions = stream?.let { it.resolution.dimensions(portrait = it.portrait) }
        return CGSize(
            width = dimensions?.width?.toDouble() ?: 1920.0,
            height = dimensions?.height?.toDouble() ?: 1080.0,
        )
    }

    fun migratePomodoroTimerWidthsToLayouts() {
        val canvasSize = migrationCanvasSize()
        for (widget in widgets) {
            if (widget.type != SettingsWidgetType.pomodoroTimer || widget.pomodoroTimer.layoutMigrated) {
                continue
            }
            val pomodoroTimer = widget.pomodoroTimer
            for (scene in scenes) {
                for (sceneWidget in scene.widgets) {
                    if (sceneWidget.widgetId != widget.id) {
                        continue
                    }
                    val side = toPixels(sceneWidget.layout.size, canvasSize.minimum())
                    val width = pomodoroTimer.widthToBeMigrated * side
                    val height = SettingsWidgetPomodoroTimer.heightToSideRatio * side
                    sceneWidget.layout = sceneWidget.layout.copy(
                        width = (100 * width / canvasSize.width).clamped(widgetLayoutWidthAndHeightRange),
                        height = (100 * height / canvasSize.height).clamped(widgetLayoutWidthAndHeightRange),
                    )
                }
            }
            pomodoroTimer.layoutMigrated = true
        }
    }

    fun migrateWheelOfLuckSizesToLayouts() {
        val canvasSize = migrationCanvasSize()
        for (widget in widgets) {
            if (widget.type != SettingsWidgetType.wheelOfLuck || widget.wheelOfLuck.layoutMigrated) {
                continue
            }
            for (scene in scenes) {
                for (sceneWidget in scene.widgets) {
                    if (sceneWidget.widgetId != widget.id) {
                        continue
                    }
                    val side = 400 * canvasSize.width / 1920
                    sceneWidget.layout = sceneWidget.layout.copy(
                        size = (100 * side / canvasSize.minimum()).clamped(1.0..100.0),
                    )
                }
            }
            widget.wheelOfLuck.layoutMigrated = true
        }
    }

    fun migrateChatWidgetSizesToLayouts() {
        val canvasWidth = migrationCanvasSize().width
        for (scene in scenes) {
            for (sceneWidget in scene.widgets) {
                if (sceneWidget.widthAndHeightMigrated) {
                    continue
                }
                val widget = findWidget(sceneWidget.widgetId)
                if (widget != null && widget.type == SettingsWidgetType.chat) {
                    val chat = widget.chat
                    sceneWidget.layout = sceneWidget.layout.copy(
                        width = (2000 * chat.fontSize.toDouble() / canvasWidth)
                            .clamped(widgetLayoutWidthAndHeightRange),
                        height = (100 * chat.heightToBeMigrated.toDouble())
                            .clamped(widgetLayoutWidthAndHeightRange),
                    )
                }
                sceneWidget.widthAndHeightMigrated = true
            }
        }
    }

    fun migrateShapeEffectCropsToLayouts() {
        for (widget in widgets) {
            if (!widget.hasCrop()) {
                continue
            }
            var crop = SettingsWidgetLayoutCrop()
            for (effect in widget.effects) {
                if (!effect.enabled ||
                    effect.type != SettingsVideoEffectType.shape ||
                    !effect.shape.cropEnabled
                ) {
                    continue
                }
                crop = crop.cropped(effect.shape.layoutCrop())
                effect.shape.cropEnabled = false
            }
            if (crop.isFull()) {
                continue
            }
            if (widget.type == SettingsWidgetType.videoSource && widget.videoSource.mirror) {
                crop = crop.mirrored()
            }
            for (scene in scenes) {
                for (sceneWidget in scene.widgets) {
                    if (sceneWidget.widgetId != widget.id) {
                        continue
                    }
                    sceneWidget.layout = sceneWidget.layout.copy(crop = crop)
                }
            }
        }
    }

    object Serializer : KSerializer<Database> by JsonObjectSerializer(
        "Database",
        { it.encode() },
        { decode(it) },
    )
}

private fun addDefaultScenes(database: Database) {
    if (isMac()) {
        var scene = SettingsScene(name = localized("Screen"))
        scene.videoSource = scene.videoSource.copy(cameraPosition = SettingsSceneCameraPosition.screenCapture)
        database.scenes.add(scene)
        if (bestFrontCameraId.isNotEmpty()) {
            scene = SettingsScene(name = localized("Front"))
            scene.videoSource = scene.videoSource.copy(
                cameraPosition = SettingsSceneCameraPosition.front,
                frontCameraId = bestFrontCameraId,
            )
            database.scenes.add(scene)
        }
    } else {
        var scene = SettingsScene(name = localized("Back"))
        scene.videoSource = scene.videoSource.copy(
            cameraPosition = defaultBackCameraPosition,
            backCameraId = bestBackCameraId,
        )
        database.scenes.add(scene)
        scene = SettingsScene(name = localized("Front"))
        scene.videoSource = scene.videoSource.copy(
            cameraPosition = SettingsSceneCameraPosition.front,
            frontCameraId = bestFrontCameraId,
        )
        database.scenes.add(scene)
        val widget = SettingsWidget(name = localized("Front"))
        widget.type = SettingsWidgetType.videoSource
        widget.videoSource.videoSource = widget.videoSource.videoSource.copy(
            cameraPosition = SettingsSceneCameraPosition.front,
            frontCameraId = bestFrontCameraId,
        )
        database.widgets.add(widget)
        scene = SettingsScene(name = localized("PiP"))
        scene.videoSource = scene.videoSource.copy(
            cameraPosition = SettingsSceneCameraPosition.back,
            backCameraId = widestBackCameraId,
        )
        scene.widgets.add(SettingsSceneWidget(widget = widget))
        database.scenes.add(scene)
    }
}

private fun addDefaultZoomPresets(database: Database) {
    database.camera.zoom = SettingsZoom()
    addDefaultBackZoomPresets(database)
    addDefaultFrontZoomPresets(database)
}

private fun backCameraVirtualDeviceSwitchOverVideoZoomFactors(): List<Float>? {
    return Cameras.backCameraSwitchOverZoomFactors()
}

private fun backCameraZoomFactorScale(hasUltraWideCamera: Boolean): Float {
    return 1.0f
}

private fun addDefaultBackZoomPresets(database: Database) {
    val zoomFactors = backCameraVirtualDeviceSwitchOverVideoZoomFactors()
    if (zoomFactors != null) {
        val hasUltraWideCamera = hasUltraWideBackCamera
        val scale = backCameraZoomFactorScale(hasUltraWideCamera)
        val xs = mutableListOf<Float>()
        if (hasUltraWideCamera) {
            xs.add(0.5f)
        } else {
            xs.add(1.0f)
        }
        for (factor in zoomFactors) {
            val x = (factor * scale).roundToInt().toFloat()
            val prevX = xs.lastOrNull()
            if (prevX != null && (x / prevX) >= 4) {
                xs.add(2 * prevX)
            }
            xs.add(x)
        }
        xs.add(2 * xs.last())
        database.camera.zoom.back = mutableListOf()
        for (x in xs) {
            val nameX = if (x < 1) formatOneDecimal(x) else x.toInt().toString()
            database.camera.zoom.back.add(
                SettingsZoomPreset(
                    id = UUID.randomUUID(),
                    name = "${nameX}x",
                    x = x,
                ),
            )
        }
    } else {
        database.camera.zoom.back = mutableListOf(
            SettingsZoomPreset(id = UUID.randomUUID(), name = "0.5x", x = 0.5f),
            SettingsZoomPreset(id = UUID.randomUUID(), name = "1x", x = 1.0f),
            SettingsZoomPreset(id = UUID.randomUUID(), name = "2x", x = 2.0f),
            SettingsZoomPreset(id = UUID.randomUUID(), name = "4x", x = 4.0f),
            SettingsZoomPreset(id = UUID.randomUUID(), name = "8x", x = 8.0f),
        )
    }
}

private fun addDefaultFrontZoomPresets(database: Database) {
    database.camera.zoom.front = mutableListOf(
        SettingsZoomPreset(id = UUID.randomUUID(), name = "0.5x", x = 0.5f),
        SettingsZoomPreset(id = UUID.randomUUID(), name = "1x", x = 1.0f),
        SettingsZoomPreset(id = UUID.randomUUID(), name = "2x", x = 2.0f),
        SettingsZoomPreset(id = UUID.randomUUID(), name = "4x", x = 4.0f),
        SettingsZoomPreset(id = UUID.randomUUID(), name = "8x", x = 8.0f),
    )
}

private fun addDefaultBitratePresets(database: Database) {
    database.bitratePresets = mutableListOf(
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 15_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 12_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 9_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 7_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 6_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 5_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 4_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 3_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 2_000_000),
        SettingsBitratePreset(id = UUID.randomUUID(), bitrate = 1_000_000),
    )
}

private fun updateQuickButton(database: Database, button: SettingsQuickButton) {
    val existingButton = database.display.buttons.firstOrNull { it.type == button.type }
    if (existingButton != null) {
        existingButton.name = button.name
        existingButton.imageOn = button.imageOn
        existingButton.imageOff = button.imageOff
    } else {
        database.display.buttons.add(button)
    }
}

private fun quickButtonPageOne(): Int {
    return 1
}

private fun quickButtonPageTwo(): Int {
    return 2
}

private fun quickButtonPageThree(): Int {
    return 3
}

private fun addMissingQuickButtonsPageOne(database: Database) {
    val page = quickButtonPageOne()
    var button = SettingsQuickButton(
        type = SettingsQuickButtonType.torch,
        imageOn = "flashlight.on.fill",
        imageOff = "flashlight.off.fill",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.mute,
        imageOn = "mic.slash",
        imageOff = "mic",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.live,
        imageOn = "dot.radiowaves.left.and.right",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.mic,
        imageOn = "music.mic",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.record,
        imageOn = "record.circle.fill",
        imageOff = "record.circle",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.snapshot,
        imageOn = "camera.aperture",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.widgets,
        imageOn = "photo.on.rectangle.fill",
        imageOff = "photo.on.rectangle",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.widgetControls,
        imageOn = "slider.horizontal.3",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.sceneEditor,
        imageOn = "rectangle.3.group.fill",
        imageOff = "rectangle.3.group",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.localOverlays,
        imageOn = "square.stack.3d.up.slash.fill",
        imageOff = "square.stack.3d.up.slash",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.blackScreen,
        imageOn = "sunset.fill",
        imageOff = "sunset",
        page = page,
    )
    updateQuickButton(database, button)
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.chat,
        imageOn = "message.fill",
        imageOff = "message",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.bitrate,
        imageOn = "speedometer",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.browser,
        imageOn = "globe",
        page = page,
    )
    updateQuickButton(database, button)
}

private fun addMissingQuickButtonsPageTwo(database: Database) {
    val page = quickButtonPageTwo()
    var button = SettingsQuickButton(
        type = SettingsQuickButtonType.draw,
        imageOn = "pencil.line",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.poll,
        imageOn = "chart.bar.xaxis",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.reactions,
        imageOn = "face.smiling",
        imageOff = "face.smiling.inverse",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.pixellate,
        imageOn = "squareshape.split.2x2",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.pinch,
        imageOn = "hand.pinch.fill",
        imageOff = "hand.pinch",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.whirlpool,
        imageOn = "tornado",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.blurFaces,
        imageOn = "face.dashed",
        imageOff = "face.dashed",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.privacy,
        imageOn = "circle.rectangle.dashed",
        imageOff = "circle.rectangle.dashed",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.blurText,
        imageOn = "text.redaction",
        imageOff = "text.redaction",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.movie,
        imageOn = "film.fill",
        imageOff = "film",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.fourThree,
        imageOn = "square.fill",
        imageOff = "square",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.crt,
        imageOn = "tv",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.grayScale,
        imageOn = "moon.fill",
        imageOff = "moon",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.sepia,
        imageOn = "moonphase.waxing.crescent.inverse",
        imageOff = "moonphase.waning.crescent",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.triple,
        imageOn = "person.3.fill",
        imageOff = "person.3",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.twin,
        imageOn = "person.2.fill",
        imageOff = "person.2",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.cameraMan,
        imageOn = "video.fill",
        imageOff = "video",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.beauty,
        imageOn = "wand.and.stars",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.moblinInMouth,
        imageOn = "mouth",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.luts,
        imageOn = "camera.filters",
        page = page,
    )
    updateQuickButton(database, button)
}

private fun addMissingQuickButtonsPageThree(database: Database) {
    val page = quickButtonPageThree()
    var button = SettingsQuickButton(
        type = SettingsQuickButtonType.obs,
        imageOn = "xserve",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.remote,
        imageOn = "appletvremote.gen1.fill",
        imageOff = "appletvremote.gen1",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.replay,
        imageOn = "play.fill",
        imageOff = "play",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.instantReplay,
        imageOn = "memories",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.djiDevices,
        imageOn = "appletvremote.gen1.fill",
        imageOff = "appletvremote.gen1",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.goPro,
        imageOn = "appletvremote.gen1.fill",
        imageOff = "appletvremote.gen1",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.interactiveChat,
        imageOn = "arrow.up.message.fill",
        imageOff = "arrow.up.message",
        isOn = true,
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.autoSceneSwitcher,
        imageOn = "autostartstop",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.lockScreen,
        imageOn = "lock.fill",
        imageOff = "lock",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.image,
        imageOn = "camera.fill",
        imageOff = "camera",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.cameraPreview,
        imageOn = "camera.rotate.fill",
        imageOff = "camera.rotate",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.stream,
        imageOn = "arrow.left.arrow.right",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.grid,
        imageOn = "grid",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.cameraLevel,
        imageOn = "level.fill",
        imageOff = "level",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.workout,
        imageOn = "figure.run",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.skipCurrentTts,
        imageOn = "waveform.slash",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.pauseTts,
        imageOn = "waveform.badge.xmark",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.moderation,
        imageOn = "shield",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.predefinedMessages,
        imageOn = "list.bullet",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.streamMarker,
        imageOn = "bookmark.fill",
        imageOff = "bookmark",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.navigation,
        imageOn = "arrow.trianglehead.turn.up.right.circle",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.reloadBrowserWidgets,
        imageOn = "arrow.clockwise",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.portrait,
        imageOn = "rectangle.portrait.rotate",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.connectionPriorities,
        imageOn = "phone.connection.fill",
        imageOff = "phone.connection",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.videoPreview,
        imageOn = "person.2.crop.square.stack",
        imageOff = "person.2.crop.square.stack",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.interactiveBrowserWidgets,
        imageOn = "hand.tap.fill",
        imageOff = "hand.tap",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.macros,
        imageOn = "increase.indent",
        imageOff = "increase.indent",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.gimbalTracking,
        imageOn = "iphone.dock.motorized.viewfinder",
        imageOff = "iphone.dock.motorized.viewfinder",
        isOn = true,
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.previewStream,
        imageOn = "video.circle.fill",
        imageOff = "video.circle",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.photoShoot,
        imageOn = "person.crop.square.badge.camera.fill",
        imageOff = "person.crop.square.badge.camera",
        page = page,
    )
    updateQuickButton(database, button)
    button = SettingsQuickButton(
        type = SettingsQuickButtonType.soundBoard,
        imageOn = "speaker.wave.2.bubble",
        page = page,
    )
    updateQuickButton(database, button)
}

private fun addMissingQuickButtons(database: Database) {
    addMissingQuickButtonsPageOne(database)
    addMissingQuickButtonsPageTwo(database)
    addMissingQuickButtonsPageThree(database)
    database.display.buttons = database.display.buttons.filter { button ->
        if (button.type == SettingsQuickButtonType.unknown) {
            return@filter false
        }
        if (button.type == SettingsQuickButtonType.workout && !isPhone()) {
            return@filter false
        }
        if (button.type == SettingsQuickButtonType.portrait && isMac()) {
            return@filter false
        }
        true
    }.toMutableList()
}

private fun addMissingDeepLinkQuickButtons(database: Database) {
    val quickButtons = database.deepLinkCreator.quickButtons
    for (quickButton in database.display.buttons) {
        val button = DeepLinkCreatorQuickButton()
        val buttonExists = quickButtons.buttons.any { quickButton.type == it.type }
        if (!buttonExists) {
            button.type = quickButton.type
            button.page = quickButton.page.value
            quickButtons.buttons.add(button)
        }
    }
    quickButtons.buttons = quickButtons.buttons
        .filter { it.type != SettingsQuickButtonType.unknown }
        .toMutableList()
}

private fun addMissingBundledLuts(database: Database) {
    val bundledLuts = mutableListOf<SettingsColorLut>()
    for (lut in allBundledLuts) {
        val existingLut = database.camera.color.bundledLuts.firstOrNull { it.name == lut.name }
        if (existingLut != null) {
            bundledLuts.add(existingLut)
        } else {
            bundledLuts.add(lut)
        }
    }
    database.camera.color.bundledLuts = bundledLuts
}

private fun addMissingGoPro(database: Database) {
    val goPro = database.goPro
    if (goPro.launchLiveStream.isEmpty()) {
        goPro.launchLiveStream = mutableListOf(SettingsGoProLaunchLiveStream())
        goPro.selectedLaunchLiveStream = goPro.launchLiveStream.firstOrNull()?.id
    }
}

private fun updateBundledAlertsMediaGallery(database: Database) {
    val bundledImages = mutableListOf<SettingsAlertsMediaGalleryItem>()
    for (image in allBundledAlertsMediaGalleryImages) {
        val existingImage = database.alertsMediaGallery.bundledImages
            .firstOrNull { it.name == image.name }
        if (existingImage != null) {
            bundledImages.add(existingImage)
        } else {
            bundledImages.add(image)
        }
    }
    database.alertsMediaGallery.bundledImages = bundledImages
    val silence = database.alertsMediaGallery.bundledSounds.firstOrNull { it.name == "Silence" }
    if (silence != null) {
        for (widget in database.widgets) {
            for (alert in remoteControlAllAlerts(widget.alerts)) {
                if (alert.soundId == silence.id) {
                    alert.soundId = null
                }
            }
            if (widget.pomodoroTimer.focusToBreakSoundId == silence.id) {
                widget.pomodoroTimer.focusToBreakSoundId = null
            }
            if (widget.pomodoroTimer.breakToFocusSoundId == silence.id) {
                widget.pomodoroTimer.breakToFocusSoundId = null
            }
        }
    }
    val bundledSounds = mutableListOf<SettingsAlertsMediaGalleryItem>()
    for (sound in allBundledAlertsMediaGallerySounds) {
        val existingSound = database.alertsMediaGallery.bundledSounds
            .firstOrNull { it.name == sound.name }
        if (existingSound != null) {
            bundledSounds.add(existingSound)
        } else {
            bundledSounds.add(sound)
        }
    }
    database.alertsMediaGallery.bundledSounds = bundledSounds
}

private fun addScenesToGameController(database: Database) {
    var button = database.gameControllers[0].buttons.value[0]
    button.function.value = SettingsControllerFunction.SWITCH_SCENE
    button.functionData.value = button.functionData.value.copy(sceneId = database.scenes[0].id)
    if (database.scenes.size > 1) {
        button = database.gameControllers[0].buttons.value[1]
        button.function.value = SettingsControllerFunction.SWITCH_SCENE
        button.functionData.value = button.functionData.value.copy(sceneId = database.scenes[1].id)
    }
}

fun getDefaultMic(): SettingsMic {
    if (isMac()) {
        return SettingsMic.bottom
    }
    return SettingsMic.bottom
}

private fun createDefault(): Database {
    val database = Database()
    addDefaultScenes(database)
    addDefaultZoomPresets(database)
    addDefaultBitratePresets(database)
    addMissingQuickButtons(database)
    addMissingDeepLinkQuickButtons(database)
    addScenesToGameController(database)
    addMissingBundledLuts(database)
    return database
}

private const val settingsJsonName = "settings.json"

private val exportDirectories = listOf(
    mediaPlayerStorageDirectory,
    pngTuberStorageDirectory,
    imagesStorageDirectory,
    alertsStorageDirectory,
    vTuberStorageDirectory,
    replayTransitionsStorageDirectory,
    browserStorageDirectory,
)

private val exportFiles = listOf(
    stealthModeImagePath,
    faceBackgroundImagePath,
    controlBarBackgroundImagePath,
)

private fun removeExportFiles() {
    for (file in exportFiles) {
        file.delete()
    }
}

private fun recreateExportDirectories() {
    for (directory in exportDirectories) {
        File(createAndGetDirectory(), directory).deleteRecursively()
        createAndGetDirectory(directory)
    }
    createAlertVideosDirectory()
}

private fun extractArchive(url: URI): ByteArray? {
    return ZipFile(File(url.path)).use { zip ->
        val entries = zip.entries().asSequence().toList()
        val settingsEntry = entries.firstOrNull { it.name == settingsJsonName } ?: return null
        removeExportFiles()
        recreateExportDirectories()
        check(entries.none { it.name.startsWith("/") || it.name.split("/").contains("..") }) { "Invalid file path" }
        val root = createAndGetDirectory()
        check(root.canonicalFile.toPath().let { base -> entries.all { File(root, it.name).canonicalFile.toPath().startsWith(base) } }) { "Invalid file path" }
        for (entry in entries) {
            val target = File(root, entry.name)
            if (entry.isDirectory) {
                target.mkdirs()
            } else {
                target.parentFile?.mkdirs()
                zip.getInputStream(entry).use { input ->
                    FileOutputStream(target).use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }
        File(root, settingsJsonName).delete()
        zip.getInputStream(settingsEntry).use { it.readBytes() }
    }
}

private val storage = SimpleStringStorage(key = "settings")

private val mainScope = CoroutineScope(Dispatchers.Main)
private val ioScope = CoroutineScope(Dispatchers.IO)

private fun writeZipFile(zip: ZipOutputStream, filename: String, file: File) {
    zip.putNextEntry(ZipEntry(filename))
    file.inputStream().use { input ->
        input.copyTo(zip)
    }
    zip.closeEntry()
}

class Settings {
    private var realDatabase = Database()

    val database: Database
        get() = realDatabase

    fun load() {
        try {
            tryLoadAndMigrate(storage.get())
        } catch (e: Exception) {
            Log.i("Settings", "settings: Failed to load with error $e. Using default.")
            realDatabase = createDefault()
        }
    }

    private fun tryLoadAndMigrate(settings: String) {
        realDatabase = Database.fromString(settings)
        addSensitiveData(realDatabase)
        migrateFromOlderVersions()
        com.moblin.android.platform.core.upperCaseMicIds(realDatabase)
    }

    fun store() {
        for (stream in realDatabase.streams) {
            stream.storeToKeychain()
        }
        try {
            val database = extractSensitiveData(realDatabase)
            storage.set(realDatabase.toJsonString())
            insertSensitiveData(realDatabase, database)
        } catch (e: Exception) {
            Log.i("Settings", "settings: Failed to store.")
        }
    }

    fun reset() {
        removeExportFiles()
        realDatabase = createDefault()
        store()
    }

    fun importFromFile(url: URI, onCompleted: (String?) -> Unit) {
        ioScope.launch {
            val settings = runCatching { extractArchive(url) }
            mainScope.launch {
                try {
                    val settingsBytes = settings.getOrThrow()
                    if (settingsBytes == null) {
                        onCompleted(localized("Settings file not found in archive"))
                        return@launch
                    }
                    tryLoadAndMigrate(String(settingsBytes, Charsets.UTF_8))
                    store()
                    onCompleted(null)
                } catch (e: Exception) {
                    onCompleted(e.localizedMessage)
                }
            }
        }
    }

    fun importFromClipboard(settings: String, onCompleted: (String?) -> Unit) {
        removeExportFiles()
        try {
            tryLoadAndMigrate(settings)
            store()
            onCompleted(null)
        } catch (e: Exception) {
            onCompleted(e.localizedMessage)
        }
    }

    fun exportToFile(onCompleted: (URI?) -> Unit) {
        store()
        val settingsJson = storage.get().toByteArray()
        val name = Build.MODEL
        ioScope.launch {
            val url = File(
                File(System.getProperty("java.io.tmpdir") ?: "."),
                "${name}_${formatFilenameDateAndTime()}.moblinSettings",
            )
            url.delete()
            try {
                ZipOutputStream(BufferedOutputStream(FileOutputStream(url))).use { zip ->
                    zip.setLevel(0)
                    zip.putNextEntry(ZipEntry(settingsJsonName))
                    zip.write(settingsJson)
                    zip.closeEntry()
                    for (fileUrl in exportFiles) {
                        if (fileUrl.exists()) {
                            writeZipFile(zip, fileUrl.name, fileUrl)
                        }
                    }
                    for (directory in exportDirectories) {
                        val directoryUrl = File(createAndGetDirectory(), directory)
                        for (fileUrl in directoryUrl.walkTopDown()) {
                            if (!fileUrl.isFile) {
                                continue
                            }
                            writeZipFile(
                                zip,
                                "$directory/${directoryUrl.toPath().relativize(fileUrl.toPath())}",
                                fileUrl,
                            )
                        }
                    }
                }
                mainScope.launch {
                    onCompleted(url.toURI())
                }
            } catch (e: Exception) {
                mainScope.launch {
                    onCompleted(null)
                }
            }
        }
    }

    private fun addSensitiveData(database: Database) {
        for (stream in database.streams) {
            stream.loadFromKeychain()
        }
    }

    private fun extractSensitiveData(fromDatabase: Database): Database {
        val toDatabase = Database()
        for (fromStream in fromDatabase.streams) {
            val toStream = SettingsStream(name = "")
            toStream.twitchAccessToken = fromStream.twitchAccessToken
            fromStream.twitchAccessToken = ""
            toStream.kickAccessToken = fromStream.kickAccessToken
            fromStream.kickAccessToken = ""
            toDatabase.streams.add(toStream)
        }
        return toDatabase
    }

    private fun insertSensitiveData(toDatabase: Database, fromDatabase: Database) {
        for ((index, fromStream) in fromDatabase.streams.withIndex()) {
            if (index >= toDatabase.streams.size) {
                break
            }
            toDatabase.streams[index].twitchAccessToken = fromStream.twitchAccessToken
            toDatabase.streams[index].kickAccessToken = fromStream.kickAccessToken
        }
    }

    private fun migrateFromOlderVersions() {
        updateBundledAlertsMediaGallery(realDatabase)
        val newButtons = realDatabase.display.buttons
        if (realDatabase.display.buttons.size != newButtons.size) {
            realDatabase.display.buttons = newButtons
            store()
        }
    }
}

private fun RgbColor.color(): Color = Color(
    red = red.toFloat() / 255.0f,
    green = green.toFloat() / 255.0f,
    blue = blue.toFloat() / 255.0f,
    alpha = (opacity ?: 1.0).toFloat(),
)
