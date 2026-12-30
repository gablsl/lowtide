package com.lowtide.application

import com.lowtide.application.reader.DiscoveredFeed
import com.lowtide.application.reader.FeedReader
import com.lowtide.domain.Feed
import com.lowtide.domain.FeedAlreadyExistsException
import com.lowtide.domain.FeedNotFoundException
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewFeed
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.TopicRepository
import com.lowtide.domain.slugOf
import org.springframework.stereotype.Service

/** What the reader can do with their sources. */
@Service
class FeedService(
    private val feeds: FeedRepository,
    private val topics: TopicRepository,
    private val reader: FeedReader,
    private val ingestion: IngestionService,
) {
    fun list(): List<Feed> = feeds.findAll()

    /** Accepts the address of a feed or of a normal page, and brings in its first articles. */
    fun follow(address: String, topicId: Long): Feed {
        requireTopic(topicId) // before the download, because the download is slow
        return save(reader.discover(address), topicId)
    }

    /** Like [follow], but creates the topic too. When the topic already exists, it uses that one. */
    fun followInNewTopic(address: String, topicName: String): Feed {
        val slug = slugOf(topicName) // a wrong name fails here, before the slow download
        val found = reader.discover(address)
        // Only now, so an address that doesn't work leaves no empty topic behind.
        val created = topics.add(topicName.trim(), slug)
        val topic = created ?: topics.findBySlug(slug) ?: throw TopicNotFoundException(slug)
        try {
            return save(found, topic.id)
        } catch (e: FeedAlreadyExistsException) {
            if (created != null) topics.delete(created.id)
            throw e
        }
    }

    private fun save(found: DiscoveredFeed, topicId: Long): Feed {
        val feed = feeds.add(NewFeed(name = found.title, topicId = topicId, url = found.url))
            ?: throw FeedAlreadyExistsException()
        ingestion.save(feed, found.articles)
        return feed
    }

    /** Changes only what is not null. */
    fun update(id: Long, enabled: Boolean? = null, topicId: Long? = null): Feed {
        var feed = feeds.findById(id) ?: throw FeedNotFoundException(id)
        if (topicId != null) {
            requireTopic(topicId)
            feed = feeds.setTopic(id, topicId) ?: throw FeedNotFoundException(id)
        }
        if (enabled != null) feed = feeds.setEnabled(id, enabled) ?: throw FeedNotFoundException(id)
        return feed
    }

    private fun requireTopic(id: Long) {
        if (topics.findById(id) == null) throw TopicNotFoundException(id)
    }

    fun unfollow(id: Long) {
        if (!feeds.delete(id)) throw FeedNotFoundException(id)
    }
}
