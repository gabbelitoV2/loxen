package com.moblin.android.media.haishinkit.media.audio

import android.media.AudioFormat
import android.media.MediaFormat
import com.moblin.android.media.MediaSample
import com.moblin.android.platform.audio.*
import com.moblin.android.platform.avfoundation.*
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Assert.assertArrayEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val startIndex: Long = 480_000L
private const val pcmStep = 2f / 32768f

private fun assertSamples(expected: List<Float>, actual: List<Float>) {
    assertEquals(expected.size, actual.size)
    assertArrayEquals(expected.toFloatArray(), actual.toFloatArray(), pcmStep)
}
private val cameraId: UUID = UUID.randomUUID()

@RunWith(RobolectricTestRunner::class)
class AudioMixerSuite {
    data class FormatCase(
        val buffered: Boolean,
        val commonFormat: Int,
        val numberOfChannels: Int,
        val interleaved: Boolean
    ) {
        val testDescription: String
            get() {
                val sampleFormat = if (commonFormat == AudioFormat.ENCODING_PCM_16BIT) "Int16" else "Float32"
                return "${if (buffered) "buffered" else "builtin"} $sampleFormat, $numberOfChannels channels"
            }
    }

    data class GainCase(
        val sourceGain: Float,
        val masterGain: Float,
        val masterMuted: Boolean
    ) {
        val testDescription: String
            get() = "gain $sourceGain, master gain $masterGain, muted $masterMuted"
    }

    data class ClipCase(
        val testDescription: String,
        val value: Float,
        val masterGain: Float,
        val expected: Float
    )

    data class DelayCase(
        val delay: Double,
        val frame: Int,
        val latency: Long
    ) {
        val testDescription: String
            get() = "$delay s"
    }

    data class BuiltinDelayCase(
        val builtinDelay: Double,
        val frame: Int
    ) {
        val testDescription: String
            get() = "$builtinDelay s"
    }

    data class PacingCase(
        val testDescription: String,
        val offsets: Map<Int, Int>,
        val skippedTicks: Set<Int>,
        val blocksPerTick: Map<Int, Int>
    )

    data class DelayChangeCase(
        val testDescription: String,
        val delays: Map<Int, Double>
    )

    data class PullCase(
        val delay: Double,
        val lookahead: Long
    ) {
        val testDescription: String
            get() = "$delay s"
    }

    data class MonoCase(
        val left: Float,
        val right: Float,
        val expected: Float
    ) {
        val testDescription: String
            get() = "left $left and right $right"
    }

    data class ChannelCase(
        val testDescription: String,
        val channelsMap: Map<Int, Int>,
        val left: Int,
        val right: Int
    )

