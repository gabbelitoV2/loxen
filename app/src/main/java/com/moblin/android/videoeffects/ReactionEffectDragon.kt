package com.moblin.android.videoeffects

import android.graphics.Bitmap
import com.moblin.android.platform.coregraphics.CGColorSpaceCreateDeviceRGB
import com.moblin.android.platform.coregraphics.CGContext
import com.moblin.android.platform.coregraphics.CGImageAlphaInfo
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.vision.VNFaceObservation
import com.moblin.android.various.calcFaceAngle
import com.moblin.android.various.rotateFace
import com.moblin.android.various.rotatePoint
import com.moblin.android.various.stableBoundingBox
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.random.Random

const val reactionEffectDragonDuration = 6.0

data class ReactionEffectDragonMouth(
    val center: CGPoint,
    val width: Double,
    val height: Double,
    val direction: CGPoint,
    val faceWidth: Double,
    val intensity: Double,
    val ears: List<CGPoint>
)

private data class ReactionEffectDragonParticle(
    var position: CGPoint,
    var velocity: CGPoint,
    var age: Double,
    val lifetime: Double,
    val startRadius: Double,
    val endRadius: Double,
    val lift: Double
)

private data class ReactionEffectDragonColor(
    val red: Double,
    val green: Double,
    val blue: Double
)

private val fireColors = listOf(
    0.0 to ReactionEffectDragonColor(red = 1.0, green = 0.95, blue = 0.65),
    0.12 to ReactionEffectDragonColor(red = 1.0, green = 0.75, blue = 0.2),
    0.35 to ReactionEffectDragonColor(red = 1.0, green = 0.4, blue = 0.05),
    1.0 to ReactionEffectDragonColor(red = 0.6, green = 0.08, blue = 0.02)
)

private fun makeFireColor(progress: Double): ReactionEffectDragonColor {
    for (index in 1 until fireColors.size) {
        if (progress <= fireColors[index].first) {
            val (fromProgress, from) = fireColors[index - 1]
            val (toProgress, to) = fireColors[index]
            val factor = (progress - fromProgress) / (toProgress - fromProgress)
            return ReactionEffectDragonColor(
                red = from.red + (to.red - from.red) * factor,
                green = from.green + (to.green - from.green) * factor,
                blue = from.blue + (to.blue - from.blue) * factor
            )
        }
    }
    return fireColors.last().second
}

private fun makeGradient(color: ReactionEffectDragonColor): ReactionEffectDragonColor = color

private fun makeFireGradients(): List<ReactionEffectDragonColor> =
    (0 until 16).map { makeGradient(makeFireColor(it / 15.0)) }

private fun gradientAlpha(t: Double): Double {
    return if (t <= 0.5) {
        1.0 + (0.35 - 1.0) * (t / 0.5)
    } else {
        0.35 * (1.0 - (t - 0.5) / 0.5)
    }
}

private fun drawRadialGradient(
    context: CGContext,
    center: CGPoint,
    radius: Double,
    color: ReactionEffectDragonColor,
    alphaScale: Double,
    rect: CGRect,
    scaleX: Double,
    scaleY: Double
) {
    if (radius <= 0.0 || alphaScale <= 0.0) {
        return
    }
    val centerX = (center.x - rect.minX) * scaleX
    val centerY = (center.y - rect.minY) * scaleY
    val radiusX = radius * scaleX
    val radiusY = radius * scaleY
    val steps = 8
    for (step in steps downTo 1) {
        val t = step.toDouble() / steps.toDouble()
        val alpha = alphaScale * gradientAlpha(t)
        if (alpha <= 0.0) {
            continue
        }
        val rx = radiusX * t
        val ry = radiusY * t
        context.setFillColor(
            red = color.red,
            green = color.green,
            blue = color.blue,
            alpha = alpha
        )
        context.fillEllipse(
            CGRect(
                x = centerX - rx,
                y = centerY - ry,
                width = 2.0 * rx,
                height = 2.0 * ry
            )
        )
    }
    val rx = radiusX / steps
    val ry = radiusY / steps
    if (rx > 0.0 && ry > 0.0) {
        context.setFillColor(
            red = color.red,
            green = color.green,
            blue = color.blue,
            alpha = alphaScale
        )
        context.fillEllipse(
            CGRect(
                x = centerX - rx,
                y = centerY - ry,
                width = 2.0 * rx,
                height = 2.0 * ry
            )
        )
    }
}

private fun makeEars(detection: VNFaceObservation, imageSize: CGSize, down: CGPoint): List<CGPoint> {
    val faceContour = detection.landmarks?.faceContour?.pointsInImage(imageSize = imageSize) ?: return emptyList()
    val first = faceContour.firstOrNull() ?: return emptyList()
    val last = faceContour.lastOrNull() ?: return emptyList()
    if (faceContour.size <= 1) {
        return emptyList()
    }
    val outward = CGPoint(x = 0.08 * (first.x - last.x), y = 0.08 * (first.y - last.y))
    return listOf(
        CGPoint(x = first.x + outward.x + down.x, y = first.y + outward.y + down.y),
        CGPoint(x = last.x - outward.x + down.x, y = last.y - outward.y + down.y)
    )
}

