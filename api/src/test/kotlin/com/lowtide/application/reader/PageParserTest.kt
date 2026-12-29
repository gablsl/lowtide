package com.lowtide.application.reader

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PageParserTest {

    private val parser = PageParser()
    private val pageUrl = "https://example.com/blog/post"

    private fun page(head: String) = "<html><head>$head</head></html>".toByteArray()

    @Test
    fun `finds the cover`() {
        val html = page("""<meta property="og:image" content="https://cdn.example.com/c.png">""")

        assertEquals("https://cdn.example.com/c.png", parser.findCover(html, pageUrl))
    }

    @Test
    fun `completes a cover address that has no domain`() {
        assertEquals("https://example.com/c.png", parser.findCover(page("""<meta property="og:image" content="/c.png">"""), pageUrl))
    }

    @Test
    fun `finds the feed that the page announces`() {
        val html = page("""<link rel="alternate" type="application/rss+xml" href="/feed">""")

        assertEquals("https://example.com/feed", parser.findFeedLink(html, pageUrl))
    }

    @Test
    fun `returns null when the page announces nothing`() {
        assertNull(parser.findCover(page(""), pageUrl))
        assertNull(parser.findFeedLink(page(""), pageUrl))
    }

    @Test
    fun `ignores addresses that are not http`() {
        assertNull(parser.findCover(page("""<meta property="og:image" content="data:image/png;base64,AA">"""), pageUrl))
    }
}
