package com.moblin.android.videoeffects

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import com.moblin.android.platform.coregraphics.CGColor
import com.moblin.android.platform.coregraphics.CGColorSpaceCreateDeviceRGB
import com.moblin.android.platform.coregraphics.CGContext
import com.moblin.android.platform.coregraphics.CGImageAlphaInfo
import com.moblin.android.platform.coregraphics.CGMutablePath
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.uikit.UIGraphicsImageRenderer
import com.moblin.android.platform.uikit.UIGraphicsImageRendererFormat
import com.moblin.android.platform.uikit.cgImage
import com.moblin.android.platform.vision.VNFaceObservation
import com.moblin.android.various.calcFaceAngle
import com.moblin.android.various.rotatePoint
import com.moblin.android.various.stableBoundingBox
import java.text.BreakIterator
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

const val reactionEffectSwarmItDuration = 8.0
private const val numberOfDrones = 20
private const val spawnDuration = 3.0
private const val scatterDuration = 1.5
private const val droneImageWidth = 160
private const val droneImageHeight = 100

private data class ReactionEffectSwarmItDrone(
    val label: ReactionEffectSpriteImage?,
    val spawnTime: Double,
    val orbitRadius: Double,
    val phase: Double,
    val speed: Double,
    val bobPhase: Double
)

private data class ReactionEffectSwarmItHead(
    val center: CGPoint,
    val faceWidth: Double
)

data class ReactionEffectSwarmItDroneImages(
    val facingRight: List<ReactionEffectSpriteImage>,
    val facingLeft: List<ReactionEffectSpriteImage>
)

private fun drawRotor(context: CGContext, centerX: Double, bladeAngle: Double) {
    val disc = CGRect(x = centerX - 26.0, y = 72.0, width = 52.0, height = 8.0)
    context.setFillColor(red = 1.0, green = 1.0, blue = 1.0, alpha = 0.3)
    context.fillEllipse(disc)
    val bladeLength = 24.0 * abs(cos(bladeAngle))
    context.setStrokeColor(color = CGColor(red = 1.0, green = 1.0, blue = 1.0, alpha = 0.9))
    context.setLineWidth(4.0)
    context.move(to = CGPoint(x = centerX - bladeLength, y = 76.0))
    context.addLine(to = CGPoint(x = centerX + bladeLength, y = 76.0))
    context.strokePath()
}

private fun makeRoundedRectPath(rect: CGRect, cornerWidth: Double, cornerHeight: Double): CGMutablePath {
    val path = CGMutablePath()
    val rx = minOf(cornerWidth, rect.width / 2.0)
    val ry = minOf(cornerHeight, rect.height / 2.0)
    val x0 = rect.minX
    val y0 = rect.minY
    val x1 = rect.maxX
    val y1 = rect.maxY
    path.move(to = CGPoint(x = x0 + rx, y = y0))
    path.addLine(to = CGPoint(x = x1 - rx, y = y0))
    path.addQuadCurve(to = CGPoint(x = x1, y = y0 + ry), control = CGPoint(x = x1, y = y0))
    path.addLine(to = CGPoint(x = x1, y = y1 - ry))
    path.addQuadCurve(to = CGPoint(x = x1 - rx, y = y1), control = CGPoint(x = x1, y = y1))
    path.addLine(to = CGPoint(x = x0 + rx, y = y1))
    path.addQuadCurve(to = CGPoint(x = x0, y = y1 - ry), control = CGPoint(x = x0, y = y1))
    path.addLine(to = CGPoint(x = x0, y = y0 + ry))
    path.addQuadCurve(to = CGPoint(x = x0 + rx, y = y0), control = CGPoint(x = x0, y = y0))
    path.closeSubpath()
    return path
}

