package com.moblin.android.media.haishinkit.media.audio

import android.media.MediaFormat
import com.moblin.android.media.MediaSample
import kotlin.math.abs
import kotlin.math.sin
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val startIndex: Long = 480_000L

@RunWith(RobolectricTestRunner::class)
class AudioMixerInputSuite {
    data class FormatCase(
        val commonFormat: Int,
        val numberOfChannels: Int,
        val interleaved: Boolean,
    ) {
        val testDescription: String
            get() {
                val sampleFormat = if (commonFormat == 3) "Int16" else "Float32"
                return "$sampleFormat, $numberOfChannels channels, interleaved $interleaved"
            }
    }

    data class PlacementCase(
        val testDescription: String,
        val isBuiltin: Boolean,
        val offset: Long,
        val shift: Long,
    ) {
        constructor(description: String, offset: Long, shift: Long) : this(description, false, offset, shift)

        constructor(description: String, offset: Long, shift: Long, isBuiltin: Boolean) : this(
            description,
            isBuiltin,
            offset,
            shift,
        )
    }

    @Test
    fun convertsFormats() {
        val cases = listOf(
            FormatCase(commonFormat = 3, numberOfChannels = 1, interleaved = true),
            FormatCase(commonFormat = 3, numberOfChannels = 4, interleaved = true),
            FormatCase(commonFormat = 3, numberOfChannels = 2, interleaved = false),
            FormatCase(commonFormat = 1, numberOfChannels = 2, interleaved = true),
            FormatCase(commonFormat = 1, numberOfChannels = 3, interleaved = false),
        )
        for (testCase in cases) {
            val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
            val format = createFormat(testCase.commonFormat, testCase.numberOfChannels, testCase.interleaved)
            val sampleBuffer = createSampleBuffers(1, format = format)[0]
            input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            val lastChannel = testCase.numberOfChannels - 1
            val before = FloatArray(8) { 1f }
            val first = FloatArray(768)
            val last = FloatArray(768)
            input.read(0, startIndex - 8L, 8, before)
            input.read(0, startIndex + 256L, 768, first)
            input.read(lastChannel, startIndex + 256L, 768, last)
            assertEquals(testCase.numberOfChannels, input.numberOfChannels)
            assertEquals(startIndex + 1024L, input.writeIndex)
            assertEquals(List(8) { 0f }, before.toList())
            assertEquals(createNoise(0, 256 until 1024), first.toList())
            assertEquals(createNoise(lastChannel, 256 until 1024), last.toList())
        }
    }

    @Test
    fun convertsOtherSampleRates() {
        val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
        val format = createFormat(3, 2, true, sampleRate = 44100.0)
        val sampleBuffers = createSampleBuffers(100, format = format, value = { _, frame ->
            (0.5 * sin(2.0 * Math.PI * 1000.0 * frame.toDouble() / 44100.0)).toFloat()
        })
        for (sampleBuffer in sampleBuffers) {
            input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
        }
        val samples = FloatArray(48000)
        input.read(1, startIndex + 24000L, 48000, samples)
        assertTrue(samples.toList().zip(createSine(24000 until 72000)).all { (a, b) -> abs(a - b) < 0.01f })
    }

    @Test
    fun placesBuffers() {
        val cases = listOf(
            PlacementCase("96 frames early", -96, 0),
            PlacementCase("96 frames late", 96, 0),
            PlacementCase("gap", 500, 500),
            PlacementCase("largest gap", 2400, 2400),
            PlacementCase("overlap", -300, -300),
            PlacementCase("covered buffer", -1024, -1024),
            PlacementCase("resync", 3000, 3000),
            PlacementCase("builtin resync backward", -3000, -3000, true),
        )
        for (testCase in cases) {
            val input = AudioMixerInput(isBuiltin = testCase.isBuiltin, sampleRate = 48000.0)
            for (sampleBuffer in createSampleBuffers(3, offset = testCase.offset)) {
                input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            }
            val end = FloatArray(256)
            val silence = FloatArray(maxOf(testCase.shift, 0L).toInt()) { 1f }
            input.read(0, input.writeIndex - 256L, 256, end)
            input.read(0, startIndex + 1024L, silence.size, silence)
            assertEquals(startIndex + 3072L + testCase.shift, input.writeIndex)
            assertEquals(createNoise(0, 2816 until 3072), end.toList())
            assertEquals(List(silence.size) { 0f }, silence.toList())
        }
    }

