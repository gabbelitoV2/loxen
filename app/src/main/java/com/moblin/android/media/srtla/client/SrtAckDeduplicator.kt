package com.moblin.android.media.srtla.client

import com.moblin.android.media.srtla.common.isSrtSnAcked

class SrtAckDeduplicator {
    private var latestNumber: UInt? = null
    private var latestSn: UInt? = null

    fun isDuplicate(number: UInt, sn: UInt): Boolean {
        if (number != 0u) {
            val latestNumber = latestNumber
            if (latestNumber != null && !isSrtSnAcked(sn = latestNumber, ackSn = number)) {
                return true
            }
            this.latestNumber = number
            if (isNewerSn(sn)) {
                latestSn = sn
            }
            return false
        } else {
            if (!isNewerSn(sn)) {
                return true
            }
            latestSn = sn
            return false
        }
    }

    private fun isNewerSn(sn: UInt): Boolean {
        val latestSn = latestSn ?: return true
        return isSrtSnAcked(sn = latestSn, ackSn = sn)
    }
}
