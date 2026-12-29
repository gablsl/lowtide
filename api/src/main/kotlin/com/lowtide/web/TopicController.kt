package com.lowtide.web

import com.lowtide.application.TopicPageService
import com.lowtide.application.TopicService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/v1/topics")
class TopicController(private val topics: TopicService, private val pages: TopicPageService) {

    @GetMapping
    fun list(): List<TopicResponse> = topics.list().map { it.toResponse() }

    /** Uses the slug, because it's what the address of the page has. The first page is 1. */
    @GetMapping("/{slug}/articles")
    fun articles(@PathVariable("slug") slug: String, @RequestParam("page", defaultValue = "1") page: Int): TopicPageResponse =
        pages.find(slug, page).toResponse()

    @PostMapping
    fun create(@Valid @RequestBody request: TopicRequest): ResponseEntity<TopicResponse> {
        val topic = topics.create(request.name)
        return ResponseEntity.created(URI.create("/api/v1/topics/${topic.id}")).body(topic.toResponse())
    }

    @PatchMapping("/{id}")
    fun rename(@PathVariable("id") id: Long, @Valid @RequestBody request: TopicRequest): TopicResponse =
        topics.rename(id, request.name).toResponse()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable("id") id: Long) = topics.delete(id)
}
