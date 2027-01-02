package com.lowtide.infrastructure

import com.lowtide.domain.Feed
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewFeed
import com.lowtide.domain.Topic
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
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
            ?.let(::findById)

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

    @Transactional
    override fun delete(id: Long): Boolean {
        detachFavorites(id)
        return jdbc.sql("delete from feeds where id = :id").param("id", id).update() == 1
    }

    private fun detachFavorites(feedId: Long) {
        jdbc.sql(
            """
            delete from edition_articles
            using articles
            where articles.id = edition_articles.article_id
              and articles.feed_id = :feedId
              and articles.favorited_at is not null
            """,
        )
            .param("feedId", feedId)
            .update()
        jdbc.sql(
            """
            update articles
            set feed_id = null, kept_source = feeds.name, kept_topic = topics.name
            from feeds
            join topics on topics.id = feeds.topic_id
            where feeds.id = :feedId
              and articles.feed_id = feeds.id
              and articles.favorited_at is not null
            """,
        )
            .param("feedId", feedId)
            .update()
    }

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