    @Test
    fun passesThrough() {
        val cases = listOf(
            FormatCase(
                buffered = false,
                commonFormat = AudioFormat.ENCODING_PCM_FLOAT,
                numberOfChannels = 2,
                interleaved = false
            ),
            FormatCase(
                buffered = true,
                commonFormat = AudioFormat.ENCODING_PCM_16BIT,
                numberOfChannels = 2,
                interleaved = true
            ),
            FormatCase(
                buffered = true,
                commonFormat = AudioFormat.ENCODING_PCM_16BIT,
                numberOfChannels = 1,
                interleaved = true
            )
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            val format = createFormat(testCase.commonFormat, testCase.numberOfChannels, testCase.interleaved)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings(cameraId = if (testCase.buffered) cameraId else null))
                )
            )
            val output = Output()
            for (tick in 0 until 60) {
                if (testCase.buffered) {
                    bufferedAudios.append(cameraId, createSampleBuffer(format, tick))
                } else {
                    mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
                }
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val frames = 256 until output.end
            assertTrue(output.isContinuous)
            assertEquals(ticksToUs(startIndex - 2400), output.presentationTimeStamps.first())
            assertSamples(List(2400) { 0f }, output.samples(0, -2400 until 0))
            assertSamples(createNoise(0, frames), output.samples(0, frames))
            assertSamples(createNoise(testCase.numberOfChannels - 1, frames), output.samples(1, frames))
        }
    }

    @Test
    fun sumsSources() {
        val mixer = AudioMixer()
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        val builtinFormat = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        val bufferedFormat = createFormat(AudioFormat.ENCODING_PCM_16BIT, 2, true)
        mixer.update(
            settings = createMixerSettings(
                listOf(
                    createSettings(id = "builtin"),
                    createSettings(id = "buffered", cameraId = cameraId, gain = 0.25f)
                )
            )
        )
        val output = Output()
        for (tick in 0 until 40) {
            mixer.appendBuiltin(createSampleBuffer(builtinFormat, tick), createTime(tick))
            bufferedAudios.append(
                cameraId,
                createSampleBuffer(bufferedFormat, tick) { channel, frame -> createNoise(channel + 2, frame) }
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val frames = 256 until output.end
        val left = createNoise(0, frames).zip(createNoise(2, frames)).map { (a, b) -> a + 0.25f * b }
        val right = createNoise(1, frames).zip(createNoise(3, frames)).map { (a, b) -> a + 0.25f * b }
        assertTrue(output.isContinuous)
        assertSamples(left, output.samples(0, frames))
        assertSamples(right, output.samples(1, frames))
    }

    @Test
    fun clipsAtFullScale() {
        val cases = listOf(
            ClipCase("positive sum", 0.75f, 1f, 1f),
            ClipCase("negative sum", -0.75f, 1f, -1f),
            ClipCase("+24 dB output gain", 0.1f, 15.85f, 1f)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(
                settings = createMixerSettings(
                    listOf(
                        createSettings(id = "builtin"),
                        createSettings(id = "buffered", cameraId = cameraId)
                    )
                )
            )
            mixer.setMasterGain(testCase.masterGain)
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            val output = Output()
            for (tick in 0 until 40) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, _ -> testCase.value },
                    createTime(tick)
                )
                bufferedAudios.append(cameraId, createSampleBuffer(format, tick) { _, _ -> testCase.value })
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            assertTrue(output.isContinuous)
            assertTrue(output.samples(0, 4096 until output.end).all { abs(it - testCase.expected) <= pcmStep })
            assertTrue(output.samples(1, 4096 until output.end).all { abs(it - testCase.expected) <= pcmStep })
        }
    }

    @Test
    fun rampsGainChanges() {
        val cases = listOf(
            GainCase(sourceGain = 0.25f, masterGain = 1f, masterMuted = false),
            GainCase(sourceGain = 1f, masterGain = 0.25f, masterMuted = false),
            GainCase(sourceGain = 1f, masterGain = 1f, masterMuted = true)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 40) {
                if (tick == 10) {
                    mixer.setMasterGain(testCase.masterGain)
                    mixer.setMasterMuted(testCase.masterMuted)
                } else if (tick == 20) {
                    mixer.update(
                        settings = createMixerSettings(listOf(createSettings(gain = testCase.sourceGain)))
                    )
                }
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, _ -> 0.5f },
                    createTime(tick)
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val gain = if (testCase.masterMuted) 0f else 0.5f * testCase.sourceGain * testCase.masterGain
            val samples = output.samples(1, 4096 until output.end)
            assertTrue(output.isContinuous)
            assertEquals(40, output.presentationTimeStamps.size)
            assertEquals(0.5f, samples.first())
            assertEquals(gain, samples.last())
            assertTrue(calcMaximumStep(samples) < (0.5f - gain) / 1024f + 1e-6f)
        }
    }

    @Test
    fun delaysContent() {
        val cases = listOf(
            DelayCase(delay = 0.0, frame = 30000, latency = 2400L),
            DelayCase(delay = 0.0001, frame = 30005, latency = 2400L),
            DelayCase(delay = 2.0, frame = 126_000, latency = 2400L),
            DelayCase(delay = -0.2, frame = 20400, latency = 12000L),
            DelayCase(delay = -0.5, frame = 6000, latency = 26400L)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(
                settings = createMixerSettings(listOf(createSettings(delay = testCase.delay)))
            )
            val output = Output()
            for (tick in 0 until 130) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, frame -> if (frame == 30000) 0.5f else 0f },
                    createTime(tick)
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            assertEquals(testCase.latency, mixer.latency)
            assertTrue(output.isContinuous)
            assertEquals(ticksToUs(startIndex - testCase.latency), output.presentationTimeStamps.first())
            assertEquals(listOf(testCase.frame), output.frames { it != 0f })
            assertSamples(listOf(0.5f), output.samples(0, testCase.frame until testCase.frame + 1))
            assertSamples(listOf(0.5f), output.samples(1, testCase.frame until testCase.frame + 1))
        }
    }

    @Test
    fun builtinDelayMovesContentOnce() {
        val cases = listOf(
            BuiltinDelayCase(builtinDelay = 0.0, frame = 30000),
            BuiltinDelayCase(builtinDelay = 0.07, frame = 33360)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 60) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, frame -> if (frame == 30000) 0.5f else 0f },
                    createTime(tick),
                    delay = testCase.builtinDelay
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            assertTrue(output.isContinuous)
            assertEquals(ticksToUs(startIndex - 2400), output.presentationTimeStamps.first())
            assertEquals(listOf(testCase.frame), output.frames { it != 0f })
        }
    }

    @Test
    fun rendersAtOutputSampleRate() {
        for (numberOfChannels in listOf(1, 2)) {
            val mixer = AudioMixer(
                format = AudioMixerOutputFormat(sampleRate = 44100.0, numberOfChannels = numberOfChannels)
            )
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings()),
                    outputFormat = AudioMixerOutputFormat(
                        sampleRate = 44100.0,
                        numberOfChannels = numberOfChannels
                    )
                )
            )
            val blocks = mutableListOf<RenderedBlock>()
            val samples = mutableListOf<Float>()
            for (tick in 0 until 60) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { channel, frame -> createSine(channel, frame) },
                    createTime(tick)
                )
                mixer.renderBlocks(createTime(tick + 1)) { block ->
                    val buffer = block.buffer
                    val frameLength = buffer.frameLength
                    blocks.add(
                        RenderedBlock(
                            presentationTimeStamp = block.presentationTimeStamp,
                            frames = frameLength,
                            sampleRate = buffer.format!!.getInteger(MediaFormat.KEY_SAMPLE_RATE),
                            channelCount = buffer.format!!.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        )
                    )
                    samples.addAll(channelFloats(buffer, 0, frameLength))
                }
            }
            val peak = samples.maxOfOrNull { abs(it) } ?: 0f
            assertTrue(blocks.size >= 50)
            assertTrue(blocks.all {
                it.frames == 1024 && it.sampleRate == 44100 && it.channelCount == numberOfChannels
            })
            val expectedDiff = 1024.0 * 1_000_000.0 / 44100.0
            assertTrue(blocks.zipWithNext().all { (a, b) ->
                abs((b.presentationTimeStamp - a.presentationTimeStamp).toDouble() - expectedDiff) < 1.0
            })
            assertTrue(abs(peak - 0.5f) < 0.02f)
        }
    }

    @Test
    fun convertsDelaysAtOutputSampleRate() {
        val mixer = AudioMixer(format = AudioMixerOutputFormat(sampleRate = 44100.0))
        mixer.update(
            settings = createMixerSettings(
                listOf(createSettings(delay = -0.2)),
                outputFormat = AudioMixerOutputFormat(sampleRate = 44100.0)
            )
        )
        assertEquals(2400L + 8820L, mixer.latency)
    }

    @Test
    fun averagesChannelsToMono() {
        val cases = listOf(
            MonoCase(left = 0.2f, right = 0.6f, expected = 0.4f),
            MonoCase(left = 1f, right = -1f, expected = 0f),
            MonoCase(left = -0.5f, right = -0.5f, expected = -0.5f)
        )
        for (testCase in cases) {
            val mixer = AudioMixer(format = AudioMixerOutputFormat(numberOfChannels = 1))
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings()),
                    outputFormat = AudioMixerOutputFormat(numberOfChannels = 1)
                )
            )
            var last: List<Float> = emptyList()
            val channelCounts = mutableSetOf<Int>()
            for (tick in 0 until 20) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { channel, _ ->
                        if (channel == 0) testCase.left else testCase.right
                    },
                    createTime(tick)
                )
                mixer.renderBlocks(createTime(tick + 1)) { block ->
                    val buffer = block.buffer
                    channelCounts.add(buffer.format!!.getInteger(MediaFormat.KEY_CHANNEL_COUNT))
                    last = channelFloats(buffer, 0, buffer.frameLength)
                }
            }
            assertEquals(setOf(1), channelCounts)
            assertTrue(last.isNotEmpty())
            assertTrue(last.all { abs(it - testCase.expected) < pcmStep })
        }
    }

    @Test
    fun rendersOneBlockPerTick() {
        val cases = listOf(
            PacingCase(
                testDescription = "ticks on block boundaries",
                offsets = (10 until 40).associateWith { if (it % 2 == 0) -96 else 96 },
                skippedTicks = emptySet(),
                blocksPerTick = emptyMap()
            ),
            PacingCase(
                testDescription = "late tick",
                offsets = mapOf(20 to 1536),
                skippedTicks = emptySet(),
                blocksPerTick = emptyMap()
            ),
            PacingCase(
                testDescription = "early tick",
                offsets = mapOf(20 to -400),
                skippedTicks = emptySet(),
                blocksPerTick = emptyMap()
            ),
            PacingCase(
                testDescription = "missed ticks",
                offsets = emptyMap(),
                skippedTicks = setOf(20, 21, 22),
                blocksPerTick = mapOf(20 to 0, 21 to 0, 22 to 0, 23 to 3)
            )
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            val blocksPerTick = mutableListOf<Int>()
            for (tick in 0 until 50) {
                mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
                var blocks = 0
                if (!testCase.skippedTicks.contains(tick)) {
                    val offset = (testCase.offsets[tick] ?: 0).toLong()
                    val now = ticksToUs(startIndex + 1024L * (tick + 1) + offset)
                    mixer.renderBlocks(now) { block ->
                        output.append(block)
                        blocks += 1
                    }
                }
                blocksPerTick.add(blocks)
            }
            assertTrue(output.isContinuous)
            assertEquals(
                (0 until 50).map { testCase.blocksPerTick[it] ?: 1 },
                blocksPerTick
            )
        }
    }

    @Test
    fun negativeDelayPausesDelivery() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        val blocksPerTick = mutableListOf<Int>()
        for (tick in 0 until 60) {
            if (tick == 20) {
                mixer.update(settings = createMixerSettings(listOf(createSettings(delay = -0.2))))
            } else if (tick == 40) {
                mixer.update(settings = createMixerSettings(listOf(createSettings())))
            }
            mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
            var blocks = 0
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
                blocks += 1
            }
            blocksPerTick.add(blocks)
        }
        val earlyFrom = 20 * 1024 - 2400 + 256
        val earlyTo = 30 * 1024 - 2400
        val early = earlyFrom until earlyTo
        val late = (30 * 1024 - 2400 + 256) until output.end
        val earlyContent = createNoise(0, (earlyFrom + 9600) until (earlyTo + 9600))
        assertEquals(2400L, mixer.latency)
        assertTrue(output.isContinuous)
        assertEquals(60, output.presentationTimeStamps.size)
        assertTrue(blocksPerTick.subList(20, 30).all { it == 0 })
        assertSamples(earlyContent, output.samples(0, early))
        assertSamples(createNoise(1, late), output.samples(1, late))
    }

    @Test
    fun delayChangesCrossfade() {
        val cases = listOf(
            DelayChangeCase(testDescription = "half a period", delays = mapOf(20 to 0.0105)),
            DelayChangeCase(
                testDescription = "slider drag",
                delays = (20 until 40).associateWith { tick -> (tick - 19).toDouble() * 0.0123 }
            )
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 80) {
                val delay = testCase.delays[tick]
                if (delay != null) {
                    mixer.update(settings = createMixerSettings(listOf(createSettings(delay = delay))))
                }
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { channel, frame -> createSine(channel, frame) },
                    createTime(tick)
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val samples = output.samples(0, 2048 until output.end)
            val peak = assertNotNull(samples.maxOfOrNull { abs(it) })
            assertTrue(output.isContinuous)
            assertTrue(peak <= 0.5f)
            assertTrue(
                calcMaximumStep(samples) < peak * (2f * maximumSineStep + 2f * PI.toFloat() / 512f)
            )
        }
    }

    @Test
    fun delayChangesSeekOnceToNewest() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 40) {
            if (tick == 20) {
                mixer.update(settings = createMixerSettings(listOf(createSettings(delay = 0.0123))))
                mixer.update(settings = createMixerSettings(listOf(createSettings(delay = 0.0246))))
                mixer.update(settings = createMixerSettings(listOf(createSettings(delay = 0.0369))))
            }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { channel, frame -> createSine(channel, frame) },
                createTime(tick)
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val seek = 20 * 1024 - 2400
        val frames = (seek + 256) until output.end
        val crossfade = output.samples(0, (seek - 1) until (seek + 257))
        val delayed = createSine(
            (frames.first - 1771) until (frames.last + 1 - 1771)
        )
        assertTrue(output.isContinuous)
        assertSamples(createSine(256 until seek), output.samples(0, 256 until seek))
        assertSamples(delayed, output.samples(0, frames))
        assertTrue(calcMaximumStep(crossfade) < maximumSineStep + PI.toFloat() / 512f)
    }

    @Test
    fun delayChangeToUnwrittenInputFadesOut() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 60) {
            if (tick < 20) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, _ -> 0.5f },
                    createTime(tick)
                )
            }
            if (tick == 20) {
                mixer.update(settings = createMixerSettings(listOf(createSettings(delay = -0.2))))
            }
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val end = 20 * 1024
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 4096 until end - 256).all { it == 0.5f })
        assertSamples(
            createFallingFade().map { 0.5f * it },
            output.samples(0, (end - 256) until end)
        )
        assertTrue(output.samples(0, end until output.end).all { it == 0f })
    }

    @Test
    fun channelsMapChangeCrossfades() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        mixer.update(
            settings = createMixerSettings(
                listOf(createSettings()),
                channelsMap = mapOf(0 to 0, 1 to 0)
            )
        )
        val output = Output()
        for (tick in 0 until 40) {
            if (tick == 20) {
                mixer.update(
                    settings = createMixerSettings(
                        listOf(createSettings()),
                        channelsMap = mapOf(0 to 1, 1 to 1)
                    )
                )
            }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { channel, _ ->
                    if (channel == 0) 0.5f else 0.25f
                },
                createTime(tick)
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val samples = output.samples(1, 4096 until output.end)
        assertTrue(output.isContinuous)
        assertEquals(0.5f, samples.first())
        assertEquals(0.25f, samples.last())
        assertTrue(calcMaximumStep(samples) < 0.25f / 1024f + 1e-6f)
        assertEquals(1, mixer.sources.size)
    }

    @Test
    fun removedSourcesFadeOut() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(
            settings = createMixerSettings(
                listOf(
                    createSettings(id = "builtin"),
                    createSettings(id = "buffered", cameraId = cameraId)
                )
            )
        )
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        val output = Output()
        for (tick in 0 until 50) {
            if (tick == 20) {
                mixer.update(
                    settings = createMixerSettings(listOf(createSettings(id = "builtin")))
                )
            } else if (tick == 30) {
                mixer.update(settings = createMixerSettings(emptyList()))
            }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.25f },
                createTime(tick)
            )
            bufferedAudios.append(
                cameraId,
                createSampleBuffer(format, tick) { _, _ -> 0.5f }
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val samples = output.samples(0, 4096 until output.end)
        assertTrue(output.isContinuous)
        assertEquals(50, output.presentationTimeStamps.size)
        assertEquals(0.75f, samples.first())
        assertTrue(output.samples(0, (20 * 1024) until (27 * 1024)).all { it == 0.25f })
        assertTrue(samples.takeLast(15 * 1024).all { it == 0f })
        assertTrue(calcMaximumStep(samples) < 0.5f / 1024f + 1e-6f)
        assertTrue(mixer.sources.isEmpty())
        assertNull(mixer.builtinInput)
        assertTrue(mixer.bufferedInputs.isEmpty())
    }

    @Test
    fun replacedSourceDoesNotReplay() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(
            settings = createMixerSettings(listOf(createSettings(id = "usb")))
        )
        val output = Output()
        for (tick in 0 until 160) {
            if (tick == 60) {
                mixer.update(
                    settings = createMixerSettings(
                        listOf(createSettings(id = "builtin", delay = 1.5))
                    )
                )
            }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, frame ->
                    if (frame == 30000 || frame == 70000) 0.5f else 0f
                },
                createTime(tick)
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        assertTrue(output.isContinuous)
        assertEquals(listOf(30000, 142_000), output.frames { it != 0f })
        assertSamples(listOf(0.5f), output.samples(0, 142_000 until 142_001))
    }

    @Test
    fun stalledSourceFadesOut() {
        for (lastFrameLength in listOf(600, 672, 928)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 40) {
                if (tick < 20) {
                    val frameLength = if (tick == 19) lastFrameLength else 1024
                    val sampleBuffer = createSampleBuffer(
                        format,
                        tick,
                        frameLength = frameLength
                    ) { _, _ -> 0.5f }
                    mixer.appendBuiltin(sampleBuffer, createTime(tick))
                }
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val end = 19 * 1024 + lastFrameLength
            assertTrue(output.isContinuous)
            assertEquals(40, output.presentationTimeStamps.size)
            assertTrue(output.samples(0, 4096 until end - 256).all { it == 0.5f })
            assertSamples(
                createFallingFade().map { 0.5f * it },
                output.samples(0, (end - 256) until end)
            )
            assertTrue(output.samples(1, end until output.end).all { it == 0f })
        }
    }

    @Test
    fun backwardResyncSilencesSource() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 40) {
            val earlyTicks = if (tick == 20) 3300L else 0L
            val presentationTimeStamp = ticksToUs(startIndex + 1024L * tick - earlyTicks)
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                presentationTimeStamp
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val cut = 20 * 1024 - 2400
        val end = 21 * 1024 - 3300
        val resync = 21 * 1024
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 4096 until cut).all { it == 0.5f })
        assertSamples(
            createFallingFade().takeLast(end - cut).map { 0.5f * it },
            output.samples(0, cut until end)
        )
        assertTrue(output.samples(0, end until resync).all { it == 0f })
        assertSamples(
            createRisingFade().map { 0.5f * it },
            output.samples(0, resync until (resync + 256))
        )
        assertTrue(output.samples(0, (resync + 256) until output.end).all { it == 0.5f })
    }

    @Test
    fun stalledSourceFadesBackIn() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 50) {
            if (tick < 20 || tick >= 30) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, _ -> 0.5f },
                    createTime(tick)
                )
            }
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val samples = output.samples(0, 4096 until output.end)
        assertTrue(output.isContinuous)
        assertTrue(samples.contains(0f))
        assertTrue(samples.takeLast(5 * 1024).all { it == 0.5f })
        assertTrue(calcMaximumStep(samples) < 0.5f * PI.toFloat() / 512f + pcmStep)
    }

    @Test
    fun lateInputPlays() {
        for (lateFrames in listOf(1200L, 4800L)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 50) {
                val now = ticksToUs(startIndex + 1024L * (tick + 1) + lateFrames)
                mixer.renderBlocks(now) { block -> output.append(block) }
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { _, _ -> 0.5f },
                    createTime(tick)
                )
                mixer.measureLatency { now }
            }
            assertEquals(lateFrames + 1792L, mixer.latency)
            assertTrue(output.isContinuous)
            assertTrue(output.left.takeLast(5 * 1024).all { it == 0.5f })
        }
    }

    @Test
    fun inputPlaysWithoutMoreLatencyWhenItBecomesLate() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 70) {
            val lateFrames: Long = if (tick < 20) 0L else 4800L
            val now = ticksToUs(startIndex + 1024L * (tick + 1) + lateFrames)
            mixer.renderBlocks(now) { block -> output.append(block) }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                createTime(tick)
            )
            mixer.measureLatency { now }
            if (tick == 19) {
                assertEquals(2400L, mixer.latency)
                assertEquals(false, mixer.builtinInput?.isMeasuringLatency)
            }
        }
        assertEquals(2400L, mixer.latency)
        assertEquals(false, mixer.builtinInput?.isMeasuringLatency)
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 4096 until output.end).all { it == 0.5f })
    }

    @Test
    fun singleLateInputKeepsLatency() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        for (tick in 0 until 30) {
            mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
            mixer.measureLatency { createTime(if (tick == 5) tick + 10 else tick + 1) }
        }
        assertEquals(2400L, mixer.latency)
    }

    @Test
    fun tooLateInputKeepsLatency() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 2, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        for (tick in 0 until 30) {
            mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
            mixer.measureLatency { createTime(tick + 40) }
        }
        assertEquals(2400L, mixer.latency)
    }

    @Test
    fun skipsForwardWhenOneSecondBehind() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings(cameraId = cameraId))))
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        val output = Output()
        val blocksPerTick = mutableListOf<Int>()
        for (tick in 0 until 100) {
            bufferedAudios.append(
                cameraId,
                createSampleBuffer(format, tick) { channel, frame -> createSine(channel, frame) }
            )
            if (tick in 20 until 90) {
                continue
            }
            var blocks = 0
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
                blocks += 1
            }
            blocksPerTick.add(blocks)
        }
        val steps = output.presentationTimeStamps.zipWithNext { a, b ->
            usToTicks(b) - usToTicks(a)
        }
        val skipped = 91 * 1024 - 3424
        val samples = output.left.takeLast(10 * 1024)
        val fade = skipped until (skipped + 256)
        val frames = (skipped + 256) until (skipped + 10 * 1024)
        assertTrue(blocksPerTick.all { it == 1 })
        assertEquals(listOf(71L * 1024L), steps.filter { it != 1024L })
        assertEquals(
            ticksToUs(startIndex + skipped.toLong()),
            output.presentationTimeStamps[20]
        )
        assertSamples(
            createSine(fade).zip(createRisingFade()).map { (a, b) -> a * b },
            samples.subList(0, 256).toList()
        )
        assertSamples(createSine(frames), samples.takeLast(frames.count()))
    }

    @Test
    fun playsAllBuiltinAfterStall() {
        for (stalledTicks in listOf(2, 9, 70, 200)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            val stallUpper = 20 + stalledTicks
            val stall = 20 until stallUpper
            for (tick in 0 until (stallUpper + 20)) {
                if (tick == stallUpper) {
                    mixer.renderBlocks(createTime(tick)) { block -> output.append(block) }
                    for (stalledTick in stall) {
                        mixer.appendBuiltin(
                            createSampleBuffer(format, stalledTick),
                            createTime(stalledTick)
                        )
                    }
                }
                if (stall.contains(tick)) {
                    continue
                }
                mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
                mixer.renderBlocks(createTime(tick + 1)) { block -> output.append(block) }
            }
            val frames = 256 until output.end
            assertTrue(output.isContinuous)
            assertTrue(output.end > (stallUpper + 16) * 1024)
            assertSamples(createNoise(0, frames), output.samples(0, frames))
        }
    }

    @Test
    fun builtinWrittenLateIsPlayed() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val output = Output()
        for (tick in 0 until 50) {
            if (tick < 20 || tick >= 30) {
                mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
            } else if (tick == 29) {
                for (lateTick in 20 until 30) {
                    mixer.appendBuiltin(
                        createSampleBuffer(format, lateTick),
                        createTime(lateTick)
                    )
                }
            }
            mixer.renderBlocks(createTime(tick + 1)) { block -> output.append(block) }
        }
        val frames = 256 until output.end
        assertTrue(output.isContinuous)
        assertSamples(createNoise(0, frames), output.samples(0, frames))
    }

    @Test
    fun stopsWaitingForBuiltinAfterTenTicks() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        val blocksPerTick = mutableListOf<Int>()
        for (tick in 0 until 45) {
            if (tick < 20) {
                mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
            }
            var blocks = 0
            mixer.renderBlocks(createTime(tick + 1)) { _ -> blocks += 1 }
            blocksPerTick.add(blocks)
        }
        assertEquals(
            List(22) { 1 } + List(10) { 0 } + listOf(10) + List(12) { 1 },
            blocksPerTick
        )
    }

    @Test
    fun delayedInputIsKeptAcrossLateTick() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(
            settings = createMixerSettings(
                listOf(
                    createSettings(id = "delayed", cameraId = cameraId, delay = 2.0),
                    createSettings(id = "early", delay = -0.5)
                )
            )
        )
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        val output = Output()
        for (tick in 0 until 320) {
            bufferedAudios.append(cameraId, createSampleBuffer(format, tick) { _, _ -> 0.5f })
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0f },
                createTime(tick)
            )
            if (tick in 150 until 160) {
                continue
            }
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        assertEquals(26400L, mixer.latency)
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, -26400 until 96000).all { it == 0f })
        assertTrue(output.samples(0, 96256 until output.end).all { it == 0.5f })
    }

    @Test
    fun overwrittenInputIsSilent() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings(delay = 2.0))))
        val output = Output()
        for (tick in 0 until 250) {
            val ahead: Long = if (tick < 150) 0L else 432_000L
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                ticksToUs(startIndex + 1024L * tick + ahead)
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val overwritten = 150 * 1024 - 2400
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 96256 until overwritten).all { it == 0.5f })
        assertTrue(output.samples(0, overwritten until output.end).all { it == 0f })
    }

    @Test
    fun picksChannels() {
        val cases = listOf(
            ChannelCase("channels 3 and 4", mapOf(0 to 2, 1 to 3), left = 2, right = 3),
            ChannelCase("channel 2 on both sides", mapOf(0 to 1, 1 to 1), left = 1, right = 1),
            ChannelCase("silent left", mapOf(0 to -1, 1 to 2), left = -1, right = 2),
            ChannelCase("missing channels", mapOf(0 to 4, 1 to 7), left = 0, right = 1)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 4, false)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings()),
                    channelsMap = testCase.channelsMap
                )
            )
            val output = Output()
            for (tick in 0 until 20) {
                mixer.appendBuiltin(createSampleBuffer(format, tick), createTime(tick))
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val frames = 256 until output.end
            assertSamples(createNoise(testCase.left, frames), output.samples(0, frames))
            assertSamples(createNoise(testCase.right, frames), output.samples(1, frames))
        }
    }

    @Test
    fun sendsSourceToBothChannels() {
        for (numberOfChannels in listOf(1, 2)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, numberOfChannels, false)
            mixer.update(settings = createMixerSettings(listOf(createSettings())))
            val output = Output()
            for (tick in 0 until 20) {
                mixer.appendBuiltin(
                    createSampleBuffer(format, tick) { channel, frame ->
                        0.5f * createNoise(channel, frame)
                    },
                    createTime(tick)
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val frames = 256 until output.end
            assertTrue(output.isContinuous)
            assertSamples(
                createNoise(0, frames).map { 0.5f * it },
                output.samples(0, frames)
            )
            assertSamples(
                createNoise(numberOfChannels - 1, frames).map { 0.5f * it },
                output.samples(1, frames)
            )
        }
    }

    @Test
    fun sourceWithoutGainStaysSilentUntilGainIsSet() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings(gain = 0f))))
        val output = Output()
        for (tick in 0 until 40) {
            if (tick == 20) {
                mixer.update(settings = createMixerSettings(listOf(createSettings())))
            }
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                createTime(tick)
            )
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
        }
        val samples = output.samples(0, 0 until output.end)
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 0 until (16 * 1024)).all { it == 0f })
        assertEquals(0.5f, samples.last())
        assertTrue(calcMaximumStep(samples) < 0.5f / 1024f + 1e-6f)
    }

    @Test
    fun statusHasInputFormatAndPeak() {
        for (numberOfChannels in listOf(1, 2)) {
            val mixer = AudioMixer()
            val format = createFormat(
                AudioFormat.ENCODING_PCM_FLOAT,
                numberOfChannels,
                false,
                sampleRate = 44100.0
            )
            mixer.update(
                settings = createMixerSettings(
                    listOf(
                        createSettings(id = "mic", cameraId = cameraId, gain = 0f),
                        createSettings(id = "builtin")
                    ),
                    isMonitoring = true
                )
            )
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            for (tick in 0 until 30) {
                bufferedAudios.append(
                    cameraId,
                    createSampleBuffer(format, tick) { _, _ -> 0.5f }
                )
                while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
                }
            }
            val status = mixer.takeStatus()
            assertEquals(listOf("mic"), status.inputs.keys.sorted())
            assertEquals<AudioMixerInputFormat?>(
                AudioMixerInputFormat(
                    sampleRate = 44100.0,
                    numberOfChannels = numberOfChannels
                ),
                status.inputs["mic"]?.format
            )
            assertTrue((status.inputs["mic"]?.peak ?: 0f) >= 0.5f)
            assertEquals(0f, mixer.takeStatus().inputs["mic"]?.peak)
        }
    }

    @Test
    fun statusHasOutputPeak() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(
            settings = createMixerSettings(listOf(createSettings()), isMonitoring = true)
        )
        mixer.setMasterGain(0.5f)
        for (tick in 0 until 20) {
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                createTime(tick)
            )
            while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
            }
            if (tick == 10) {
                mixer.takeStatus()
            }
        }
        assertEquals(0.25f, mixer.takeStatus().outputPeak)
        assertEquals(0f, mixer.takeStatus().outputPeak)
    }

    @Test
    fun statusHasNoPeaksWhenNotMonitoring() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(settings = createMixerSettings(listOf(createSettings())))
        for (tick in 0 until 20) {
            mixer.appendBuiltin(
                createSampleBuffer(format, tick) { _, _ -> 0.5f },
                createTime(tick)
            )
            while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
            }
        }
        val status = mixer.takeStatus()
        assertEquals(0f, status.inputs["mic"]?.peak)
        assertEquals(0f, status.outputPeak)
    }

    @Test
    fun heldInputPlaysDirectlyWhenGainIsSet() {
        for (delay in listOf(0.0, 0.5)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_16BIT, 1, true)
            mixer.update(
                settings = createMixerSettings(
                    listOf(
                        createSettings(
                            cameraId = cameraId,
                            gain = 0f,
                            delay = delay
                        )
                    )
                )
            )
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            val output = Output()
            for (tick in 0 until 80) {
                if (tick == 60) {
                    assertEquals(0, mixer.bufferedInputs[cameraId]?.input?.numberOfChannels)
                    mixer.update(
                        settings = createMixerSettings(
                            listOf(
                                createSettings(
                                    cameraId = cameraId,
                                    delay = delay
                                )
                            )
                        )
                    )
                    assertTrue(
                        mixer.bufferedInputs[cameraId]?.heldSampleBuffers?.isEmpty() == true
                    )
                }
                bufferedAudios.append(
                    cameraId,
                    createSampleBuffer(format, tick) { _, _ -> 0.5f }
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val rampStart = 61 * 1024 - 2400 - 1024
            assertTrue(output.isContinuous)
            assertTrue(output.samples(0, 0 until rampStart).all { it == 0f })
            assertTrue(output.samples(0, (rampStart + 1024) until output.end).all { it == 0.5f })
            assertTrue(
                calcMaximumStep(output.samples(0, 0 until output.end)) < 0.5f / 1024f + 1e-6f
            )
        }
    }

    @Test
    fun inputPlaysDirectlyWhenGainIsSetAgain() {
        for (setAgainTick in listOf(33, 50, 70)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_16BIT, 1, true)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings(cameraId = cameraId, delay = 0.5))
                )
            )
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            val output = Output()
            for (tick in 0 until 90) {
                if (tick == 30) {
                    mixer.update(
                        settings = createMixerSettings(
                            listOf(
                                createSettings(
                                    cameraId = cameraId,
                                    gain = 0f,
                                    delay = 0.5
                                )
                            )
                        )
                    )
                } else if (tick == setAgainTick) {
                    mixer.update(
                        settings = createMixerSettings(
                            listOf(createSettings(cameraId = cameraId, delay = 0.5))
                        )
                    )
                }
                bufferedAudios.append(
                    cameraId,
                    createSampleBuffer(format, tick) { _, _ -> 0.5f }
                )
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val rampStart = (setAgainTick + 1) * 1024 - 2400 - 1024
            assertTrue(output.isContinuous)
            assertTrue(output.samples(0, (rampStart - 1024) until rampStart).all { it == 0f })
            assertTrue(output.samples(0, (rampStart + 1024) until output.end).all { it == 0.5f })
        }
    }

    @Test
    fun idleInputIsFreedAndHoldsFewSampleBuffers() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_16BIT, 1, true)
        mixer.update(
            settings = createMixerSettings(listOf(createSettings(cameraId = cameraId)))
        )
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        for (tick in 0 until 60) {
            if (tick == 20) {
                assertEquals(1, mixer.bufferedInputs[cameraId]?.input?.numberOfChannels)
                mixer.update(
                    settings = createMixerSettings(
                        listOf(createSettings(cameraId = cameraId, gain = 0f))
                    )
                )
            }
            bufferedAudios.append(cameraId, createSampleBuffer(format, tick))
            while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
            }
        }
        assertEquals(0, mixer.bufferedInputs[cameraId]?.input?.numberOfChannels)
        assertEquals(7, mixer.bufferedInputs[cameraId]?.heldSampleBuffers?.size)
    }

    @Test
    fun monitoringConvertsHeldInput() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_16BIT, 2, true)
        mixer.update(
            settings = createMixerSettings(
                listOf(createSettings(cameraId = cameraId, gain = 0f))
            )
        )
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        for (tick in 0 until 3) {
            bufferedAudios.append(cameraId, createSampleBuffer(format, tick))
            while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
            }
        }
        assertEquals(2, mixer.bufferedInputs[cameraId]?.heldSampleBuffers?.size)
        assertTrue(mixer.takeStatus().inputs.isEmpty())
        mixer.update(
            settings = createMixerSettings(
                listOf(createSettings(cameraId = cameraId, gain = 0f)),
                isMonitoring = true
            )
        )
        assertEquals<AudioMixerInputFormat?>(
            AudioMixerInputFormat(sampleRate = 48000.0, numberOfChannels = 2),
            mixer.takeStatus().inputs["mic"]?.format
        )
    }

    @Test
    fun pullsBufferedInputPastEndOfBlockLookahead() {
        val cases = listOf(
            PullCase(delay = 0.0, lookahead = 1536L),
            PullCase(delay = 0.5, lookahead = 1536L),
            PullCase(delay = -0.2, lookahead = 11136L)
        )
        for (testCase in cases) {
            val mixer = AudioMixer()
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings(cameraId = cameraId, delay = testCase.delay))
                )
            )
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            val output = Output()
            for (tick in 0 until 20) {
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            assertEquals(
                bufferedAudios.ends,
                output.presentationTimeStamps.map { it + ticksToUs(testCase.lookahead) }
            )
        }
    }

    @Test
    fun pullsBufferedInputWithoutGain() {
        for (gain in listOf(0f, 1f)) {
            val mixer = AudioMixer()
            val format = createFormat(AudioFormat.ENCODING_PCM_16BIT, 1, true)
            mixer.update(
                settings = createMixerSettings(
                    listOf(createSettings(cameraId = cameraId, gain = gain))
                )
            )
            val bufferedAudios = BufferedAudios()
            mixer.delegate = bufferedAudios
            for (tick in 0 until 40) {
                bufferedAudios.append(cameraId, createSampleBuffer(format, tick))
                while (mixer.renderNextBlock(createTime(tick + 1)) != null) {
                }
            }
            assertEquals(1, bufferedAudios.sampleBuffers[cameraId]?.size)
        }
    }

    @Test
    fun bufferedInputNeedsNoLatency() {
        val mixer = AudioMixer()
        val format = createFormat(AudioFormat.ENCODING_PCM_FLOAT, 1, false)
        mixer.update(
            settings = createMixerSettings(listOf(createSettings(cameraId = cameraId)))
        )
        val bufferedAudios = BufferedAudios()
        mixer.delegate = bufferedAudios
        val output = Output()
        for (tick in 0 until 40) {
            while (true) {
                val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                output.append(block)
            }
            bufferedAudios.append(
                cameraId,
                createSampleBuffer(format, tick) { _, _ -> 0.5f }
            )
        }
        assertEquals(2400L, mixer.latency)
        assertTrue(output.isContinuous)
        assertTrue(output.samples(0, 4096 until output.end).all { it == 0.5f })
    }

    @Test
    fun playsBufferedAudioWithoutGaps() {
        for (sampleRate in listOf(48000.0, 44100.0)) {
            val mixer = AudioMixer()
            val format = createFormat(
                AudioFormat.ENCODING_PCM_16BIT,
                1,
                true,
                sampleRate = sampleRate
            )
            mixer.update(
                settings = createMixerSettings(listOf(createSettings(cameraId = cameraId)))
            )
            val bufferedAudio = BufferedAudioDelegate()
            mixer.delegate = bufferedAudio
            val output = Output()
            for (tick in 0 until 400) {
                val offsetUs = 1024L * tick * 1_000_000L / sampleRate.toLong()
                val presentationTimeStamp = createTime(0) + offsetUs
                val sampleBuffer = createSampleBuffer(
                    format,
                    1024 * tick,
                    presentationTimeStamp
                ) { _, frame ->
                    (0.5 * sin(2.0 * PI * 1000.0 * frame / sampleRate)).toFloat()
                }
                bufferedAudio.bufferedAudio.appendSampleBuffer(sampleBuffer)
                while (true) {
                    val block = mixer.renderNextBlock(createTime(tick + 1)) ?: break
                    output.append(block)
                }
            }
            val samples = output.samples(0, 8192 until output.end)
            val peaks = (0 until (samples.size - 127) step 128).map { start ->
                samples.subList(start, start + 128).map { abs(it) }.maxOrNull() ?: 0f
            }
            assertTrue(output.isContinuous)
            assertTrue(peaks.all { abs(it - 0.5f) < 0.01f })
            assertTrue(calcMaximumStep(samples) < 1.01f * maximumSineStep)
        }
    }

    @Test
    fun sharesOneInputPerDevice() {
        val mixer = AudioMixer()
        mixer.update(
            settings = createMixerSettings(
                listOf(
                    createSettings(id = "1"),
                    createSettings(id = "2"),
                    createSettings(id = "3", cameraId = cameraId),
                    createSettings(id = "4", cameraId = cameraId)
                )
            )
        )
        assertEquals(4, mixer.sources.size)
        assertNotNull(mixer.builtinInput)
        assertEquals(listOf(cameraId), mixer.bufferedInputs.keys.toList())
    }
}

