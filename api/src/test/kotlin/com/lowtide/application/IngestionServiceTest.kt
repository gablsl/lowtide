package com.lowtide.application

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeFeedRepository
import com.lowtide.FakePageFetcher
import com.lowtide.aFeed
import com.lowtide.application.reader.FeedParser
import com.lowtide.application.reader.FeedReader
import com.lowtide.application.reader.PageParser
import com.lowtide.domain.FeedRepository
import com.lowtide.rss
import com.lowtide.testProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IngestionServiceTest {

    private val articles = FakeArticleRepository()

    private fun service(feeds: FeedRepository, vararg pages: Pair<String, String>) = IngestionService(
        feeds,
        articles,
        FeedReader(FakePageFetcher(mapOf(*pages)), FeedParser(), PageParser()),
        testProperties,
    )

    @Test
    fun `saves only the newest articles, and only once`() {
        val service = service(FakeFeedRepository(aFeed()), "https://blog.example/feed" to rss("Blog", 1, 2, 3))

        assertEquals(2, service.refreshAll().single().newArticles)
        assertEquals(setOf("https://blog.example/3", "https://blog.example/2"), articles.saved.keys.toSet())
        assertEquals(0, service.refreshAll().single().newArticles)
    }

    @Test
    fun `a broken feed is recorded and doesn't stop the others`() {
        val feeds = FakeFeedRepository(aFeed(id = 1, url = "https://broken.example/feed"), aFeed(id = 2, name = "Good"))
        val results = service(feeds, "https://blog.example/feed" to rss("Good", 1)).refreshAll()

        assertEquals("Couldn't open https://broken.example/feed", results[0].error)
        assertEquals(1, results[1].newArticles)
        assertEquals("Couldn't open https://broken.example/feed", feeds.findAll()[0].lastError)
        assertNull(feeds.findAll()[1].lastError)
    }

    @Test
    fun `skips paused feeds`() {
        val feeds = FakeFeedRepository(aFeed(enabled = false))

        assertEquals(emptyList(), service(feeds, "https://blog.example/feed" to rss("Blog", 1)).refreshAll())
    }

    @Test
    fun `takes the cover from the article page`() {
        service(
            FakeFeedRepository(aFeed()),
            "https://blog.example/feed" to rss("Blog", 1),
            "https://blog.example/1" to """<meta property="og:image" content="/cover.png">""",
        ).refreshAll()

        assertEquals("https://blog.example/cover.png", articles.saved.values.single().imageUrl)
    }
}
