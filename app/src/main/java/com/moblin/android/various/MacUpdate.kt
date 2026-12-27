package com.moblin.android.various

import com.moblin.android.platform.codable.codableJson
import java.net.URI
import java.net.URISyntaxException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

data class MacUpdateRelease(
    val version: String,
    val pageUrl: URI,
    val packageUrl: URI,
)

@Serializable
private data class GitHubReleaseAsset(
    val name: String,
    val browser_download_url: String,
)

@Serializable
private data class GitHubRelease(
    val tag_name: String,
    val html_url: String,
    val draft: Boolean,
    val prerelease: Boolean,
    val assets: List<GitHubReleaseAsset>,
)

private fun parseMacUpdateVersion(version: String): List<Int>? {
    val parts = version.split(".")
    if (parts.size != 3) {
        return null
    }
    val numbers = parts.mapNotNull { part ->
        val negative = part.startsWith("-")
        val body = if (part.startsWith("+") || negative) part.substring(1) else part
        if (body.isEmpty() || body.any { it !in '0'..'9' }) {
            null
        } else {
            val value = body.toLongOrNull()
            if (value == null || value > Int.MAX_VALUE || (negative && value != 0L)) {
                null
            } else {
                value.toInt()
            }
        }
    }
    if (numbers.size != 3) {
        return null
    }
    return numbers
}

fun parseMacUpdateTag(tag: String): String? {
    if (!tag.startsWith("mac-")) {
        return null
    }
    val version = tag.substring(4)
    if (parseMacUpdateVersion(version) == null) {
        return null
    }
    return version
}

private fun isMacUpdateVersionOlder(first: String, second: String): Boolean {
    val firstVersion = parseMacUpdateVersion(first) ?: return false
    val secondVersion = parseMacUpdateVersion(second) ?: return false
    for (index in 0 until minOf(firstVersion.size, secondVersion.size)) {
        if (firstVersion[index] != secondVersion[index]) {
            return firstVersion[index] < secondVersion[index]
        }
    }
    return firstVersion.size < secondVersion.size
}

private fun makeGitHubUrl(string: String): URI? {
    val url = try {
        URI(string)
    } catch (error: URISyntaxException) {
        return null
    }
    if (url.scheme != "https" || url.host?.lowercase() != "github.com") {
        return null
    }
    return url
}

private fun makeMacUpdateRelease(release: GitHubRelease): MacUpdateRelease? {
    if (release.draft || release.prerelease) {
        return null
    }
    val version = parseMacUpdateTag(release.tag_name) ?: return null
    val pageUrl = makeGitHubUrl(release.html_url) ?: return null
    val asset = release.assets.firstOrNull { it.name.endsWith(".pkg") } ?: return null
    val packageUrl = makeGitHubUrl(asset.browser_download_url) ?: return null
    return MacUpdateRelease(version = version, pageUrl = pageUrl, packageUrl = packageUrl)
}

fun findMacUpdateRelease(releases: ByteArray, currentVersion: String): MacUpdateRelease? {
    val decoded = runCatching {
        codableJson.decodeFromString(
            ListSerializer(GitHubRelease.serializer()),
            releases.decodeToString().removePrefix("\uFEFF")
        )
    }.getOrNull() ?: return null
    return decoded
        .mapNotNull { makeMacUpdateRelease(it) }
        .filter { isMacUpdateVersionOlder(currentVersion, it.version) }
        .maxWithOrNull(Comparator { first, second ->
            when {
                isMacUpdateVersionOlder(first.version, second.version) -> -1
                isMacUpdateVersionOlder(second.version, first.version) -> 1
                else -> 0
            }
        })
}