private class BufferedAudios : AudioMixerDelegate {
    val sampleBuffers: MutableMap<UUID, MutableList<MediaSample>> = mutableMapOf()
    val ends: MutableList<Long> = mutableListOf()

    fun append(cameraId: UUID, sampleBuffer: MediaSample) {
        sampleBuffers.getOrPut(cameraId) { mutableListOf() }.add(sampleBuffer)
    }

    override fun audioMixerGetBufferedSampleBuffer(cameraId: UUID, before: Long): MediaSample? {
        if (ends.lastOrNull() != before) {
            ends.add(before)
        }
        val sampleBuffer = sampleBuffers[cameraId]?.firstOrNull() ?: return null
        if (sampleBuffer.presentationTimeUs >= before) {
            return null
        }
        return sampleBuffers[cameraId]?.removeAt(0)
    }
}

private class BufferedAudioDelegate : AudioMixerDelegate {
    val bufferedAudio = BufferedAudio(
        cameraId = cameraId,
        name = "",
        latency = 0.1,
        manualOutput = true,
        driftTracker = null
    )

    override fun audioMixerGetBufferedSampleBuffer(cameraId: UUID, before: Long): MediaSample? {
        return bufferedAudio.getNextSampleBuffer(presentationTimeStamp = before)
    }
}

