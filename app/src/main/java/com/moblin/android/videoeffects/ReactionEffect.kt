package com.moblin.android.videoeffects

import android.graphics.Bitmap
import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.media.haishinkit.media.video.VideoEffect
import com.moblin.android.media.haishinkit.media.video.VideoEffectDetectionsMode
import com.moblin.android.media.haishinkit.media.video.VideoEffectInfo
import com.moblin.android.media.haishinkit.media.video.VideoEffectVideoSource
import com.moblin.android.platform.Bundle
import com.moblin.android.platform.coregraphics.CGColorSpaceCreateDeviceRGB
import com.moblin.android.platform.coregraphics.CGContext
import com.moblin.android.platform.coregraphics.CGImageAlphaInfo
import com.moblin.android.platform.coregraphics.CGMutablePath
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTILayer
import com.moblin.android.platform.metalpetal.MTIMultilayerCompositingFilter
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.metalpetal.MTKTextureLoader
import com.moblin.android.platform.vision.VNFaceObservation
import com.moblin.android.various.calcBoundingBox
import com.moblin.android.various.settings.SettingsWidgetAlertFacePosition
import com.moblin.android.videoeffects.alerts.AlertsEffectBackgroundLandmarkRectangle
import com.moblin.android.videoeffects.alerts.AlertsEffectFaceLandmark
import com.moblin.android.videoeffects.alerts.AlertsEffectGifImage
import com.moblin.android.videoeffects.alerts.AlertsEffectLandmarkSettings
import com.moblin.android.videoeffects.alerts.alertsEffectBackgroundFaceRectangle
import com.moblin.android.videoeffects.alerts.alertsEffectBackgroundLeftEyeRectangle
import com.moblin.android.videoeffects.alerts.alertsEffectBackgroundMouthRectangle
import com.moblin.android.videoeffects.alerts.alertsEffectBackgroundRightEyeRectangle
import com.moblin.android.videoeffects.alerts.calcAlertsEffectFacePlacement
import com.moblin.android.videoeffects.alerts.calculateAlertsEffectLandmarkSettings
import com.moblin.android.videoeffects.alerts.compositeAlertsEffectFaceImage
import com.moblin.android.videoeffects.alerts.loadAlertsEffectGifImages
import com.moblin.android.videoeffects.alerts.makeAlertsEffectFaceLayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class ReactionEffectReaction {
    glasses,
    sparkle,
    pope,
    pizzaChef,
    clown,
    poop,
    dragon,
    megaCook,
    swarmIt,
}

class ReactionEffectSpriteImage(image: Bitmap) {
    private val source: Bitmap = image
    private var ciImage: CIImage? = null
    private var metalPetalImage: MTIImage? = null

    val width: Double
        get() = source.width.toDouble()

    val height: Double
        get() = source.height.toDouble()

    fun getCiImage(): CIImage {
        ciImage?.let { return it }
        val created = CIImage(cgImage = source)
        ciImage = created
        return created
    }

    fun getMetalPetalImage(): MTIImage {
        metalPetalImage?.let { return it }
        val created = MTIImage(
            cgImage = source,
            options = mapOf(MTKTextureLoader.Option.SRGB to false),
            isOpaque = false,
        )
        metalPetalImage = created
        return created
    }
}

data class ReactionEffectSprite(
    val image: ReactionEffectSpriteImage,
    val rect: CGRect,
)

interface ReactionEffectAnimation {
    fun isDone(): Boolean
    fun update(presentationTimeStamp: Double, detections: List<VNFaceObservation>, imageSize: CGSize): List<ReactionEffectSprite>
}

private data class ReactionEffectLayerDefinition(
    val imageName: String,
    val loopCount: Int,
    val landmarkSettings: AlertsEffectLandmarkSettings,
) {
    constructor(
        imageName: String,
        loopCount: Int,
        facePosition: SettingsWidgetAlertFacePosition,
    ) : this(
        imageName = imageName,
        loopCount = loopCount,
        landmarkSettings = calculateAlertsEffectLandmarkSettings(facePosition = facePosition),
    )
}

