package com.lowtide.web

import com.lowtide.application.FeedService
import com.lowtide.application.IngestionService
import com.lowtide.application.RefreshResult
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
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/v1/feeds")
class FeedController(private val feeds: FeedService, private val ingestion: IngestionService) {

    @GetMapping
    fun list(): List<FeedResponse> = feeds.list().map { it.toResponse() }

    @PostMapping
    fun follow(@Valid @RequestBody request: FollowFeedRequest): ResponseEntity<FeedResponse> {
        val feed = when (request.topicId) {
            null -> feeds.followInNewTopic(request.url, request.newTopic.orEmpty())
            else -> feeds.follow(request.url, request.topicId)
        }
        return ResponseEntity.created(URI.create("/api/v1/feeds/${feed.id}")).body(feed.toResponse())
    }

    @PatchMapping("/{id}")
    fun update(@PathVariable("id") id: Long, @RequestBody request: UpdateFeedRequest): FeedResponse =
        feeds.update(id, request.enabled, request.topicId).toResponse()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unfollow(@PathVariable("id") id: Long) = feeds.unfollow(id)

    /** An action and not a resource, so it is a POST with a verb. */
    @PostMapping("/refresh")
    fun refresh(): List<RefreshResult> = ingestion.refreshAll()
}
