package com.lowtide.web

import com.lowtide.FakeArticleRepository
import com.lowtide.FakeFeedRepository
import com.lowtide.FakePageFetcher
import com.lowtide.FakeTopicRepository
import com.lowtide.aFeed
import com.lowtide.application.FeedService
import com.lowtide.application.IngestionService
import com.lowtide.application.reader.FeedParser
import com.lowtide.application.reader.FeedReader
import com.lowtide.application.reader.PageParser
import com.lowtide.rss
import com.lowtide.testProperties
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import kotlin.test.Test

/** Checks the HTTP side: status codes, headers and the format of the errors. */
class FeedControllerTest {

    private val topics = FakeTopicRepository().apply {
        add("Tech", "tech")
        add("Games", "games")
    }
    private val feeds = FakeFeedRepository(aFeed(id = 1), topics = topics)
    private val reader = FeedReader(
        FakePageFetcher(mapOf("https://new.example/feed" to rss("New", 1))),
        FeedParser(),
        PageParser(),
    )
    private val ingestion = IngestionService(feeds, FakeArticleRepository(), reader, testProperties)
    private val mvc: MockMvc = MockMvcBuilders
        .standaloneSetup(FeedController(FeedService(feeds, topics, reader, ingestion), ingestion))
        .setControllerAdvice(ApiExceptionHandler())
        .build()

    private fun follow(url: String, topic: String = """"topicId": 1""") = mvc.perform(
        post("/api/v1/feeds")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"url": "$url", $topic}"""),
    )

    @Test
    fun `answers 201 with the address of the new feed`() {
        follow("https://new.example/feed")
            .andExpect(status().isCreated)
            .andExpect(header().string("Location", "/api/v1/feeds/2"))
            .andExpect(jsonPath("$.name").value("New"))
    }

    @Test
    fun `answers 409 for a repeated feed and 422 for one we can't read`() {
        follow("https://new.example/feed")

        follow("https://new.example/feed")
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.detail").value("You already follow this source"))
        follow("https://offline.example").andExpect(status().`is`(422))
    }

    @Test
    fun `answers 201 with the new topic`() {
        follow("https://new.example/feed", """"newTopic": "Cooking"""")
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.topic.name").value("Cooking"))
    }

    @Test
    fun `answers 400 without exactly one topic and 404 for one that doesn't exist`() {
        val wrong = listOf(""""topicId": null""", """"topicId": 1, "newTopic": "Cooking"""", """"newTopic": " """")
        wrong.forEach { follow("https://new.example/feed", it).andExpect(status().isBadRequest) }
        follow("https://new.example/feed", """"topicId": 99""").andExpect(status().isNotFound)
    }

    @Test
    fun `answers 200, 204 and 404 when it changes a feed`() {
        mvc.perform(patch("/api/v1/feeds/1").contentType(MediaType.APPLICATION_JSON).content("""{"enabled": false}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.enabled").value(false))
        mvc.perform(patch("/api/v1/feeds/1").contentType(MediaType.APPLICATION_JSON).content("""{"topicId": 2}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.topic.name").value("Games"))
            .andExpect(jsonPath("$.enabled").value(false))
        mvc.perform(delete("/api/v1/feeds/1")).andExpect(status().isNoContent)
        mvc.perform(delete("/api/v1/feeds/1")).andExpect(status().isNotFound)
    }
}
