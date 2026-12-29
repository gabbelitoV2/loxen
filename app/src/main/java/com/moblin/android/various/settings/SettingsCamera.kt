package com.moblin.android.various.settings

import com.moblin.android.platform.codable.JsonObjectSerializer
import com.moblin.android.platform.codable.decode
import com.moblin.android.platform.codable.encodeContainer
import com.moblin.android.platform.swiftui.Published
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable(with = SettingsCamera.Serializer::class)
class SettingsCamera {
    var zoom: SettingsZoom = SettingsZoom()
    var tapToFocus: Boolean by Published(false)
    var videoStabilizationMode: SettingsVideoStabilizationMode by Published(SettingsVideoStabilizationMode.off)
    var color: SettingsColor = SettingsColor()
    var mirrorFrontCamera: SettingsMirrorFrontCamera by Published(SettingsMirrorFrontCamera.streamAndScreen)
    var alwaysAttachCameraPreview: Boolean by Published(false)
    var alwaysAttachPhotoShoot: Boolean by Published(false)
    var controlsEnabled: Boolean by Published(false)
    var fixedHorizon: Boolean by Published(false)

    fun encode(): JsonObject = encodeContainer {
        encode("zoom", zoom, SettingsZoom.serializer())
        encode("tapToFocus", tapToFocus)
        encode("videoStabilizationMode", videoStabilizationMode)
        encode("color", color, SettingsColor.serializer())
        encode("mirrorFrontCamera", mirrorFrontCamera)
        encode("alwaysAttachCameraPreview", alwaysAttachCameraPreview)
        encode("alwaysAttachPhotoShoot", alwaysAttachPhotoShoot)
        encode("controlsEnabled", controlsEnabled)
        encode("fixedHorizon", fixedHorizon)
    }

    companion object {
        fun decode(container: JsonObject): SettingsCamera {
            val camera = SettingsCamera()
            camera.zoom = container.decode("zoom", SettingsZoom.serializer(), SettingsZoom())
            camera.tapToFocus = container.decode("tapToFocus", false)
            camera.videoStabilizationMode = container.decode(
                "videoStabilizationMode",
                SettingsVideoStabilizationMode.off,
            )
            camera.color = container.decode("color", SettingsColor.serializer(), SettingsColor())
            camera.mirrorFrontCamera = container.decode(
                "mirrorFrontCamera",
                SettingsMirrorFrontCamera.streamAndScreen,
            )
            camera.alwaysAttachCameraPreview = container.decode("alwaysAttachCameraPreview", false)
            camera.alwaysAttachPhotoShoot = container.decode("alwaysAttachPhotoShoot", false)
            camera.controlsEnabled = container.decode("controlsEnabled", false)
            camera.fixedHorizon = container.decode("fixedHorizon", false)
            return camera
        }
    }

    object Serializer : KSerializer<SettingsCamera> by JsonObjectSerializer(
        "SettingsCamera",
        { it.encode() },
        { decode(it) },
    )
}