private data class ReactionEffectLayer(
    val images: ArrayDeque<AlertsEffectGifImage>,
    val landmarkSettings: AlertsEffectLandmarkSettings,
)

private data class ReactionEffectImage(
    val image: EffectImageCiImage,
    val landmarkSettings: AlertsEffectLandmarkSettings,
)

private fun makeFacePosition(x: Double, y: Double, width: Double, height: Double): SettingsWidgetAlertFacePosition {
    val facePosition = SettingsWidgetAlertFacePosition()
    facePosition.x = x
    facePosition.y = y
    facePosition.width = width
    facePosition.height = height
    return facePosition
}

private fun makeCenteredLayerDefinition(
    imageName: String,
    landmark: AlertsEffectBackgroundLandmarkRectangle,
    centerY: Double,
    height: Double,
): ReactionEffectLayerDefinition {
    val size = height * alertsEffectBackgroundFaceRectangle.height()
    val facePosition = makeFacePosition(
        x = (landmark.topLeftX + landmark.bottomRightX) / 2 - size / 2,
        y = landmark.topLeftY + centerY * landmark.height() - size / 2,
        width = size,
        height = size,
    )
    return ReactionEffectLayerDefinition(imageName = imageName, loopCount = 1, facePosition = facePosition)
}

private fun makeMegaCookHatLayerDefinition(): ReactionEffectLayerDefinition = makeCenteredLayerDefinition(
    imageName = "Mega cook hat",
    landmark = alertsEffectBackgroundFaceRectangle,
    centerY = -1.1,
    height = 2.16,
)

private fun makeLayerDefinitions(reaction: ReactionEffectReaction): List<ReactionEffectLayerDefinition> = when (reaction) {
    ReactionEffectReaction.glasses -> listOf(
        ReactionEffectLayerDefinition(
            imageName = "Sunglasses",
            loopCount = 3,
            facePosition = makeFacePosition(x = 0.24, y = 0.30, width = 0.49, height = 0.49),
        ),
    )
    ReactionEffectReaction.sparkle -> {
        val eye = alertsEffectBackgroundRightEyeRectangle
        listOf(
            ReactionEffectLayerDefinition(
                imageName = "White star",
                loopCount = 1,
                facePosition = makeFacePosition(
                    x = (eye.topLeftX + eye.bottomRightX) / 2 + 0.01,
                    y = eye.topLeftY + 0.03,
                    width = eye.width() * 0.8,
                    height = eye.height() * 0.8,
                ),
            ),
        )
    }
    ReactionEffectReaction.pope -> listOf(
        makeCenteredLayerDefinition(
            imageName = "Pope hat",
            landmark = alertsEffectBackgroundFaceRectangle,
            centerY = -1.0,
            height = 1.8,
        ),
    )
    ReactionEffectReaction.pizzaChef -> listOf(
        makeCenteredLayerDefinition(
            imageName = "Chef hat",
            landmark = alertsEffectBackgroundFaceRectangle,
            centerY = -0.85,
            height = 1.45,
        ),
        makeCenteredLayerDefinition(
            imageName = "Moustache",
            landmark = alertsEffectBackgroundMouthRectangle,
            centerY = 0.05,
            height = 0.3,
        ),
    )
    ReactionEffectReaction.clown -> listOf(
        makeCenteredLayerDefinition(
            imageName = "Clown left eye",
            landmark = alertsEffectBackgroundLeftEyeRectangle,
            centerY = 0.5,
            height = 0.6,
        ),
        makeCenteredLayerDefinition(
            imageName = "Clown right eye",
            landmark = alertsEffectBackgroundRightEyeRectangle,
            centerY = 0.5,
            height = 0.6,
        ),
        makeCenteredLayerDefinition(
            imageName = "Clown wig",
            landmark = alertsEffectBackgroundFaceRectangle,
            centerY = -0.45,
            height = 2.27,
        ),
        ReactionEffectLayerDefinition(
            imageName = "Clown nose",
            loopCount = 1,
            landmarkSettings = AlertsEffectLandmarkSettings(
                landmark = AlertsEffectFaceLandmark.nose,
                height = 0.3,
                centerX = 0.5,
                centerY = 0.58,
            ),
        ),
    )
    ReactionEffectReaction.poop -> listOf(
        makeCenteredLayerDefinition(
            imageName = "Poop",
            landmark = alertsEffectBackgroundFaceRectangle,
            centerY = -0.75,
            height = 1.21,
        ),
    )
    ReactionEffectReaction.dragon -> listOf(
        makeCenteredLayerDefinition(
            imageName = "Dragon horns",
            landmark = alertsEffectBackgroundFaceRectangle,
            centerY = -0.64,
            height = 0.94,
        ),
    )
    ReactionEffectReaction.megaCook -> listOf(makeMegaCookHatLayerDefinition())
    ReactionEffectReaction.swarmIt -> emptyList()
}

