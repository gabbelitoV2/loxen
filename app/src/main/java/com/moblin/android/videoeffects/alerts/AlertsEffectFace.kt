package com.moblin.android.videoeffects.alerts

import com.moblin.android.platform.coregraphics.CGAffineTransform
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.metalpetal.MTILayer
import com.moblin.android.platform.vision.VNFaceLandmarkRegion2D
import com.moblin.android.platform.vision.VNFaceObservation
import com.moblin.android.various.calcBoundingBox
import com.moblin.android.various.calcFaceAngle
import com.moblin.android.various.rotateFace
import com.moblin.android.various.rotatePoint
import com.moblin.android.various.stableBoundingBox
import com.moblin.android.various.settings.SettingsWidgetAlertFacePosition
import com.moblin.android.videoeffects.scaled
import com.moblin.android.videoeffects.translated

private const val alertsEffectBackgroundFaceImageWidth = 130.0
private const val alertsEffectBackgroundFaceImageHeight = 160.0

data class AlertsEffectBackgroundLandmarkRectangle private constructor(
    val topLeftX: Double,
    val topLeftY: Double,
    val bottomRightX: Double,
    val bottomRightY: Double,
) {
    fun width(): Double {
        return bottomRightX - topLeftX
    }

    fun height(): Double {
        return bottomRightY - topLeftY
    }

    companion object {
        operator fun invoke(
            topLeftX: Double,
            topLeftY: Double,
            bottomRightX: Double,
            bottomRightY: Double,
        ): AlertsEffectBackgroundLandmarkRectangle {
            return AlertsEffectBackgroundLandmarkRectangle(
                topLeftX = topLeftX / alertsEffectBackgroundFaceImageWidth,
                topLeftY = topLeftY / alertsEffectBackgroundFaceImageHeight,
                bottomRightX = bottomRightX / alertsEffectBackgroundFaceImageWidth,
                bottomRightY = bottomRightY / alertsEffectBackgroundFaceImageHeight,
            )
        }
    }
}

val alertsEffectBackgroundLeftEyeRectangle = AlertsEffectBackgroundLandmarkRectangle(
    topLeftX = 40.0,
    topLeftY = 89.0,
    bottomRightX = 62.0,
    bottomRightY = 103.0,
)
val alertsEffectBackgroundRightEyeRectangle = AlertsEffectBackgroundLandmarkRectangle(
    topLeftX = 72.0,
    topLeftY = 89.0,
    bottomRightX = 94.0,
    bottomRightY = 103.0,
)
val alertsEffectBackgroundMouthRectangle = AlertsEffectBackgroundLandmarkRectangle(
    topLeftX = 50.0,
    topLeftY = 120.0,
    bottomRightX = 82.0,
    bottomRightY = 130.0,
)
val alertsEffectBackgroundFaceRectangle = AlertsEffectBackgroundLandmarkRectangle(
    topLeftX = 25.0,
    topLeftY = 80.0,
    bottomRightX = 105.0,
    bottomRightY = 147.0,
)

enum class AlertsEffectFaceLandmark {
    face,
    leftEye,
    rightEye,
    mouth,
    nose,
}

data class AlertsEffectLandmarkSettings(
    val landmark: AlertsEffectFaceLandmark,
    val height: Double,
    val centerX: Double,
    val centerY: Double,
)

data class AlertsEffectFacePlacement(
    val center: CGPoint,
    val height: Double,
    val rotation: Double,
)

private fun isInRectangle(
    x: Double,
    y: Double,
    rectangle: AlertsEffectBackgroundLandmarkRectangle,
): Boolean {
    return x > rectangle.topLeftX && x < rectangle.bottomRightX && y > rectangle.topLeftY &&
        y < rectangle.bottomRightY
}

private fun calculateLandmark(facePosition: SettingsWidgetAlertFacePosition): AlertsEffectFaceLandmark {
    val centerX = facePosition.x + facePosition.width / 2
    val centerY = facePosition.y + facePosition.height / 2
    return if (isInRectangle(centerX, centerY, alertsEffectBackgroundLeftEyeRectangle)) {
        AlertsEffectFaceLandmark.leftEye
    } else if (isInRectangle(centerX, centerY, alertsEffectBackgroundRightEyeRectangle)) {
        AlertsEffectFaceLandmark.rightEye
    } else if (isInRectangle(centerX, centerY, alertsEffectBackgroundMouthRectangle)) {
        AlertsEffectFaceLandmark.mouth
    } else {
        AlertsEffectFaceLandmark.face
    }
}

