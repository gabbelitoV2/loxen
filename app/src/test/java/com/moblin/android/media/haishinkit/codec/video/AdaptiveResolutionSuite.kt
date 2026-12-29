package com.moblin.android.media.haishinkit.codec.video

import android.util.Size
import kotlin.math.roundToLong
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun makeSettings(
    bitrate: Int,
    videoSize: Size,
    adaptiveResolution: Boolean,
    thresholdsFactor: Double,
): VideoEncoderSettings {
    val settings = VideoEncoderSettings()
    settings.videoSize = videoSize
    settings.bitrate = bitrate
    settings.adaptiveResolution = adaptiveResolution
    settings.updateAdtaptiveResolutionThresholds(factor = thresholdsFactor)
    return settings
}

private data class Step(
    val bitrate: Int,
    val time: Double,
)

private fun makeAdaptiveResolution(steps: List<Step>): AdaptiveResolution {
    var adaptiveResolution = AdaptiveResolution()
    for (step in steps) {
        adaptiveResolution.update(
            settings = makeSettings(
                bitrate = step.bitrate,
                videoSize = Size(1920, 1080),
                adaptiveResolution = true,
                thresholdsFactor = 1.0,
            ),
            presentationTimeStamp = (step.time * 1_000_000.0).roundToLong(),
        )
    }
    return adaptiveResolution
}

@RunWith(RobolectricTestRunner::class)
class AdaptiveResolutionSuite {
    class SizeCase(
        val name: String,
        val bitrate: Int,
        val videoSize: Size = Size(1920, 1080),
        val adaptiveResolution: Boolean = true,
        val thresholdsFactor: Double = 1.0,
        val expected: Size,
    ) {
        val testDescription: String
            get() = name

        fun settings(): VideoEncoderSettings {
            return makeSettings(
                bitrate = bitrate,
                videoSize = videoSize,
                adaptiveResolution = adaptiveResolution,
                thresholdsFactor = thresholdsFactor,
            )
        }
    }

    @Test
    fun size() {
        val cases = listOf(
            SizeCase(
                name = "Just below 160p threshold",
                bitrate = 99999,
                expected = Size(284, 160),
            ),
            SizeCase(
                name = "At 160p threshold",
                bitrate = 100_000,
                expected = Size(640, 360),
            ),
            SizeCase(
                name = "Just below 360p threshold",
                bitrate = 249_999,
                expected = Size(640, 360),
            ),
            SizeCase(
                name = "At 360p threshold",
                bitrate = 250_000,
                expected = Size(854, 480),
            ),
            SizeCase(
                name = "Just below 480p threshold",
                bitrate = 499_999,
                expected = Size(854, 480),
            ),
            SizeCase(
                name = "At 480p threshold",
                bitrate = 500_000,
                expected = Size(1280, 720),
            ),
            SizeCase(
                name = "Just below 720p threshold",
                bitrate = 749_999,
                expected = Size(1280, 720),
            ),
            SizeCase(
                name = "At 720p threshold",
                bitrate = 750_000,
                expected = Size(1920, 1080),
            ),
            SizeCase(
                name = "4K just below 1080p threshold",
                bitrate = 1_499_999,
                videoSize = Size(3840, 2160),
                expected = Size(1920, 1080),
            ),
            SizeCase(
                name = "4K at 1080p threshold",
                bitrate = 1_500_000,
                videoSize = Size(3840, 2160),
                expected = Size(3840, 2160),
            ),
            SizeCase(
                name = "Portrait",
                bitrate = 300_000,
                videoSize = Size(1080, 1920),
                expected = Size(480, 854),
            ),
            SizeCase(
                name = "Never larger than 720p stream",
                bitrate = 1_000_000,
                videoSize = Size(1280, 720),
                expected = Size(1280, 720),
            ),
            SizeCase(
                name = "Never larger than 360p stream",
                bitrate = 600_000,
                videoSize = Size(640, 360),
                expected = Size(640, 360),
            ),
            SizeCase(
                name = "Just below 160p threshold with factor 2",
                bitrate = 199_999,
                thresholdsFactor = 2.0,
                expected = Size(284, 160),
            ),
            SizeCase(
                name = "At 160p threshold with factor 2",
                bitrate = 200_000,
                thresholdsFactor = 2.0,
                expected = Size(640, 360),
            ),
            SizeCase(
                name = "Disabled",
                bitrate = 50000,
                adaptiveResolution = false,
                expected = Size(1920, 1080),
            ),
        )
        for (testCase in cases) {
            var adaptiveResolution = AdaptiveResolution()
            assertEquals(testCase.expected, adaptiveResolution.update(settings = testCase.settings(), presentationTimeStamp = 0L))
        }
    }

