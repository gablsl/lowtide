package com.lowtide.infrastructure

import com.lowtide.domain.Article
import com.lowtide.domain.EditionRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Repository
class JdbcEditionRepository(private val jdbc: JdbcClient) : EditionRepository {

    override fun findArticles(date: LocalDate): List<Article> =
        jdbc.sql(
            """
            select articles.*, feeds.name as source, topics.name as topic
            from edition_articles
            join articles on articles.id = edition_articles.article_id
            join feeds on feeds.id = articles.feed_id
            join topics on topics.id = feeds.topic_id
            where edition_articles.edition_date = :date
              and feeds.enabled
            order by edition_articles.position
            """,
        )
            .param("date", date)
            .query { row: ResultSet, _: Int -> row.toArticle() }
            .list()

    override fun findUsedPositions(date: LocalDate): Set<Int> =
        jdbc.sql("select position from edition_articles where edition_date = :date")
            .param("date", date)
            .query { row: ResultSet, _: Int -> row.getInt("position") }
            .set()

    override fun findCandidates(date: LocalDate, oldest: Instant): List<Article> =
        jdbc.sql(
            """
            select articles.*, feeds.name as source, topics.name as topic
            from articles
            join feeds on feeds.id = articles.feed_id
            join topics on topics.id = feeds.topic_id
            where feeds.enabled
              and articles.read_at is null
              and articles.published_at >= :oldest
              and not exists (
                  select 1 from edition_articles
                  where edition_articles.article_id = articles.id
                    and edition_articles.edition_date = :date
              )
            """,
        )
            .param("oldest", oldest.atOffset(ZoneOffset.UTC))
            .param("date", date)
            .query { row: ResultSet, _: Int -> row.toArticle() }
            .list()

    override fun add(date: LocalDate, position: Int, articleId: Long) {
        jdbc.sql(
            """
            insert into edition_articles (edition_date, position, article_id)
            values (:date, :position, :articleId)
            on conflict do nothing
            """,
        )
            .param("date", date)
            .param("position", position)
            .param("articleId", articleId)
            .update()
    }

    private fun ResultSet.toArticle() = Article(
        id = getLong("id"),
        feedId = getLong("feed_id"),
        source = getString("source"),
        topic = getString("topic"),
        title = getString("title"),
        url = getString("url"),
        excerpt = getString("excerpt"),
        imageUrl = getString("image_url"),
        publishedAt = getObject("published_at", OffsetDateTime::class.java).toInstant(),
        read = getObject("read_at") != null,
    )
}