private fun calcPolygonArea(points: List<CGPoint>): Double {
    var area = 0.0
    for (index in points.indices) {
        val from = points[index]
        val to = points[(index + 1) % points.size]
        area += from.x * to.y - to.x * from.y
    }
    return abs(area) / 2.0
}

private fun makeReactionEffectDragonMouth(
    detection: VNFaceObservation,
    imageSize: CGSize
): ReactionEffectDragonMouth? {
    val rotationAngle = detection.calcFaceAngle(imageSize = imageSize) ?: return null
    val faceBoundingBox = detection.stableBoundingBox(imageSize = imageSize, rotationAngle = rotationAngle) ?: return null
    val innerLips = detection.landmarks?.innerLips?.pointsInImage(imageSize = imageSize) ?: return null
    if (innerLips.size <= 2) {
        return null
    }
    if (faceBoundingBox.width <= 0.0) {
        return null
    }
    val rotatedInnerLips = rotateFace(allPoints = innerLips, rotationAngle = -rotationAngle)
    val minX = rotatedInnerLips.minOf { it.x }
    val maxX = rotatedInnerLips.maxOf { it.x }
    val width = maxX - minX
    if (width <= 0.0) {
        return null
    }
    val opening = calcPolygonArea(innerLips) / width / faceBoundingBox.width
    val intensity = minOf(maxOf((opening - 0.04) / 0.2, 0.0), 1.0)
    val center = CGPoint(
        x = innerLips.sumOf { it.x } / innerLips.size.toDouble(),
        y = innerLips.sumOf { it.y } / innerLips.size.toDouble()
    )
    val direction = rotatePoint(point = CGPoint(x = 0.0, y = -1.0), alpha = rotationAngle)
    val earsDown = CGPoint(
        x = 0.2 * faceBoundingBox.width * direction.x,
        y = 0.2 * faceBoundingBox.width * direction.y
    )
    return ReactionEffectDragonMouth(
        center = center,
        width = width,
        height = calcPolygonArea(innerLips) / width,
        direction = direction,
        faceWidth = faceBoundingBox.width,
        intensity = intensity,
        ears = makeEars(detection, imageSize, earsDown)
    )
}

private data class ReactionEffectDragonImage(
    val image: Bitmap,
    val rect: CGRect
)