private fun calcAnimationDuration(reaction: ReactionEffectReaction): Double? = when (reaction) {
    ReactionEffectReaction.dragon -> reactionEffectDragonDuration
    ReactionEffectReaction.swarmIt -> reactionEffectSwarmItDuration
    else -> null
}

private fun loadLayer(definition: ReactionEffectLayerDefinition): ReactionEffectLayer? {
    val url = Bundle.url("Alerts.bundle/${definition.imageName}", "gif") ?: return null
    val images = loadAlertsEffectGifImages(url = url, loopCount = definition.loopCount)
    if (images.isEmpty()) {
        return null
    }
    return ReactionEffectLayer(images = images, landmarkSettings = definition.landmarkSettings)
}

private fun loadStillLayer(definition: ReactionEffectLayerDefinition, duration: Double): ReactionEffectLayer? {
    val url = Bundle.url("Alerts.bundle/${definition.imageName}", "png") ?: return null
    val image = CIImage(contentsOf = url) ?: return null
    return ReactionEffectLayer(
        images = ArrayDeque(
            listOf(
                AlertsEffectGifImage(
                    image = image.toEffectImage(isOpaque = false),
                    timeOffset = duration,
                ),
            ),
        ),
        landmarkSettings = definition.landmarkSettings,
    )
}

private fun addSmoothClosedPath(context: CGContext, points: List<CGPoint>) {
    if (points.size <= 2) {
        return
    }
    val path = CGMutablePath()
    path.move(to = points[0])
    for (index in points.indices) {
        val previous = points[(index + points.size - 1) % points.size]
        val from = points[index]
        val to = points[(index + 1) % points.size]
        val next = points[(index + 2) % points.size]
        path.addCurve(
            to = to,
            control1 = CGPoint(
                x = from.x + (to.x - previous.x) / 6.0,
                y = from.y + (to.y - previous.y) / 6.0,
            ),
            control2 = CGPoint(
                x = to.x - (next.x - from.x) / 6.0,
                y = to.y - (next.y - from.y) / 6.0,
            ),
        )
    }
    path.closeSubpath()
    context.addPath(path)
}

private fun makeMouthOpening(outerLips: List<CGPoint>, innerLips: List<CGPoint>): List<CGPoint> {
    val left = outerLips.minByOrNull { it.x } ?: return emptyList()
    val right = outerLips.maxByOrNull { it.x } ?: return emptyList()
    if (innerLips.isEmpty()) {
        return emptyList()
    }
    val length = hypot(right.x - left.x, right.y - left.y)
    if (length <= 0) {
        return emptyList()
    }
    val center = CGPoint(x = (left.x + right.x) / 2, y = (left.y + right.y) / 2)
    val axis = CGPoint(x = (right.x - left.x) / length, y = (right.y - left.y) / length)
    fun height(point: CGPoint): Double {
        return (point.y - center.y) * axis.x - (point.x - center.x) * axis.y
    }
    val top = innerLips.map { height(it) }.maxOrNull()!!
    val bottom = innerLips.map { height(it) }.minOrNull()!!
    val outerTop = outerLips.map { height(it) }.maxOrNull()!!
    val halfWidth = length / 2 - 0.65 * maxOf(outerTop - top, 0.0)
    if (halfWidth <= 0) {
        return emptyList()
    }
    fun makePoint(angle: Double, height: Double): CGPoint {
        val u = halfWidth * cos(angle)
        val v = height * sin(angle)
        return CGPoint(
            x = center.x + u * axis.x - v * axis.y,
            y = center.y + u * axis.y + v * axis.x,
        )
    }
    val angles = (0..12).map { it.toDouble() * PI / 12 }
    return angles.map { makePoint(it, top) } + angles.reversed().map { makePoint(it, bottom) }
}

