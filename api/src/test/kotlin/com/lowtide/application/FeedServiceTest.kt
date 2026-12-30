package com.lowtide.application

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeFeedRepository
import com.lowtide.FakePageFetcher
import com.lowtide.FakeTopicRepository
import com.lowtide.aFeed
import com.lowtide.application.reader.FeedParser
import com.lowtide.application.reader.FeedReader
import com.lowtide.application.reader.PageParser
import com.lowtide.domain.FeedAlreadyExistsException
import com.lowtide.domain.FeedNotFoundException
import com.lowtide.domain.InvalidTopicNameException
import com.lowtide.domain.PageUnavailableException
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.UnreadableFeedException
import com.lowtide.rss
import com.lowtide.testProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FeedServiceTest {

    private val topics = FakeTopicRepository()
    private val tech = topics.add("Tech", "tech")!!
    private val feeds = FakeFeedRepository(topics = topics)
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
    private val service =
        FeedService(feeds, topics, reader, IngestionService(feeds, articles, reader, testProperties))

    @Test
    fun `follows a site from its normal address and brings in its articles`() {
        val feed = service.follow(" blog.example ", tech.id)

        assertEquals("My Blog", feed.name)
        assertEquals(tech, feed.topic)
        assertEquals("https://blog.example/feed", feed.url)
        assertTrue(articles.exists("https://blog.example/1"))
    }

    @Test
    fun `doesn't follow the same feed twice`() {
        service.follow("blog.example", tech.id)

        assertFailsWith<FeedAlreadyExistsException> { service.follow("https://blog.example/feed", tech.id) }
    }

    @Test
    fun `needs a topic that exists`() {
        assertFailsWith<TopicNotFoundException> { service.follow("blog.example", 99) }
        assertEquals(emptyList(), feeds.findAll())
        assertFailsWith<TopicNotFoundException> {
            service.update(service.follow("blog.example", tech.id).id, topicId = 99)
        }
    }

    @Test
    fun `creates the topic together with its first source`() {
        val feed = service.followInNewTopic("blog.example", " Games ")

        assertEquals("Games", feed.topic.name)
        assertEquals(listOf("Games", "Tech"), topics.findAll().map { it.name })
        assertTrue(articles.exists("https://blog.example/1"))
    }

    @Test
    fun `uses the topic that already has this name`() {
        assertEquals(tech, service.followInNewTopic("blog.example", "tech").topic)
        assertEquals(listOf(tech), topics.findAll())
    }

    @Test
    fun `leaves no empty topic behind when the source can't be followed`() {
        assertFailsWith<PageUnavailableException> { service.followInNewTopic("offline.example", "Games") }
        assertFailsWith<InvalidTopicNameException> { service.followInNewTopic("blog.example", "!!!") }
        service.follow("blog.example", tech.id)
        assertFailsWith<FeedAlreadyExistsException> { service.followInNewTopic("blog.example", "Games") }

        assertEquals(listOf(tech), topics.findAll())
    }

    @Test
    fun `keeps a topic that existed when the source is repeated`() {
        val games = topics.add("Games", "games")!!
        service.follow("blog.example", tech.id)

        assertFailsWith<FeedAlreadyExistsException> { service.followInNewTopic("blog.example", "Games") }
        assertEquals(games, topics.findById(games.id))
    }

    @Test
    fun `moves a feed to another topic without changing the rest`() {
        val id = service.follow("blog.example", tech.id).id
        service.update(id, enabled = false)
        val games = topics.add("Games", "games")!!
        val moved = service.update(id, topicId = games.id)

        assertEquals(games, moved.topic)
        assertFalse(moved.enabled)
    }

    @Test
    fun `explains why an address can't be followed`() {
        assertFailsWith<UnreadableFeedException> { service.follow("nofeed.example", tech.id) }
        assertFailsWith<UnreadableFeedException> { service.follow("empty.example", tech.id) }
        assertFailsWith<PageUnavailableException> { service.follow("offline.example", tech.id) }
        assertEquals(emptyList(), feeds.findAll())
    }

    @Test
    fun `pauses and unfollows a feed`() {
        val id = service.follow("blog.example", tech.id).id

        assertFalse(service.update(id, enabled = false).enabled)
        service.unfollow(id)
        assertEquals(emptyList(), service.list())
    }

    @Test
    fun `fails when the feed doesn't exist`() {
        assertFailsWith<FeedNotFoundException> { service.update(aFeed().id, topicId = tech.id) }
        assertFailsWith<FeedNotFoundException> { service.unfollow(aFeed().id) }
    }
}
