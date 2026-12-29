package com.lowtide.infrastructure

import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.NewArticle
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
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
}
