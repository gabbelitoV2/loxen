package com.moblin.android.media.haishinkit.media.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

const val audioMixerFramesPerBlock = 1024
const val audioMixerFadeFrames = 256

private val risingFade: FloatArray = FloatArray(audioMixerFadeFrames) { index ->
    0.5f - 0.5f * cos(PI.toFloat() * (index.toFloat() + 0.5f) / audioMixerFadeFrames.toFloat())
}

private val fallingFade: FloatArray = FloatArray(audioMixerFadeFrames) { index ->
    1f - risingFade[index]
}

fun makeAudioMixerIndex(time: Long, sampleRate: Double): Long {
    val scale = sampleRate.toInt().toLong()
    val numerator = time * scale
    val denominator = 1_000_000L
    val sign = if (numerator < 0L) -1L else 1L
    val absolute = abs(numerator)
    val rounded = (absolute + denominator / 2L) / denominator
    return sign * rounded
}

fun makeAudioMixerSamples(count: Int): FloatArray {
    return FloatArray(count) { 0f }
}

fun calcAudioMixerPeak(samples: FloatArray, count: Int): Float {
    var peak = 0f
    for (i in 0 until count) {
        val value = abs(samples[i])
        if (value > peak) {
            peak = value
        }
    }
    return peak
}

fun fadeInAudioMixerSamples(samples: FloatArray,
                            position: Int = 0,
                            count: Int = audioMixerFadeFrames,
                            offset: Int = 0) {
    for (i in 0 until count) {
        samples[offset + i] = samples[offset + i] * risingFade[position + i]
    }
}

fun fadeOutAudioMixerSamples(samples: FloatArray,
                             position: Int = 0,
                             count: Int = audioMixerFadeFrames,
                             offset: Int = 0) {
    for (i in 0 until count) {
        samples[offset + i] = samples[offset + i] * fallingFade[position + i]
    }
}

fun crossfadeAudioMixerSamples(from: FloatArray,
                               to: FloatArray,
                               output: FloatArray) {
    val frames = audioMixerFadeFrames
    for (i in 0 until frames) {
        output[i] = from[i] * fallingFade[i]
    }
    for (i in 0 until frames) {
        output[i] = to[i] * risingFade[i] + output[i]
    }
}
