package com.lowtide.infrastructure

import com.lowtide.domain.Topic
import com.lowtide.domain.TopicRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import kotlin.jvm.optionals.getOrNull

@Repository
class JdbcTopicRepository(private val jdbc: JdbcClient) : TopicRepository {

    override fun findAll(): List<Topic> =
        jdbc.sql("select * from topics order by name")
            .query { row: ResultSet, _: Int -> row.toTopic() }
            .list()

    override fun findById(id: Long): Topic? =
        jdbc.sql("select * from topics where id = :id")
            .param("id", id)
            .query { row: ResultSet, _: Int -> row.toTopic() }
            .optional()
            .getOrNull()

    override fun findBySlug(slug: String): Topic? =
        jdbc.sql("select * from topics where slug = :slug")
            .param("slug", slug)
            .query { row: ResultSet, _: Int -> row.toTopic() }
            .optional()
            .getOrNull()

    override fun add(name: String, slug: String): Topic? =
        jdbc.sql("insert into topics (name, slug) values (:name, :slug) on conflict (slug) do nothing returning *")
            .param("name", name)
            .param("slug", slug)
            .query { row: ResultSet, _: Int -> row.toTopic() }
            .optional()
            .getOrNull()

    override fun rename(id: Long, name: String, slug: String): Topic? =
        jdbc.sql("update topics set name = :name, slug = :slug where id = :id returning *")
            .param("name", name)
            .param("slug", slug)
            .param("id", id)
            .query { row: ResultSet, _: Int -> row.toTopic() }
            .optional()
            .getOrNull()

    override fun hasFeeds(id: Long): Boolean =
        jdbc.sql("select exists (select 1 from feeds where topic_id = :id)")
            .param("id", id)
            .query { row: ResultSet, _: Int -> row.getBoolean(1) }
            .single()

    override fun delete(id: Long): Boolean =
        jdbc.sql("delete from topics where id = :id").param("id", id).update() == 1

    private fun ResultSet.toTopic() = Topic(getLong("id"), getString("name"), getString("slug"))
}
