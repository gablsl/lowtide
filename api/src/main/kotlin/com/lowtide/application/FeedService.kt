package com.lowtide.application

import com.lowtide.application.reader.FeedReader
import com.lowtide.domain.Feed
import com.lowtide.domain.FeedAlreadyExistsException
import com.lowtide.domain.FeedNotFoundException
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewFeed
import org.springframework.stereotype.Service

/** What the reader can do with their sources. */
@Service
class FeedService(
    private val feeds: FeedRepository,
    private val reader: FeedReader,
    private val ingestion: IngestionService,
) {
    fun list(): List<Feed> = feeds.findAll()

    /** Accepts the address of a feed or of a normal page, and brings in its first articles. */
    fun follow(address: String, topic: String): Feed {
        val found = reader.discover(address)
        val feed = feeds.add(NewFeed(name = found.title, topic = topic.trim(), url = found.url))
            ?: throw FeedAlreadyExistsException()
        ingestion.save(feed, found.articles)
        return feed
    }

    fun setEnabled(id: Long, enabled: Boolean): Feed =
        feeds.setEnabled(id, enabled) ?: throw FeedNotFoundException(id)

    fun unfollow(id: Long) {
        if (!feeds.delete(id)) throw FeedNotFoundException(id)
    }
}
