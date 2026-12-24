package com.moblin.android.media.srtla

import com.moblin.android.media.srtla.client.SrtAckDeduplicator
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private data class Ack(
    val number: UInt,
    val sn: UInt,
)

private data class AckCase(
    val testDescription: String,
    val earlier: List<Ack>,
    val ack: Ack,
)

private fun makeDeduplicator(after: List<Ack>): SrtAckDeduplicator {
    val deduplicator = SrtAckDeduplicator()
    for (ack in after) {
        deduplicator.isDuplicate(number = ack.number, sn = ack.sn)
    }
    return deduplicator
}

@RunWith(RobolectricTestRunner::class)
class SrtAckDeduplicatorSuite {
    @Test
    fun isNotDuplicate() {
        val cases = listOf(
            AckCase("first full", earlier = emptyList(), ack = Ack(number = 1u, sn = 100u)),
            AckCase("first light", earlier = emptyList(), ack = Ack(number = 0u, sn = 100u)),
            AckCase("newer number", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 2u, sn = 200u)),
            AckCase(
                "number wraps at 32 bits",
                earlier = listOf(Ack(number = 0xFFFF_FFFFu, sn = 100u)),
                ack = Ack(number = 1u, sn = 200u),
            ),
            AckCase(
                "number wraps at 31 bits",
                earlier = listOf(Ack(number = 0x7FFF_FFFFu, sn = 100u)),
                ack = Ack(number = 1u, sn = 200u),
            ),
            AckCase("light with newer sn", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 0u, sn = 101u)),
            AckCase(
                "light after light with newer sn",
                earlier = listOf(Ack(number = 0u, sn = 100u)),
                ack = Ack(number = 0u, sn = 101u),
            ),
            AckCase("light sn wraps", earlier = listOf(Ack(number = 1u, sn = 0x7FFF_FFFFu)), ack = Ack(number = 0u, sn = 3u)),
            AckCase("full sn wraps", earlier = listOf(Ack(number = 1u, sn = 0x7FFF_FFFFu)), ack = Ack(number = 2u, sn = 3u)),
            AckCase("newer number same sn", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 2u, sn = 100u)),
            AckCase("newer number older sn", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 2u, sn = 99u)),
            AckCase(
                "full after light with same sn",
                earlier = listOf(Ack(number = 1u, sn = 100u), Ack(number = 0u, sn = 150u)),
                ack = Ack(number = 2u, sn = 150u),
            ),
            AckCase(
                "full after light with newer sn",
                earlier = listOf(Ack(number = 1u, sn = 100u), Ack(number = 0u, sn = 150u)),
                ack = Ack(number = 2u, sn = 120u),
            ),
        )
        for (ackCase in cases) {
            val deduplicator = makeDeduplicator(after = ackCase.earlier)
            val duplicate = deduplicator.isDuplicate(number = ackCase.ack.number, sn = ackCase.ack.sn)
            assertFalse(duplicate)
        }
    }

    @Test
    fun isDuplicate() {
        val cases = listOf(
            AckCase("same number", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 1u, sn = 100u)),
            AckCase(
                "third copy",
                earlier = listOf(Ack(number = 1u, sn = 100u), Ack(number = 1u, sn = 100u)),
                ack = Ack(number = 1u, sn = 100u),
            ),
            AckCase(
                "older number after newer",
                earlier = listOf(Ack(number = 1u, sn = 100u), Ack(number = 2u, sn = 200u)),
                ack = Ack(number = 1u, sn = 100u),
            ),
            AckCase(
                "older number across wrap",
                earlier = listOf(Ack(number = 0xFFFF_FFFFu, sn = 100u), Ack(number = 1u, sn = 200u)),
                ack = Ack(number = 0xFFFF_FFFFu, sn = 100u),
            ),
            AckCase(
                "light with same sn as full",
                earlier = listOf(Ack(number = 1u, sn = 100u)),
                ack = Ack(number = 0u, sn = 100u),
            ),
            AckCase("light with older sn", earlier = listOf(Ack(number = 1u, sn = 100u)), ack = Ack(number = 0u, sn = 99u)),
            AckCase("same light", earlier = listOf(Ack(number = 0u, sn = 100u)), ack = Ack(number = 0u, sn = 100u)),
            AckCase(
                "light with older sn across wrap",
                earlier = listOf(Ack(number = 1u, sn = 3u)),
                ack = Ack(number = 0u, sn = 0x7FFF_FFFFu),
            ),
        )
        for (ackCase in cases) {
            val deduplicator = makeDeduplicator(after = ackCase.earlier)
            val duplicate = deduplicator.isDuplicate(number = ackCase.ack.number, sn = ackCase.ack.sn)
            assertTrue(duplicate)
        }
    }
}
