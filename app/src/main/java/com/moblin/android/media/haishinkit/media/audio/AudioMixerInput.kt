package com.moblin.android.media.haishinkit.media.audio

import android.media.AudioFormat
import android.media.MediaFormat
import com.moblin.android.platform.log.Log
import com.moblin.android.media.MediaSample
import com.moblin.android.media.kCMTimeInvalidUs
import com.moblin.android.platform.audio.isSameAudioFormat
import com.moblin.android.platform.audio.makePcmFormat
import com.moblin.android.platform.avfoundation.AVAudioConverter
import com.moblin.android.platform.avfoundation.AVAudioPCMBuffer
import com.moblin.android.platform.avfoundation.frameLength
import com.moblin.android.platform.avfoundation.kAudioFormatLinearPCM
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val maximumFrames = 16384
private const val ringFrames = 1 shl 18
private const val ringMask: Long = (1L shl 18) - 1L
private const val TAG = "AudioMixerInput"

private fun Double.audioMixerRounded(): Double =
    if (this >= 0.0) floor(this + 0.5) else ceil(this - 0.5)

data class AudioMixerInputFormat(
    val sampleRate: Double,
    val numberOfChannels: Int,
)

data class AudioMixerInputStatus(
    val format: AudioMixerInputFormat,
    val peak: Float,
)

class AudioMixerInput(isBuiltin: Boolean, sampleRate: Double) {
    private val isBuiltin: Boolean = isBuiltin
    private val sampleRate: Double = sampleRate
    var numberOfChannels: Int = 0
        private set
    var writeIndex: Long = 0
        private set
    var requiredLatency: Long = 0
        private set
    var isMeasuringLatency: Boolean = true
        private set
    private var unmeasuredFrames = 0
    private var lowestLatency: Long = Long.MAX_VALUE
    private var numberOfMeasurements = 0
    private var ring: MutableList<FloatArray> = mutableListOf()
    private var scratch: MutableList<FloatArray> = mutableListOf()
    private val slipScratch: FloatArray = makeAudioMixerSamples(audioMixerFadeFrames)
    private var streamDescription: MediaFormat? = null
    private var isDirect = false
    private var isInt16 = false
    private var isInterleaved = false
    private var converter: AVAudioConverter? = null
    private var converterInput: MediaSample? = null
    private var converterOutput: MediaSample? = null
    private var converterBacklog = 0.0
    private var isStarted = false
    private var fadeInPosition = audioMixerFadeFrames
    private var timestampError = 0.0
    private var peak: Float = 0f

    val oldestIndex: Long
        get() = writeIndex - ringFrames.toLong()

    fun append(sampleBuffer: MediaSample, presentationTimeStamp: Long, measurePeak: Boolean = false) {
        if (presentationTimeStamp == kCMTimeInvalidUs) {
            return
        }
        val converted = convert(sampleBuffer) ?: return
        if (measurePeak) {
            for (channel in 0 until numberOfChannels) {
                peak = max(peak, calcAudioMixerPeak(scratch[channel], converted.first))
            }
        }
        place(makeAudioMixerIndex(presentationTimeStamp, sampleRate) - converted.second, converted.first)
    }

    fun startMeasuringLatency() {
        if (!isBuiltin || isMeasuringLatency) {
            return
        }
        isMeasuringLatency = true
        unmeasuredFrames = 0
        lowestLatency = Long.MAX_VALUE
        numberOfMeasurements = 0
    }

    fun measureLatency(now: Long): Boolean {
        if (unmeasuredFrames <= 0) {
            return false
        }
        val age = makeAudioMixerIndex(now, sampleRate) - writeIndex
        val margin = audioMixerFadeFrames + audioMixerFramesPerBlock / 2
        lowestLatency = min(lowestLatency, age + (unmeasuredFrames + margin).toLong())
        numberOfMeasurements += 1
        unmeasuredFrames = 0
        if (numberOfMeasurements != 10) {
            return false
        }
        isMeasuringLatency = false
        if (lowestLatency <= requiredLatency || lowestLatency > (sampleRate / 2).toLong()) {
            return false
        }
        requiredLatency = lowestLatency
        return true
    }

