package com.moblin.android.media.haishinkit.codec.audio

import android.media.MediaFormat
import com.moblin.android.media.MediaSample
import com.moblin.android.platform.audio.makePcmFormat
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.MediaCodecInfoBuilder
import org.robolectric.shadows.ShadowMediaCodecList
import java.util.concurrent.Executors
import kotlin.test.assertEquals

private class AudioEncoderTester : AudioEncoderDelegate {
    @Volatile
    var numberOfOutputFormats = 0

    override fun audioEncoderOutputFormat(format: MediaFormat) {
        numberOfOutputFormats += 1
    }

    override fun audioEncoderOutputBuffer(buffer: MediaSample, presentationTimeStamp: Long) {
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(instrumentedPackages = ["com.moblin.android.media.haishinkit.codec.audio"])
class AudioEncoderSuite {
    @Before
    fun registerEncoder() {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 48000, 1)
        ShadowMediaCodecList.addCodec(
            MediaCodecInfoBuilder.newBuilder()
                .setName("audio-encoder-suite-aac")
                .setIsEncoder(true)
                .setCapabilities(
                    MediaCodecInfoBuilder.CodecCapabilitiesBuilder.newBuilder()
                        .setMediaFormat(format)
                        .setIsEncoder(true)
                        .build(),
                )
                .build(),
        )
    }

    @Test
    fun sameInputSourceFormatKeepsConverter() {
        val tester = AudioEncoderTester()
        val encoder = createEncoder(tester)
        encoder.setInputSourceFormat(createInputSourceFormat(48000.0))
        encoder.setInputSourceFormat(createInputSourceFormat(48000.0))
        assertEquals(1, tester.numberOfOutputFormats)
    }

    @Test
    fun newInputSourceFormatCreatesConverter() {
        val tester = AudioEncoderTester()
        val encoder = createEncoder(tester)
        encoder.setInputSourceFormat(createInputSourceFormat(48000.0))
        encoder.setInputSourceFormat(createInputSourceFormat(44100.0))
        assertEquals(2, tester.numberOfOutputFormats)
    }

    @Test
    fun sameInputSourceFormatAfterStopCreatesConverter() {
        val tester = AudioEncoderTester()
        val lockQueue = newLockQueue()
        try {
            val encoder = createEncoder(tester, lockQueue)
            encoder.setInputSourceFormat(createInputSourceFormat(48000.0))
            encoder.stopRunning()
            runBlocking(lockQueue) {}
            encoder.setInputSourceFormat(createInputSourceFormat(48000.0))
            assertEquals(2, tester.numberOfOutputFormats)
        } finally {
            lockQueue.close()
        }
    }
}

private fun createEncoder(
    delegate: AudioEncoderTester,
    lockQueue: CoroutineDispatcher = newLockQueue()
): AudioEncoder {
    val encoder = AudioEncoder(lockQueue)
    encoder.delegate = delegate
    return encoder
}

private fun createInputSourceFormat(sampleRate: Double): MediaFormat =
    makePcmFormat(sampleRate = sampleRate.toInt(), channels = 1)

private fun newLockQueue(): ExecutorCoroutineDispatcher =
    Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "audio-encoder-suite").apply { isDaemon = true }
    }.asCoroutineDispatcher()
