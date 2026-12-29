package com.lowtide.infrastructure

import com.lowtide.domain.Feed
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewFeed
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime
import kotlin.jvm.optionals.getOrNull

@Repository
class JdbcFeedRepository(private val jdbc: JdbcClient) : FeedRepository {

    override fun findAll(): List<Feed> =
        jdbc.sql("select * from feeds order by topic, name")
            .query { row: ResultSet, _: Int -> row.toFeed() }
            .list()

    override fun add(feed: NewFeed): Feed? =
        jdbc.sql(
            """
            insert into feeds (name, topic, url) values (:name, :topic, :url)
            on conflict (url) do nothing
            returning *
            """,
        )
            .param("name", feed.name)
            .param("topic", feed.topic)
            .param("url", feed.url)
            .query { row: ResultSet, _: Int -> row.toFeed() }
            .optional()
            .getOrNull()

    override fun setEnabled(id: Long, enabled: Boolean): Feed? =
        jdbc.sql("update feeds set enabled = :enabled where id = :id returning *")
            .param("enabled", enabled)
            .param("id", id)
            .query { row: ResultSet, _: Int -> row.toFeed() }
            .optional()
            .getOrNull()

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
        topic = getString("topic"),
        url = getString("url"),
        enabled = getBoolean("enabled"),
        lastCheckedAt = getObject("last_checked_at", OffsetDateTime::class.java)?.toInstant(),
        lastError = getString("last_error"),
    )
}