fun calculateAlertsEffectLandmarkSettings(
    facePosition: SettingsWidgetAlertFacePosition,
): AlertsEffectLandmarkSettings {
    val landmark = calculateLandmark(facePosition)
    val centerX = facePosition.x + facePosition.width / 2
    val centerY = facePosition.y + facePosition.height / 2
    val landmarkRectangle: AlertsEffectBackgroundLandmarkRectangle = when (landmark) {
        AlertsEffectFaceLandmark.face, AlertsEffectFaceLandmark.nose ->
            alertsEffectBackgroundFaceRectangle
        AlertsEffectFaceLandmark.leftEye ->
            alertsEffectBackgroundLeftEyeRectangle
        AlertsEffectFaceLandmark.rightEye ->
            alertsEffectBackgroundRightEyeRectangle
        AlertsEffectFaceLandmark.mouth ->
            alertsEffectBackgroundMouthRectangle
    }
    val x = (centerX - landmarkRectangle.topLeftX) / landmarkRectangle.width()
    val y = (centerY - landmarkRectangle.topLeftY) / landmarkRectangle.height()
    val height = facePosition.height / alertsEffectBackgroundFaceRectangle.height()
    return AlertsEffectLandmarkSettings(
        landmark = landmark,
        height = height,
        centerX = x,
        centerY = y,
    )
}

private fun calcLandmarkBoundingBox(
    landmark: VNFaceLandmarkRegion2D?,
    imageSize: CGSize,
    rotationAngle: Double,
): CGRect? {
    if (landmark == null) {
        return null
    }
    val points = rotateFace(
        allPoints = landmark.pointsInImage(imageSize = imageSize),
        rotationAngle = -rotationAngle,
    )
    return calcBoundingBox(points = points)
}

fun calcAlertsEffectFacePlacement(
    detection: VNFaceObservation,
    imageSize: CGSize,
    landmarkSettings: AlertsEffectLandmarkSettings,
    heightFromWidth: Boolean = false,
): AlertsEffectFacePlacement? {
    val rotationAngle = detection.calcFaceAngle(imageSize = imageSize) ?: return null
    val faceBoundingBox = detection.stableBoundingBox(
        imageSize = imageSize,
        rotationAngle = rotationAngle,
    ) ?: return null
    val faceHeight = if (heightFromWidth) {
        faceBoundingBox.width * 1.2
    } else {
        faceBoundingBox.height
    }
    val height = faceHeight * landmarkSettings.height
    val center: CGPoint = when (landmarkSettings.landmark) {
        AlertsEffectFaceLandmark.face -> CGPoint(
            x = faceBoundingBox.minX + landmarkSettings.centerX * faceBoundingBox.width,
            y = faceBoundingBox.maxY - landmarkSettings.centerY * faceHeight,
        )
        AlertsEffectFaceLandmark.leftEye,
        AlertsEffectFaceLandmark.rightEye,
        AlertsEffectFaceLandmark.mouth,
        AlertsEffectFaceLandmark.nose,
        -> {
            val landmark = when (landmarkSettings.landmark) {
                AlertsEffectFaceLandmark.leftEye -> detection.landmarks?.leftEye
                AlertsEffectFaceLandmark.nose -> detection.landmarks?.nose
                AlertsEffectFaceLandmark.rightEye -> detection.landmarks?.rightEye
                else -> detection.landmarks?.outerLips
            }
            val boundingBox = calcLandmarkBoundingBox(landmark, imageSize, rotationAngle)
                ?: return null
            CGPoint(
                x = boundingBox.minX + landmarkSettings.centerX * boundingBox.width,
                y = boundingBox.minY - landmarkSettings.centerY * boundingBox.height,
            )
        }
    }
    return AlertsEffectFacePlacement(center = center, height = height, rotation = rotationAngle)
}

fun compositeAlertsEffectFaceImage(
    alertImage: CIImage,
    placement: AlertsEffectFacePlacement,
    image: CIImage,
): CIImage {
    val scale = placement.height / alertImage.extent.height
    val scaledImage = alertImage.scaled(x = scale, y = scale)
    val centerPoint = rotatePoint(
        point = CGPoint(
            x = placement.center.x - scaledImage.extent.midX,
            y = placement.center.y - scaledImage.extent.midY,
        ),
        alpha = placement.rotation,
    )
    return scaledImage
        .transformed(by = CGAffineTransform(rotationAngle = placement.rotation))
        .translated(x = centerPoint.x, y = centerPoint.y)
        .composited(over = image)
}

fun makeAlertsEffectFaceLayer(
    alertImage: MTIImage,
    imageSize: CGSize,
    placement: AlertsEffectFacePlacement,
): MTILayer {
    val scale = placement.height / alertImage.extent.height
    val size = CGSize(width = alertImage.extent.width * scale, height = placement.height)
    val centerPoint = rotatePoint(
        point = CGPoint(
            x = placement.center.x - size.width / 2,
            y = placement.center.y - size.height / 2,
        ),
        alpha = placement.rotation,
    )
    val rotatedCenter = rotatePoint(
        point = CGPoint(x = size.width / 2, y = size.height / 2),
        alpha = placement.rotation,
    )
    val center = CGPoint(x = rotatedCenter.x + centerPoint.x, y = rotatedCenter.y + centerPoint.y)
    return MTILayer(
        content = alertImage,
        position = CGPoint(x = center.x, y = imageSize.height - center.y),
        size = size,
        rotation = (-placement.rotation).toFloat(),
    )
}