private fun drawDrone(context: CGContext, bladeAngle: Double) {
    context.setStrokeColor(color = CGColor(red = 0.45, green = 0.45, blue = 0.5, alpha = 1.0))
    context.setLineWidth(4.0)
    context.move(to = CGPoint(x = 64, y = 40))
    context.addLine(to = CGPoint(x = 58, y = 14))
    context.move(to = CGPoint(x = 92, y = 40))
    context.addLine(to = CGPoint(x = 98, y = 14))
    context.move(to = CGPoint(x = 46, y = 14))
    context.addLine(to = CGPoint(x = 70, y = 14))
    context.move(to = CGPoint(x = 86, y = 14))
    context.addLine(to = CGPoint(x = 110, y = 14))
    context.strokePath()
    context.setFillColor(red = 0.25, green = 0.25, blue = 0.28, alpha = 1.0)
    context.fill(CGRect(x = 22, y = 54, width = 116, height = 7))
    context.fill(CGRect(x = 26, y = 61, width = 8, height = 12))
    context.fill(CGRect(x = 126, y = 61, width = 8, height = 12))
    drawRotor(context, 30.0, bladeAngle)
    drawRotor(context, 130.0, bladeAngle + PI / 2.0)
    val body = makeRoundedRectPath(CGRect(x = 50, y = 38, width = 60, height = 26), 10.0, 10.0)
    context.addPath(body)
    context.setFillColor(red = 0.15, green = 0.15, blue = 0.18, alpha = 1.0)
    context.fillPath()
    context.addPath(body)
    context.setStrokeColor(color = CGColor(red = 0.6, green = 0.6, blue = 0.65, alpha = 1.0))
    context.setLineWidth(3.0)
    context.strokePath()
    context.setFillColor(red = 0.1, green = 0.1, blue = 0.12, alpha = 1.0)
    context.fillEllipse(CGRect(x = 98, y = 30, width = 16, height = 16))
    context.setFillColor(red = 0.2, green = 0.9, blue = 1.0, alpha = 1.0)
    context.fillEllipse(CGRect(x = 104, y = 34, width = 8, height = 8))
    context.fillEllipse(CGRect(x = 56, y = 47, width = 6, height = 6))
}

private fun flipHorizontally(bitmap: Bitmap): Bitmap {
    val matrix = Matrix()
    matrix.setScale(-1f, 1f)
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, false)
}

private fun makeDroneImages(facingLeft: Boolean): List<ReactionEffectSpriteImage> {
    return listOf(0.0, 45.0, 90.0, 135.0).mapNotNull { degrees ->
        val context = CGContext(
            data = null,
            width = droneImageWidth,
            height = droneImageHeight,
            bitsPerComponent = 8,
            bytesPerRow = 0,
            space = CGColorSpaceCreateDeviceRGB(),
            bitmapInfo = CGImageAlphaInfo.premultipliedLast.rawValue
        ) ?: return@mapNotNull null
        drawDrone(context, degrees * PI / 180.0)
        val image = context.makeImage() ?: return@mapNotNull null
        val result = if (facingLeft) flipHorizontally(image) else image
        ReactionEffectSpriteImage(image = result)
    }
}

fun makeReactionEffectSwarmItDroneImages(): ReactionEffectSwarmItDroneImages {
    return ReactionEffectSwarmItDroneImages(
        facingRight = makeDroneImages(facingLeft = false),
        facingLeft = makeDroneImages(facingLeft = true)
    )
}

private fun graphemeCount(value: String): Int {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(value)
    iterator.first()
    var count = 0
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        count += 1
        end = iterator.next()
    }
    return count
}

private fun graphemePrefix(value: String, count: Int): String {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(value)
    var start = iterator.first()
    var end = iterator.next()
    var index = 0
    while (end != BreakIterator.DONE && index < count) {
        start = end
        end = iterator.next()
        index += 1
    }
    return value.substring(0, start)
}

