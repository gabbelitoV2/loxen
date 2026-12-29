package com.moblin.android.various.model

import com.moblin.android.platform.core.ContinuousClock
import org.junit.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecorderRestartBackoffSuite {
    data class ImmediateFailuresCase(
        val testDescription: String,
        val failures: Int,
        val delay: Double,
    ) {
        constructor(failures: Int, delay: Double) : this(
            "$failures immediate failures then $delay seconds",
            failures,
            delay,
        )
    }

    data class RunningTimeCase(
        val testDescription: String,
        val runningTime: Int,
        val delay: Double,
    ) {
        constructor(runningTime: Int, delay: Double) : this(
            "ran $runningTime seconds then $delay seconds",
            runningTime,
            delay,
        )
    }

    @Test
    fun delayAfterImmediateFailures() {
        val cases = listOf(
            ImmediateFailuresCase(0, 1.0),
            ImmediateFailuresCase(1, 2.0),
            ImmediateFailuresCase(2, 4.0),
            ImmediateFailuresCase(5, 32.0),
            ImmediateFailuresCase(6, 60.0),
            ImmediateFailuresCase(20, 60.0),
        )
        for (testCase in cases) {
            val (backoff, restartTime) = makeBackoff(failures = testCase.failures)
            assertEquals(testCase.delay, backoff.nextDelay(now = restartTime), 0.0)
        }
    }

    @Test
    fun delayAfterRunningTime() {
        val cases = listOf(
            RunningTimeCase(0, 8.0),
            RunningTimeCase(59, 8.0),
            RunningTimeCase(60, 1.0),
            RunningTimeCase(3600, 1.0),
        )
        for (testCase in cases) {
            val (backoff, restartTime) = makeBackoff(failures = 3)
            assertEquals(
                testCase.delay,
                backoff.nextDelay(
                    now = restartTime.advanced(bySeconds = testCase.runningTime.toDouble()),
                ),
                0.0,
            )
        }
    }

    companion object {
        private fun makeBackoff(failures: Int): Pair<RecorderRestartBackoff, ContinuousClock.Instant> {
            val backoff = RecorderRestartBackoff()
            var now = ContinuousClock.now
            repeat(failures) {
                now = now.advanced(bySeconds = backoff.nextDelay(now = now))
            }
            return backoff to now
        }
    }
}