private class Output {
    val presentationTimeStamps: MutableList<Long> = mutableListOf()
    val left: MutableList<Float> = mutableListOf()
    val right: MutableList<Float> = mutableListOf()

    val isContinuous: Boolean
        get() = presentationTimeStamps.isNotEmpty() &&
            presentationTimeStamps.zipWithNext().all { (a, b) ->
                usToTicks(b) - usToTicks(a) == 1024L
            }

    val end: Int
        get() = left.size - offset

    private val offset: Int
        get() {
            val first = presentationTimeStamps.firstOrNull() ?: ticksToUs(startIndex)
            return (startIndex - usToTicks(first)).toInt()
        }

    fun append(block: AudioMixerBlock) {
        presentationTimeStamps.add(block.presentationTimeStamp)
        val buffer = block.buffer
        val count = buffer.frameLength
        left.addAll(channelFloats(buffer, 0, count))
        right.addAll(channelFloats(buffer, 1, count))
    }

    fun samples(channel: Int, frames: IntRange): List<Float> {
        if (frames.isEmpty()) {
            return emptyList()
        }
        val source = if (channel == 0) left else right
        val from = frames.first + offset
        val to = frames.last + 1 + offset
        return source.subList(from, to).toList()
    }

    fun frames(predicate: (Float) -> Boolean): List<Int> {
        return left.indices.filter { predicate(left[it]) }.map { it - offset }
    }
}

