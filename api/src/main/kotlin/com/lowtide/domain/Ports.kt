package com.lowtide.domain

/*
 * What the application needs from the outside world. The real versions are in `infrastructure`.
 * The tests use simple versions in memory, so they need no database and no internet.
 */

interface FeedRepository {
    fun findAll(): List<Feed>

    /** Returns null when a feed with this URL already exists. */
    fun add(feed: NewFeed): Feed?

    /** Returns the updated feed, or null when it doesn't exist. */
    fun setEnabled(id: Long, enabled: Boolean): Feed?

    /** `error` is null when the check worked. */
    fun recordCheck(id: Long, error: String?)

    /** Also deletes the articles of the feed. Returns false when it doesn't exist. */
    fun delete(id: Long): Boolean
}

interface ArticleRepository {
    fun exists(url: String): Boolean

    /** Returns false when an article with this URL was already saved. */
    fun add(feedId: Long, article: NewArticle): Boolean

    /** The newest article of each enabled feed, then the second newest of each, and so on. */
    fun findEdition(size: Int): List<Article>
}

fun interface PageFetcher {
    /** Downloads a page or a feed. Throws [PageUnavailableException] when it can't. */
    fun fetch(url: String): ByteArray
}
