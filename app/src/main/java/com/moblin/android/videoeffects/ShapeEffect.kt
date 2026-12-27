package com.moblin.android.videoeffects

import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.media.haishinkit.media.video.VideoEffect
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIColor
import com.moblin.android.platform.coreimage.CIFilter
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTILayer
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.SettingsWidgetLayoutCrop
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.round

private fun shapeBorderWidthPixels(borderWidth: Double, size: CGSize): Double {
    return 0.025 * borderWidth * minOf(size.height, size.width)
}

private fun shapeSnappedBorderWidthPixels(borderWidth: Double, size: CGSize): Double {
    return if (borderWidth > 0) {
        maxOf(
            minOf(
                maxOf(round(borderWidth), 1.0),
                floor((minOf(size.height, size.width) - 1) / 2),
            ),
            0.0,
        )
    } else {
        0.0
    }
}

private fun shapeRoundedRectangle(extent: CGRect, color: CIColor, radius: Float): CIImage? {
    val generator = CIFilter.roundedRectangleGenerator()
    generator.color = color
    generator.extent = extent
    generator.radius = radius
    return generator.outputImage
}

private fun shapeCornerRadiusPixels(cornerRadius: Float, size: CGSize): Float {
    return minOf(size.height, size.width).toFloat() / 2 * cornerRadius
}

data class ShapeEffectSettings(
    val cornerRadius: Float = 0f,
    val borderWidth: Double = 1.0,
    val borderColor: CIColor = CIColor.black,
)

data class WidgetShapePlacement(
    val scale: Double,
    val size: CGSize,
    val borderWidth: Double,
    val borderSize: CGSize,
    val center: CGPoint,
    val rect: CGRect,
)

data class WidgetShape(
    var contentRegion: CGRect,
    var cornerRadius: Float = 0f,
    var borderWidth: Double = 0.0,
    var borderColor: CIColor = CIColor.black,
    var rotation: Double = 0.0,
) {
    fun crop(crop: SettingsWidgetLayoutCrop, mirror: Boolean) {
        var cropValue = if (mirror) crop.mirrored() else crop
        when (rotation) {
            90.0 -> {
                cropValue = SettingsWidgetLayoutCrop(
                    x = cropValue.y,
                    y = 1 - cropValue.x - cropValue.width,
                    width = cropValue.height,
                    height = cropValue.width,
                )
            }
            180.0 -> {
                cropValue = SettingsWidgetLayoutCrop(
                    x = 1 - cropValue.x - cropValue.width,
                    y = 1 - cropValue.y - cropValue.height,
                    width = cropValue.width,
                    height = cropValue.height,
                )
            }
            270.0 -> {
                cropValue = SettingsWidgetLayoutCrop(
                    x = 1 - cropValue.y - cropValue.height,
                    y = cropValue.x,
                    width = cropValue.height,
                    height = cropValue.width,
                )
            }
            else -> {}
        }
        contentRegion = cropValue.region(contentRegion)
    }

    fun apply(settings: ShapeEffectSettings) {
        cornerRadius = settings.cornerRadius
        borderWidth = settings.borderWidth
        borderColor = settings.borderColor
    }

    fun unsnappedSize(layout: SettingsWidgetLayout, streamSize: CGSize, resize: Boolean = true): CGSize {
        val contentSize = rotated(contentRegion.size)
        val scale = contentScale(layout = layout, streamSize = streamSize, resize = resize)
        return CGSize(width = contentSize.width * scale, height = contentSize.height * scale)
    }

    fun placement(layout: SettingsWidgetLayout, streamSize: CGSize, resize: Boolean = true): WidgetShapePlacement {
        val size = unsnappedSize(layout = layout, streamSize = streamSize, resize = resize)
        val rect = snapToPixels(
            CGRect(
                origin = layoutPosition(layout = layout, size = size, streamSize = streamSize),
                size = size,
            ),
        )
        val borderWidth =
            shapeSnappedBorderWidthPixels(shapeBorderWidthPixels(this.borderWidth, size), rect.size)
        return WidgetShapePlacement(
            scale = contentScale(layout = layout, streamSize = streamSize, resize = resize),
            size = rotated(rect.insetBy(dx = borderWidth, dy = borderWidth).size),
            borderWidth = borderWidth,
            borderSize = rotated(rect.size),
            center = CGPoint(x = rect.midX, y = rect.midY),
            rect = rect,
        )
    }

    private fun contentScale(layout: SettingsWidgetLayout, streamSize: CGSize, resize: Boolean): Double {
        return if (resize) {
            layoutScale(layout = layout, size = rotated(contentRegion.size), streamSize = streamSize)
        } else {
            1.0
        }
    }

    fun visibleContentRegion(placement: WidgetShapePlacement): CGRect {
        return contentRegion.insetBy(
            dx = placement.borderWidth * contentRegion.width / placement.borderSize.width,
            dy = placement.borderWidth * contentRegion.height / placement.borderSize.height,
        )
    }

    fun bordered(image: CIImage, placement: WidgetShapePlacement): CIImage {
        if (cornerRadius == 0f && placement.borderWidth == 0.0) {
            return image
        }
        val extent = CGRect(origin = CGPoint.zero, size = placement.rect.size)
        val contentExtent = extent.insetBy(dx = placement.borderWidth, dy = placement.borderWidth)
        var imageResult = image.translated(x = -image.extent.minX, y = -image.extent.minY)
        var borderImage = CIImage(color = borderColor).cropped(to = extent)
        if (cornerRadius != 0f) {
            val roundedCornersBlender = CIFilter.blendWithMask()
            roundedCornersBlender.inputImage = imageResult
            roundedCornersBlender.maskImage = shapeRoundedRectangle(
                extent = contentExtent,
                color = CIColor.white,
                radius = contentCornerRadiusPixels(placement = placement),
            )
            imageResult = roundedCornersBlender.outputImage ?: imageResult
            borderImage = shapeRoundedRectangle(
                extent = extent,
                color = borderColor,
                radius = cornerRadiusPixels(extent.size),
            ) ?: borderImage
        } else {
            imageResult = imageResult.cropped(to = contentExtent)
        }
        if (placement.borderWidth != 0.0) {
            return imageResult.composited(over = borderImage)
        } else {
            return imageResult
        }
    }

    fun cornerRadiusPixels(size: CGSize): Float {
        return shapeCornerRadiusPixels(cornerRadius, size)
    }

    fun contentCornerRadiusPixels(placement: WidgetShapePlacement): Float {
        return maxOf(cornerRadiusPixels(placement.borderSize) - placement.borderWidth.toFloat(), 0f)
    }

    fun rotated(size: CGSize): CGSize {
        return if (isQuarterTurn()) {
            CGSize(width = size.height, height = size.width)
        } else {
            size
        }
    }

    fun rotationRadians(): Double {
        return rotation * PI / 180.0
    }

    fun mirrorFlipOptions(): MTILayer.FlipOptions {
        return if (isQuarterTurn()) {
            MTILayer.FlipOptions.flipVertically
        } else {
            MTILayer.FlipOptions.flipHorizontally
        }
    }

    private fun isQuarterTurn(): Boolean {
        return rotation == 90.0 || rotation == 270.0
    }
}

class ShapeEffect : VideoEffect() {
    private var settings: ShapeEffectSettings = ShapeEffectSettings()

    fun setSettings(settings: ShapeEffectSettings) {
        processorPipelineQueue.launch {
            this@ShapeEffect.settings = settings
        }
    }

    override fun modifyWidgetShape(shape: WidgetShape) {
        shape.apply(settings)
    }
}
