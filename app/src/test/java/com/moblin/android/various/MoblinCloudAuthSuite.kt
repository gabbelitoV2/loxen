package com.moblin.android.various

import java.net.URI
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MoblinCloudAuthSuite {
    data class LoginUrlCase(
        val testDescription: String,
        val url: String,
        val platform: MoblinCloudAuthPlatform,
        val expected: String?,
    )

    @Test
    fun loginUrl() {
        val cases = listOf(
            LoginUrlCase(
                "twitch",
                "https://cloud-api.moblin.app",
                MoblinCloudAuthPlatform.twitch,
                "https://cloud-api.moblin.app/auth/twitch/login?app=moblin&challenge=c",
            ),
            LoginUrlCase(
                "kick",
                "https://cloud-api.moblin.app",
                MoblinCloudAuthPlatform.kick,
                "https://cloud-api.moblin.app/auth/kick/login?app=moblin&challenge=c",
            ),
            LoginUrlCase(
                "google",
                "https://cloud-api.moblin.app",
                MoblinCloudAuthPlatform.google,
                "https://cloud-api.moblin.app/auth/google/login?app=moblin&challenge=c",
            ),
            LoginUrlCase(
                "http with port and path",
                "http://192.168.1.2:8080/api",
                MoblinCloudAuthPlatform.twitch,
                "http://192.168.1.2:8080/api/auth/twitch/login?app=moblin&challenge=c",
            ),
            LoginUrlCase("unsupported scheme", "ftp://host", MoblinCloudAuthPlatform.twitch, null),
            LoginUrlCase("no scheme", "host", MoblinCloudAuthPlatform.twitch, null),
            LoginUrlCase("empty", "", MoblinCloudAuthPlatform.twitch, null),
        )
        for (testCase in cases) {
            val url = makeMoblinCloudAuthLoginUrl(url = testCase.url, platform = testCase.platform, challenge = "c")
            assertEquals(testCase.expected, url?.toString(), testCase.testDescription)
        }
    }

    data class KeyUrlCase(val testDescription: String, val url: String, val expected: String?)

    @Test
    fun keyUrl() {
        val cases = listOf(
            KeyUrlCase("https", "https://cloud-api.moblin.app", "https://cloud-api.moblin.app/auth/moblin"),
            KeyUrlCase(
                "http with port and path",
                "http://192.168.1.2:8080/api",
                "http://192.168.1.2:8080/api/auth/moblin",
            ),
            KeyUrlCase("unsupported scheme", "wss://host", null),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                makeMoblinCloudAuthKeyUrl(url = testCase.url)?.toString(),
                testCase.testDescription,
            )
        }
    }

    @Test
    fun challengeIsTheUnpaddedBase64UrlSha256OfTheVerifier() {
        assertEquals(
            "iMnq5o6zALKXGivsnlom_0F5_WYda32GHkxlV7mq7hQ",
            makeMoblinCloudAuthChallenge(verifier = "verifier"),
        )
    }

    data class CallbackCase(val testDescription: String, val url: String, val expected: MoblinCloudAuthCallback)

    @Test
    fun callback() {
        val failed = MoblinCloudAuthCallback.Failed
        val cases = listOf(
            CallbackCase("code", "moblin-cloud://sign-in?code=abc-_1", MoblinCloudAuthCallback.Code("abc-_1")),
            CallbackCase("empty code", "moblin-cloud://sign-in?code=", failed),
            CallbackCase("banned", "moblin-cloud://sign-in?signInBanned", MoblinCloudAuthCallback.Banned),
            CallbackCase("refused", "moblin-cloud://sign-in?signInRefused", MoblinCloudAuthCallback.Refused),
            CallbackCase("failed", "moblin-cloud://sign-in?signInFailed", failed),
            CallbackCase("unknown query", "moblin-cloud://sign-in?other=1", failed),
            CallbackCase("no query", "moblin-cloud://sign-in", failed),
            CallbackCase("other host", "moblin-cloud://other?code=abc", failed),
            CallbackCase("other scheme", "moblin://sign-in?code=abc", failed),
            CallbackCase("loopback", "http://127.0.0.1:1234/?code=abc", failed),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.expected,
                parseMoblinCloudAuthCallback(url = URI(testCase.url)),
                testCase.testDescription,
            )
        }
    }
}
