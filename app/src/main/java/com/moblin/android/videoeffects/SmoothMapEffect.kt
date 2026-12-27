package com.moblin.android.videoeffects

import android.location.Location
import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.media.haishinkit.media.video.VideoEffectInfo
import com.moblin.android.platform.Bundle
import com.moblin.android.platform.coregraphics.CGAffineTransform
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.mapkit.MKMapCamera
import com.moblin.android.platform.mapkit.MKMapSnapshotter
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.uikit.cgImage
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidgetMap
import com.moblin.android.various.utils.CLLocationCoordinate2D
import com.moblin.android.various.utils.translateMeters
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

private val smoothMapDistantPast: Instant = Instant.ofEpochSecond(-62135769600L)

private fun Instant.timeIntervalSince(other: Instant): Double =
    Duration.between(other, this).toNanos() / 1_000_000_000.0

private fun Instant.advancedBy(seconds: Double): Instant =
    plusNanos((seconds * 1_000_000_000.0).toLong())

private val Location.smoothCourse: Double
    get() = if (hasBearing()) bearing.toDouble() else -1.0

private val Location.smoothTimestamp: Instant
    get() = Instant.ofEpochMilli(time)

private fun makeLocation(latitude: Double, longitude: Double): Location =
    Location("").apply {
        this.latitude = latitude
        this.longitude = longitude
    }

private data class SmoothMapState(
    val latitude: Double,
    val longitude: Double,
    val course: Double,
    val speed: Double,
) {
    val coordinate: CLLocationCoordinate2D
        get() = CLLocationCoordinate2D(latitude = latitude, longitude = longitude)
}

private data class SmoothMapSnapshot(
    val snapshot: MKMapSnapshotter.Snapshot,
    val image: CIImage,
    val pixelsPerPoint: Double,
    val pixelsPerMeter: Double,
    val center: CLLocationCoordinate2D,
    val sideInMeters: Double,
    val heading: Double,
)

class SmoothMapEffect(widget: SettingsWidgetMap) : MapEffect(widget) {
    private val smoothWidget = widget.clone()
    private var smoothSceneWidget: SettingsSceneWidget? = null
    private var smoothNewLocations: ArrayDeque<Location> = ArrayDeque()
    private val smoothDot: EffectImageCgImage? = Bundle.image("MapDot")?.let { it.cgImage.toEffectImage() }
    private var target: Location? = null
    private var fromState: SmoothMapState? = null
    private var toState: SmoothMapState? = null
    private var segmentStart: Instant = smoothMapDistantPast
    private var segmentDuration: Double = 0.0
    private var zoomOutStart: Instant? = null
    private var currentSnapshot: SmoothMapSnapshot? = null
    private var smoothSnapshotter: MKMapSnapshotter? = null
    private var isSmoothSnapshotInProgress: Boolean = false
    private var latestSnapshotRequest: Instant = smoothMapDistantPast

    override fun zoomOutTemporarily() {
        processorPipelineQueue.launch {
            if (zoomOutStart == null) {
                zoomOutStart = Instant.now()
            }
        }
    }

    override fun setSceneWidget(sceneWidget: SettingsSceneWidget?) {
        processorPipelineQueue.launch {
            smoothSceneWidget = sceneWidget
        }
    }

    override fun updateLocation(location: Location) {
        processorPipelineQueue.launch {
            smoothNewLocations.addLast(location)
            if (smoothNewLocations.size > 10) {
                smoothNewLocations.removeFirst()
            }
        }
    }

    override fun execute(image: CIImage, info: VideoEffectInfo): CIImage {
        val sceneWidget = smoothSceneWidget ?: return image
        val mapWithDotImage = makeMapWithDot(sceneWidget = sceneWidget, size = image.extent.size) ?: return image
        return applyEffectsResizeMirrorMove(mapWithDotImage, sceneWidget, false, image.extent, info)
            .composited(over = image)
    }

