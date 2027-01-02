package com.lowtide.web

import com.lowtide.FakeArticleRepository
import com.lowtide.anArticle
import com.lowtide.application.ArticleService
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArticleControllerTest {

    private val articles = FakeArticleRepository().apply {
        byTopic[1] = listOf(anArticle(id = 1, publishedAt = Instant.EPOCH))
    }
    private val service = ArticleService(articles)
    private val mvc: MockMvc = MockMvcBuilders
        .standaloneSetup(ArticleController(service), FavoriteController(service))
        .setControllerAdvice(ApiExceptionHandler())
        .build()

    private fun update(id: Long, body: String) =
        mvc.perform(patch("/api/v1/articles/$id").contentType(MediaType.APPLICATION_JSON).content(body))

    private fun isRead() = articles.byTopic.getValue(1).single().read

    @Test
    fun `answers 204 when an article changes to read and back`() {
        update(1, """{"read": true}""").andExpect(status().isNoContent)
        assertTrue(isRead())
        update(1, """{"read": false}""").andExpect(status().isNoContent)
        assertFalse(isRead())
    }

    @Test
    fun `a favorite appears in the favorites until it changes back`() {
        update(1, """{"favorite": true}""").andExpect(status().isNoContent)
        mvc.perform(get("/api/v1/favorites"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.articles[0].id").value(1))
            .andExpect(jsonPath("$.articles[0].favorite").value(true))
            .andExpect(jsonPath("$.hasOlder").value(false))
        assertFalse(isRead())

        update(1, """{"favorite": false}""").andExpect(status().isNoContent)
        mvc.perform(get("/api/v1/favorites")).andExpect(jsonPath("$.articles").isEmpty)
    }

    @Test
    fun `answers 404 for an article that doesn't exist and 400 without a value`() {
        update(99, """{"read": true}""").andExpect(status().isNotFound)
        update(99, """{"favorite": true}""").andExpect(status().isNotFound)
        update(1, "{}").andExpect(status().isBadRequest)
    }
}
