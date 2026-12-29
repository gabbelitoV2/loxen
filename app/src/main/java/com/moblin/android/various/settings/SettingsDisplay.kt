package com.moblin.android.various.settings

import androidx.compose.ui.graphics.Color
import com.moblin.android.common.various.RgbColor
import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.swiftui.Published
import com.moblin.android.platform.swiftui.PublishedList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonObject

@Serializable(with = SettingsDisplay.Serializer::class)
class SettingsDisplay {
    var quickButtons: SettingsQuickButtons = SettingsQuickButtons()
    var buttons: MutableList<SettingsQuickButton> by PublishedList()
    var streamButtonColor: RgbColor = defaultStreamButtonColor
    var streamButtonColorColor: Color by Published(defaultStreamButtonColor.color())
    var show: SettingsShow = SettingsShow()
    var bigAudioLevelMeter: Boolean by Published(false)
    var zoomAndSceneButtonsLayout: SettingsZoomAndSceneButtonsLayout by Published(
        SettingsZoomAndSceneButtonsLayout.stacked
    )
    var zoomAndSceneBigButtons: Boolean by Published(false)
    var externalDisplayContent: SettingsExternalDisplayContent by Published(SettingsExternalDisplayContent.stream)
    var networkInterfaceNames: MutableList<SettingsNetworkInterfaceName> by PublishedList()
    var lowBitrateWarning: Boolean by Published(true)
    var startStopRecordingConfirmations: Boolean by Published(true)
    var vibrate: Boolean by Published(false)
    var autoRotateToPortrait: Boolean by Published(false)
    var portrait: Boolean by Published(false)
    var portraitVideoOffsetFromTop: Double = 0.0

    fun encode(): JsonObject = encodeContainer {
        encode("quickButtons", quickButtons, SettingsQuickButtons.serializer())
        encode("buttons", buttons, ListSerializer(SettingsQuickButton.serializer()))
        encode("streamButtonColor", streamButtonColor)
        encode("show", show, SettingsShow.serializer())
        encode("bigAudioLevelMeter", bigAudioLevelMeter)
        encode("zoomAndSceneButtonsLayout", zoomAndSceneButtonsLayout)
        encode("zoomAndSceneBigButtons", zoomAndSceneBigButtons)
        encode("externalDisplayContent", externalDisplayContent)
        encode(
            "networkInterfaceNames",
            networkInterfaceNames,
            ListSerializer(SettingsNetworkInterfaceName.serializer()),
        )
        encode("lowBitrateWarning", lowBitrateWarning)
        encode("startStopRecordingConfirmations", startStopRecordingConfirmations)
        encode("vibrate", vibrate)
        encode("autoRotateToPortrait", autoRotateToPortrait)
        encode("portrait", portrait)
        encode("portraitVideoOffsetFromTop", portraitVideoOffsetFromTop)
    }

    companion object {
        fun decode(container: JsonObject): SettingsDisplay {
            val display = SettingsDisplay()
            display.quickButtons = container.decode(
                "quickButtons",
                SettingsQuickButtons.serializer(),
                SettingsQuickButtons(),
            )
            display.buttons = container.decode(
                "buttons",
                ListSerializer(SettingsQuickButton.serializer()),
                emptyList(),
            ).toMutableList()
            display.streamButtonColor = container.decode("streamButtonColor", defaultStreamButtonColor)
            display.streamButtonColorColor = display.streamButtonColor.color()
            display.show = container.decode("show", SettingsShow.serializer(), SettingsShow())
            display.bigAudioLevelMeter = container.decode("bigAudioLevelMeter", false)
            display.zoomAndSceneButtonsLayout = container.decode(
                "zoomAndSceneButtonsLayout",
                SettingsZoomAndSceneButtonsLayout.stacked,
            )
            display.zoomAndSceneBigButtons = container.decode("zoomAndSceneBigButtons", false)
            display.externalDisplayContent = container.decode(
                "externalDisplayContent",
                SettingsExternalDisplayContent.stream,
            )
            display.networkInterfaceNames = container.decode(
                "networkInterfaceNames",
                ListSerializer(SettingsNetworkInterfaceName.serializer()),
                emptyList(),
            ).toMutableList()
            display.lowBitrateWarning = container.decode("lowBitrateWarning", true)
            display.startStopRecordingConfirmations = container.decode("startStopRecordingConfirmations", true)
            display.vibrate = container.decode("vibrate", false)
            display.autoRotateToPortrait = container.decode("autoRotateToPortrait", false)
            display.portrait = container.decode("portrait", false)
            display.portraitVideoOffsetFromTop = container.decode("portraitVideoOffsetFromTop", 0.0)
            return display
        }
    }

    object Serializer : KSerializer<SettingsDisplay> by JsonObjectSerializer(
        "SettingsDisplay",
        { it.encode() },
        { decode(it) },
    )
}

private fun RgbColor.color(): Color =
    Color(
        red = red.toFloat() / 255f,
        green = green.toFloat() / 255f,
        blue = blue.toFloat() / 255f,
    )
