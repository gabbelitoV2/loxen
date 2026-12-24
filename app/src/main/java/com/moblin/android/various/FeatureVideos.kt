package com.moblin.android.various

import com.moblin.android.various.utils.Identifiable

data class FeatureVideo(override val id: String, val thumbnail: String) : Identifiable<String> {
    fun url(): String {
        return "https://www.youtube.com/shorts/$id"
    }

    companion object {
        val soundBoard = FeatureVideo(id = "qJaUdIUuIhM", thumbnail = "FeatureVideoSoundBoard")
        val webcamInObs = FeatureVideo(id = "_4ISwYTKV3s", thumbnail = "FeatureVideoWebcamInObs")
        val chatSnapshotsToDiscord = FeatureVideo(
            id = "MHUT8al6Wg8",
            thumbnail = "FeatureVideoChatSnapshotsToDiscord",
        )
        val twitchRaid = FeatureVideo(id = "r-60-f4prss", thumbnail = "FeatureVideoTwitchRaid")
        val zoomAndSceneControls = FeatureVideo(
            id = "5v07BwaDe0s",
            thumbnail = "FeatureVideoZoomAndSceneControls",
        )
        val findQuickButtons = FeatureVideo(
            id = "QWYT2eC-cio",
            thumbnail = "FeatureVideoFindQuickButtons",
        )
        val widgetPositioning = FeatureVideo(
            id = "LvI8mal2Rk4",
            thumbnail = "FeatureVideoWidgetPositioning",
        )
        val reactions = FeatureVideo(id = "2nCTa-3D9vM", thumbnail = "FeatureVideoReactions")
        val all: List<FeatureVideo> = listOf(
            reactions,
            widgetPositioning,
            findQuickButtons,
            webcamInObs,
            chatSnapshotsToDiscord,
            soundBoard,
            twitchRaid,
            zoomAndSceneControls,
        )
    }
}
