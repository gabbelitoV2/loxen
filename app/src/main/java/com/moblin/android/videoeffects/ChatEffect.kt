package com.moblin.android.videoeffects

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.moblin.android.AppDelegate
import com.moblin.android.common.various.color
import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.media.haishinkit.media.video.VideoEffect
import com.moblin.android.media.haishinkit.media.video.VideoEffectInfo
import com.moblin.android.platform.combine.AnyCancellable
import com.moblin.android.platform.combine.dropFirst
import com.moblin.android.platform.combine.sink
import com.moblin.android.platform.core.ContinuousClock
import com.moblin.android.platform.coregraphics.CGColor
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coregraphics.toCGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTILayer
import com.moblin.android.platform.metalpetal.MTIMultilayerCompositingFilter
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.uikit.CALayer
import com.moblin.android.platform.uikit.UIGraphicsImageRenderer
import com.moblin.android.platform.uikit.UIGraphicsImageRendererFormat
import com.moblin.android.platform.uikit.UIView
import com.moblin.android.platform.uikit.cgImage
import com.moblin.android.platform.uikit.frame
import com.moblin.android.platform.uikit.removeFromSuperview
import com.moblin.android.platform.video.CVPixelBuffer
import com.moblin.android.platform.video.CVPixelBufferPool
import com.moblin.android.platform.video.CVPixelBufferPoolCreate
import com.moblin.android.platform.video.CVPixelBufferPoolCreatePixelBuffer
import com.moblin.android.platform.video.kCVPixelBufferHeightKey
import com.moblin.android.platform.video.kCVPixelBufferIOSurfacePropertiesKey
import com.moblin.android.platform.video.kCVPixelBufferMetalCompatibilityKey
import com.moblin.android.platform.video.kCVPixelBufferPixelFormatTypeKey
import com.moblin.android.platform.video.kCVPixelBufferWidthKey
import com.moblin.android.platform.video.kCVPixelFormatType_32BGRA
import com.moblin.android.various.ChatPost
import com.moblin.android.various.MainTimer
import com.moblin.android.various.model.chat.ChatProvider
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidgetChat
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.view.utils.ChatLineContent
import com.moblin.android.view.utils.ChatLineStyle
import com.moblin.android.view.utils.ChatLineUiView
import java.lang.ref.WeakReference
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.round
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.moblin.android.common.various.seconds

private fun makeChatLineStyle(settings: SettingsWidgetChat): ChatLineStyle {
    return ChatLineStyle(
        fontSize = settings.fontSize.toFloat(),
        borderColor = if (settings.shadowColorEnabled) settings.shadowColor.color() else null,
        borderWidth = 1.5f,
        backgroundColor = if (settings.backgroundColorEnabled) {
            settings.backgroundColor.color().copy(alpha = 0.6f)
        } else {
            null
        },
        messageColor = settings.messageColor.color(),
        boldUsername = settings.boldUsername,
        boldMessage = settings.boldMessage,
        badges = settings.badges,
        sharedChatIcons = settings.sharedChatIcons,
        animatedEmotes = settings.animatedEmotes,
        bigGifScale = 3f,
        highlightSymbolColor = Color.White,
        highlightDefaultColor = settings.messageColorColor,
        nicknames = settings.nicknames,
        displayStyle = settings.displayStyle,
        font = settings.font,
    )
}

private data class ChatLineKey(
    val postId: Int,
    val highlight: Boolean,
)

