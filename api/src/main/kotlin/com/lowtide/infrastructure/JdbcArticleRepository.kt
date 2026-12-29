package com.lowtide.infrastructure

import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.NewArticle
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Repository
class JdbcArticleRepository(private val jdbc: JdbcClient) : ArticleRepository {

    override fun exists(url: String): Boolean =
        jdbc.sql("select exists (select 1 from articles where url = :url)")
            .param("url", url)
            .query { row: ResultSet, _: Int -> row.getBoolean(1) }
            .single()

    override fun add(feedId: Long, article: NewArticle): Boolean =
        jdbc.sql(
            """
            insert into articles (feed_id, title, url, excerpt, image_url, published_at)
            values (:feedId, :title, :url, :excerpt, :imageUrl, :publishedAt)
            on conflict (url) do nothing
            """,
        )
            .param("feedId", feedId)
            .param("title", article.title)
            .param("url", article.url)
            .param("excerpt", article.excerpt)
            .param("imageUrl", article.imageUrl)
            .param("publishedAt", article.publishedAt.atOffset(ZoneOffset.UTC))
            .update() == 1

    /** Ordering only by date would let a site that posts every day hide one that posts once a month. */
    override fun findEdition(size: Int): List<Article> =
        jdbc.sql(
            """
            select *
            from (
                select articles.*, feeds.name as source, feeds.topic,
                       row_number() over (partition by feed_id order by published_at desc, articles.id desc) as position
                from articles
                join feeds on feeds.id = articles.feed_id
                where feeds.enabled
            ) ranked
            order by position, published_at desc
            limit :size
            """,
        )
            .param("size", size)
            .query { row: ResultSet, _: Int -> row.toArticle() }
            .list()

    private fun ResultSet.toArticle() = Article(
        id = getLong("id"),
        source = getString("source"),
        topic = getString("topic"),
        title = getString("title"),
        url = getString("url"),
        excerpt = getString("excerpt"),
        imageUrl = getString("image_url"),
        publishedAt = getObject("published_at", OffsetDateTime::class.java).toInstant(),
    )
}
