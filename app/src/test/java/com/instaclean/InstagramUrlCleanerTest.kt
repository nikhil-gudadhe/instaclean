package com.instaclean

import org.junit.Assert.*
import org.junit.Test

class InstagramUrlCleanerTest {
    @Test fun removesQueryAndFragmentFromReel() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/reel/ABC123/?igsh=abc&utm_source=copy_link#fragment"
        )
        assertTrue(result.success)
        assertEquals("https://www.instagram.com/reel/ABC123/", result.cleanedUrl)
    }

    @Test fun supportsPostLinks() {
        val result = InstagramUrlCleaner.clean("https://www.instagram.com/p/POST123/?tracking=1")
        assertEquals("https://www.instagram.com/p/POST123/", result.cleanedUrl)
    }

    @Test fun rejectsNonInstagramLinks() {
        assertFalse(InstagramUrlCleaner.clean("https://example.com/reel/ABC123").success)
    }

    @Test fun rejectsProfileLinksInMvp() {
        assertFalse(InstagramUrlCleaner.clean("https://www.instagram.com/someprofile/").success)
    }

    @Test fun extractsUrlFromSharedText() {
        val result = InstagramUrlCleaner.clean(
            "Check this out https://www.instagram.com/reel/ABC123/?igsh=xyz"
        )
        assertEquals("https://www.instagram.com/reel/ABC123/", result.cleanedUrl)
    }
}
