package com.lowtide.web

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeTopicRepository
import com.lowtide.application.TopicPageService
import com.lowtide.application.TopicService
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import kotlin.test.Test

class TopicControllerTest {

    private val topics = FakeTopicRepository()
    private val mvc: MockMvc = MockMvcBuilders
        .standaloneSetup(TopicController(TopicService(topics), TopicPageService(topics, FakeArticleRepository())))
        .setControllerAdvice(ApiExceptionHandler())
        .build()

    private fun send(request: MockHttpServletRequestBuilder, name: String) =
        mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content("""{"name": "$name"}"""))

    @Test
    fun `answers 201 with the address of the new topic`() {
        send(post("/api/v1/topics"), "Video games")
            .andExpect(status().isCreated)
            .andExpect(header().string("Location", "/api/v1/topics/1"))
            .andExpect(jsonPath("$.slug").value("video-games"))
    }

    @Test
    fun `answers 400 for a name that can't be used and 409 for a repeated one`() {
        send(post("/api/v1/topics"), " ").andExpect(status().isBadRequest)
        send(post("/api/v1/topics"), "!!!").andExpect(status().isBadRequest)
        send(post("/api/v1/topics"), "Games").andExpect(status().isCreated)
        send(post("/api/v1/topics"), "games").andExpect(status().isConflict)
    }

    @Test
    fun `answers 200 for the page of a topic and 404 for one that doesn't exist`() {
        topics.add("Games", "games")

        mvc.perform(get("/api/v1/topics/games/articles"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.topic.name").value("Games"))
            .andExpect(jsonPath("$.hasOlder").value(false))
        mvc.perform(get("/api/v1/topics/other/articles")).andExpect(status().isNotFound)
    }

    @Test
    fun `answers 200, 409, 204 and 404 when it changes a topic`() {
        topics.add("Games", "games")
        topics.add("Travel", "travel")
        topics.use(2)

        send(patch("/api/v1/topics/1"), "Video games").andExpect(status().isOk)
        send(patch("/api/v1/topics/9"), "Other").andExpect(status().isNotFound)
        mvc.perform(delete("/api/v1/topics/2")).andExpect(status().isConflict)
        mvc.perform(delete("/api/v1/topics/1")).andExpect(status().isNoContent)
        mvc.perform(delete("/api/v1/topics/1")).andExpect(status().isNotFound)
    }
}