    fun read(channel: Int, at: Long, count: Int, into: FloatArray, outputOffset: Int = 0) {
        val start = max(at, oldestIndex)
        val end = min(at + count.toLong(), writeIndex)
        if (channel < 0 || channel >= numberOfChannels || start >= end) {
            into.fill(0f, outputOffset, outputOffset + count)
            return
        }
        val head = (start - at).toInt()
        val length = (end - start).toInt()
        val position = (start and ringMask).toInt()
        val first = min(length, ringFrames - position)
        into.fill(0f, outputOffset, outputOffset + head)
        ring[channel].copyInto(
            destination = into,
            destinationOffset = outputOffset + head,
            startIndex = position,
            endIndex = position + first,
        )
        ring[channel].copyInto(
            destination = into,
            destinationOffset = outputOffset + head + first,
            startIndex = 0,
            endIndex = length - first,
        )
        into.fill(0f, outputOffset + head + length, outputOffset + count)
    }

    fun takeStatus(): AudioMixerInputStatus? {
        val description = streamDescription ?: return null
        val sampleRateValue = description.getInteger(MediaFormat.KEY_SAMPLE_RATE).toDouble()
        val status = AudioMixerInputStatus(
            format = AudioMixerInputFormat(sampleRate = sampleRateValue, numberOfChannels = numberOfChannels),
            peak = peak,
        )
        peak = 0f
        return status
    }

    private fun convert(sampleBuffer: MediaSample): Pair<Int, Long>? {
        val description = sampleBuffer.format ?: return null
        if (description.getString(MediaFormat.KEY_MIME) != kAudioFormatLinearPCM) {
            return null
        }
        if (!description.containsKey(MediaFormat.KEY_SAMPLE_RATE) ||
            !description.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
        ) {
            return null
        }
        val inputSampleRate = description.getInteger(MediaFormat.KEY_SAMPLE_RATE).toDouble()
        val inputChannels = description.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        if (inputSampleRate <= 0.0 || inputChannels <= 0) {
            return null
        }
        val count = sampleBuffer.numSamples
        if (count <= 0 || count > maximumFrames) {
            return null
        }
        if (count.toDouble() * sampleRate / inputSampleRate > maximumFrames.toDouble()) {
            return null
        }
        val previous = streamDescription
        if (previous == null || !description.isSameAudioFormat(previous)) {
            setFormat(description)
        }
        val activeConverter = converter
        if (activeConverter != null) {
            return convertWithConverter(activeConverter, sampleBuffer, count)
        }
        if (!isDirect) {
            return null
        }
        val bytesPerSample = if (isInt16) 2 else 4
        val requiredBytes = count * numberOfChannels * bytesPerSample
        if (sampleBuffer.data.size < requiredBytes) {
            return null
        }
        convertDirect(sampleBuffer.data, count)
        return count to 0L
    }

    private fun convertDirect(data: ByteArray, count: Int) {
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val channels = numberOfChannels
        if (isInt16) {
            val shorts = buffer.asShortBuffer()
            for (channel in 0 until channels) {
                val output = scratch[channel]
                if (isInterleaved) {
                    var index = channel
                    for (i in 0 until count) {
                        output[i] = shorts.get(index).toFloat() / 32768f
                        index += channels
                    }
                } else {
                    val base = channel * count
                    for (i in 0 until count) {
                        output[i] = shorts.get(base + i).toFloat() / 32768f
                    }
                }
            }
        } else {
            val floats = buffer.asFloatBuffer()
            for (channel in 0 until channels) {
                val output = scratch[channel]
                if (isInterleaved) {
                    var index = channel
                    for (i in 0 until count) {
                        output[i] = floats.get(index)
                        index += channels
                    }
                } else {
                    val base = channel * count
                    for (i in 0 until count) {
                        output[i] = floats.get(base + i)
                    }
                }
            }
        }
    }

