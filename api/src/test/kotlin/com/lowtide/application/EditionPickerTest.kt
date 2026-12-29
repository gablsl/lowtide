package com.lowtide.application

import com.lowtide.anArticle
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class EditionPickerTest {

    /** A bigger hour is a newer article. */
    private fun article(id: Long, feedId: Long, topic: String, hour: Int) =
        anArticle(id, feedId, topic, Instant.parse("2026-12-20T00:00:00Z").plusSeconds(hour * 3600L))

    @Test
    fun `topics take turns, even when one has many more sources`() {
        val tech = (1L..8L).map { article(id = it, feedId = it, topic = "Tech", hour = 10 + it.toInt()) }
        val games = listOf(article(id = 20, feedId = 20, topic = "Games", hour = 1))
        val travel = listOf(article(id = 30, feedId = 30, topic = "Travel", hour = 2))

        assertEquals(listOf(8L, 30L, 20L, 7L), pickArticles(tech + games + travel, places = 4).map { it.id })
    }

    @Test
    fun `sources take turns inside a topic`() {
        val busy = listOf(article(1, feedId = 1, "Tech", hour = 9), article(2, feedId = 1, "Tech", hour = 8))
        val quiet = listOf(article(3, feedId = 2, "Tech", hour = 1))

        assertEquals(listOf(1L, 3L, 2L), pickArticles(busy + quiet, places = 10).map { it.id })
    }

    @Test
    fun `one topic can use all the places`() {
        val articles = (1L..12L).map { article(it, feedId = 1, "Tech", hour = it.toInt()) }

        assertEquals((12L downTo 3L).toList(), pickArticles(articles, places = 10).map { it.id })
    }

    @Test
    fun `the same topic can be written with capital letters or not`() {
        val articles = listOf(
            article(1, feedId = 1, "Games", hour = 9),
            article(2, feedId = 2, "games", hour = 8),
            article(3, feedId = 3, "Travel", hour = 1),
        )

        assertEquals(listOf(1L, 3L), pickArticles(articles, places = 2).map { it.id })
    }

    @Test
    fun `works without articles`() {
        assertEquals(emptyList(), pickArticles(emptyList(), places = 10))
    }
}