fun makeReactionEffectSwarmItLabelImage(name: String): ReactionEffectSpriteImage? {
    val text = if (graphemeCount(name) > 16) graphemePrefix(name, 15) + "…" else name
    val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    outlinePaint.typeface = Typeface.DEFAULT_BOLD
    outlinePaint.textSize = 64f
    outlinePaint.color = android.graphics.Color.BLACK
    outlinePaint.style = Paint.Style.STROKE
    outlinePaint.strokeWidth = 64f * 14f / 100f
    outlinePaint.strokeJoin = Paint.Join.ROUND
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    fillPaint.typeface = Typeface.DEFAULT_BOLD
    fillPaint.textSize = 64f
    fillPaint.color = android.graphics.Color.WHITE
    fillPaint.style = Paint.Style.FILL
    val textWidth = fillPaint.measureText(text).toDouble()
    val metrics = fillPaint.fontMetrics
    val textHeight = (metrics.bottom - metrics.top).toDouble()
    if (textWidth <= 0.0 || textHeight <= 0.0) {
        return null
    }
    val format = UIGraphicsImageRendererFormat()
    format.scale = 1f
    format.opaque = false
    val renderer = UIGraphicsImageRenderer(
        size = CGSize(width = ceil(textWidth) + 12.0, height = ceil(textHeight) + 12.0),
        format = format
    )
    val image = renderer.image { context ->
        val canvas = context.cgContext
        val fm = fillPaint.fontMetrics
        val baseline = 6f - fm.ascent
        canvas.drawText(text, 6f, baseline, outlinePaint)
        canvas.drawText(text, 6f, baseline, fillPaint)
    }
    val cgImage = image.cgImage
    return ReactionEffectSpriteImage(image = cgImage)
}

private fun makeHead(detection: VNFaceObservation, imageSize: CGSize): ReactionEffectSwarmItHead? {
    val rotationAngle = detection.calcFaceAngle(imageSize = imageSize) ?: return null
    val faceBoundingBox = detection.stableBoundingBox(
        imageSize = imageSize,
        rotationAngle = rotationAngle
    ) ?: return null
    if (faceBoundingBox.width <= 0.0) {
        return null
    }
    val center = CGPoint(
        x = faceBoundingBox.midX,
        y = faceBoundingBox.midY + 0.35 * faceBoundingBox.width
    )
    return ReactionEffectSwarmItHead(
        center = rotatePoint(point = center, alpha = rotationAngle),
        faceWidth = faceBoundingBox.width
    )
}

