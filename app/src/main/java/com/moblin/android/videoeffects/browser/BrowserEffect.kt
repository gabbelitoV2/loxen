package com.moblin.android.videoeffects.browser

import com.moblin.android.common.various.clamped
import com.moblin.android.media.haishinkit.media.processorPipelineQueue
import com.moblin.android.media.haishinkit.media.video.VideoEffect
import com.moblin.android.media.haishinkit.media.video.VideoEffectInfo
import com.moblin.android.platform.core.ContinuousClock
import com.moblin.android.platform.coregraphics.CGPoint
import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.platform.coreimage.CIImage
import com.moblin.android.platform.metalpetal.MTIImage
import com.moblin.android.platform.network.NWEndpoint
import com.moblin.android.platform.webkit.URLRequest
import com.moblin.android.platform.webkit.WKSnapshotConfiguration
import com.moblin.android.platform.webkit.WKUserContentController
import com.moblin.android.platform.webkit.WKUserScript
import com.moblin.android.platform.webkit.WKUserScriptInjectionTime
import com.moblin.android.platform.webkit.WKWebView
import com.moblin.android.platform.webkit.WKWebViewConfiguration
import com.moblin.android.various.ChatPost
import com.moblin.android.various.MainTimer
import com.moblin.android.various.network.setHttpProxy
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidgetBrowser
import com.moblin.android.various.settings.SettingsWidgetBrowserMode
import com.moblin.android.various.settings.SettingsWidgetLayout
import com.moblin.android.various.settings.widgetLayoutWidthAndHeightRange
import com.moblin.android.various.utils.loadStringResource
import com.moblin.android.various.utils.screenScale
import com.moblin.android.videoeffects.EffectImageCgImage
import com.moblin.android.videoeffects.WidgetShape
import com.moblin.android.videoeffects.toEffectImage
import com.moblin.android.videoeffects.toPixels
import java.util.Base64
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.moblin.android.platform.uikit.cgImage
import com.moblin.android.common.various.seconds

private fun createStyleSheetSource(styleSheet: String): String? {
    if (styleSheet.isEmpty()) {
        return null
    }
    val styleSheetData = styleSheet.toByteArray(Charsets.UTF_8)
    return """
        (() => {
            const style = document.createElement('style');
            style.type = 'text/css';
            style.innerHTML = window.atob('${Base64.getEncoder().encodeToString(styleSheetData)}');
            document.head.appendChild(style);
        })();
        """.trimIndent()
}

fun browserWebViewSize(layout: SettingsWidgetLayout, canvasSize: CGSize): CGSize {
    return CGSize(
        width = Math.round(toPixels(layout.width, canvasSize.width)).toDouble(),
        height = Math.round(toPixels(layout.height, canvasSize.height)).toDouble(),
    )
}

fun browserUnscaledLayout(
    layout: SettingsWidgetLayout,
    size: CGSize,
    canvasSize: CGSize,
): SettingsWidgetLayout {
    return layout.copy(
        size = 100 * maxOf(
            layout.crop.width * size.width / canvasSize.width,
            layout.crop.height * size.height / canvasSize.height,
        )
    )
}

fun browserMatchSceneSizeLayout(
    layout: SettingsWidgetLayout,
    size: CGSize,
    canvasSize: CGSize,
): SettingsWidgetLayout {
    val shape = WidgetShape(contentRegion = CGRect(origin = CGPoint.zero, size = size))
    shape.crop(layout.crop, false)
    val scale = shape.placement(layout = layout, streamSize = canvasSize).scale
    return layout.copy(
        width = (100 * size.width * scale / canvasSize.width).clamped(to = widgetLayoutWidthAndHeightRange),
        height = (100 * size.height * scale / canvasSize.height).clamped(to = widgetLayoutWidthAndHeightRange),
    )
}

private fun viewportScript(width: String): String {
    return """
        (() => {
            const meta = document.createElement('meta');
            meta.name = 'viewport';
            meta.content = 'width=$width, initial-scale=1';
            (document.head ?? document.documentElement).appendChild(meta);
        })();
        """.trimIndent()
}

private fun videoScript(): String = loadStringResource(name = "video", ext = "js")

private fun addScript(
    configuration: WKWebViewConfiguration,
    script: String,
    injectionTime: WKUserScriptInjectionTime,
) {
    configuration.userContentController.addUserScript(
        WKUserScript(source = script, injectionTime = injectionTime, forMainFrameOnly = false)
    )
}

class BrowserEffectMinimized {
    val value = MutableStateFlow(false)
}