private class ChatRenderer(
    private val settings: SettingsWidgetChat,
    private val chat: ChatProvider,
    private var width: Double,
    private val onImage: (EffectImage?) -> Unit,
) {
    private val containerView = UIView()
    private val lineViews = mutableMapOf<ChatLineKey, ChatLineUiView>()
    private val barLayers = mutableListOf<CALayer>()
    private var cancellables = mutableListOf<AnyCancellable>()
    private var stateCancellables = mutableListOf<AnyCancellable>()
    private var renderPending = false
    private var layoutPending = false
    private var pixelBufferPool: CVPixelBufferPool? = null
    private var pixelBufferPoolSize = CGSize.zero
    private val expiryTimer = MainTimer()

    init {
        containerView.backgroundColor = Color.Transparent
        val weakSelf = WeakReference(this)
        chat.posts
            .sink { weakSelf.get()?.scheduleRender() }
            .store(into = cancellables)
        chat.moreThanOneStreamingPlatform
            .sink { weakSelf.get()?.scheduleRender() }
            .store(into = cancellables)
        scheduleRender()
    }

    fun setWidth(width: Double) {
        if (width == this.width) {
            return
        }
        this.width = width
        scheduleRender()
    }

    fun stop() {
        for (cancellable in cancellables) {
            cancellable.cancel()
        }
        cancellables.clear()
        for (cancellable in stateCancellables) {
            cancellable.cancel()
        }
        stateCancellables.clear()
        expiryTimer.stop()
        for (lineView in lineViews.values) {
            lineView.unregister()
        }
    }

    fun scheduleRender(layout: Boolean = true) {
        layoutPending = layoutPending || layout
        if (renderPending) {
            return
        }
        renderPending = true
        CoroutineScope(Dispatchers.Main).launch {
            renderPending = false
            if (layoutPending) {
                layoutPending = false
                this@ChatRenderer.layout()
            }
            render()
        }
    }

    private fun lineView(key: ChatLineKey): ChatLineUiView {
        lineViews[key]?.let { return it }
        val lineView = ChatLineUiView(AppDelegate.context, imageScale = 1f)
        val weakSelf = WeakReference(this)
        lineView.onImageLoaded = { weakSelf.get()?.scheduleRender() }
        lineView.onImageFrame = { weakSelf.get()?.scheduleRender(layout = false) }
        lineView.onImageSizeLoaded = { weakSelf.get()?.scheduleRender() }
        containerView.addSubview(lineView)
        lineViews[key] = lineView
        return lineView
    }

    private fun barLayer(index: Int): CALayer {
        while (barLayers.size <= index) {
            val barLayer = CALayer()
            barLayer.actions = mapOf<String, Any?>(
                "bounds" to null,
                "position" to null,
                "backgroundColor" to null,
            )
            containerView.layer.addSublayer(barLayer)
            barLayers.add(barLayer)
        }
        return barLayers[index]
    }

    private fun place(lineView: ChatLineUiView, content: ChatLineContent, x: Double, y: Double): CGSize {
        lineView.setContent(content)
        val size = lineView.size(availableWidth = (width - x).toFloat())
        val cgSize = CGSize(width = size.width, height = size.height)
        lineView.frame = CGRect(x = x, y = y, width = cgSize.width, height = cgSize.height)
        return cgSize
    }

    private fun layout() {
        val now = ContinuousClock.now
        val posts = chat.posts.value
            .takeLast(settings.maximumNumberOfMessages)
            .filter { !it.state.deleted.value && !isExpired(post = it, now = now) }
        scheduleExpiry(posts = posts, now = now)
        for (cancellable in stateCancellables) {
            cancellable.cancel()
        }
        stateCancellables = posts.map { post ->
            val weakSelf = WeakReference(this)
            post.state.deleted.dropFirst().sink { weakSelf.get()?.scheduleRender() }
        }.toMutableList()
        val style = makeChatLineStyle(settings = settings)
        val keys = mutableSetOf<ChatLineKey>()
        var barIndex = 0
        var y = 0.0
        var maxX = 0.0
        for ((index, post) in posts.withIndex()) {
            if (index > 0) {
                y += 1
            }
            val startY = y
            var x = 3.0
            var highlightImageLineView: ChatLineUiView? = null
            var highlightImageSize = CGSize.zero
            val highlight = post.highlight
            if (highlight != null && highlight.titleSegments != null) {
                val highlightStyle = style.copy(backgroundColor = null)
                val key = ChatLineKey(postId = post.id, highlight = true)
                keys.add(key)
                val lineView = lineView(key = key)
                lineView.setContent(highlightStyle.makeHighlightImageContent(highlight = highlight))
                val size = lineView.size(availableWidth = (width - x).toFloat())
                highlightImageSize = CGSize(width = size.width, height = size.height)
                highlightImageLineView = lineView
                x += highlightImageSize.width
            }
            val content = style.makeContent(
                post = post,
                platform = chat.moreThanOneStreamingPlatform.value,
                deleted = false,
            )
            val key = ChatLineKey(postId = post.id, highlight = false)
            keys.add(key)
            val size = place(lineView = lineView(key = key), content = content, x = x, y = y)
            highlightImageLineView?.frame = CGRect(
                x = 3.0,
                y = y + (size.height - highlightImageSize.height) / 2,
                width = highlightImageSize.width,
                height = highlightImageSize.height,
            )
            y += size.height
            maxX = maxOf(maxX, x + size.width)
            if (highlight != null) {
                val barLayer = barLayer(index = barIndex)
                barLayer.backgroundColor = CGColor(color = highlight.barColor)
                barLayer.frame = CGRect(x = 0.0, y = startY, width = 3.0, height = y - startY)
                barIndex += 1
            }
        }
        for ((key, lineView) in lineViews.toList()) {
            if (key !in keys) {
                lineView.unregister()
                lineView.removeFromSuperview()
                lineViews.remove(key)
            }
        }
        while (barLayers.size > barIndex) {
            barLayers.removeAt(barLayers.size - 1).removeFromSuperlayer()
        }
        containerView.frame = CGRect(
            x = 0.0,
            y = 0.0,
            width = minOf(ceil(maxX), width),
            height = y,
        )
    }

    private fun expiryTime(post: ChatPost): ContinuousClock.Instant {
        val elapsed = java.time.Duration.between(post.timestampTime, java.time.Instant.now()).toMillis() / 1000.0
        return ContinuousClock.now.advanced(bySeconds = settings.maximumAge.toDouble() - elapsed)
    }

    private fun isExpired(post: ChatPost, now: ContinuousClock.Instant): Boolean {
        return settings.maximumAgeEnabled && expiryTime(post = post) <= now
    }

    private fun scheduleExpiry(posts: List<ChatPost>, now: ContinuousClock.Instant) {
        if (!settings.maximumAgeEnabled) {
            expiryTimer.stop()
            return
        }
        val expiry = posts.map { expiryTime(post = it) }.minOrNull()
        if (expiry == null) {
            expiryTimer.stop()
            return
        }
        val timeout = (now.duration(to = expiry).inWholeMilliseconds + 1) / 1000.0
        val weakSelf = WeakReference(this)
        expiryTimer.startSingleShot(timeout = timeout) {
            weakSelf.get()?.scheduleRender()
        }
    }

    private fun makePixelBuffer(size: CGSize): CVPixelBuffer? {
        if (size != pixelBufferPoolSize) {
            pixelBufferPoolSize = size
            pixelBufferPool = com.moblin.android.platform.video.swapPool(pixelBufferPool, null)
            val attributes = mapOf<String, Any>(
                kCVPixelBufferPixelFormatTypeKey to kCVPixelFormatType_32BGRA,
                kCVPixelBufferIOSurfacePropertiesKey to emptyMap<String, Any>(),
                kCVPixelBufferMetalCompatibilityKey to true,
                kCVPixelBufferWidthKey to size.width.toInt(),
                kCVPixelBufferHeightKey to size.height.toInt(),
            )
            pixelBufferPool = CVPixelBufferPoolCreate(attributes)
        }
        val pool = pixelBufferPool ?: return null
        return CVPixelBufferPoolCreatePixelBuffer(pool)
    }

    private fun render() {
        val size = containerView.bounds.size
        if (size.width <= 0.0 || size.height <= 0.0) {
            onImage(null)
            return
        }
        val format = UIGraphicsImageRendererFormat()
        format.scale = 1f
        format.opaque = false
        com.moblin.android.platform.core.PipelineStats.increment("chatRenders")
        val image = UIGraphicsImageRenderer(size = size, format = format)
            .image { context ->
                containerView.draw(context.cgContext)
            }
        onImage(image.toEffectImage())
    }
}

