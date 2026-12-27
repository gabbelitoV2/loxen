package com.moblin.android.media.haishinkit.media.video

import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTIAlphaType
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.video.CVPixelBuffer
import com.moblin.android.platform.vision.VNFaceObservation
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.videoeffects.WidgetShape
import com.moblin.android.videoeffects.cropped
import com.moblin.android.videoeffects.dewarp360.graphicsEpsilon
import com.moblin.android.videoeffects.placed
import com.moblin.android.videoeffects.resizeMirrorMoveComposited
import com.moblin.android.videoeffects.resized
import java.util.UUID
import kotlinx.coroutines.launch

class VideoEffectVideoSourceImages {
    var ciImages: MutableMap<UUID, CIImage> = mutableMapOf()
    var metalPetalImages: MutableMap<UUID, MTIImage> = mutableMapOf()
}

data class VideoEffectInfo(
    val sceneVideoSourceId: UUID,
    val detectionJobs: List<DetectionJob>,
    val detections: Map<UUID, Detections>,
    val presentationTimeStamp: Long,
    val videoUnit: VideoUnit,
    val isFirstAfterAttach: Boolean,
    val effects: List<VideoEffect>,
    val videoSourceImages: VideoEffectVideoSourceImages = VideoEffectVideoSourceImages(),
) {
    fun faceDetections(videoSourceId: UUID): List<VNFaceObservation>? {
        return detections[videoSourceId]?.face
    }

    fun getCiImage(videoSourceId: UUID, applyVideoSourcesEffects: Boolean): CIImage? {
        if (!applyVideoSourcesEffects) {
            return getRawCiImage(videoSourceId)
        }
        videoSourceImages.ciImages[videoSourceId]?.let { return it }
        var image = getRawCiImage(videoSourceId) ?: return null
        for (effect in effects) {
            if (effect.videoSourceIds.contains(videoSourceId)) {
                image = effect.executeVideoSource(
                    image,
                    VideoEffectVideoSource(id = videoSourceId, isScene = false),
                    this,
                )
            }
        }
        videoSourceImages.ciImages[videoSourceId] = image
        return image
    }

    fun getMetalPetalImage(videoSourceId: UUID, applyVideoSourcesEffects: Boolean): MTIImage? {
        if (!applyVideoSourcesEffects) {
            return getRawMetalPetalImage(videoSourceId)
        }
        videoSourceImages.metalPetalImages[videoSourceId]?.let { return it }
        var image = getRawMetalPetalImage(videoSourceId) ?: return null
        for (effect in effects) {
            if (effect.videoSourceIds.contains(videoSourceId)) {
                image = effect.executeVideoSourceMetalPetal(
                    image,
                    VideoEffectVideoSource(id = videoSourceId, isScene = false),
                    this,
                )
            }
        }
        videoSourceImages.metalPetalImages[videoSourceId] = image
        return image
    }

    private fun getRawCiImage(videoSourceId: UUID): CIImage? {
        val imageBuffer = detectionJobs
            .firstOrNull { it.videoSourceId == videoSourceId }
            ?.imageBuffer
            ?: return videoUnit.getCiImage(videoSourceId, presentationTimeStamp)
        return videoUnit.makeCiImage(imageBuffer)
    }

    private fun getRawMetalPetalImage(videoSourceId: UUID): MTIImage? {
        val imageBuffer = detectionJobs
            .firstOrNull { it.videoSourceId == videoSourceId }
            ?.imageBuffer
            ?: return videoUnit.getMetalPetalImage(videoSourceId, presentationTimeStamp)
        return MTIImage(cvPixelBuffer = imageBuffer, alphaType = MTIAlphaType.alphaIsOne)
    }
}

sealed class VideoEffectDetectionsMode {
    object Off : VideoEffectDetectionsMode()

    data class Now(val videoSourceIds: List<UUID?>) : VideoEffectDetectionsMode()

    data class Interval(val videoSourceId: UUID?, val interval: Double) : VideoEffectDetectionsMode()
}

data class VideoEffectVideoSource(val id: UUID, val isScene: Boolean)

open class VideoEffect {
    var effects: MutableList<VideoEffect> = mutableListOf()
    private var sceneVideoSource = true
    var videoSourceIds: Set<UUID> = emptySet()
        private set

    fun setVideoSources(scene: Boolean, ids: Set<UUID>) {
        processorPipelineQueue.launch {
            sceneVideoSource = scene
            videoSourceIds = ids
        }
    }

