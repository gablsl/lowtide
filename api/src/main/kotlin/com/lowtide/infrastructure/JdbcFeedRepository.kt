package com.lowtide.infrastructure

import com.lowtide.domain.Feed
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewFeed
import com.lowtide.domain.Topic
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime
import kotlin.jvm.optionals.getOrNull

@Repository
class JdbcFeedRepository(private val jdbc: JdbcClient) : FeedRepository {

    override fun findAll(): List<Feed> =
        jdbc.sql(
            """
            select feeds.*, topics.name as topic_name, topics.slug as topic_slug
            from feeds
            join topics on topics.id = feeds.topic_id
            order by topics.name, feeds.name
            """,
        )
            .query { row: ResultSet, _: Int -> row.toFeed() }
            .list()

    override fun findById(id: Long): Feed? =
        jdbc.sql(
            """
            select feeds.*, topics.name as topic_name, topics.slug as topic_slug
            from feeds
            join topics on topics.id = feeds.topic_id
            where feeds.id = :id
            """,
        )
            .param("id", id)
            .query { row: ResultSet, _: Int -> row.toFeed() }
            .optional()
            .getOrNull()

    override fun add(feed: NewFeed): Feed? =
        jdbc.sql(
            """
            insert into feeds (name, topic_id, url) values (:name, :topicId, :url)
            on conflict (url) do nothing
            returning id
            """,
        )
            .param("name", feed.name)
            .param("topicId", feed.topicId)
            .param("url", feed.url)
            .query { row: ResultSet, _: Int -> row.getLong("id") }
            .optional()
            .getOrNull()
            ?.let(::findById) // reads it again to get its topic

    override fun setEnabled(id: Long, enabled: Boolean): Feed? {
        jdbc.sql("update feeds set enabled = :enabled where id = :id")
            .param("enabled", enabled)
            .param("id", id)
            .update()
        return findById(id)
    }

    override fun setTopic(id: Long, topicId: Long): Feed? {
        jdbc.sql("update feeds set topic_id = :topicId where id = :id")
            .param("topicId", topicId)
            .param("id", id)
            .update()
        return findById(id)
    }

    override fun recordCheck(id: Long, error: String?) {
        jdbc.sql("update feeds set last_checked_at = now(), last_error = :error where id = :id")
            .param("error", error)
            .param("id", id)
            .update()
    }

    /** The articles go too, because of "on delete cascade" in the table. */
    override fun delete(id: Long): Boolean =
        jdbc.sql("delete from feeds where id = :id").param("id", id).update() == 1

    private fun ResultSet.toFeed() = Feed(
        id = getLong("id"),
        name = getString("name"),
        topic = Topic(getLong("topic_id"), getString("topic_name"), getString("topic_slug")),
        url = getString("url"),
        enabled = getBoolean("enabled"),
        lastCheckedAt = getObject("last_checked_at", OffsetDateTime::class.java)?.toInstant(),
        lastError = getString("last_error"),
    )
}
