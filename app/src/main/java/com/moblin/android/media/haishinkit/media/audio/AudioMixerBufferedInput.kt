package com.moblin.android.media.haishinkit.media.audio

import com.moblin.android.media.MediaSample

class AudioMixerBufferedInput(private val sampleRate: Double) {
    var input: AudioMixerInput = AudioMixerInput(isBuiltin = false, sampleRate = sampleRate)
        private set
    val heldSampleBuffers: ArrayDeque<MediaSample> = ArrayDeque()

    fun append(sampleBuffer: MediaSample, measurePeak: Boolean) {
        input.append(sampleBuffer, sampleBuffer.presentationTimeUs, measurePeak = measurePeak)
    }

    fun hold(sampleBuffer: MediaSample, duration: Double) {
        val newest = sampleBuffer.presentationTimeUs
        val last = heldSampleBuffers.lastOrNull()
        if (last != null && newest < last.presentationTimeUs) {
            heldSampleBuffers.clear()
            resetInput()
        }
        heldSampleBuffers.addLast(sampleBuffer)
        while (heldSampleBuffers.size > 1 &&
            (newest - heldSampleBuffers[1].presentationTimeUs) / 1_000_000.0 >= duration
        ) {
            heldSampleBuffers.removeFirst()
            resetInput()
        }
    }

    fun appendHeld(measurePeak: Boolean) {
        for (sampleBuffer in heldSampleBuffers) {
            append(sampleBuffer, measurePeak = measurePeak)
        }
        heldSampleBuffers.clear()
    }

    private fun resetInput() {
        if (input.numberOfChannels > 0) {
            input = AudioMixerInput(isBuiltin = false, sampleRate = sampleRate)
        }
    }
}
