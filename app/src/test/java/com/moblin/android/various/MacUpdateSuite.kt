package com.moblin.android.various

import java.net.URI
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun makeRelease(
    tag: String,
    draft: Boolean = false,
    prerelease: Boolean = false,
    assets: List<String> = listOf("Moblin.pkg"),
    host: String = "github.com",
): JsonObject = buildJsonObject {
    put("tag_name", tag)
    put("html_url", "https://$host/eerimoq/moblin/releases/tag/$tag")
    put("draft", draft)
    put("prerelease", prerelease)
    put("assets", buildJsonArray {
        for (name in assets) {
            add(buildJsonObject {
                put("name", name)
                put("browser_download_url", "https://$host/eerimoq/moblin/releases/download/$tag/$name")
            })
        }
    })
}

private fun makeReleases(releases: List<JsonObject>): ByteArray =
    JsonArray(releases).toString().encodeToByteArray()

@RunWith(RobolectricTestRunner::class)
class MacUpdateSuite {
    data class TagCase(val tag: String, val version: String?)

    @Test
    fun parseTag() {
        val cases = listOf(
            TagCase("mac-40.934.0", "40.934.0"),
            TagCase("mac-1.0.0", "1.0.0"),
            TagCase("ios-40.934.0", null),
            TagCase("40.934.0", null),
            TagCase("mac-40.934.0-569", null),
            TagCase("mac-40.934", null),
            TagCase("mac-40.934.0.1", null),
            TagCase("mac-40.934.x", null),
            TagCase("mac-40..0", null),
            TagCase("mac-40.-1.0", null),
            TagCase("mac-", null),
            TagCase("", null),
        )
        for (testCase in cases) {
            assertEquals(testCase.version, parseMacUpdateTag(tag = testCase.tag))
        }
    }

    data class FindCase(
        val name: String,
        val releases: ByteArray,
        val currentVersion: String = "40.934.0",
        val version: String?,
    )

    @Test
    fun findRelease() {
        val cases = listOf(
            FindCase(
                name = "newer patch",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.1"))),
                version = "40.934.1",
            ),
            FindCase(
                name = "newer minor",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.935.0"))),
                version = "40.935.0",
            ),
            FindCase(
                name = "newer major",
                releases = makeReleases(listOf(makeRelease(tag = "mac-41.0.0"))),
                version = "41.0.0",
            ),
            FindCase(
                name = "same",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.0"))),
                version = null,
            ),
            FindCase(
                name = "older",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.933.9"))),
                version = null,
            ),
            FindCase(
                name = "numeric not text order",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.1000.0"))),
                version = "40.1000.0",
            ),
            FindCase(
                name = "numeric not text order, older",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.99.0"))),
                version = null,
            ),
            FindCase(
                name = "highest of many",
                releases = makeReleases(
                    listOf(
                        makeRelease(tag = "mac-40.934.1"),
                        makeRelease(tag = "mac-40.936.0"),
                        makeRelease(tag = "mac-40.935.2"),
                    ),
                ),
                version = "40.936.0",
            ),
            FindCase(
                name = "ios ignored",
                releases = makeReleases(
                    listOf(makeRelease(tag = "ios-41.0.0"), makeRelease(tag = "mac-40.934.1")),
                ),
                version = "40.934.1",
            ),
            FindCase(
                name = "draft ignored",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.1", draft = true))),
                version = null,
            ),
            FindCase(
                name = "prerelease ignored",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.1", prerelease = true))),
                version = null,
            ),
            FindCase(
                name = "no package ignored",
                releases = makeReleases(
                    listOf(
                        makeRelease(tag = "mac-40.934.2", assets = listOf("notes.txt")),
                        makeRelease(tag = "mac-40.934.1"),
                    ),
                ),
                version = "40.934.1",
            ),
            FindCase(
                name = "other host ignored",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.1", host = "example.com"))),
                version = null,
            ),
            FindCase(
                name = "bad current version",
                releases = makeReleases(listOf(makeRelease(tag = "mac-40.934.1"))),
                currentVersion = "-",
                version = null,
            ),
            FindCase(
                name = "no releases",
                releases = makeReleases(emptyList()),
                version = null,
            ),
        )
        for (testCase in cases) {
            assertEquals(
                testCase.version,
                findMacUpdateRelease(
                    releases = testCase.releases,
                    currentVersion = testCase.currentVersion,
                )?.version,
            )
        }
    }

    @Test
    fun findReleaseUrls() {
        val release = findMacUpdateRelease(
            releases = makeReleases(
                listOf(makeRelease(tag = "mac-1.0.1", assets = listOf("notes.txt", "Moblin.pkg"))),
            ),
            currentVersion = "1.0.0",
        )
        assertEquals(
            MacUpdateRelease(
                version = "1.0.1",
                pageUrl = URI("https://github.com/eerimoq/moblin/releases/tag/mac-1.0.1"),
                packageUrl = URI("https://github.com/eerimoq/moblin/releases/download/mac-1.0.1/Moblin.pkg"),
            ),
            release,
        )
    }

    @Test
    fun findReleaseNotJson() {
        assertNull(
            findMacUpdateRelease(
                releases = "not json".toByteArray(),
                currentVersion = "1.0.0",
            ),
        )
    }
}
