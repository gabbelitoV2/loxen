package com.moblin.android.media.haishinkit.mpeg

import kotlin.test.assertContentEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

data class LengthPrefixedNalUnitStartCodesCase(
    val testDescription: String,
    val data: ByteArray,
    val offset: Int,
    val expected: ByteArray?,
)

@RunWith(RobolectricTestRunner::class)
class NalUnitStreamSuite {
    @Test
    fun removeLengthPrefixedStartCodes() {
        val cases = listOf(
            LengthPrefixedNalUnitStartCodesCase(
                testDescription = "four bytes start codes",
                data = byteArrayOf(
                    0x17, 0x01, 0x00, 0x00, 0x00,
                    0x00, 0x00, 0x00, 0x0D,
                    0x00, 0x00, 0x00, 0x01, 0x09, 0x10,
                    0x00, 0x00, 0x00, 0x01, 0x65, 0xAA.toByte(), 0xBB.toByte(),
                ),
                offset = 5,
                expected = byteArrayOf(
                    0x00, 0x00, 0x00, 0x02, 0x09, 0x10,
                    0x00, 0x00, 0x00, 0x03, 0x65, 0xAA.toByte(), 0xBB.toByte(),
                ),
            ),
            LengthPrefixedNalUnitStartCodesCase(
                testDescription = "three bytes start codes",
                data = byteArrayOf(
                    0x00, 0x00, 0x00, 0x0B,
                    0x00, 0x00, 0x01, 0x09, 0x10,
                    0x00, 0x00, 0x01, 0x65, 0xAA.toByte(), 0xBB.toByte(),
                ),
                offset = 0,
                expected = byteArrayOf(
                    0x00, 0x00, 0x00, 0x02, 0x09, 0x10,
                    0x00, 0x00, 0x00, 0x03, 0x65, 0xAA.toByte(), 0xBB.toByte(),
                ),
            ),
            LengthPrefixedNalUnitStartCodesCase(
                testDescription = "length prefixed NAL units",
                data = byteArrayOf(
                    0x17, 0x01, 0x00, 0x00, 0x00,
                    0x00, 0x00, 0x00, 0x02, 0x09, 0x10,
                    0x00, 0x00, 0x00, 0x03, 0x65, 0xAA.toByte(), 0xBB.toByte(),
                ),
                offset = 5,
                expected = null,
            ),
            LengthPrefixedNalUnitStartCodesCase(
                testDescription = "too short",
                data = byteArrayOf(
                    0x17, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x04, 0x00, 0x00, 0x00, 0x01,
                ),
                offset = 5,
                expected = null,
            ),
        )
        for (testCase in cases) {
            val expected = testCase.expected
            val actual = removeLengthPrefixedNalUnitStartCodes(
                data = testCase.data,
                offset = testCase.offset,
            )
            if (expected == null) {
                assertNull(actual)
            } else {
                assertNotNull(actual)
                assertContentEquals(expected, actual)
            }
        }
    }
}