class ReactionEffectDragon : ReactionEffectAnimation {
    private var particles: MutableList<ReactionEffectDragonParticle> = mutableListOf()
    private var smokeParticles: MutableList<ReactionEffectDragonParticle> = mutableListOf()
    private val gradients = makeFireGradients()
    private val smokeGradient = makeGradient(ReactionEffectDragonColor(red = 0.3, green = 0.3, blue = 0.32))
    private var basePresentationTimeStamp: Double? = null
    private var latestPresentationTimeStamp = 0.0
    private var done = false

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
        var mouths: List<ReactionEffectDragonMouth> = emptyList()
        if (presentationTimeStamp - basePresentationTimeStamp!! < reactionEffectDragonDuration) {
            mouths = detections.mapNotNull { makeReactionEffectDragonMouth(it, imageSize) }
        } else if (particles.isEmpty() && smokeParticles.isEmpty()) {
            done = true
        }
        step(timeDelta, mouths)
        val image = makeImage(imageSize) ?: return emptyList()
        return listOf(
            ReactionEffectSprite(
                image = ReactionEffectSpriteImage(image = image.image),
                rect = image.rect
            )
        )
    }

    fun step(timeDelta: Double, mouths: List<ReactionEffectDragonMouth>) {
        moveParticles(particles, timeDelta)
        moveParticles(smokeParticles, timeDelta)
        for (mouth in mouths) {
            if (mouth.ears.size == 2) {
                for ((ear, otherEar) in listOf(mouth.ears[0] to mouth.ears[1], mouth.ears[1] to mouth.ears[0])) {
                    val count = (45.0 * timeDelta + Random.nextDouble()).toInt()
                    for (i in 0 until count) {
                        if (smokeParticles.size >= 500) {
                            break
                        }
                        smokeParticles.add(makeSmokeParticle(mouth, ear, otherEar))
                    }
                }
            }
        }
        for (mouth in mouths) {
            if (mouth.intensity > 0.0) {
                val count = (280.0 * mouth.intensity * timeDelta + Random.nextDouble()).toInt()
                for (i in 0 until count) {
                    if (particles.size >= 450) {
                        break
                    }
                    val age = if (timeDelta > 0.0) Random.nextDouble(0.0, timeDelta) else 0.0
                    particles.add(makeParticle(mouth, age))
                }
            }
        }
    }

    private fun moveParticles(particles: MutableList<ReactionEffectDragonParticle>, timeDelta: Double) {
        val drag = exp(-1.5 * timeDelta)
        for (index in particles.indices) {
            var particle = particles[index]
            particle.age += timeDelta
            val velocityX = particle.velocity.x * drag
            val velocityY = particle.velocity.y * drag + particle.lift * timeDelta
            particle.velocity = CGPoint(x = velocityX, y = velocityY)
            val positionX = particle.position.x + velocityX * timeDelta
            val positionY = particle.position.y + velocityY * timeDelta
            particle.position = CGPoint(x = positionX, y = positionY)
            particles[index] = particle
        }
        particles.removeAll { it.age >= it.lifetime }
    }

    private fun makeSmokeParticle(
        mouth: ReactionEffectDragonMouth,
        ear: CGPoint,
        otherEar: CGPoint
    ): ReactionEffectDragonParticle {
        val distance = hypot(ear.x - otherEar.x, ear.y - otherEar.y)
        val outward = CGPoint(
            x = (ear.x - otherEar.x) / maxOf(distance, 1.0),
            y = (ear.y - otherEar.y) / maxOf(distance, 1.0)
        )
        val direction = rotatePoint(point = outward, alpha = Random.nextDouble(-0.4, 0.4))
        val speed = mouth.faceWidth * Random.nextDouble(0.8, 1.8)
        return ReactionEffectDragonParticle(
            position = ear,
            velocity = CGPoint(x = direction.x * speed, y = direction.y * speed),
            age = 0.0,
            lifetime = Random.nextDouble(1.2, 2.0),
            startRadius = mouth.faceWidth * 0.12,
            endRadius = mouth.faceWidth * Random.nextDouble(0.3, 0.5),
            lift = mouth.faceWidth * 1.2
        )
    }

    private fun makeParticle(
        mouth: ReactionEffectDragonMouth,
        age: Double
    ): ReactionEffectDragonParticle {
        val direction = rotatePoint(point = mouth.direction, alpha = Random.nextDouble(-0.6, 0.6))
        val speed = mouth.faceWidth * (3.0 + 7.0 * mouth.intensity) * Random.nextDouble(0.5, 1.0)
        val offset = mouth.width * Random.nextDouble(-0.45, 0.45)
        val depth = mouth.height * Random.nextDouble(-0.6, 0.3)
        val velocity = CGPoint(x = direction.x * speed, y = direction.y * speed)
        return ReactionEffectDragonParticle(
            position = CGPoint(
                x = mouth.center.x - mouth.direction.y * offset + mouth.direction.x * depth + velocity.x * age,
                y = mouth.center.y + mouth.direction.x * offset + mouth.direction.y * depth + velocity.y * age
            ),
            velocity = velocity,
            age = age,
            lifetime = (0.45 + 0.8 * mouth.intensity) * Random.nextDouble(0.6, 1.0),
            startRadius = mouth.width * Random.nextDouble(0.3, 0.5),
            endRadius = mouth.faceWidth * (0.4 + 0.8 * mouth.intensity) * Random.nextDouble(0.7, 1.0),
            lift = mouth.faceWidth * 4.0
        )
    }

    private fun calcRadius(particle: ReactionEffectDragonParticle): Double {
        val progress = particle.age / particle.lifetime
        return particle.startRadius + (particle.endRadius - particle.startRadius) * progress
    }

    private fun makeImage(imageSize: CGSize): ReactionEffectDragonImage? {
        var bounds = CGRect.nullRect
        for (particle in particles + smokeParticles) {
            val radius = calcRadius(particle)
            bounds = bounds.union(
                CGRect(
                    x = particle.position.x - radius,
                    y = particle.position.y - radius,
                    width = 2.0 * radius,
                    height = 2.0 * radius
                )
            )
        }
        val rect = bounds.intersection(CGRect(origin = CGPoint.zero, size = imageSize)).integral
        if (rect.isNull || rect.width <= 0.0 || rect.height <= 0.0) {
            return null
        }
        val scale = minOf(160.0 / maxOf(rect.width, rect.height), 1.0)
        val width = ceil(rect.width * scale)
        val height = ceil(rect.height * scale)
        val context = CGContext(
            data = null,
            width = width.toInt(),
            height = height.toInt(),
            bitsPerComponent = 8,
            bytesPerRow = 0,
            space = CGColorSpaceCreateDeviceRGB(),
            bitmapInfo = CGImageAlphaInfo.premultipliedLast.rawValue
        ) ?: return null
        val scaleX = width / rect.width
        val scaleY = height / rect.height
        for (particle in smokeParticles) {
            val progress = particle.age / particle.lifetime
            val alpha = 0.6 * minOf(progress * 20.0, 1.0) * (1.0 - progress)
            drawRadialGradient(
                context = context,
                center = particle.position,
                radius = calcRadius(particle),
                color = smokeGradient,
                alphaScale = alpha,
                rect = rect,
                scaleX = scaleX,
                scaleY = scaleY
            )
        }
        for (particle in particles) {
            val progress = particle.age / particle.lifetime
            val alpha = 0.9 * (1.0 - progress).pow(1.5)
            val gradientIndex = (progress * 15.0).toInt()
            drawRadialGradient(
                context = context,
                center = particle.position,
                radius = calcRadius(particle),
                color = gradients[gradientIndex],
                alphaScale = alpha,
                rect = rect,
                scaleX = scaleX,
                scaleY = scaleY
            )
        }
        val image = context.makeImage() ?: return null
        return ReactionEffectDragonImage(image = image, rect = rect)
    }
}