    private fun convertWithConverter(
        converter: AVAudioConverter,
        sampleBuffer: MediaSample,
        count: Int,
    ): Pair<Int, Long>? {
        val inputBuffer = converterInput ?: return null
        val outputBuffer = converterOutput ?: return null
        val bytesPerSample = if (isInt16) 2 else 4
        val copyBytes = count * numberOfChannels * bytesPerSample
        if (sampleBuffer.data.size < copyBytes) {
            return null
        }
        val inputData = inputBuffer.data
        if (inputData.size >= copyBytes) {
            sampleBuffer.data.copyInto(inputData, destinationOffset = 0, startIndex = 0, endIndex = copyBytes)
        } else {
            inputBuffer.data = sampleBuffer.data.copyOf(copyBytes)
        }
        inputBuffer.frameLength = count
        outputBuffer.frameLength = 0
        val error = converter.convert(to = outputBuffer, from = inputBuffer)
        if (error != null) {
            Log.i(TAG, "audio-mixer: Conversion failed: $error")
            converter.reset()
            converterBacklog = 0.0
            return null
        }
        val availableFrames = if (numberOfChannels > 0) {
            outputBuffer.data.size / (numberOfChannels * 2)
        } else {
            0
        }
        val frames = min(outputBuffer.frameLength, availableFrames)
        val shorts = ByteBuffer.wrap(outputBuffer.data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        for (channel in 0 until numberOfChannels) {
            val output = scratch[channel]
            var index = channel
            for (i in 0 until frames) {
                output[i] = shorts.get(index).toFloat() / 32768f
                index += numberOfChannels
            }
        }
        val delay = converterBacklog.audioMixerRounded().toLong()
        val inputSampleRate = converter.inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE).toDouble()
        converterBacklog += count.toDouble() * sampleRate / inputSampleRate
        converterBacklog -= frames.toDouble()
        return if (frames > 0) frames to delay else null
    }

    private fun setFormat(description: MediaFormat) {
        streamDescription = description
        isMeasuringLatency = false
        startMeasuringLatency()
        val channels = if (description.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
            description.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        } else {
            0
        }
        if (channels != numberOfChannels) {
            allocateChannels(channels)
        }
        val inputSampleRate = if (description.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
            description.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        } else {
            0
        }
        val pcmEncoding = if (description.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
            description.getInteger(MediaFormat.KEY_PCM_ENCODING)
        } else {
            AudioFormat.ENCODING_PCM_16BIT
        }
        val isFloat = pcmEncoding == AudioFormat.ENCODING_PCM_FLOAT
        val int16 = pcmEncoding == AudioFormat.ENCODING_PCM_16BIT
        val bits = when {
            isFloat -> 32
            int16 -> 16
            pcmEncoding == AudioFormat.ENCODING_PCM_8BIT -> 8
            else -> 0
        }
        isInterleaved = true
        isInt16 = int16
        isDirect = inputSampleRate.toDouble() == sampleRate && (int16 || (isFloat && bits == 32))
        converter?.release()
        converter = null
        converterInput = null
        converterOutput = null
        converterBacklog = 0.0
        if (!isDirect) {
            makeConverter(description, channels)
        }
        Log.i(
            TAG,
            "audio-mixer: Input format $inputSampleRate Hz, $channels channels, $bits bits, " +
                "direct $isDirect, converter ${converter != null}",
        )
    }

    private fun makeConverter(description: MediaFormat, channels: Int) {
        val inputFormat = description
        val outputFormat = makePcmFormat(sampleRate = sampleRate.toInt(), channels = channels)
        converter = AVAudioConverter.create(from = inputFormat, to = outputFormat)
        converterInput = AVAudioPCMBuffer(pcmFormat = inputFormat, frameCapacity = maximumFrames)
        converterOutput = AVAudioPCMBuffer(pcmFormat = outputFormat, frameCapacity = 2 * maximumFrames)
    }

    private fun place(index: Long, count: Int) {
        var currentCount = count
        var skip = 0
        val delta = index - writeIndex
        if (!isStarted || abs(delta) > 2400) {
            if (isStarted) {
                Log.d(TAG, "audio-mixer: Resync of $delta frames")
            }
            jump(to = index)
        } else if (isBuiltin) {
            currentCount = slip(delta, currentCount)
        } else if (delta > 96) {
            Log.d(TAG, "audio-mixer: Gap of $delta frames")
            jump(to = index)
        } else if (delta < -96) {
            Log.d(TAG, "audio-mixer: Overlap of ${-delta} frames")
            skip = (-delta).toInt()
            fadeOutTail(writeIndex)
            fadeInPosition = 0
        }
        if (skip < currentCount) {
            write(skip, currentCount - skip)
        }
    }

    private fun jump(to: Long) {
        if (isStarted) {
            val target = min(to, writeIndex)
            fadeOutTail(target)
            clear(target, min(abs(to - writeIndex), ringFrames.toLong()).toInt())
        }
        writeIndex = to
        isStarted = true
        fadeInPosition = 0
        timestampError = 0.0
    }

