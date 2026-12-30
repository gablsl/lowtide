package com.lowtide.web

import com.lowtide.application.TopicPage
import com.lowtide.domain.Article
import com.lowtide.domain.Feed
import com.lowtide.domain.Topic
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

/*
 * What goes in and out of the API. It is separate from the domain, so we can
 * change the code inside without breaking who uses the API.
 */

/** The topic is one that exists (`topicId`) or the name of a new one (`newTopic`). */
data class FollowFeedRequest(
    @field:NotBlank @field:Size(max = 2000) val url: String,
    val topicId: Long? = null,
    @field:Size(max = 60) val newTopic: String? = null,
) {
    /** With both, we would have to guess which one the person wants. */
    @get:AssertTrue
    val hasOneTopic: Boolean get() = (topicId == null) != (newTopic == null)
}

/** What is missing doesn't change. */
data class UpdateFeedRequest(val enabled: Boolean? = null, val topicId: Long? = null)

data class TopicRequest(@field:NotBlank @field:Size(max = 60) val name: String)

data class TopicResponse(val id: Long, val name: String, val slug: String)

data class FeedResponse(
    val id: Long,
    val name: String,
    val topic: TopicResponse,
    val url: String,
    val enabled: Boolean,
    val lastCheckedAt: Instant?,
    val lastError: String?,
)

data class UpdateArticleRequest(val read: Boolean)

data class ArticleResponse(
    val id: Long,
    val source: String,
    val topic: String,
    val title: String,
    val url: String,
    val excerpt: String,
    val imageUrl: String?,
    val publishedAt: Instant,
    val read: Boolean,
)

data class EditionResponse(val articles: List<ArticleResponse>)

data class TopicPageResponse(val topic: TopicResponse, val articles: List<ArticleResponse>, val hasOlder: Boolean)

fun Feed.toResponse() = FeedResponse(id, name, topic.toResponse(), url, enabled, lastCheckedAt, lastError)

fun Topic.toResponse() = TopicResponse(id, name, slug)

fun TopicPage.toResponse() = TopicPageResponse(topic.toResponse(), articles.map { it.toResponse() }, hasOlder)

fun Article.toResponse() = ArticleResponse(id, source, topic, title, url, excerpt, imageUrl, publishedAt, read)

data class AccountStatusResponse(val exists: Boolean, val needsSetupCode: Boolean)

/** `toString` hides the password, so it never ends in a log by accident. */
data class SignUpRequest(val email: String, val password: String, val setupCode: String? = null) {
    override fun toString() = "SignUpRequest"
}

data class LoginRequest(val email: String, val password: String) {
    override fun toString() = "LoginRequest"
}

data class LoginResponse(val token: String) {
    override fun toString() = "LoginResponse"
}
