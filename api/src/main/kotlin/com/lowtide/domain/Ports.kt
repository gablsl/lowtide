package com.lowtide.domain

import java.time.Instant
import java.time.LocalDate

interface FeedRepository {
    fun findAll(): List<Feed>

    fun findById(id: Long): Feed?

    fun add(feed: NewFeed): Feed?

    fun setEnabled(id: Long, enabled: Boolean): Feed?

    fun setTopic(id: Long, topicId: Long): Feed?

    fun recordCheck(id: Long, error: String?)

    fun delete(id: Long): Boolean
}

interface TopicRepository {
    fun findAll(): List<Topic>

    fun findById(id: Long): Topic?

    fun findBySlug(slug: String): Topic?

    fun add(name: String, slug: String): Topic?

    fun rename(id: Long, name: String, slug: String): Topic?

    fun hasFeeds(id: Long): Boolean

    fun delete(id: Long): Boolean
}

interface ArticleRepository {
    fun exists(url: String): Boolean

    fun add(feedId: Long, article: NewArticle): Boolean

    fun setRead(id: Long, read: Boolean): Boolean

    fun setFavorite(id: Long, favorite: Boolean): Boolean

    fun findFavorites(skip: Long, limit: Int): List<Article>

    fun findByTopic(topicId: Long, skip: Long, limit: Int): List<Article>
}

interface EditionRepository {
    fun findArticles(date: LocalDate): List<Article>

    fun findUsedPositions(date: LocalDate): Set<Int>

    fun findCandidates(date: LocalDate, oldest: Instant): List<Article>

    fun add(date: LocalDate, position: Int, articleId: Long)
}

interface AccountRepository {
    fun find(): Account?

    fun create(email: String, passwordHash: String): Boolean

    fun changePassword(passwordHash: String)
}

interface LoginRepository {
    fun endAll()
}

interface PasswordHasher {
    fun hash(password: String): String

    fun matches(password: String, hash: String): Boolean
}

fun interface PageFetcher {
    fun fetch(url: String): ByteArray
}
