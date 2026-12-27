package com.moblin.android.media.haishinkit.media

import com.moblin.android.platform.log.Log
import com.moblin.android.media.MediaSample
import com.moblin.android.platform.coregraphics.CGSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

interface MacScreenCaptureDelegate {
    fun macScreenCaptureDidStart(cameraId: UUID, name: String, latency: Double)

    fun macScreenCaptureDidStop(cameraId: UUID)

    fun macScreenCaptureDidOutputSampleBuffer(cameraId: UUID, sampleBuffer: MediaSample)

    fun macScreenCaptureDidOutputAudioSampleBuffer(cameraId: UUID, sampleBuffer: MediaSample)
}

private const val macScreenCaptureLatency = 0.15

private const val macScreenCaptureTag = "MacScreenCapture"

private val macScreenCaptureScope = CoroutineScope(Dispatchers.Main)

private fun displayUuid(id: Long): String? =
    null

private fun capturableWindows(content: Any): List<Any> =
    emptyList()

private fun toWindows(windows: List<Any>): List<MacScreenCaptureWindow> =
    emptyList()

class MacScreenCapture(
    override val target: MacScreenCaptureTarget,
    private val fps: Double,
    private var delegate: MacScreenCaptureDelegate?,
) : MacScreenCapturing {
    companion object {
        suspend fun listContent(): MacScreenCaptureContent =
            TODO("no Android counterpart for ScreenCaptureKit")
    }

    private var task: Job? = null

    private var stopped = false

    private var streamStopped: Channel<Boolean>? = null

    private var latestSampleBufferWithImageBuffer: MediaSample? = null

    private var size = CGSize.zero

    private var updatingConfiguration = false

    fun start() {
        task = macScreenCaptureScope.launch {
            while (isActive) {
                if (!capture()) {
                    break
                }
            }
        }
    }

    override fun stop() {
        task?.cancel()
        task = null
        processorPipelineQueue.launch {
            stopped = true
        }
    }

    private suspend fun capture(): Boolean {
        try {
            val contentFilter = makeContentFilter()
            if (contentFilter == null) {
                Log.i(macScreenCaptureTag, "mac-screen-capture: ${target.name}: Window is closed")
                return false
            }
            Unit
        } catch (e: Exception) {
            if (!currentCoroutineContext().isActive) {
                return false
            }
            Log.i(macScreenCaptureTag, "mac-screen-capture: ${target.name}: Failed to start: ${e.message}")
            runCatching { delay(5000) }
        }
        return true
    }

    private suspend fun followApplication(stream: Any, displayId: Long) {
        if (target.kind !is MacScreenCaptureTargetKind.Application) {
            return
        }
        Unit
    }

    private fun started() {
        processorPipelineQueue.launch {
            if (stopped) {
                return@launch
            }
            delegate?.macScreenCaptureDidStart(
                cameraId = target.id,
                name = target.name,
                latency = macScreenCaptureLatency,
            )
        }
    }

    private fun ended() {
        processorPipelineQueue.launch {
            latestSampleBufferWithImageBuffer = null
            if (stopped) {
                return@launch
            }
            delegate?.macScreenCaptureDidStop(cameraId = target.id)
        }
    }

    private fun makeConfiguration(size: CGSize): Any =
        TODO("no Android counterpart for ScreenCaptureKit")

    private suspend fun makeContentFilter(): Pair<Any, Long>? =
        null

    private suspend fun isWindowClosed(): Boolean {
        if (target.kind !is MacScreenCaptureTargetKind.Window) {
            return false
        }
        return false
    }

    private fun makeContentFilter(content: Any): Pair<Any, Long>? =
        null

    private fun makeDisplayContentFilter(display: Any?): Pair<Any, Long>? =
        null

    private fun makeApplicationContentFilter(
        content: Any,
        bundleIdentifier: String,
    ): Pair<Any, Long>? =
        TODO("no Android counterpart for ScreenCaptureKit")

    fun stream(stream: Any, didOutputSampleBuffer: MediaSample, of: Any) {
        if (stopped) {
            return
        }
        Unit
    }

    private fun handleAudio(sampleBuffer: MediaSample) {
        if (sampleBuffer.data.isEmpty() || sampleBuffer.numSamples <= 0) {
            return
        }
        val presentationTimeStamp =
            sampleBuffer.presentationTimeUs + (macScreenCaptureLatency * 1_000_000).toLong()
        val newSampleBuffer = sampleBuffer.replacePresentationTimeStamp(presentationTimeStamp)
        delegate?.macScreenCaptureDidOutputAudioSampleBuffer(cameraId = target.id, sampleBuffer = newSampleBuffer)
    }

    private fun handleScreen(stream: Any, didOutputSampleBuffer: MediaSample) {
        updateConfigurationIfContentSizeChanged(stream = stream, sampleBuffer = didOutputSampleBuffer)
        var sampleBuffer = didOutputSampleBuffer
        val latest = latestSampleBufferWithImageBuffer
        if (sampleBuffer.data.isNotEmpty()) {
            latestSampleBufferWithImageBuffer = sampleBuffer
        } else if (latest != null) {
            sampleBuffer = latest
        } else {
            return
        }
        delegate?.macScreenCaptureDidOutputSampleBuffer(cameraId = target.id, sampleBuffer = sampleBuffer)
    }

    private fun updateConfigurationIfContentSizeChanged(stream: Any, sampleBuffer: MediaSample) {
        val size = contentSize(sampleBuffer = sampleBuffer)
        if (updatingConfiguration || size == null || size == this.size) {
            return
        }
        this.size = size
        updatingConfiguration = true
        Unit
    }

    private fun contentSize(sampleBuffer: MediaSample): CGSize? =
        null

    fun stream(stream: Any, didStopWithError: Throwable) {
        Log.i(macScreenCaptureTag, "mac-screen-capture: ${target.name}: Stopped with error: ${didStopWithError.message}")
        streamStopped?.trySend(false)
        streamStopped?.close()
    }
}
