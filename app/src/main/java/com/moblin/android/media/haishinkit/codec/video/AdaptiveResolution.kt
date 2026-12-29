package com.moblin.android.media.haishinkit.codec.video

import android.util.Size
import com.moblin.android.media.haishinkit.extension.convertTo
import com.moblin.android.media.kCMTimeInvalidUs

data class AdaptiveResolution(
    private var videoSize: Size = Size(0, 0),
    private var holdOffStartTime: Double? = null,
) {
    fun update(settings: VideoEncoderSettings, presentationTimeStamp: Long): Size {
        if (!settings.adaptiveResolution) {
            return settings.videoSize
        }
        val newVideoSize = getVideoSize(settings)
        val time = if (presentationTimeStamp == kCMTimeInvalidUs) {
            Double.NaN
        } else {
            presentationTimeStamp / 1_000_000.0
        }
        val holdOff = holdOffStartTime
        if (newVideoSize.height > videoSize.height && holdOff != null && time - holdOff < 3) {
            return videoSize
        }
        videoSize = newVideoSize
        holdOffStartTime = time
        return videoSize
    }

    private fun getVideoSize(settings: VideoEncoderSettings): Size {
        val videoSize = getBitrateVideoSize(settings)
        if (videoSize == null || videoSize.height > settings.videoSize.height) {
            return settings.videoSize
        }
        return videoSize
    }

    private fun getBitrateVideoSize(settings: VideoEncoderSettings): Size? {
        return if (settings.bitrate < settings.adaptiveResolution160Threshold) {
            settings.videoSize.convertTo(dimension = 160)
        } else if (settings.bitrate < settings.adaptiveResolution360Threshold) {
            settings.videoSize.convertTo(dimension = 360)
        } else if (settings.bitrate < settings.adaptiveResolution480Threshold) {
            settings.videoSize.convertTo(dimension = 480)
        } else if (settings.bitrate < settings.adaptiveResolution720Threshold) {
            settings.videoSize.convertTo(dimension = 720)
        } else if (settings.bitrate < settings.adaptiveResolution1080Threshold) {
            settings.videoSize.convertTo(dimension = 1080)
        } else {
            settings.videoSize
        }
    }
}
