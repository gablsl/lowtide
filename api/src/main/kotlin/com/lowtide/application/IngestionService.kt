package com.lowtide.application

import com.lowtide.LowtideProperties
import com.lowtide.application.reader.FeedReader
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.Feed
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.LowtideException
import com.lowtide.domain.NewArticle
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/** `error` is null when the feed worked. */
data class RefreshResult(val source: String, val newArticles: Int, val error: String?)

/** Brings articles from the feeds into the database. */
@Service
class IngestionService(
    private val feeds: FeedRepository,
    private val articles: ArticleRepository,
    private val reader: FeedReader,
    private val properties: LowtideProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** Checks all the enabled feeds at the same time, so a slow site doesn't delay the others. */
    fun refreshAll(): List<RefreshResult> {
        val enabled = feeds.findAll().filter { it.enabled }
        return Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            executor.invokeAll(enabled.map { feed -> Callable { refresh(feed) } }).map { it.get() }
        }
    }

    /** An error stays inside its own feed: it is recorded, and never stops the others. */
    private fun refresh(feed: Feed): RefreshResult =
        try {
            RefreshResult(feed.name, save(feed, reader.read(feed.url).articles), error = null)
        } catch (e: Exception) {
            log.warn("Could not refresh {}", feed.name, e)
            val message = if (e is LowtideException) e.message else "Something went wrong while reading this source"
            feeds.recordCheck(feed.id, message)
            RefreshResult(feed.name, 0, message)
        }

    /** Saves the newest articles that we don't have yet, and returns how many they were. */
    fun save(feed: Feed, found: List<NewArticle>): Int {
        val added = found.sortedByDescending { it.publishedAt }
            .take(properties.ingestion.articlesPerFeed)
            .filterNot { articles.exists(it.url) }
            .map { it.copy(imageUrl = reader.findCover(it.url) ?: it.imageUrl) }
            .count { articles.add(feed.id, it) }
        feeds.recordCheck(feed.id, error = null)
        return added
    }
}
