package com.moblin.android.videoeffects

import android.graphics.Bitmap
import com.moblin.android.platform.coregraphics.CGAffineTransform
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTIAlphaType
import com.moblin.android.platform.metalpetal.MTIColor
import com.moblin.android.platform.metalpetal.MTICornerRadius
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.metalpetal.MTILayer
import com.moblin.android.platform.metalpetal.MTIMultilayerCompositingFilter
import com.moblin.android.platform.video.CVPixelBuffer
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import kotlin.math.ceil
import kotlin.math.floor

@Volatile
var highQualityDownsampling = false

fun toPixels(percentage: Double, total: Double): Double = (percentage * total) / 100

interface EffectImage {
    fun getCiImage(): CIImage
    fun getMetalPetalImage(): MTIImage
}

class EffectImageCgImage(image: Bitmap) : EffectImage {
    private val source: Bitmap = image
    private var ciImage: CIImage? = null
    private var metalPetalImage: MTIImage? = null

    val size: CGSize
        get() = CGSize(width = source.width, height = source.height)

    override fun getCiImage(): CIImage {
        val cached = ciImage
        if (cached != null) {
            return cached
        }
        val created = CIImage(cgImage = source)
        ciImage = created
        return created
    }

    override fun getMetalPetalImage(): MTIImage {
        val cached = metalPetalImage
        if (cached != null) {
            return cached
        }
        val created = MTIImage(cgImage = source)
        metalPetalImage = created
        return created
    }
}

class EffectImageCiImage(image: CIImage, private val isOpaque: Boolean) : EffectImage {
    private val source: CIImage = image
    private var metalPetalImage: MTIImage? = null

    override fun getCiImage(): CIImage = source

    override fun getMetalPetalImage(): MTIImage {
        val cached = metalPetalImage
        if (cached != null) {
            return cached
        }
        val created = MTIImage(ciImage = source, isOpaque = isOpaque)
        metalPetalImage = created
        return created
    }
}

class EffectImagePixelBuffer(pixelBuffer: CVPixelBuffer) : EffectImage {
    private val source: CVPixelBuffer = pixelBuffer
    private var ciImage: CIImage? = null
    private var metalPetalImage: MTIImage? = null

    override fun getCiImage(): CIImage {
        val cached = ciImage
        if (cached != null) {
            return cached
        }
        val created = CIImage(cvPixelBuffer = source)
        ciImage = created
        return created
    }

    override fun getMetalPetalImage(): MTIImage {
        val cached = metalPetalImage
        if (cached != null) {
            return cached
        }
        val created = MTIImage(cvPixelBuffer = source, alphaType = MTIAlphaType.premultiplied)
        metalPetalImage = created
        return created
    }
}

fun CIImage.toEffectImage(isOpaque: Boolean): EffectImageCiImage = EffectImageCiImage(image = this, isOpaque = isOpaque)

fun Bitmap.toEffectImage(): EffectImageCgImage = EffectImageCgImage(image = this)

fun layoutScale(layout: SettingsWidgetLayout, size: CGSize, streamSize: CGSize): Double =
    minOf(toPixels(layout.size, streamSize.width) / size.width,
        toPixels(layout.size, streamSize.height) / size.height)

private fun layoutOffset(offset: Double,
                         size: Double,
                         streamSize: Double,
                         isCenter: Boolean,
                         isNear: Boolean): Double {
    return if (isCenter) {
        (streamSize - size) / 2 + toPixels(offset, streamSize)
    } else if (isNear) {
        toPixels(offset, streamSize)
    } else {
        streamSize - toPixels(offset, streamSize) - size
    }
}

fun layoutPosition(layout: SettingsWidgetLayout, size: CGSize, streamSize: CGSize): CGPoint {
    val alignment = layout.alignment
    return CGPoint(x = layoutOffset(layout.x,
            size.width,
            streamSize.width,
            alignment.isHorizontalCenter(),
            alignment.isLeft()),
        y = layoutOffset(layout.y,
            size.height,
            streamSize.height,
            alignment.isVerticalCenter(),
            alignment.isTop()))
}

private fun swiftRounded(value: Double): Double =
    if (value >= 0) floor(value + 0.5) else ceil(value - 0.5)

fun snapToPixels(rect: CGRect): CGRect {
    val minX = swiftRounded(rect.minX)
    val minY = swiftRounded(rect.minY)
    return CGRect(x = minX,
        y = minY,
        width = maxOf(swiftRounded(rect.maxX) - minX, 1.0),
        height = maxOf(swiftRounded(rect.maxY) - minY, 1.0))
}

fun layoutRect(layout: SettingsWidgetLayout, size: CGSize, streamSize: CGSize): CGRect =
    snapToPixels(CGRect(origin = layoutPosition(layout, size, streamSize), size = size))

fun layoutCenter(layout: SettingsWidgetLayout, size: CGSize, streamSize: CGSize): CGPoint {
    val position = layoutPosition(layout = layout, size = size, streamSize = streamSize)
    return CGPoint(x = position.x + size.width / 2, y = position.y + size.height / 2)
}

fun MTIImage.moveComposited(layout: SettingsWidgetLayout, backgroundImage: MTIImage): MTIImage {
    return composited(layout = layout,
        mirror = false,
        backgroundImage = backgroundImage,
        shape = WidgetShape(contentRegion = extent),
        resize = false)
}

