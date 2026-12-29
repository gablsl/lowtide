package com.lowtide.application

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeTopicRepository
import com.lowtide.anArticle
import com.lowtide.domain.TopicNotFoundException
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TopicPageServiceTest {

    private val topics = FakeTopicRepository()
    private val articles = FakeArticleRepository()
    private val service = TopicPageService(topics, articles)

    private fun addTopic(total: Int) {
        val id = topics.add("Games", "games")!!.id
        articles.byTopic[id] = (1L..total).map { anArticle(it, publishedAt = Instant.EPOCH) }
    }

    @Test
    fun `gives 30 articles at a time and says when there are older ones`() {
        addTopic(total = 31)
        val first = service.find("games", 1)
        val second = service.find("games", 2)

        assertEquals((1L..30L).toList(), first.articles.map { it.id })
        assertTrue(first.hasOlder)
        assertEquals(listOf(31L), second.articles.map { it.id })
        assertFalse(second.hasOlder)
    }

    @Test
    fun `a full last page has nothing older`() {
        addTopic(total = 30)

        assertFalse(service.find("games", 1).hasOlder)
    }

    @Test
    fun `a page number below 1 gives the first page`() {
        addTopic(total = 1)

        assertEquals(1, service.find("games", -5).articles.size)
    }

    @Test
    fun `fails when the topic doesn't exist`() {
        assertFailsWith<TopicNotFoundException> { service.find("games", 1) }
    }
}