    override fun executeMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        val sceneWidget = smoothSceneWidget ?: return image
        val mapWithDotImage = makeMapWithDot(sceneWidget = sceneWidget, size = image.extent.size) ?: return image
        return applyEffectsResizeMirrorMoveMetalPetal(
            MTIImage(ciImage = mapWithDotImage, isOpaque = true),
            sceneWidget,
            false,
            image,
            info,
        )
    }

    private fun makeMapWithDot(sceneWidget: SettingsSceneWidget, size: CGSize): CIImage? {
        val now = Instant.now()
        updateTarget(now = now)
        val state = interpolatedState(now = now) ?: return null
        val dot = smoothDot ?: return null
        val zoomOutFactor = currentZoomOutFactor(now = now)
        var distance = smoothWidget.size
        var dotOffsetInMeters = 0.0
        if (state.speed > 4 && zoomOutFactor == null) {
            distance += 150 * (state.speed - 4)
            if (!smoothWidget.northUp) {
                val halfMapSideLength = tan(PI / 12) * distance
                val maxDotOffsetFromCenter = halfMapSideLength / 2
                val k = maxDotOffsetFromCenter / (20 - 4)
                dotOffsetInMeters = minOf(k * (state.speed - 4), maxDotOffsetFromCenter)
            }
        }
        if (zoomOutFactor != null) {
            distance *= 5.0.pow(zoomOutFactor.toDouble())
        }
        val sideInMeters = 2 * tan(PI / 12) * distance
        val course = Math.toRadians(state.course)
        val visibleCenter = state.coordinate.translateMeters(
            x = sin(course) * dotOffsetInMeters,
            y = cos(course) * dotOffsetInMeters,
        )
        requestSnapshotIfNeeded(
            now = now,
            center = visibleCenter,
            sideInMeters = sideInMeters,
            heading = if (smoothWidget.northUp) 0.0 else state.course,
        )
        val snapshot = currentSnapshot ?: return null
        val imageHeight = snapshot.image.extent.height
        val imageWidth = snapshot.image.extent.width
        val centerPoint = snapshot.snapshot.point(`for` = visibleCenter)
        val centerX = centerPoint.x * snapshot.pixelsPerPoint
        val centerY = imageHeight - centerPoint.y * snapshot.pixelsPerPoint
        val dotPoint = snapshot.snapshot.point(`for` = state.coordinate)
        val dotX = dotPoint.x * snapshot.pixelsPerPoint
        val dotY = imageHeight - dotPoint.y * snapshot.pixelsPerPoint
        val rotation = if (smoothWidget.northUp)
            0.0
        else
            Math.toRadians(headingDifference(state.course, snapshot.heading))
        val available = minOf(minOf(centerX, imageWidth - centerX), minOf(centerY, imageHeight - centerY))
        val maximumSide = 2 * available / (abs(cos(rotation)) + abs(sin(rotation)))
        val sideInPixels = minOf(sideInMeters * snapshot.pixelsPerMeter, maximumSide)
        if (sideInPixels <= 1) {
            return null
        }
        val height = toPixels(sceneWidget.layout.size, size.height)
        val width = toPixels(sceneWidget.layout.size, size.width)
        val side = maxOf(40.0, minOf(height, width))
        val scale = side / sideInPixels
        val transform = CGAffineTransform(translationX = -centerX, y = -centerY)
            .concatenating(CGAffineTransform(rotationAngle = rotation))
            .concatenating(CGAffineTransform(scaleX = scale, y = scale))
            .concatenating(CGAffineTransform(translationX = side / 2, y = side / 2))
        val mapImage = snapshot.image
            .transformed(by = transform)
            .cropped(to = CGRect(x = 0.0, y = 0.0, width = side, height = side))
        val dotCenter = CGPoint(x = dotX, y = dotY).applying(transform)
        val dotImage = dot.getCiImage()
        return dotImage
            .translated(
                x = dotCenter.x - dotImage.extent.width / 2,
                y = dotCenter.y - dotImage.extent.height / 2,
            )
            .composited(over = mapImage)
    }

    private fun nextNewLocation(now: Instant): Location? {
        val delay = smoothWidget.delay
        return smoothNewLocations.lastOrNull { it.smoothTimestamp.advancedBy(delay) <= now }
            ?: smoothNewLocations.firstOrNull()
    }

    private fun updateTarget(now: Instant) {
        val location = nextNewLocation(now = now) ?: return
        val currentTarget = target
        if (currentTarget != null &&
            currentTarget.latitude == location.latitude &&
            currentTarget.longitude == location.longitude &&
            currentTarget.speed.toDouble() == location.speed.toDouble() &&
            currentTarget.smoothCourse == location.smoothCourse
        ) {
            return
        }
        val current = interpolatedState(now = now)
        val locationCourse = location.smoothCourse
        val next = SmoothMapState(
            latitude = location.latitude,
            longitude = location.longitude,
            course = if (locationCourse >= 0) locationCourse else (current?.course ?: 0.0),
            speed = maxOf(location.speed.toDouble(), 0.0),
        )
        if (current != null && currentTarget != null &&
            makeLocation(latitude = current.latitude, longitude = current.longitude)
                .distanceTo(location).toDouble() < 1000
        ) {
            fromState = current
            segmentDuration = minOf(maxOf(now.timeIntervalSince(segmentStart), 0.5), 2.0)
        } else {
            fromState = next
            segmentDuration = 0.0
        }
        toState = next
        segmentStart = now
        target = location
    }

    private fun interpolatedState(now: Instant): SmoothMapState? {
        val from = fromState ?: return null
        val to = toState ?: return null
        if (segmentDuration <= 0) {
            return to
        }
        val t = minOf(maxOf(now.timeIntervalSince(segmentStart) / segmentDuration, 0.0), 1.0)
        val courseDelta = (to.course - from.course + 540.0) % 360.0 - 180.0
        var course = from.course + courseDelta * t
        if (course < 0) {
            course += 360.0
        } else if (course >= 360.0) {
            course -= 360.0
        }
        return SmoothMapState(
            latitude = from.latitude + (to.latitude - from.latitude) * t,
            longitude = from.longitude + (to.longitude - from.longitude) * t,
            course = course,
            speed = from.speed + (to.speed - from.speed) * t,
        )
    }

    private fun currentZoomOutFactor(now: Instant): Int? {
        val start = zoomOutStart ?: return null
        val factor = 2 + now.timeIntervalSince(start).toInt()
        if (factor >= 10) {
            zoomOutStart = null
            return null
        }
        return factor
    }

    private fun headingDifference(heading: Double, otherHeading: Double): Double =
        (heading - otherHeading + 540.0) % 360.0 - 180.0

    private fun requestSnapshotIfNeeded(
        now: Instant,
        center: CLLocationCoordinate2D,
        sideInMeters: Double,
        heading: Double,
    ) {
        if (isSmoothSnapshotInProgress || now.timeIntervalSince(latestSnapshotRequest) <= 0.25) {
            return
        }
        val existing = currentSnapshot
        if (existing != null) {
            val ratio = sideInMeters / existing.sideInMeters
            val offset = makeLocation(latitude = center.latitude, longitude = center.longitude)
                .distanceTo(
                    makeLocation(latitude = existing.center.latitude, longitude = existing.center.longitude),
                ).toDouble()
            val headingDrift = abs(headingDifference(heading, existing.heading))
            if (!(ratio < 0.8 || ratio > 1.25 || offset > 0.4 * sideInMeters || headingDrift > 15.0)) {
                return
            }
        }
        val camera = MKMapCamera()
        camera.centerCoordinate = center
        camera.centerCoordinateDistance = 3 * sideInMeters / (2 * tan(PI / 12))
        camera.heading = heading
        camera.pitch = 0.0
        val options = MKMapSnapshotter.Options()
        options.camera = camera
        val size = CGSize(width = 768.0, height = 768.0)
        options.size = size
        val mapSnapshotter = MKMapSnapshotter(options = options)
        smoothSnapshotter = mapSnapshotter
        isSmoothSnapshotInProgress = true
        latestSnapshotRequest = now
        mapSnapshotter.start(with = null) { snapshot, error ->
            if (snapshot == null || error != null) {
                processorPipelineQueue.launch {
                    isSmoothSnapshotInProgress = false
                }
                return@start
            }
            val image = snapshot.image.cgImage
            val pixelsPerPoint = image.width.toDouble() / size.width
            val centerPoint = snapshot.point(`for` = center)
            val northPoint = snapshot.point(`for` = center.translateMeters(x = 0.0, y = 100.0))
            val pixelsPerMeter = hypot(centerPoint.x - northPoint.x, centerPoint.y - northPoint.y) / 100 *
                pixelsPerPoint
            val mapSnapshot = SmoothMapSnapshot(
                snapshot = snapshot,
                image = CIImage(cgImage = image),
                pixelsPerPoint = pixelsPerPoint,
                pixelsPerMeter = pixelsPerMeter,
                center = center,
                sideInMeters = sideInMeters,
                heading = heading,
            )
            processorPipelineQueue.launch {
                isSmoothSnapshotInProgress = false
                currentSnapshot = mapSnapshot
            }
        }
    }
}