fun MTIImage.positionComposited(position: CGPoint, backgroundImage: MTIImage, size: CGSize? = null): MTIImage {
    val filter = MTIMultilayerCompositingFilter()
    filter.inputBackgroundImage = backgroundImage
    filter.layers = listOf(
        MTILayer(content = this, position = position, size = size),
    )
    return filter.outputImage ?: backgroundImage
}

fun MTIImage.resizeMirrorMoveComposited(layout: SettingsWidgetLayout, mirror: Boolean, backgroundImage: MTIImage, shape: WidgetShape): MTIImage {
    return composited(layout = layout, mirror = mirror, backgroundImage = backgroundImage, shape = shape, resize = true)
}

private fun MTIImage.composited(layout: SettingsWidgetLayout,
                               mirror: Boolean,
                               backgroundImage: MTIImage,
                               shape: WidgetShape,
                               resize: Boolean): MTIImage {
    val placement = shape.placement(layout, backgroundImage.extent.size, resize)
    val rotation = shape.rotationRadians().toFloat()
    val layers = mutableListOf<MTILayer>()
    if (placement.borderWidth > 0) {
        layers.add(MTILayer(content = MTIImage.white,
            position = placement.center,
            size = placement.borderSize,
            rotation = rotation,
            cornerRadius = MTICornerRadius(shape.cornerRadiusPixels(placement.borderSize)),
            tintColor = MTIColor(red = shape.borderColor.red.toFloat(),
                green = shape.borderColor.green.toFloat(),
                blue = shape.borderColor.blue.toFloat(),
                alpha = shape.borderColor.alpha.toFloat())))
    }
    layers.add(MTILayer(content = this,
        contentRegion = shape.visibleContentRegion(placement),
        contentFlipOptions = if (mirror) shape.mirrorFlipOptions() else MTILayer.FlipOptions.donotFlip,
        position = placement.center,
        size = placement.size,
        rotation = rotation,
        cornerRadius = MTICornerRadius(shape.contentCornerRadiusPixels(placement))))
    val filter = MTIMultilayerCompositingFilter()
    filter.inputBackgroundImage = backgroundImage
    filter.layers = layers
    return filter.outputImage ?: backgroundImage
}

fun CIImage.resized(to: CGSize, mirror: Boolean): CIImage {
    val scaleX = to.width / extent.width
    val scaleY = to.height / extent.height
    val image = translated(x = -extent.minX, y = -extent.minY).clampedToExtent()
    val scaledImage = if (mirror) {
        image.scaled(x = -scaleX, y = scaleY).translated(x = to.width, y = 0.0)
    } else {
        image.scaled(x = scaleX, y = scaleY)
    }
    return scaledImage.cropped(to = CGRect(origin = CGPoint.zero, size = to))
}

fun CIImage.cropped(crop: SettingsWidgetLayoutCrop, mirror: Boolean): CIImage {
    if (crop.isFull()) {
        return this
    }
    val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = extent.size))
    shape.crop(crop, mirror)
    val region = shape.contentRegion
    val y = extent.height - region.maxY
    return translated(x = -extent.minX, y = -extent.minY)
        .cropped(to = CGRect(x = region.minX, y = y, width = region.width, height = region.height))
        .translated(x = -region.minX, y = -y)
}

fun CIImage.placed(`in`: CGRect, streamSize: CGSize): CIImage =
    translated(x = swiftRounded(`in`.midX - extent.midX),
        y = swiftRounded(streamSize.height - `in`.midY - extent.midY))

fun CIImage.resizeMirrorMove(layout: SettingsWidgetLayout, streamSize: CGSize, mirror: Boolean): CIImage {
    val placement = WidgetShape(contentRegion = extent).placement(layout, streamSize)
    return resized(to = placement.rect.size, mirror = mirror).placed(`in` = placement.rect, streamSize = streamSize)
}

fun CIImage.move(layout: SettingsWidgetLayout, streamSize: CGSize): CIImage =
    placed(`in` = layoutRect(layout, extent.size, streamSize), streamSize = streamSize)

fun CIImage.translated(x: Double, y: Double): CIImage = transformed(by = CGAffineTransform(translationX = x, y = y))

fun CIImage.scaled(x: Double, y: Double): CIImage = transformed(by = CGAffineTransform(scaleX = x, y = y), highQualityDownsample = highQualityDownsampling)

fun CIImage.scaledTo(size: CGSize): CIImage {
    val scaleX = size.width / extent.width
    val scaleY = size.height / extent.height
    val scale = minOf(scaleX, scaleY)
    return scaled(x = scale, y = scale)
}

fun CIImage.scaledToFill(size: CGSize): CIImage {
    val scaleX = size.width / extent.width
    val scaleY = size.height / extent.height
    val scale = maxOf(scaleX, scaleY)
    return scaled(x = scale, y = scale)
}

fun CIImage.centered(size: CGSize): CIImage {
    val targetCenterX = size.width / 2
    val targetCenterY = size.height / 2
    val currentCenterX = extent.width / 2
    val currentCenterY = extent.height / 2
    val x = targetCenterX - currentCenterX
    val y = targetCenterY - currentCenterY
    return translated(x = x, y = y)
}