private data class RenderedBlock(
    val presentationTimeStamp: Long,
    val frames: Int,
    val sampleRate: Int,
    val channelCount: Int
)

private fun ticksToUs(ticks: Long): Long = ticks * 1_000_000L / 48_000L

private fun usToTicks(us: Long): Long = (us * 48_000L + 500_000L) / 1_000_000L

private fun createTime(tick: Int): Long = ticksToUs(startIndex + 1024L * tick)

private fun channelFloats(buffer: MediaSample, channel: Int, count: Int): List<Float> {
    val format = buffer.format
    val channels = format?.getInteger(MediaFormat.KEY_CHANNEL_COUNT) ?: 1
    val encoding = if (format != null && format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
        format.getInteger(MediaFormat.KEY_PCM_ENCODING)
    } else {
        null
    }
    val isFloat = encoding == AudioFormat.ENCODING_PCM_FLOAT ||
        (encoding == null && buffer.data.size >= count * channels * 4)
    return if (isFloat) {
        val data = java.nio.ByteBuffer.wrap(buffer.data)
            .order(java.nio.ByteOrder.LITTLE_ENDIAN)
            .asFloatBuffer()
        List(count) { index -> data.get(index * channels + channel) }
    } else {
        val data = java.nio.ByteBuffer.wrap(buffer.data)
            .order(java.nio.ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
        List(count) { index -> data.get(index * channels + channel).toFloat() / 32768f }
    }
}

private fun createMixerSettings(
    sources: List<AudioMixerSourceSettings>,
    channelsMap: Map<Int, Int> = mapOf(0 to 0, 1 to 1),
    outputFormat: AudioMixerOutputFormat = AudioMixerOutputFormat(),
    isMonitoring: Boolean = false
): AudioMixerSettings {
    return AudioMixerSettings(
        sources = sources,
        channelsMap = channelsMap,
        outputFormat = outputFormat,
        isMonitoring = isMonitoring
    )
}

private fun createSettings(
    id: String = "mic",
    cameraId: UUID? = null,
    gain: Float = 1f,
    delay: Double = 0.0
): AudioMixerSourceSettings {
    return AudioMixerSourceSettings(
        id = id,
        cameraId = cameraId,
        gain = gain,
        delay = delay
    )
}

private fun createSampleBuffer(format: MediaFormat, tick: Int): MediaSample {
    return createSampleBuffer(format, tick, 1024, { channel, frame -> createNoise(channel, frame) })
}

private fun createSampleBuffer(
    format: MediaFormat,
    tick: Int,
    value: (Int, Int) -> Float
): MediaSample {
    return createSampleBuffer(format, tick, 1024, value)
}

private fun createSampleBuffer(
    format: MediaFormat,
    tick: Int,
    frameLength: Int,
    value: (Int, Int) -> Float
): MediaSample {
    return createSampleBuffer(format, 1024 * tick, createTime(tick), frameLength, value)
}
