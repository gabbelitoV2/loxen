package com.moblin.android.platform.devicecheck

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlinx.coroutines.runBlocking
import org.junit.Test

class DCAppAttestServiceSuite {
    private val service = DCAppAttestService.shared

    @Test
    fun isNeverSupported() {
        assertFalse(service.isSupported)
    }

    // The callers catch Exception, so an Error such as NotImplementedError would crash the app.
    @Test
    fun callsThrowAnExceptionThatCallersCatch() {
        val calls = listOf<suspend () -> Any>(
            { service.generateKey() },
            { service.attestKey("key", clientDataHash = ByteArray(32)) },
            { service.generateAssertion("key", clientDataHash = ByteArray(32)) },
        )
        for (call in calls) {
            val error = assertFailsWith<Exception> { runBlocking { call() } }
            assertEquals(DCError.Code.featureUnsupported, (error as DCError).code)
        }
    }
}
