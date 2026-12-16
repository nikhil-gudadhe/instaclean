package com.instaclean

import java.net.URI
import java.util.Locale

/**
 * Local-only Instagram URL cleaner.
 *
 * Removes URL query parameters and fragments while preserving
 * supported Instagram content URLs.
 */
object InstagramUrlCleaner {

    data class Result(
        val success: Boolean,
        val cleanedUrl: String? = null,
        val message: String
    )

    private val allowedHosts = setOf(
        "instagram.com",
        "www.instagram.com",
        "m.instagram.com"
    )

    private val supportedContentTypes = setOf("reel", "p", "tv")

    private val urlRegex = Regex(
        """https?://[^\s<>"']+""",
        RegexOption.IGNORE_CASE
    )

    private val shortcodeRegex = Regex("""[A-Za-z0-9_-]+""")
    private val usernameRegex = Regex("""[A-Za-z0-9._]{1,30}""")
    private val storyIdRegex = Regex("""[0-9]+""")

    fun extractUrl(text: String): String? {
        val candidates = urlRegex.findAll(text).map {
            cleanTrailingPunctuation(it.value)
        }

        return candidates.firstOrNull { it.isNotBlank() }
            ?: text.trim().takeIf {
                it.startsWith("www.instagram.com/", true) ||
                it.startsWith("instagram.com/", true)
            }?.let {
                "https://$it"
            }
    }

    fun clean(input: String): Result {
        val candidates = urlRegex.findAll(input)
            .map { cleanTrailingPunctuation(it.value) }
            .toList()
            .filter { it.isNotBlank() }

        val urls = if (candidates.isNotEmpty()) {
            candidates
        } else {
            val trimmed = input.trim()
            if (
                trimmed.startsWith("www.instagram.com/", true) ||
                trimmed.startsWith("instagram.com/", true)
            ) {
                listOf("https://$trimmed")
            } else {
                emptyList()
            }
        }

        if (urls.isEmpty()) {
            return Result(
                false,
                message = "No Instagram URL was found."
            )
        }

        var lastError = "This doesn't look like a supported Instagram link."

        for (candidate in urls) {
            val result = cleanCandidate(candidate)

            if (result.success) {
                return result
            }

            lastError = result.message
        }

        return Result(false, message = lastError)
    }

    private fun cleanCandidate(candidate: String): Result {
        return try {
            val uri = URI(candidate)

            val scheme = uri.scheme?.lowercase(Locale.ROOT)
            val host = uri.host?.lowercase(Locale.ROOT)

            if (scheme !in setOf("http", "https") || host !in allowedHosts) {
                return Result(
                    false,
                    message = "This doesn't look like a supported Instagram link."
                )
            }

            if (uri.userInfo != null || uri.port != -1) {
                return Result(
                    false,
                    message = "This Instagram URL format isn't supported."
                )
            }

            val segments = uri.rawPath.orEmpty()
                .split("/")
                .filter { it.isNotEmpty() }

            if (segments.isEmpty()) {
                return unsupportedLink()
            }

            val contentType = segments[0].lowercase(Locale.ROOT)

            when (contentType) {
                "reel", "p", "tv" -> {
                    if (
                        segments.size != 2 ||
                        !shortcodeRegex.matches(segments[1])
                    ) {
                        return unsupportedLink()
                    }
                }

                "stories" -> {
                    if (
                        segments.size != 3 ||
                        segments[1].equals("highlights", ignoreCase = true) ||
                        !usernameRegex.matches(segments[1]) ||
                        !storyIdRegex.matches(segments[2])
                    ) {
                        return Result(
                            false,
                            message = "This Story link format isn't supported."
                        )
                    }
                }

                else -> return unsupportedLink()
            }

            // All path segments have been validated.
            // Query parameters and fragments are intentionally omitted.
            val canonicalPath = "/" + segments.joinToString("/") + "/"

            val canonicalUrl = "https://$host$canonicalPath"

            Result(
                success = true,
                cleanedUrl = canonicalUrl,
                message = "Unnecessary URL parameters removed."
            )

        } catch (_: Exception) {
            Result(
                false,
                message = "The URL could not be read. Please try sharing it again."
            )
        }
    }

    private fun unsupportedLink(): Result {
        return Result(
            false,
            message = "InstaClean supports Instagram Reels, posts, IGTV and individual Stories."
        )
    }

    private fun cleanTrailingPunctuation(url: String): String {
        var result = url

        while (
            result.isNotEmpty() &&
            result.last() in charArrayOf('.', ',', ';', ':', '!', '?')
        ) {
            result = result.dropLast(1)
        }

        // Remove only unmatched closing brackets.
        val pairs = listOf('(' to ')', '[' to ']', '{' to '}')

        for ((open, close) in pairs) {
            while (
                result.endsWith(close) &&
                result.count { it == close } > result.count { it == open }
            ) {
                result = result.dropLast(1)
            }
        }

        return result
    }
}
