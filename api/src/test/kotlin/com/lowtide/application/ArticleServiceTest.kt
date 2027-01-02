package com.lowtide.application

import com.lowtide.FakeArticleRepository
import com.lowtide.anArticle
import com.lowtide.domain.ArticleNotFoundException
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArticleServiceTest {

    private val articles = FakeArticleRepository()
    private val service = ArticleService(articles)

    private fun addFavorites(total: Int) {
        articles.byTopic[1] = (1L..total).map { anArticle(it, publishedAt = Instant.EPOCH).copy(favorite = true) }
    }

    @Test
    fun `gives 30 favorites at a time and says when there are older ones`() {
        addFavorites(total = 31)
        val first = service.favorites(1)
        val second = service.favorites(2)

        assertEquals((1L..30L).toList(), first.articles.map { it.id })
        assertTrue(first.hasOlder)
        assertEquals(listOf(31L), second.articles.map { it.id })
        assertFalse(second.hasOlder)
    }

    @Test
    fun `a page number below 1 gives the first page`() {
        addFavorites(total = 1)

        assertEquals(1, service.favorites(-5).articles.size)
    }

    @Test
    fun `only favorites are in the list`() {
        addFavorites(total = 2)
        service.setFavorite(1, false)

        assertEquals(listOf(2L), service.favorites(1).articles.map { it.id })
    }

    @Test
    fun `fails when the article doesn't exist`() {
        assertFailsWith<ArticleNotFoundException> { service.setFavorite(99, true) }
    }
}