fun chatEffectBox(layout: SettingsWidgetLayout, streamSize: CGSize): CGRect {
    return layoutRect(
        layout = layout,
        size = CGSize(
            width = toPixels(layout.width, streamSize.width),
            height = toPixels(layout.height, streamSize.height),
        ),
        streamSize = streamSize,
    )
}

fun chatEffectRect(box: CGRect, chatSize: CGSize): CGRect {
    return CGRect(
        x = box.minX,
        y = box.maxY - chatSize.height,
        width = chatSize.width,
        height = chatSize.height,
    )
}

class ChatEffect(private val chat: ChatProvider) : VideoEffect() {
    private var sceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
    private var chatImage: EffectImage? = null
    private var renderer: ChatRenderer? = null
    private var settings = SettingsWidgetChat()
    private var width: Double = 0.0
    private var started: Boolean = false

    fun start() {
        if (started) {
            return
        }
        started = true
        CoroutineScope(Dispatchers.Main.immediate).launch {
            startInternal()
        }
    }

    fun stop() {
        if (!started) {
            return
        }
        started = false
        CoroutineScope(Dispatchers.Main.immediate).launch {
            stopInternal()
        }
    }

    fun setSceneWidget(sceneWidget: SettingsSceneWidget, canvasSize: Size) {
        val canvas = canvasSize.toCGSize()
        width = round(toPixels(sceneWidget.layout.width, canvas.width))
        renderer?.setWidth(width)
        processorPipelineQueue.launch {
            this@ChatEffect.sceneWidget = sceneWidget
        }
    }

