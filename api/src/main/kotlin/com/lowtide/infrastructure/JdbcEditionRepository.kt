package com.lowtide.infrastructure

import com.lowtide.domain.Article
import com.lowtide.domain.EditionRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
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
                  select 1 from articles newer
                  where newer.feed_id = articles.feed_id
                    and lower(newer.title) = lower(articles.title)
                    and (newer.published_at, newer.id) > (articles.published_at, articles.id)
              )
              and not exists (
                  select 1
                  from edition_articles
                  join articles chosen on chosen.id = edition_articles.article_id
                  where edition_articles.edition_date = :date
                    and chosen.feed_id = articles.feed_id
                    and lower(chosen.title) = lower(articles.title)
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
}