    private class ChangeCase(
        val name: String,
        val steps: List<Step>,
        val bitrate: Int,
        val time: Double,
        val adaptiveResolution: Boolean = true,
        val expected: Size,
    ) {
        val testDescription: String
            get() = name

        fun settings(): VideoEncoderSettings {
            return makeSettings(
                bitrate = bitrate,
                videoSize = Size(1920, 1080),
                adaptiveResolution = adaptiveResolution,
                thresholdsFactor = 1.0,
            )
        }
    }

    @Test
    fun change() {
        val cases = listOf(
            ChangeCase(
                name = "Down during hold-off is immediate",
                steps = listOf(Step(bitrate = 1_000_000, time = 100.0)),
                bitrate = 300_000,
                time = 100.1,
                expected = Size(854, 480),
            ),
            ChangeCase(
                name = "Down again during hold-off is immediate",
                steps = listOf(
                    Step(bitrate = 1_000_000, time = 100.0),
                    Step(bitrate = 300_000, time = 105.0),
                ),
                bitrate = 200_000,
                time = 105.1,
                expected = Size(640, 360),
            ),
            ChangeCase(
                name = "Up just before hold-off end is held",
                steps = listOf(Step(bitrate = 300_000, time = 100.0)),
                bitrate = 1_000_000,
                time = 102.9,
                expected = Size(854, 480),
            ),
            ChangeCase(
                name = "Up at hold-off end",
                steps = listOf(Step(bitrate = 300_000, time = 100.0)),
                bitrate = 1_000_000,
                time = 103.0,
                expected = Size(1920, 1080),
            ),
            ChangeCase(
                name = "Up just before hold-off end after down is held",
                steps = listOf(
                    Step(bitrate = 1_000_000, time = 100.0),
                    Step(bitrate = 300_000, time = 105.0),
                ),
                bitrate = 1_000_000,
                time = 107.9,
                expected = Size(854, 480),
            ),
            ChangeCase(
                name = "Up at hold-off end after down",
                steps = listOf(
                    Step(bitrate = 1_000_000, time = 100.0),
                    Step(bitrate = 300_000, time = 105.0),
                ),
                bitrate = 1_000_000,
                time = 108.0,
                expected = Size(1920, 1080),
            ),
            ChangeCase(
                name = "Dip restarts hold-off",
                steps = listOf(
                    Step(bitrate = 300_000, time = 100.0),
                    Step(bitrate = 1_000_000, time = 101.0),
                    Step(bitrate = 300_000, time = 102.0),
                ),
                bitrate = 1_000_000,
                time = 104.9,
                expected = Size(854, 480),
            ),
            ChangeCase(
                name = "Up at hold-off end after dip",
                steps = listOf(
                    Step(bitrate = 300_000, time = 100.0),
                    Step(bitrate = 1_000_000, time = 101.0),
                    Step(bitrate = 300_000, time = 102.0),
                ),
                bitrate = 1_000_000,
                time = 105.0,
                expected = Size(1920, 1080),
            ),
            ChangeCase(
                name = "Up just below threshold is held",
                steps = listOf(Step(bitrate = 300_000, time = 100.0)),
                bitrate = 499_999,
                time = 110.0,
                expected = Size(854, 480),
            ),
            ChangeCase(
                name = "Up at threshold",
                steps = listOf(Step(bitrate = 300_000, time = 100.0)),
                bitrate = 500_000,
                time = 110.0,
                expected = Size(1280, 720),
            ),
            ChangeCase(
                name = "Disabled during hold-off",
                steps = listOf(Step(bitrate = 300_000, time = 100.0)),
                bitrate = 300_000,
                time = 100.1,
                adaptiveResolution = false,
                expected = Size(1920, 1080),
            ),
        )
        for (testCase in cases) {
            var adaptiveResolution = makeAdaptiveResolution(steps = testCase.steps)
            assertEquals(
                testCase.expected,
                adaptiveResolution.update(
                    settings = testCase.settings(),
                    presentationTimeStamp = (testCase.time * 1_000_000.0).roundToLong(),
                ),
            )
        }
    }
}
