package com.moblin.android.view.utils

import android.content.Context
import android.graphics.Bitmap
import android.view.Choreographer
import android.widget.ImageView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.moblin.android.AppDelegate
import com.moblin.android.various.AnimatedImageSource
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch

private val animatedImageQueue = CoroutineScope(Executors.newSingleThreadExecutor().asCoroutineDispatcher())
private val mainScope = CoroutineScope(Dispatchers.Main)

open class AnimatedImageUiView(context: Context = AppDelegate.context) : ImageView(context) {
    private var data: ByteArray? = null
    private var source: AnimatedImageSource? = null
    private var startTimes: MutableList<Double> = mutableListOf()
    private var totalDuration = 0.0
    private var startTime = System.nanoTime()
    private var currentIndex = -1
    private var decoding = false
    private var displayLink: Choreographer.FrameCallback? = null
    private var attached = false
    private val choreographer = Choreographer.getInstance()

    init {
        isClickable = false
        isFocusable = false
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        scaleType = ImageView.ScaleType.FIT_CENTER
    }

    open fun setData(data: ByteArray) {
        if (this.data?.contentEquals(data) == true) {
            return
        }
        this.data = data
        source = null
        currentIndex = -1
        decoding = false
        setImageBitmap(null)
        updateDisplayLink()
        animatedImageQueue.launch {
            val source = AnimatedImageSource(data = data)
            mainScope.launch {
                if (this@AnimatedImageUiView.data?.contentEquals(data) == true) {
                    setSource(source = source)
                }
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attached = true
        updateDisplayLink()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        attached = false
        updateDisplayLink()
    }

    private fun setSource(source: AnimatedImageSource?) {
        this.source = source
        startTimes = mutableListOf()
        totalDuration = 0.0
        for (duration in source?.durations ?: emptyList()) {
            startTimes.add(totalDuration)
            totalDuration += duration
        }
        startTime = System.nanoTime()
        showFrame(0)
        updateDisplayLink()
    }

    private fun updateDisplayLink() {
        val isAnimating = attached && (source?.frameCount ?: 0) > 1
        if (isAnimating && displayLink == null) {
            val displayLink = object : Choreographer.FrameCallback {
                override fun doFrame(frameTimeNanos: Long) {
                    if (this@AnimatedImageUiView.displayLink !== this) {
                        return
                    }
                    tick()
                    if (this@AnimatedImageUiView.displayLink === this) {
                        choreographer.postFrameCallback(this)
                    }
                }
            }
            this.displayLink = displayLink
            choreographer.postFrameCallback(displayLink)
        } else if (!isAnimating && displayLink != null) {
            displayLink?.let { choreographer.removeFrameCallback(it) }
            displayLink = null
        }
    }

    private fun tick() {
        if (totalDuration <= 0.0) {
            return
        }
        val elapsedSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0
        val offset = elapsedSeconds % totalDuration
        var index = startTimes.size - 1
        while (index > 0 && startTimes[index] > offset) {
            index -= 1
        }
        showFrame(index)
    }

    private fun showFrame(index: Int) {
        val source = this.source ?: return
        if (index == currentIndex || decoding) {
            return
        }
        currentIndex = index
        decoding = true
        animatedImageQueue.launch {
            val frame = source.frame(index)
            mainScope.launch {
                if (source === this@AnimatedImageUiView.source) {
                    decoding = false
                    setImageBitmap(frame as? Bitmap)
                }
            }
        }
    }
}

@Composable
fun AnimatedImageView(data: ByteArray, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> AnimatedImageUiView(context) },
        modifier = modifier,
        update = { view -> view.setData(data) }
    )
}
