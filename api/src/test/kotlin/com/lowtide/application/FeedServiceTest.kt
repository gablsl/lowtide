package com.lowtide.application

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeFeedRepository
import com.lowtide.FakePageFetcher
import com.lowtide.aFeed
import com.lowtide.application.reader.FeedParser
import com.lowtide.application.reader.FeedReader
import com.lowtide.application.reader.PageParser
import com.lowtide.domain.FeedAlreadyExistsException
import com.lowtide.domain.FeedNotFoundException
import com.lowtide.domain.PageUnavailableException
import com.lowtide.domain.UnreadableFeedException
import com.lowtide.rss
import com.lowtide.testProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FeedServiceTest {

    private val feeds = FakeFeedRepository()
    private val articles = FakeArticleRepository()
    private val reader = FeedReader(
        FakePageFetcher(
            mapOf(
                "https://blog.example/feed" to rss("My Blog", 1),
                "https://blog.example" to """<link rel="alternate" type="application/rss+xml" href="/feed">""",
                "https://empty.example" to rss("Empty") + "<item></item>",
                "https://nofeed.example" to "<html></html>",
            ),
        ),
        FeedParser(),
        PageParser(),
    )
    private val service = FeedService(feeds, reader, IngestionService(feeds, articles, reader, testProperties))

    @Test
    fun `follows a site from its normal address and brings in its articles`() {
        val feed = service.follow(" blog.example ", " Tech ")

        assertEquals("My Blog", feed.name)
        assertEquals("Tech", feed.topic)
        assertEquals("https://blog.example/feed", feed.url)
        assertTrue(articles.exists("https://blog.example/1"))
    }

    @Test
    fun `doesn't follow the same feed twice`() {
        service.follow("blog.example", "Tech")

        assertFailsWith<FeedAlreadyExistsException> { service.follow("https://blog.example/feed", "Tech") }
    }

    @Test
    fun `explains why an address can't be followed`() {
        assertFailsWith<UnreadableFeedException> { service.follow("nofeed.example", "Tech") }
        assertFailsWith<UnreadableFeedException> { service.follow("empty.example", "Tech") }
        assertFailsWith<PageUnavailableException> { service.follow("offline.example", "Tech") }
        assertEquals(emptyList(), feeds.findAll())
    }

    @Test
    fun `pauses and unfollows a feed`() {
        val id = service.follow("blog.example", "Tech").id

        assertFalse(service.setEnabled(id, false).enabled)
        service.unfollow(id)
        assertEquals(emptyList(), service.list())
    }

    @Test
    fun `fails when the feed doesn't exist`() {
        assertFailsWith<FeedNotFoundException> { service.setEnabled(aFeed().id, true) }
        assertFailsWith<FeedNotFoundException> { service.unfollow(aFeed().id) }
    }
}