    @Test
    fun fadesJoins() {
        val cases = listOf(
            PlacementCase("gap", 500, 500),
            PlacementCase("overlap", -300, -300),
            PlacementCase("resync", 3000, 3000),
            PlacementCase("builtin resync", 3000, 3000, true),
        )
        for (testCase in cases) {
            val input = AudioMixerInput(isBuiltin = testCase.isBuiltin, sampleRate = 48000.0)
            for (sampleBuffer in createSampleBuffers(2, offset = testCase.offset)) {
                input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            }
            val join = 1024 + maxOf(testCase.shift, 0L).toInt()
            val first = join - testCase.shift.toInt()
            val fadeOut = FloatArray(256)
            val fadeIn = FloatArray(256)
            input.read(0, startIndex + 768L, 256, fadeOut)
            input.read(0, startIndex + join.toLong(), 256, fadeIn)
            assertEquals(
                createNoise(0, 768 until 1024).zip(createFallingFade()).map { (a, b) -> a * b },
                fadeOut.toList(),
            )
            assertEquals(
                createNoise(0, first until first + 256).zip(createRisingFade()).map { (a, b) -> a * b },
                fadeIn.toList(),
            )
        }
    }

    @Test
    fun fadesInAcrossSmallBuffers() {
        val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
        for (sampleBuffer in createSampleBuffers(3, frameLength = 100)) {
            input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
        }
        val samples = FloatArray(256)
        input.read(0, startIndex, 256, samples)
        assertEquals(
            createNoise(0, 0 until 256).zip(createRisingFade()).map { (a, b) -> a * b },
            samples.toList(),
        )
    }

    @Test
    fun builtinAbsorbsTimestampSteps() {
        for (step in listOf(97, 700, -97, -700)) {
            val input = AudioMixerInput(isBuiltin = true, sampleRate = 48000.0)
            val sampleBuffers = createSampleBuffers(3)
            val offset = cmTimeUs(step.toLong(), 48000)
            input.append(sampleBuffers[0], sampleBuffers[0].presentationTimeUs)
            input.append(sampleBuffers[1], sampleBuffers[1].presentationTimeUs + offset)
            input.append(sampleBuffers[2], sampleBuffers[2].presentationTimeUs)
            val samples = FloatArray(2816)
            input.read(0, startIndex + 256L, 2816, samples)
            assertEquals(createNoise(0, 256 until 3072), samples.toList())
            assertEquals(startIndex + 3072L, input.writeIndex)
        }
    }

    @Test
    fun slipsFollowTimestamps() {
        for (ppm in listOf(200.0, -200.0)) {
            val input = AudioMixerInput(isBuiltin = true, sampleRate = 48000.0)
            val format = createFormat(1, 1, false)
            val sampleBuffers = createSampleBuffers(
                940,
                format = format,
                ppm = ppm,
                value = { channel, frame -> createSine(channel, frame) },
            )
            for (sampleBuffer in sampleBuffers) {
                input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            }
            val last = sampleBuffers.last()
            val lastIndex = makeAudioMixerIndex(last.presentationTimeUs, 48000.0) + 1024L
            val samples = FloatArray(96000)
            input.read(0, input.writeIndex - 96000L, 96000, samples)
            assertTrue(abs(input.writeIndex - lastIndex) < 96L)
            assertTrue(calcMaximumStep(samples.toList()) < maximumSineStep * (1f + Math.PI.toFloat() / 512f))
        }
    }

    @Test
    fun builtinDoesNotSlipSmallBuffers() {
        for (ppm in listOf(2000.0, -2000.0)) {
            val input = AudioMixerInput(isBuiltin = true, sampleRate = 48000.0)
            for (sampleBuffer in createSampleBuffers(400, frameLength = 256, ppm = ppm)) {
                input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            }
            val samples = FloatArray(1024)
            input.read(0, startIndex + 101_376L, 1024, samples)
            assertEquals(createNoise(0, 101_376 until 102_400), samples.toList())
            assertEquals(startIndex + 102_400L, input.writeIndex)
        }
    }

