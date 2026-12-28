package com.moblin.android.media.haishinkit.media.audio

import android.media.MediaFormat
import com.moblin.android.media.MediaSample
import com.moblin.android.platform.audio.makePcmFormat
import com.moblin.android.platform.avfoundation.AVAudioPCMBuffer
import com.moblin.android.platform.avfoundation.frameLength
import com.moblin.android.platform.avfoundation.int16ChannelData
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val maximumSineStep: Float = (0.5 * 2 * Math.PI * 1000 / 48000).toFloat()

fun createFormat(
    commonFormat: Int,
    numberOfChannels: Int,
    interleaved: Boolean,
    sampleRate: Double = 48000.0,
): MediaFormat {
    return makePcmFormat(sampleRate = sampleRate.toInt(), channels = numberOfChannels)
}

fun createNoise(channel: Int, frame: Int): Float {
    if (channel < 0) {
        return 0f
    }
    return (((frame + 1L) * 7919 + channel * 3331) % 52001 - 26000).toFloat() / 32768f
}

fun createNoise(channel: Int, frames: IntRange): List<Float> {
    return frames.map { createNoise(channel, it) }
}

fun createSine(channel: Int, frame: Int): Float {
    return (0.5 * sin(2 * Math.PI * 1000 * frame / 48000)).toFloat()
}

fun createSine(frames: IntRange): List<Float> {
    return frames.map { createSine(0, it) }
}

fun createRisingFade(): List<Float> {
    return (0 until 256).map {
        0.5f - 0.5f * cos(Math.PI.toFloat() * (it.toFloat() + 0.5f) / 256f)
    }
}

fun createFallingFade(): List<Float> {
    return createRisingFade().map { 1f - it }
}

fun createSampleBuffer(
    format: MediaFormat,
    firstFrame: Int,
    presentationTimeStamp: Long,
    frameLength: Int = 1024,
    value: (Int, Int) -> Float = { channel, frame -> createNoise(channel, frame) },
): MediaSample {
    val numberOfChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
    val buffer = AVAudioPCMBuffer(pcmFormat = format, frameCapacity = frameLength)!!
    buffer.frameLength = frameLength
    val samples = buffer.int16ChannelData[0]
    for (channel in 0 until numberOfChannels) {
        for (frame in 0 until frameLength) {
            val sample = value(channel, firstFrame + frame)
            val position = frame * numberOfChannels + channel
            samples.put(position, (sample * 32768f).toInt().coerceIn(-32768, 32767).toShort())
        }
    }
    return buffer.replacePresentationTimeStamp(presentationTimeStamp)
}

fun calcMaximumStep(samples: List<Float>): Float {
    return samples.zip(samples.drop(1)).map { (a, b) -> abs(b - a) }.maxOrNull() ?: 0f
}