    fun videoSourcesDetectionsMode(): VideoEffectDetectionsMode {
        val ids = videoSourceIds.map { it as UUID? }.toMutableList()
        if (sceneVideoSource) {
            ids.add(null)
        }
        return if (ids.isEmpty()) VideoEffectDetectionsMode.Off else VideoEffectDetectionsMode.Now(ids)
    }

    open fun needsFaceDetections(interval: Double): VideoEffectDetectionsMode {
        return VideoEffectDetectionsMode.Off
    }

    open fun needsTextDetections(interval: Double): VideoEffectDetectionsMode {
        return VideoEffectDetectionsMode.Off
    }

    open fun isEnabled(): Boolean {
        return true
    }

    open fun executeEarly(image: CIImage, info: VideoEffectInfo): CIImage {
        return image
    }

    open fun execute(image: CIImage, info: VideoEffectInfo): CIImage {
        if (!sceneVideoSource) {
            return image
        }
        return executeVideoSource(
            image,
            VideoEffectVideoSource(id = info.sceneVideoSourceId, isScene = true),
            info,
        )
    }

    open fun executeMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        if (!sceneVideoSource) {
            return image
        }
        return executeVideoSourceMetalPetal(
            image,
            VideoEffectVideoSource(id = info.sceneVideoSourceId, isScene = true),
            info,
        )
    }

    open fun executeVideoSource(
        image: CIImage,
        videoSource: VideoEffectVideoSource,
        info: VideoEffectInfo,
    ): CIImage {
        return image
    }

    open fun executeVideoSourceMetalPetal(
        image: MTIImage,
        videoSource: VideoEffectVideoSource,
        info: VideoEffectInfo,
    ): MTIImage {
        return image
    }

    open fun isMetalPetal(): Boolean {
        return false
    }

    open fun prepare(size: CGSize, info: VideoEffectInfo) {}

    open fun removed() {}

    open fun shouldRemove(): Boolean {
        return false
    }

    open fun applyEffectsResizeMirrorMove(
        image: CIImage,
        sceneWidget: SettingsSceneWidget,
        mirror: Boolean,
        backgroundImageExtent: CGRect,
        info: VideoEffectInfo,
    ): CIImage {
        val croppedImage = applyEarlyEffects(image, info).cropped(sceneWidget.layout.crop, mirror)
        val shape = WidgetShape(contentRegion = croppedImage.extent)
        for (effect in effects) {
            effect.modifyWidgetShape(shape)
        }
        shape.contentRegion = croppedImage.extent
        val placement = shape.placement(sceneWidget.layout, backgroundImageExtent.size)
        return shape.bordered(
            applyEffects(croppedImage.resized(placement.rect.size, mirror), info),
            placement,
        )
            .placed(placement.rect, backgroundImageExtent.size)
            .cropped(to = backgroundImageExtent)
    }

    open fun applyEffectsResizeMirrorMoveMetalPetal(
        image: MTIImage,
        sceneWidget: SettingsSceneWidget,
        mirror: Boolean,
        backgroundImage: MTIImage,
        info: VideoEffectInfo,
        widgetShape: WidgetShape? = null,
    ): MTIImage {
        val shape = widgetShape?.copy() ?: WidgetShape(contentRegion = image.extent)
        shape.crop(sceneWidget.layout.crop, mirror)
        val processedImage = applyEffectsMetalPetal(image, info)
        for (effect in effects) {
            effect.modifyWidgetShape(shape)
        }
        return processedImage.resizeMirrorMoveComposited(sceneWidget.layout, mirror, backgroundImage, shape)
    }

    open fun modifyWidgetShape(shape: WidgetShape) {}

    private fun applyEarlyEffects(image: CIImage, info: VideoEffectInfo): CIImage {
        var result = image
        for (effect in effects) {
            result = effect.executeEarly(result, info)
        }
        return result
    }

    private fun applyEffects(image: CIImage, info: VideoEffectInfo): CIImage {
        var result = image
        for (effect in effects) {
            result = effect.execute(result, info)
        }
        return result.cropped(to = result.extent.insetBy(dx = graphicsEpsilon, dy = graphicsEpsilon))
    }

    private fun applyEffectsMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        var result = image
        for (effect in effects) {
            result = effect.executeMetalPetal(result, info)
        }
        return result
    }
}