class BrowserEffect(
    url: java.net.URI?,
    styleSheet: String,
    widget: SettingsWidgetBrowser,
    filesDirectory: java.io.File,
    moblinAccess: Boolean,
    proxyServer: java.net.InetSocketAddress?,
) : VideoEffect(), BrowserEffectServerDelegate {
    val webView: WKWebView
    private var snapshot: EffectImageCgImage? = null
    private val snapshotQueue = ArrayDeque<EffectImageCgImage>()
    var width: Double
        private set
    var height: Double
        private set
    private val matchSceneSize: Boolean
    private var request: URLRequest?
    var isLoaded: Boolean = false
        private set
    val layout = MutableStateFlow<SettingsWidgetLayout?>(null)
    private val mode: SettingsWidgetBrowserMode
    private var baseFps: Double
    private var fps: Double
    private val snapshotTimer = MainTimer()
    private var snapshotInProgress = false
    private var nextSnapshotTime: ContinuousClock.Instant = ContinuousClock.now
    private val scale: Double
    private var sceneWidget: SettingsSceneWidget? = null
    private val server: BrowserEffectServer
    private val speechToText: Boolean
    private var stopped = false
    private var suspended = false
    private val snapshotConfiguration: WKSnapshotConfiguration
    var onVideoPlaying: ((Boolean) -> Unit)? = null
    private val userContentController: WKUserContentController
    val localOnly: Boolean
    val minimized = BrowserEffectMinimized()

    init {
        scale = screenScale().toDouble()
        this.request = url?.let { URLRequest(url = it) }
        baseFps = widget.baseFps.toDouble()
        fps = baseFps
        isLoaded = false
        localOnly = widget.localOnly
        mode = if (widget.localOnly) {
            SettingsWidgetBrowserMode.audioOnly
        } else {
            widget.mode
        }
        suspended = mode != SettingsWidgetBrowserMode.periodicAudioAndVideo
        speechToText = widget.speechToText
        width = widget.width.toDouble()
        height = widget.height.toDouble()
        matchSceneSize = widget.matchSceneSize
        snapshotConfiguration = WKSnapshotConfiguration()
        snapshotConfiguration.snapshotWidth = width / scale
        val configuration = WKWebViewConfiguration()
        configuration.allowsInlineMediaPlayback = true
        configuration.allowsPictureInPictureMediaPlayback = false
        configuration.mediaTypesRequiringUserActionForPlayback = emptySet()
        configuration.setURLSchemeHandler(
            BrowserEffectFilesSchemeHandler(directory = filesDirectory),
            forURLScheme = browserFilesScheme,
        )
        val source = createStyleSheetSource(styleSheet)
        if (source != null) {
            addScript(configuration, source, WKUserScriptInjectionTime.atDocumentEnd)
        }
        configuration.userContentController.addUserScript(
            WKUserScript(
                source = viewportScript(if (widget.matchSceneSize) "device-width" else widget.width.toString()),
                injectionTime = WKUserScriptInjectionTime.atDocumentStart,
                forMainFrameOnly = true,
            )
        )
        addScript(configuration, videoScript(), WKUserScriptInjectionTime.atDocumentStart)
        configuration.setHttpProxy(endpoint = proxyServer?.let {
            NWEndpoint.hostPort(NWEndpoint.Host(it.hostString), NWEndpoint.Port(it.port))
        })
        userContentController = configuration.userContentController
        server = BrowserEffectServer(configuration = configuration, moblinAccess = moblinAccess)
        webView = WKWebView(
            frame = CGRect(x = 0.0, y = 0.0, width = width, height = height),
            configuration = configuration,
        )
        webView.isOpaque = false
        webView.backgroundColor = android.graphics.Color.TRANSPARENT
        webView.scrollView.backgroundColor = android.graphics.Color.TRANSPARENT
        Unit
        webView.scrollView.showsVerticalScrollIndicator = false
        webView.scrollView.showsHorizontalScrollIndicator = false
        server.webView = webView
        server.delegate = this
    }

    override fun isEnabled(): Boolean {
        return mode != SettingsWidgetBrowserMode.audioOnly && (snapshot != null || snapshotQueue.isNotEmpty())
    }

    fun sendChatMessage(post: ChatPost) {
        server.sendChatMessage(post = post)
    }

    fun sendSpeechToText(position: Int, text: String) {
        if (!speechToText) {
            return
        }
        server.sendSpeechToText(position = position, text = text)
    }

    fun sendSpeechToTextClear() {
        if (!speechToText) {
            return
        }
        server.sendSpeechToTextClear()
    }

    fun stop() {
        stopTakeSnapshots()
    }

    fun toggleMinimized() {
        minimized.value.value = !minimized.value.value
        Unit
    }

    fun setRequest(request: URLRequest?) {
        this.request = request
        reload()
    }

    fun reload() {
        if (!isLoaded) {
            return
        }
        load()
    }

    fun setSceneWidget(sceneWidget: SettingsSceneWidget?, canvasSize: CGSize = CGSize.zero) {
        if (matchSceneSize && sceneWidget != null) {
            val size = browserWebViewSize(sceneWidget.layout, canvasSize)
            sceneWidget.layout = browserUnscaledLayout(sceneWidget.layout, size, canvasSize)
            width = size.width
            height = size.height
            webView.frame = webView.frame.copy(width = size.width, height = size.height)
            snapshotConfiguration.snapshotWidth = width / scale
        }
        layout.value = sceneWidget?.layout
        stopTakeSnapshots()
        if (sceneWidget != null) {
            setSceneWidgetEnabled(sceneWidget = sceneWidget)
        } else if (isLoaded) {
            setSceneWidgetDisabled()
        }
    }

    fun setProxyServer(endpoint: java.net.InetSocketAddress?) {
        webView.configuration.setHttpProxy(endpoint = endpoint?.let {
            NWEndpoint.hostPort(NWEndpoint.Host(it.hostString), NWEndpoint.Port(it.port))
        })
        reload()
    }

    override fun execute(image: CIImage, info: VideoEffectInfo): CIImage {
        val snapshot = nextSnapshot()?.getCiImage() ?: return image
        var image = image
        val sceneWidget = this.sceneWidget
        if (sceneWidget != null) {
            image = applyEffectsResizeMirrorMove(snapshot, sceneWidget, false, image.extent, info)
                .composited(over = image)
        }
        return image
    }

    override fun executeMetalPetal(image: MTIImage, info: VideoEffectInfo): MTIImage {
        val snapshot = nextSnapshot()?.getMetalPetalImage() ?: return image
        var image = image
        val sceneWidget = this.sceneWidget
        if (sceneWidget != null) {
            image = applyEffectsResizeMirrorMoveMetalPetal(
                snapshot,
                sceneWidget,
                false,
                image,
                info,
            )
        }
        return image
    }

    private fun load() {
        val request = this.request
        if (request != null) {
            webView.load(request)
        } else {
            loadBlankPage()
        }
    }

    private fun loadBlankPage() {
        webView.loadHTMLString("<html></html>", baseURL = null)
    }

    private fun nextSnapshot(): EffectImageCgImage? {
        val next = snapshotQueue.removeFirstOrNull()
        if (next != null) {
            snapshot = next
        }
        return snapshot
    }

    private fun clearSnapshots() {
        snapshot = null
        snapshotQueue.clear()
    }

    private fun setSceneWidgetEnabled(sceneWidget: SettingsSceneWidget) {
        processorPipelineQueue.launch {
            this@BrowserEffect.sceneWidget = sceneWidget
        }
        if (!isLoaded) {
            load()
            server.enable()
            isLoaded = true
        }
        stopped = false
        startTakeSnapshots()
    }

    private fun setSceneWidgetDisabled() {
        processorPipelineQueue.launch {
            this@BrowserEffect.clearSnapshots()
        }
        loadBlankPage()
        server.disable()
        isLoaded = false
    }

    private fun startTakeSnapshots() {
        if (suspended) {
            return
        }
        resumeTakeSnapshots()
    }

    private fun stopTakeSnapshots() {
        stopped = true
        snapshotTimer.stop()
    }

    private fun suspendTakeSnapshots() {
        suspended = true
        snapshotTimer.stop()
        processorPipelineQueue.launch {
            this@BrowserEffect.clearSnapshots()
        }
    }

    private fun resumeTakeSnapshots() {
        suspended = false
        if (stopped) {
            return
        }
        nextSnapshotTime = ContinuousClock.now
        scheduleSnapshot()
    }

    private fun scheduleSnapshot() {
        if (snapshotInProgress) {
            return
        }
        val now = ContinuousClock.now
        val interval = 1 / fps
        nextSnapshotTime = maxOf(nextSnapshotTime.advanced(bySeconds = interval), now.advanced(bySeconds = -interval))
        val timeout = maxOf(now.duration(to = nextSnapshotTime).toDouble(DurationUnit.SECONDS), 0.0)
        snapshotTimer.startSingleShot(timeout = timeout) {
            takeSnapshot()
        }
    }

    private fun takeSnapshot() {
        snapshotInProgress = true
        webView.takeSnapshot(with = snapshotConfiguration) { image, _ ->
            snapshotInProgress = false
            if (stopped || suspended) {
                return@takeSnapshot
            }
            scheduleSnapshot()
            val snapshot = image?.cgImage?.toEffectImage() ?: return@takeSnapshot
            processorPipelineQueue.launch {
                this@BrowserEffect.snapshotQueue.addLast(snapshot)
                if (this@BrowserEffect.snapshotQueue.size > 2) {
                    this@BrowserEffect.snapshotQueue.removeFirst()
                }
            }
        }
    }

    override fun browserEffectServerVideoPlaying() {
        fps = 30.0
        if (mode != SettingsWidgetBrowserMode.audioOnly) {
            resumeTakeSnapshots()
        }
        onVideoPlaying?.invoke(true)
    }

    override fun browserEffectServerVideoEnded() {
        fps = baseFps
        if (mode == SettingsWidgetBrowserMode.periodicAudioAndVideo) {
            resumeTakeSnapshots()
        } else {
            suspendTakeSnapshots()
        }
        onVideoPlaying?.invoke(false)
    }
}