    fun setSettings(settings: SettingsWidgetChat) {
        this.settings.update(other = settings)
        CoroutineScope(Dispatchers.Main.immediate).launch {
            renderer?.scheduleRender()
        }
    }

    private fun startInternal() {
        val weakSelf = WeakReference(this)
        renderer = ChatRenderer(settings = settings, chat = chat, width = width) { image ->
            weakSelf.get()?.setChatImage(image = image)
        }
    }

    private fun stopInternal() {
        renderer?.stop()
        renderer = null
    }

    private fun setChatImage(image: EffectImage?) {
        processorPipelineQueue.launch {
            this@ChatEffect.chatImage = image
        }
    }

    override fun execute(image: CIImage, info: VideoEffectInfo): CIImage {
        var chatImage = chatImage?.getCiImage() ?: return image
        val box = chatEffectBox(sceneWidget.layout, image.extent.size)
        if (chatImage.extent.height > box.height) {
            chatImage = chatImage.cropped(
                to = CGRect(
                    x = chatImage.extent.minX,
                    y = chatImage.extent.minY,
                    width = chatImage.extent.width,
                    height = box.height,
                ),
            )
        }
        return chatImage
            .placed(`in` = chatEffectRect(box, chatImage.extent.size), streamSize = image.extent.size)
            .cropped(to = image.extent)
            .composited(over = image)
    }

    override fun executeMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        val chatImage = chatImage?.getMetalPetalImage() ?: return image
        var contentRegion = chatImage.extent
        val box = chatEffectBox(sceneWidget.layout, image.extent.size)
        if (contentRegion.height > box.height) {
            contentRegion = CGRect(
                x = contentRegion.minX,
                y = contentRegion.maxY - box.height,
                width = contentRegion.width,
                height = box.height,
            )
        }
        val rect = chatEffectRect(box, contentRegion.size)
        val filter = MTIMultilayerCompositingFilter()
        filter.inputBackgroundImage = image
        filter.layers = listOf(
            MTILayer(
                content = chatImage,
                contentRegion = contentRegion,
                position = CGPoint(x = rect.midX, y = rect.midY),
                size = rect.size,
            ),
        )
        return filter.outputImage ?: image
    }
}
