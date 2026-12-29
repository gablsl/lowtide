package com.lowtide.application.reader

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FeedParserTest {

    private val parser = FeedParser()

    private fun parse(items: String) = parser.parse(
        """<?xml version="1.0" encoding="UTF-8"?><rss version="2.0"><channel>
           <title>Channel</title><link>https://example.com</link>$items</channel></rss>""".toByteArray(),
    )!!.articles

    @Test
    fun `reads a WordPress summary and removes its footer`() {
        val article = parse(
            """<item><title><![CDATA[Shipping & learning]]></title>
               <link>https://example.com/a</link>
               <pubDate>Fri, 27 Nov 2026 14:00:11 +0000</pubDate>
               <description><![CDATA[<p>We shipped it.</p>
               <p>The post <a href="x">Shipping</a> appeared first on <a href="y">Blog</a>.</p>]]></description></item>""",
        ).single()

        assertEquals("Shipping & learning", article.title)
        assertEquals("We shipped it.", article.excerpt)
        assertEquals(Instant.parse("2026-11-27T14:00:11Z"), article.publishedAt)
        assertNull(article.imageUrl)
    }

    @Test
    fun `reads the image from the featuredImage tag`() {
        val article = parse(
            """<item><title>You&#8217;ve got it</title><link>https://example.com/a</link>
               <pubDate>Fri, 18 Dec 2026 14:50:52 +0000</pubDate>
               <featuredImage>https://example.com/cover.jpeg</featuredImage></item>""",
        ).single()

        assertEquals("You’ve got it", article.title)
        assertEquals("https://example.com/cover.jpeg", article.imageUrl)
    }

    @Test
    fun `reads the image from the article body, ignores pixels and cleans the link`() {
        val article = parse(
            """<item><title>Medium</title>
               <link>https://example.com/a?source=rss----26---4&amp;page=2</link>
               <pubDate>Mon, 28 Dec 2026 16:47:45 GMT</pubDate>
               <content:encoded><![CDATA[<img src="https://example.com/pixel" width="1" height="1">
               <figure><img src="https://example.com/real.png"><figcaption>Caption</figcaption></figure>
               <p>Hello</p>]]></content:encoded></item>""",
        ).single()

        assertEquals("https://example.com/real.png", article.imageUrl)
        assertEquals("https://example.com/a?page=2", article.url)
        assertEquals("Hello", article.excerpt)
    }

    @Test
    fun `skips the list of authors but keeps a sentence that starts with By`() {
        fun excerpt(body: String) = parse(
            """<item><title>T</title><link>https://example.com/a</link>
               <pubDate>Mon, 28 Dec 2026 16:47:45 GMT</pubDate>
               <content:encoded><![CDATA[$body]]></content:encoded></item>""",
        ).single().excerpt

        assertEquals("The story.", excerpt("<p>By: <a>Ana Souza</a> and Leo Lima</p><p>The story.</p>"))
        assertEquals("By 2026 it changed. More.", excerpt("<p>By 2026 it changed.</p><p>More.</p>"))
    }

    @Test
    fun `reads the name of the feed`() {
        val feed = """<rss><channel><title><![CDATA[Tom &amp; Ana]]></title><item></item></channel></rss>"""

        assertEquals("Tom & Ana", parser.parse(feed.toByteArray())?.title)
    }

    @Test
    fun `reads Atom feeds`() {
        val article = parser.parse(
            """<feed xmlns="http://www.w3.org/2005/Atom"><entry><title>Atom</title>
               <link rel="alternate" href="https://example.com/atom"/>
               <updated>2026-12-24T10:00:00Z</updated><summary>Short</summary></entry></feed>""".toByteArray(),
        )!!.articles.single()

        assertEquals("https://example.com/atom", article.url)
        assertEquals("Short", article.excerpt)
    }

    @Test
    fun `cuts long text between words`() {
        val excerpt = parse(
            """<item><title>Long</title><link>https://example.com/a</link>
               <pubDate>Mon, 28 Dec 2026 16:47:45 GMT</pubDate>
               <description>${"word ".repeat(100)}</description></item>""",
        ).single().excerpt

        assertTrue(excerpt.length <= 201)
        assertTrue(excerpt.endsWith("word…"))
    }

    @Test
    fun `skips items with an unsafe link or no date`() {
        val articles = parse(
            """<item><title>Bad</title><link>javascript:alert(1)</link>
               <pubDate>Mon, 28 Dec 2026 16:47:45 GMT</pubDate></item>
               <item><title>No date</title><link>https://example.com/a</link></item>""",
        )

        assertTrue(articles.isEmpty())
    }

    @Test
    fun `returns null for a page that is not a feed`() {
        assertNull(parser.parse("<html><body>Hi</body></html>".toByteArray()))
    }
}