private data class ReactionEffectLipstickColor(
    val red: Double,
    val green: Double,
    val blue: Double,
)

private val lipstickColors = listOf(
    ReactionEffectLipstickColor(red = 0.8, green = 0.04, blue = 0.12),
    ReactionEffectLipstickColor(red = 0.18, green = 0.37, blue = 0.75),
    ReactionEffectLipstickColor(red = 0.16, green = 0.49, blue = 0.39),
)

private data class ReactionEffectLipstickImage(
    val image: Bitmap,
    val rect: CGRect,
)

private fun makeLipstickImage(
    detection: VNFaceObservation,
    imageSize: CGSize,
    color: ReactionEffectLipstickColor,
): ReactionEffectLipstickImage? {
    val outerLips = detection.landmarks?.outerLips?.pointsInImage(imageSize = imageSize) ?: return null
    val boundingBox = calcBoundingBox(points = outerLips) ?: return null
    val rect = boundingBox
        .offsetBy(dx = 0.0, dy = -boundingBox.height)
        .insetBy(dx = -2.0, dy = -2.0)
        .integral
    if (rect.width <= 0 || rect.height <= 0) {
        return null
    }
    val scale = minOf(128.0 / rect.width, 1.0)
    val width = ceil(rect.width * scale)
    val height = ceil(rect.height * scale)
    val context = CGContext(
        data = null,
        width = width.toInt(),
        height = height.toInt(),
        bitsPerComponent = 8,
        bytesPerRow = 0,
        space = CGColorSpaceCreateDeviceRGB(),
        bitmapInfo = CGImageAlphaInfo.premultipliedLast.rawValue,
    ) ?: return null
    val scaleX = width / rect.width
    val scaleY = height / rect.height
    fun toContext(point: CGPoint): CGPoint = CGPoint(
        x = (point.x - rect.minX) * scaleX,
        y = (point.y - rect.minY) * scaleY,
    )
    val outerPoints = outerLips.map { toContext(it) }
    addSmoothClosedPath(context, outerPoints)
    val innerLips = detection.landmarks?.innerLips?.pointsInImage(imageSize = imageSize)
    if (innerLips != null) {
        val opening = makeMouthOpening(outerLips, innerLips)
        if (opening.isNotEmpty()) {
            fun signedArea(points: List<CGPoint>): Double {
                var area = 0.0
                for (index in points.indices) {
                    val a = points[index]
                    val b = points[(index + 1) % points.size]
                    area += a.x * b.y - b.x * a.y
                }
                return area / 2.0
            }
            var transformedOpening = opening.map { toContext(it) }
            if (signedArea(transformedOpening) * signedArea(outerPoints) > 0) {
                transformedOpening = transformedOpening.reversed()
            }
            val openingPath = CGMutablePath()
            openingPath.addLines(between = transformedOpening)
            openingPath.closeSubpath()
            context.addPath(openingPath)
        }
    }
    context.setFillColor(
        red = color.red,
        green = color.green,
        blue = color.blue,
        alpha = 0.8,
    )
    context.fillPath()
    val image = context.makeImage() ?: return null
    return ReactionEffectLipstickImage(image = image, rect = rect)
}

private fun sortFacesLeftToRight(detections: List<VNFaceObservation>): List<VNFaceObservation> =
    detections.sortedBy { it.boundingBox.minX }

