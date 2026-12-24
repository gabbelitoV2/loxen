package com.moblin.android.platform.devicecheck

class DCError(val code: Code) : Exception("App Attest: $code") {
    enum class Code {
        unknownSystemFailure,
        featureUnsupported,
        invalidInput,
        invalidKey,
        serverUnavailable,
    }
}

// App Attest proves to a server that a request comes from an app of the developer's Apple team. Android has nothing
// that such a server accepts, so it is never supported here.
class DCAppAttestService private constructor() {
    val isSupported: Boolean = false

    suspend fun generateKey(): String = unsupported()

    suspend fun attestKey(keyId: String, clientDataHash: ByteArray): ByteArray = unsupported()

    suspend fun generateAssertion(keyId: String, clientDataHash: ByteArray): ByteArray = unsupported()

    private fun unsupported(): Nothing = throw DCError(DCError.Code.featureUnsupported)

    companion object {
        val shared = DCAppAttestService()
    }
}
