package com.lowtide.domain

import java.time.Instant
import java.time.LocalDate

/*
 * What the application needs from the outside world. The real versions are in `infrastructure`.
 * The tests use simple versions in memory, so they need no database and no internet.
 */

interface FeedRepository {
    fun findAll(): List<Feed>

    fun findById(id: Long): Feed?

    /** Returns null when a feed with this URL already exists. */
    fun add(feed: NewFeed): Feed?

    /** Returns the updated feed, or null when it doesn't exist. */
    fun setEnabled(id: Long, enabled: Boolean): Feed?

    /** Returns the updated feed, or null when it doesn't exist. */
    fun setTopic(id: Long, topicId: Long): Feed?

    /** `error` is null when the check worked. */
    fun recordCheck(id: Long, error: String?)

    /** Also deletes the articles of the feed. Returns false when it doesn't exist. */
    fun delete(id: Long): Boolean
}

interface TopicRepository {
    fun findAll(): List<Topic>

    fun findById(id: Long): Topic?

    fun findBySlug(slug: String): Topic?

    /** Returns null when a topic with this slug already exists. */
    fun add(name: String, slug: String): Topic?

    /** Returns the updated topic, or null when it doesn't exist. */
    fun rename(id: Long, name: String, slug: String): Topic?

    fun hasFeeds(id: Long): Boolean

    /** Returns false when it doesn't exist. */
    fun delete(id: Long): Boolean
}

interface ArticleRepository {
    fun exists(url: String): Boolean

    /** Returns false when an article with this URL was already saved. */
    fun add(feedId: Long, article: NewArticle): Boolean

    /** Returns false when the article doesn't exist. */
    fun setRead(id: Long, read: Boolean): Boolean

    /**
     * The newest first, from the enabled feeds of the topic. Skips the first `skip` articles.
     * When a feed repeats a title, only the newest one appears.
     */
    fun findByTopic(topicId: Long, skip: Long, limit: Int): List<Article>
}

/** The articles chosen for each day. */
interface EditionRepository {
    /** In the order of the page. Articles of paused feeds are left out. */
    fun findArticles(date: LocalDate): List<Article>

    /** Includes the places of paused feeds, so their articles can come back. */
    fun findUsedPositions(date: LocalDate): Set<Int>

    /**
     * Articles that can still enter this edition: not read, not older than `oldest`, and from an enabled feed.
     * When a feed repeats a title, only the newest one counts, and never next to another one in the same edition.
     */
    fun findCandidates(date: LocalDate, oldest: Instant): List<Article>

    /** Does nothing when the place is taken or the article is already in this edition. */
    fun add(date: LocalDate, position: Int, articleId: Long)
}

interface AccountRepository {
    fun find(): Account?

    /** Returns false when there is already an account. */
    fun create(email: String, passwordHash: String): Boolean

    fun changePassword(passwordHash: String)
}

interface LoginRepository {
    /** Logs out every device. */
    fun endAll()
}

interface PasswordHasher {
    fun hash(password: String): String

    fun matches(password: String, hash: String): Boolean
}

fun interface PageFetcher {
    /** Downloads a page or a feed. Throws [PageUnavailableException] when it can't. */
    fun fetch(url: String): ByteArray
}