class ReactionEffect : VideoEffect() {
    private var reactionsLayers: MutableMap<ReactionEffectReaction, List<ReactionEffectLayer>> = mutableMapOf()
    private var queue: ArrayDeque<ReactionEffectReaction> = ArrayDeque()
    private var current: ReactionEffectReaction? = null
    private var playingLayers: List<ReactionEffectLayer> = emptyList()
    private var playingLipstickColorOffset: Int? = null
    private var droneImages = ReactionEffectSwarmItDroneImages(facingRight = emptyList(), facingLeft = emptyList())
    private var swarmItDroneNames: MutableList<String> = mutableListOf()
    private var playingAnimation: ReactionEffectReaction? = null
    private var playingAnimationDuration = 0.0
    private var playingSwarmItDroneImages = ReactionEffectSwarmItDroneImages(facingRight = emptyList(), facingLeft = emptyList())
    private var playingSwarmItLabels: List<ReactionEffectSpriteImage> = emptyList()
    private var animationBasePresentationTimeStamp: Double? = null
    private var animations: MutableMap<VideoEffectVideoSource, ReactionEffectAnimation> = mutableMapOf()
    private var basePresentationTimeStamp: Double? = null
    private var images: List<ReactionEffectImage> = emptyList()

    init {
        CoroutineScope(Dispatchers.Default).launch {
            val loaded = mutableMapOf<ReactionEffectReaction, List<ReactionEffectLayer>>()
            for (reaction in ReactionEffectReaction.entries) {
                val definitions = makeLayerDefinitions(reaction = reaction)
                if (reaction == ReactionEffectReaction.dragon) {
                    loaded[reaction] = definitions.mapNotNull {
                        loadStillLayer(it, reactionEffectDragonDuration)
                    }
                } else {
                    loaded[reaction] = definitions.mapNotNull { loadLayer(it) }
                }
            }
            val loadedDroneImages = makeReactionEffectSwarmItDroneImages()
            CoroutineScope(Dispatchers.Main).launch {
                this@ReactionEffect.reactionsLayers = loaded
                this@ReactionEffect.droneImages = loadedDroneImages
            }
        }
    }

    fun play(reaction: ReactionEffectReaction) {
        if (current == reaction || queue.contains(reaction)) {
            return
        }
        queue.addLast(reaction)
        tryPlayNext()
    }

    fun playSwarmIt(droneNames: List<String>) {
        if (current != ReactionEffectReaction.swarmIt && !queue.contains(ReactionEffectReaction.swarmIt)) {
            swarmItDroneNames = droneNames.toMutableList()
        }
        play(reaction = ReactionEffectReaction.swarmIt)
    }

    private fun tryPlayNext() {
        if (current != null) {
            return
        }
        val reaction = queue.removeFirstOrNull() ?: return
        current = reaction
        val layers = (reactionsLayers[reaction] ?: emptyList()).map {
            it.copy(images = ArrayDeque(it.images))
        }
        val animationDuration = calcAnimationDuration(reaction)
        if (layers.isEmpty() && animationDuration == null) {
            completeCurrent()
            return
        }
        val lipstickColorOffset = if (reaction == ReactionEffectReaction.clown) {
            lipstickColors.indices.random()
        } else {
            null
        }
        val droneImages = this.droneImages
        val swarmItLabels: List<ReactionEffectSpriteImage>
        if (reaction == ReactionEffectReaction.swarmIt) {
            swarmItLabels = swarmItDroneNames.mapNotNull { makeReactionEffectSwarmItLabelImage(it) }
            swarmItDroneNames = mutableListOf()
        } else {
            swarmItLabels = emptyList()
        }
        processorPipelineQueue.launch {
            playingLayers = layers
            playingLipstickColorOffset = lipstickColorOffset
            playingAnimation = if (animationDuration != null) reaction else null
            playingAnimationDuration = animationDuration ?: 0.0
            playingSwarmItDroneImages = droneImages
            playingSwarmItLabels = swarmItLabels
            animationBasePresentationTimeStamp = null
            animations.clear()
            basePresentationTimeStamp = null
            images = emptyList()
        }
    }

