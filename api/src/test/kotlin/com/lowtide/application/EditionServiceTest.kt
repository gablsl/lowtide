package com.lowtide.application

import com.lowtide.FakeEditionRepository
import com.lowtide.anArticle
import com.lowtide.testProperties
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class EditionServiceTest {

    private val morning = Instant.parse("2026-12-20T12:00:00Z")
    private val nextMorning = morning + Duration.ofDays(1)
    private val editions = FakeEditionRepository()

    private fun addArticles(ids: LongRange, publishedAt: Instant) =
        ids.forEach { editions.articles[it] = anArticle(it, publishedAt = publishedAt) }

    private fun editionAt(now: Instant): List<Long> =
        EditionService(editions, testProperties, Clock.fixed(now, ZoneOffset.UTC)).today().map { it.id }

    @Test
    fun `a full edition doesn't change when newer articles arrive`() {
        addArticles(1L..12L, morning - Duration.ofHours(5))
        val first = editionAt(morning)
        addArticles(20L..25L, morning)

        assertEquals(10, first.size)
        assertEquals(first, editionAt(morning + Duration.ofHours(1)))
    }

    @Test
    fun `new articles use the free places, after the ones already there`() {
        addArticles(1L..1L, morning - Duration.ofHours(5))
        editionAt(morning)
        addArticles(2L..2L, morning)

        assertEquals(listOf(1L, 2L), editionAt(morning + Duration.ofHours(1)))
    }

    @Test
    fun `a read article stays today and doesn't come back tomorrow`() {
        addArticles(1L..2L, morning)
        editionAt(morning)
        editions.articles[1] = editions.articles.getValue(1).copy(read = true)

        assertEquals(listOf(1L, 2L), editionAt(morning))
        assertEquals(listOf(2L), editionAt(nextMorning))
    }

    @Test
    fun `articles older than 14 days stay out`() {
        addArticles(1L..1L, morning - Duration.ofDays(14))
        addArticles(2L..2L, morning - Duration.ofDays(14) - Duration.ofSeconds(1))

        assertEquals(listOf(1L), editionAt(morning))
    }

    @Test
    fun `the day changes at midnight in the time zone of the reader, not in UTC`() {
        addArticles(1L..10L, morning)
        val today = editionAt(morning)
        addArticles(20L..29L, morning + Duration.ofHours(1))

        assertEquals(today, editionAt(Instant.parse("2026-12-21T02:59:00Z"))) // 23:59 in São Paulo
        assertEquals((20L..29L).toList(), editionAt(Instant.parse("2026-12-21T03:00:00Z")))
    }
}