    @Test
    fun gapAfterWraparoundIsSilent() {
        val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
        val sampleBuffers = createSampleBuffers(601)
        for (sampleBuffer in sampleBuffers.dropLast(1)) {
            input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
        }
        val last = sampleBuffers[600]
        input.append(last, last.presentationTimeUs + cmTimeUs(500, 48000))
        val silence = FloatArray(500) { 1f }
        input.read(0, startIndex + 600L * 1024, 500, silence)
        assertEquals(List(500) { 0f }, silence.toList())
        assertEquals(startIndex + 601L * 1024 + 500L, input.writeIndex)
    }

    @Test
    fun backwardResyncClearsRing() {
        for (isBuiltin in listOf(true, false)) {
            val input = AudioMixerInput(isBuiltin = isBuiltin, sampleRate = 48000.0)
            val sampleBuffers = createSampleBuffers(601)
            for (sampleBuffer in sampleBuffers.dropLast(1)) {
                input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
            }
            val last = sampleBuffers[600]
            input.append(last, last.presentationTimeUs - cmTimeUs(3000, 48000))
            val abandoned = FloatArray(1976) { 1f }
            input.read(0, input.oldestIndex, 1976, abandoned)
            assertEquals(List(1976) { 0f }, abandoned.toList())
            assertEquals(startIndex + 601L * 1024 - 3000L, input.writeIndex)
        }
    }

    @Test
    fun readsAcrossRingWraparound() {
        val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
        for (sampleBuffer in createSampleBuffers(600)) {
            input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
        }
        val wrapped = FloatArray(8)
        val oldest = FloatArray(8) { 1f }
        input.read(0, (1L shl 20) - 4L, 8, wrapped)
        input.read(0, input.oldestIndex - 4L, 8, oldest)
        assertEquals(startIndex + 600L * 1024, input.writeIndex)
        assertEquals(startIndex + 600L * 1024 - (1L shl 18), input.oldestIndex)
        assertEquals(createNoise(0, 568_572 until 568_580), wrapped.toList())
        assertEquals(listOf(0f, 0f, 0f, 0f) + createNoise(0, 352_256 until 352_260), oldest.toList())
    }

    @Test
    fun readsZerosOutsideInput() {
        val input = AudioMixerInput(isBuiltin = false, sampleRate = 48000.0)
        val sampleBuffer = createSampleBuffers(1)[0]
        input.append(sampleBuffer, sampleBuffer.presentationTimeUs)
        val end = FloatArray(8) { 1f }
        val missingChannel = FloatArray(8) { 1f }
        input.read(0, startIndex + 1020L, 8, end)
        input.read(1, startIndex + 300L, 8, missingChannel)
        assertEquals(createNoise(0, 1020 until 1024) + listOf(0f, 0f, 0f, 0f), end.toList())
        assertEquals(List(8) { 0f }, missingChannel.toList())
    }

    @Test
    fun crossfadesFromFirstToSecond() {
        val ones = FloatArray(audioMixerFadeFrames) { 1f }
        val zeros = FloatArray(audioMixerFadeFrames) { 0f }
        val fadeOut = FloatArray(audioMixerFadeFrames)
        val fadeIn = FloatArray(audioMixerFadeFrames)
        crossfadeAudioMixerSamples(ones, zeros, fadeOut)
        crossfadeAudioMixerSamples(zeros, ones, fadeIn)
        assertEquals(createFallingFade(), fadeOut.toList())
        assertEquals(createRisingFade(), fadeIn.toList())
    }
}

private fun createSampleBuffers(
    count: Int,
    format: MediaFormat = createFormat(3, 1, true),
    frameLength: Int = 1024,
    offset: Long = 0L,
    ppm: Double = 0.0,
    value: (Int, Int) -> Float = { channel, frame -> createNoise(channel, frame) },
): List<MediaSample> {
    val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).toLong()
    val start = startIndex * sampleRate / 48000L
    return (0 until count).map { index ->
        var timestamp = start + Math.round(
            (frameLength * index).toDouble() * (1.0 + ppm / 1_000_000.0),
        )
        if (index > 0) {
            timestamp += offset
        }
        val time = timestamp * 1_000_000L / sampleRate
        createSampleBuffer(
            format,
            frameLength * index,
            time,
            frameLength = frameLength,
            value = value,
        )
    }
}

private fun cmTimeUs(value: Long, timescale: Int): Long = value * 1_000_000L / timescale