class ReactionEffectSwarmIt(
    private val droneImages: ReactionEffectSwarmItDroneImages,
    labels: List<ReactionEffectSpriteImage>
) : ReactionEffectAnimation {
    private val drones: List<ReactionEffectSwarmItDrone>
    private var head: ReactionEffectSwarmItHead? = null
    private var basePresentationTimeStamp: Double? = null
    private var latestPresentationTimeStamp = 0.0
    private var frameNumber = 0
    private var done = false

    init {
        val limitedLabels = labels.take(numberOfDrones)
        val labelsBySlot = mutableMapOf<Int, ReactionEffectSpriteImage>()
        limitedLabels.forEachIndexed { index, label ->
            labelsBySlot[index * numberOfDrones / limitedLabels.size] = label
        }
        drones = (0 until numberOfDrones).map { index ->
            val slot = index * 7 % numberOfDrones
            ReactionEffectSwarmItDrone(
                label = labelsBySlot[slot],
                spawnTime = spawnDuration * index.toDouble() / numberOfDrones.toDouble(),
                orbitRadius = Random.nextDouble(1.1, 1.9),
                phase = 2.0 * PI * slot.toDouble() / numberOfDrones.toDouble() + Random.nextDouble(-0.1, 0.1),
                speed = Random.nextDouble(0.92, 1.08),
                bobPhase = Random.nextDouble(0.0, 2.0 * PI)
            )
        }
    }

    override fun isDone(): Boolean = done

    override fun update(
        presentationTimeStamp: Double,
        detections: List<VNFaceObservation>,
        imageSize: CGSize
    ): List<ReactionEffectSprite> {
        if (basePresentationTimeStamp == null) {
            basePresentationTimeStamp = presentationTimeStamp
            latestPresentationTimeStamp = presentationTimeStamp
        }
        val timeDelta = minOf(maxOf(presentationTimeStamp - latestPresentationTimeStamp, 0.0), 0.1)
        latestPresentationTimeStamp = presentationTimeStamp
        frameNumber += 1
        val elapsed = presentationTimeStamp - basePresentationTimeStamp!!
        if (elapsed >= reactionEffectSwarmItDuration) {
            done = true
            return emptyList()
        }
        updateHead(detections, imageSize, timeDelta)
        val head = this.head ?: return emptyList()
        if (droneImages.facingRight.isEmpty() || droneImages.facingLeft.isEmpty()) {
            return emptyList()
        }
        val droneWidth = maxOf(0.55 * head.faceWidth, 0.1 * imageSize.height)
        val labelHeight = maxOf(0.17 * head.faceWidth, 0.032 * imageSize.height)
        val sprites = mutableListOf<ReactionEffectSprite>()
        for (drone in drones) {
            val center = calcDroneCenter(drone, head, elapsed) ?: continue
            val nextCenter = calcDroneCenter(drone, head, elapsed + 0.05) ?: continue
            val images = if (nextCenter.x < center.x) droneImages.facingLeft else droneImages.facingRight
            val spawnScale = minOf((elapsed - drone.spawnTime) / 0.3, 1.0)
            val width = droneWidth * spawnScale
            val height = width * droneImageHeight.toDouble() / droneImageWidth.toDouble()
            val droneRect = CGRect(
                x = center.x - width / 2.0,
                y = center.y - height / 2.0,
                width = width,
                height = height
            )
            sprites.add(ReactionEffectSprite(image = images[frameNumber % images.size], rect = droneRect))
            val label = drone.label
            if (label != null) {
                val scaledLabelHeight = labelHeight * spawnScale
                val labelWidth = scaledLabelHeight * label.width / label.height
                sprites.add(
                    ReactionEffectSprite(
                        image = label,
                        rect = CGRect(
                            x = center.x - labelWidth / 2.0,
                            y = droneRect.minY - scaledLabelHeight,
                            width = labelWidth,
                            height = scaledLabelHeight
                        )
                    )
                )
            }
        }
        return sprites
    }

    private fun updateHead(
        detections: List<VNFaceObservation>,
        imageSize: CGSize,
        timeDelta: Double
    ) {
        val newHead = detections.mapNotNull { makeHead(it, imageSize) }
            .maxByOrNull { it.faceWidth } ?: return
        val oldHead = head
        if (oldHead == null) {
            head = newHead
            return
        }
        val centerFactor = 1.0 - exp(-timeDelta / 0.1)
        val faceWidthFactor = 1.0 - exp(-timeDelta / 0.5)
        head = ReactionEffectSwarmItHead(
            center = CGPoint(
                x = oldHead.center.x + centerFactor * (newHead.center.x - oldHead.center.x),
                y = oldHead.center.y + centerFactor * (newHead.center.y - oldHead.center.y)
            ),
            faceWidth = oldHead.faceWidth + faceWidthFactor * (newHead.faceWidth - oldHead.faceWidth)
        )
    }

    private fun calcDroneCenter(
        drone: ReactionEffectSwarmItDrone,
        head: ReactionEffectSwarmItHead,
        elapsed: Double
    ): CGPoint? {
        val age = elapsed - drone.spawnTime
        if (age < 0.0) {
            return null
        }
        val startSpeed = 0.8
        val endSpeed = 3.0
        val angle = drone.phase + drone.speed * (
            startSpeed * age + (endSpeed - startSpeed) * age * age /
                (2.0 * reactionEffectSwarmItDuration)
            )
        val scatterProgress = maxOf(
            elapsed - (reactionEffectSwarmItDuration - scatterDuration),
            0.0
        ) / scatterDuration
        val radius = head.faceWidth * (drone.orbitRadius + 6.0 * scatterProgress * scatterProgress)
        val bob = 0.08 * head.faceWidth * sin(2.0 * elapsed + drone.bobPhase)
        return CGPoint(
            x = head.center.x + radius * cos(angle),
            y = head.center.y + 0.75 * radius * sin(angle) + bob
        )
    }
}
