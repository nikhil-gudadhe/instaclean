package com.instaclean

import java.net.URI
import java.util.Locale

/**
 * Local-only URL cleaner.
 *
 * For Reel, post and IGTV content URLs, the shortcode is in the path, so
 * query parameters and fragments can be removed while preserving the content URL.
 * Unsupported Instagram paths are rejected rather than modified speculatively.
 */
object InstagramUrlCleaner {
    data class Result(
        val success: Boolean,
        val cleanedUrl: String? = null,
        val message: String
    )

    private val supportedContentTypes = setOf("reel", "p", "tv")
    private val urlRegex = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    fun extractUrl(text: String): String? {
        val candidate = urlRegex.find(text)?.value
            ?: text.trim().takeIf { it.startsWith("www.instagram.com/", true) || it.startsWith("instagram.com/", true) }
                ?.let { "https://$it" }
            ?: return null

        return candidate.trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '}')
    }

    fun clean(input: String): Result {
        val extracted = extractUrl(input)
            ?: return Result(false, message = "No Instagram URL was found.")

        return try {
            val uri = URI(extracted)
            val scheme = uri.scheme?.lowercase(Locale.ROOT)
            val host = uri.host?.lowercase(Locale.ROOT)

            if (scheme !in setOf("http", "https") || host !in setOf(
                    "instagram.com", "www.instagram.com", "m.instagram.com"
                )
            ) {
                return Result(false, message = "This doesn't look like a supported Instagram link.")
            }

            if (uri.userInfo != null || uri.port != -1) {
                return Result(false, message = "This Instagram URL format isn't supported.")
            }

            val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
            if (segments.size < 2 || segments[0].lowercase(Locale.ROOT) !in supportedContentTypes) {
                return Result(
                    false,
                    message = "For this first version, InstaClean supports Instagram Reel, post and IGTV links."
                )
            }

            // The content shortcode is in the path. Drop query/fragment attribution data.
            val canonical = URI(
                "https",
                null,
                host,
                -1,
                "/" + segments.joinToString("/") + "/",
                null,
                null
            ).toASCIIString()

            Result(true, cleanedUrl = canonical, message = "Tracking and sharing parameters removed.")
        } catch (_: Exception) {
            Result(false, message = "The URL could not be read. Please try sharing it again.")
        }
    }
}