    private fun slip(delta: Long, count: Int): Int {
        timestampError += (delta.toDouble() - timestampError) * 0.05
        if (abs(timestampError) <= 48.0 || count <= audioMixerFadeFrames) {
            return count
        }
        return if (timestampError > 0.0) {
            timestampError -= 1.0
            insertFrame(count)
            count + 1
        } else {
            timestampError += 1.0
            dropFrame(count)
            count - 1
        }
    }

    private fun insertFrame(count: Int) {
        val previousPosition = ((writeIndex - 1) and ringMask).toInt()
        val frames = audioMixerFadeFrames
        for (channel in 0 until numberOfChannels) {
            val samples = scratch[channel]
            slipScratch[0] = ring[channel][previousPosition]
            samples.copyInto(slipScratch, destinationOffset = 1, startIndex = 0, endIndex = frames - 1)
            samples.copyInto(samples, destinationOffset = frames, startIndex = frames - 1, endIndex = count)
            crossfadeAudioMixerSamples(samples, slipScratch, samples)
        }
    }

    private fun dropFrame(count: Int) {
        val frames = audioMixerFadeFrames
        val shifted = FloatArray(frames)
        for (channel in 0 until numberOfChannels) {
            val samples = scratch[channel]
            samples.copyInto(shifted, destinationOffset = 0, startIndex = 1, endIndex = 1 + frames)
            crossfadeAudioMixerSamples(samples, shifted, slipScratch)
            if (count - frames - 1 > 0) {
                samples.copyInto(samples, destinationOffset = frames, startIndex = frames + 1, endIndex = count)
            }
            slipScratch.copyInto(samples, destinationOffset = 0, startIndex = 0, endIndex = frames)
        }
    }

    private fun write(offset: Int, count: Int) {
        if (fadeInPosition < audioMixerFadeFrames) {
            val frames = min(count, audioMixerFadeFrames - fadeInPosition)
            for (channel in 0 until numberOfChannels) {
                val temp = scratch[channel].copyOfRange(offset, offset + frames)
                fadeInAudioMixerSamples(temp, position = fadeInPosition, count = frames)
                temp.copyInto(scratch[channel], destinationOffset = offset, startIndex = 0, endIndex = frames)
            }
            fadeInPosition += frames
        }
        val position = (writeIndex and ringMask).toInt()
        val first = min(count, ringFrames - position)
        for (channel in 0 until numberOfChannels) {
            scratch[channel].copyInto(
                destination = ring[channel],
                destinationOffset = position,
                startIndex = offset,
                endIndex = offset + first,
            )
            scratch[channel].copyInto(
                destination = ring[channel],
                destinationOffset = 0,
                startIndex = offset + first,
                endIndex = offset + count,
            )
        }
        writeIndex += count.toLong()
        unmeasuredFrames = count
    }

    private fun fadeOutTail(end: Long) {
        val position = ((end - audioMixerFadeFrames.toLong()) and ringMask).toInt()
        val first = min(audioMixerFadeFrames, ringFrames - position)
        val temp = FloatArray(audioMixerFadeFrames)
        for (channel in 0 until numberOfChannels) {
            ring[channel].copyInto(
                destination = temp,
                destinationOffset = 0,
                startIndex = position,
                endIndex = position + first,
            )
            fadeOutAudioMixerSamples(temp, count = first)
            temp.copyInto(
                destination = ring[channel],
                destinationOffset = position,
                startIndex = 0,
                endIndex = first,
            )
            fadeOutAudioMixerSamples(
                ring[channel],
                position = first,
                count = audioMixerFadeFrames - first,
            )
        }
    }

    private fun clear(index: Long, count: Int) {
        val position = (index and ringMask).toInt()
        val first = min(count, ringFrames - position)
        for (channel in 0 until numberOfChannels) {
            ring[channel].fill(0f, position, position + first)
            ring[channel].fill(0f, 0, count - first)
        }
    }

    private fun allocateChannels(channels: Int) {
        deallocateChannels()
        numberOfChannels = channels
        ring = MutableList(channels) { makeAudioMixerSamples(ringFrames) }
        scratch = MutableList(channels) { makeAudioMixerSamples(2 * maximumFrames + 1) }
        isStarted = false
    }

    private fun deallocateChannels() {
        ring.clear()
        scratch.clear()
    }
}