    private fun completeCurrent() {
        current = null
        tryPlayNext()
    }

    override fun needsFaceDetections(interval: Double): VideoEffectDetectionsMode {
        return if (isPlaying()) {
            videoSourcesDetectionsMode()
        } else {
            VideoEffectDetectionsMode.Off
        }
    }

    override fun isEnabled(): Boolean = isPlaying()

    private fun isPlaying(): Boolean = playingLayers.isNotEmpty() || playingAnimation != null

    override fun execute(image: CIImage, info: VideoEffectInfo): CIImage {
        update(info.presentationTimeStamp / 1_000_000.0)
        return super.execute(image, info)
    }

    override fun executeMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        update(info.presentationTimeStamp / 1_000_000.0)
        return super.executeMetalPetal(image, info)
    }

    override fun executeVideoSource(
        image: CIImage,
        videoSource: VideoEffectVideoSource,
        info: VideoEffectInfo,
    ): CIImage {
        val presentationTimeStamp = info.presentationTimeStamp / 1_000_000.0
        val detections = sortFacesLeftToRight(info.faceDetections(videoSource.id) ?: emptyList())
        val sprites = getNextAnimationSprites(
            videoSource,
            presentationTimeStamp,
            detections,
            image.extent.size,
        )
        var outputImage = image
        detections.forEachIndexed { index, detection ->
            val offset = playingLipstickColorOffset
            if (offset != null) {
                val lipstick = makeLipstickImage(
                    detection,
                    image.extent.size,
                    lipstickColors[(offset + index) % lipstickColors.size],
                )
                if (lipstick != null) {
                    outputImage = CIImage(cgImage = lipstick.image)
                        .scaled(
                            x = lipstick.rect.width / lipstick.image.width.toDouble(),
                            y = lipstick.rect.height / lipstick.image.height.toDouble(),
                        )
                        .translated(x = lipstick.rect.minX, y = lipstick.rect.minY)
                        .composited(over = outputImage)
                }
            }
            for (reactionImage in images) {
                val placement = calcAlertsEffectFacePlacement(
                    detection = detection,
                    imageSize = image.extent.size,
                    landmarkSettings = reactionImage.landmarkSettings,
                    heightFromWidth = true,
                ) ?: continue
                outputImage = compositeAlertsEffectFaceImage(
                    reactionImage.image.getCiImage(),
                    placement,
                    outputImage,
                )
            }
        }
        for (sprite in sprites) {
            outputImage = sprite.image.getCiImage()
                .scaled(
                    x = sprite.rect.width / sprite.image.width,
                    y = sprite.rect.height / sprite.image.height,
                )
                .translated(x = sprite.rect.minX, y = sprite.rect.minY)
                .composited(over = outputImage)
        }
        return outputImage.cropped(to = image.extent)
    }

    override fun executeVideoSourceMetalPetal(
        image: MTIImage,
        videoSource: VideoEffectVideoSource,
        info: VideoEffectInfo,
    ): MTIImage {
        val presentationTimeStamp = info.presentationTimeStamp / 1_000_000.0
        val imageSize = image.extent.size
        val detections = sortFacesLeftToRight(info.faceDetections(videoSource.id) ?: emptyList())
        val sprites = getNextAnimationSprites(videoSource, presentationTimeStamp, detections, imageSize)
        val layers = mutableListOf<MTILayer>()
        detections.forEachIndexed { index, detection ->
            val offset = playingLipstickColorOffset
            if (offset != null) {
                val lipstick = makeLipstickImage(
                    detection,
                    imageSize,
                    lipstickColors[(offset + index) % lipstickColors.size],
                )
                if (lipstick != null) {
                    layers.add(
                        MTILayer(
                            content = MTIImage(
                                cgImage = lipstick.image,
                                options = mapOf(MTKTextureLoader.Option.SRGB to false),
                                isOpaque = false,
                            ),
                            position = CGPoint(x = lipstick.rect.midX, y = imageSize.height - lipstick.rect.midY),
                            size = lipstick.rect.size,
                            rotation = 0f,
                        ),
                    )
                }
            }
            for (reactionImage in images) {
                val placement = calcAlertsEffectFacePlacement(
                    detection = detection,
                    imageSize = imageSize,
                    landmarkSettings = reactionImage.landmarkSettings,
                    heightFromWidth = true,
                ) ?: continue
                layers.add(
                    makeAlertsEffectFaceLayer(
                        reactionImage.image.getMetalPetalImage(),
                        imageSize,
                        placement,
                    ),
                )
            }
        }
        for (sprite in sprites) {
            layers.add(
                MTILayer(
                    content = sprite.image.getMetalPetalImage(),
                    position = CGPoint(x = sprite.rect.midX, y = imageSize.height - sprite.rect.midY),
                    size = sprite.rect.size,
                    rotation = 0f,
                ),
            )
        }
        if (layers.isEmpty()) {
            return image
        }
        val filter = MTIMultilayerCompositingFilter()
        filter.inputBackgroundImage = image
        filter.layers = layers
        return filter.outputImage ?: image
    }

    private fun update(presentationTimeStamp: Double) {
        images = getNextImages(presentationTimeStamp)
        updateAnimation(presentationTimeStamp)
    }

    private fun updateAnimation(presentationTimeStamp: Double) {
        if (playingAnimation == null) {
            return
        }
        if (animationBasePresentationTimeStamp == null) {
            animationBasePresentationTimeStamp = presentationTimeStamp
        }
        if (presentationTimeStamp - animationBasePresentationTimeStamp!! < playingAnimationDuration + 2) {
            return
        }
        playingAnimation = null
        animations.clear()
        completeCurrentIfDone()
    }

    private fun makeAnimation(reaction: ReactionEffectReaction): ReactionEffectAnimation? = when (reaction) {
        ReactionEffectReaction.dragon -> ReactionEffectDragon()
        ReactionEffectReaction.swarmIt -> ReactionEffectSwarmIt(
            droneImages = playingSwarmItDroneImages,
            labels = playingSwarmItLabels,
        )
        else -> null
    }

    private fun getNextAnimationSprites(
        videoSource: VideoEffectVideoSource,
        presentationTimeStamp: Double,
        detections: List<VNFaceObservation>,
        imageSize: CGSize,
    ): List<ReactionEffectSprite> {
        val playingAnimation = this.playingAnimation ?: return emptyList()
        val animation = (animations[videoSource] ?: makeAnimation(playingAnimation)) ?: return emptyList()
        animations[videoSource] = animation
        if (animation.isDone()) {
            return emptyList()
        }
        return animation.update(presentationTimeStamp, detections, imageSize)
    }

    private fun getNextImages(presentationTimeStamp: Double): List<ReactionEffectImage> {
        if (playingLayers.isEmpty()) {
            return emptyList()
        }
        if (basePresentationTimeStamp == null) {
            basePresentationTimeStamp = presentationTimeStamp
        }
        val timeOffset = presentationTimeStamp - basePresentationTimeStamp!!
        val result = mutableListOf<ReactionEffectImage>()
        for (index in playingLayers.indices) {
            while (true) {
                val image = playingLayers[index].images.firstOrNull() ?: break
                if (timeOffset < image.timeOffset) {
                    break
                }
                playingLayers[index].images.removeFirst()
            }
            val image = playingLayers[index].images.firstOrNull()
            if (image != null) {
                result.add(
                    ReactionEffectImage(
                        image = image.image,
                        landmarkSettings = playingLayers[index].landmarkSettings,
                    ),
                )
            }
        }
        if (result.isEmpty()) {
            playingLayers = emptyList()
            completeCurrentIfDone()
        }
        return result
    }

    private fun completeCurrentIfDone() {
        if (playingLayers.isNotEmpty() || playingAnimation != null) {
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            completeCurrent()
        }
    }
}
