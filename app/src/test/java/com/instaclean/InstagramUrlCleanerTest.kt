package com.instaclean

import org.junit.Assert.*
import org.junit.Test

class InstagramUrlCleanerTest {

    @Test
    fun removesQueryAndFragmentFromReel() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/reel/ABC123/?igsh=abc&utm_source=copy_link#fragment"
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/reel/ABC123/",
            result.cleanedUrl
        )
    }

    @Test
    fun supportsPostLinks() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/p/POST123/?tracking=1"
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/p/POST123/",
            result.cleanedUrl
        )
    }

    @Test
    fun supportsIgtvLinks() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/tv/TV123/?utm_source=share"
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/tv/TV123/",
            result.cleanedUrl
        )
    }

    @Test
    fun supportsStoryLinks() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/jitendrak1/4051906308606053951?utm_source=ig_story_item_share&dmpr=abc=="
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/stories/jitendrak1/4051906308606053951/",
            result.cleanedUrl
        )
    }

    @Test
    fun removesStorySharingParameters() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/jitendrak1/4051906308606053951?utm_source=ig_story_item_share&dmpr=MWt1NnY3a3lpMjUxag=="
        )

        assertTrue(result.success)
        assertFalse(result.cleanedUrl!!.contains("utm_source"))
        assertFalse(result.cleanedUrl.contains("dmpr"))
    }

    @Test
    fun rejectsNonInstagramLinks() {
        val result = InstagramUrlCleaner.clean(
            "https://example.com/reel/ABC123"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsProfileLinks() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/someprofile/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsStoryWithoutStoryId() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/jitendrak1/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsNonNumericStoryId() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/jitendrak1/invalid123/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsStoryWithExtraPathSegments() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/jitendrak1/4051906308606053951/extra/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsExtraReelPathSegments() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/reel/ABC123/extra/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsUnsupportedDomains() {
        val result = InstagramUrlCleaner.clean(
            "https://instagram.com.example.com/reel/ABC123/"
        )

        assertFalse(result.success)
    }

    @Test
    fun rejectsCustomPorts() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com:8080/reel/ABC123/"
        )

        assertFalse(result.success)
    }

    @Test
    fun extractsInstagramUrlFromSharedText() {
        val result = InstagramUrlCleaner.clean(
            "Check this out https://www.instagram.com/reel/ABC123/?igsh=xyz"
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/reel/ABC123/",
            result.cleanedUrl
        )
    }

    @Test
    fun findsInstagramUrlAfterUnrelatedUrl() {
        val result = InstagramUrlCleaner.clean(
            "Visit https://example.com first, then https://www.instagram.com/reel/ABC123/"
        )

        assertTrue(result.success)
        assertEquals(
            "https://www.instagram.com/reel/ABC123/",
            result.cleanedUrl
        )
    }

    @Test
    fun rejectsStoryHighlights() {
        val result = InstagramUrlCleaner.clean(
            "https://www.instagram.com/stories/highlights/123456789/"
        )

        assertFalse(result.success)
    }

    @Test
    fun supportsMobileInstagramDomain() {
        val result = InstagramUrlCleaner.clean(
            "https://m.instagram.com/reel/ABC123/?igsh=xyz"
        )

        assertTrue(result.success)
        assertEquals(
            "https://m.instagram.com/reel/ABC123/",
            result.cleanedUrl
        )
    }
}
