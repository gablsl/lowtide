package com.lowtide.infrastructure

import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.NewArticle
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.ZoneOffset

@Repository
class JdbcArticleRepository(private val jdbc: JdbcClient) : ArticleRepository {

    override fun exists(url: String): Boolean =
        jdbc.sql("select exists (select 1 from articles where url = :url and feed_id is not null)")
            .param("url", url)
            .query { row: ResultSet, _: Int -> row.getBoolean(1) }
            .single()

    override fun add(feedId: Long, article: NewArticle): Boolean =
        jdbc.sql(
            """
            insert into articles (feed_id, title, url, excerpt, image_url, published_at)
            values (:feedId, :title, :url, :excerpt, :imageUrl, :publishedAt)
            on conflict (url) do update
            set feed_id = excluded.feed_id, kept_source = null, kept_topic = null
            where articles.feed_id is null
            """,
        )
            .param("feedId", feedId)
            .param("title", article.title)
            .param("url", article.url)
            .param("excerpt", article.excerpt)
            .param("imageUrl", article.imageUrl)
            .param("publishedAt", article.publishedAt.atOffset(ZoneOffset.UTC))
            .update() == 1

    override fun setRead(id: Long, read: Boolean): Boolean =
        jdbc.sql("update articles set read_at = case when :read then coalesce(read_at, now()) end where id = :id")
            .param("read", read)
            .param("id", id)
            .update() == 1

    override fun setFavorite(id: Long, favorite: Boolean): Boolean {
        if (!favorite && deleteDetached(id)) return true
        return jdbc.sql(
            """
            update articles
            set favorited_at = case when :favorite then coalesce(favorited_at, now()) end
            where id = :id
            """,
        )
            .param("favorite", favorite)
            .param("id", id)
            .update() == 1
    }

    private fun deleteDetached(id: Long): Boolean =
        jdbc.sql("delete from articles where id = :id and feed_id is null").param("id", id).update() == 1

    override fun findFavorites(skip: Long, limit: Int): List<Article> =
        jdbc.sql(
            """
            select articles.*,
                   coalesce(feeds.name, articles.kept_source) as source,
                   coalesce(topics.name, articles.kept_topic) as topic
            from articles
            left join feeds on feeds.id = articles.feed_id
            left join topics on topics.id = feeds.topic_id
            where articles.favorited_at is not null
            order by articles.favorited_at desc, articles.id desc
            limit :limit offset :skip
            """,
        )
            .param("limit", limit)
            .param("skip", skip)
            .query { row: ResultSet, _: Int -> row.toArticle() }
            .list()

    override fun findByTopic(topicId: Long, skip: Long, limit: Int): List<Article> =
        jdbc.sql(
            """
            select articles.*, feeds.name as source, topics.name as topic
            from articles
            join feeds on feeds.id = articles.feed_id
            join topics on topics.id = feeds.topic_id
            where topics.id = :topicId
              and feeds.enabled
              and not exists (
                  select 1 from articles newer
                  where newer.feed_id = articles.feed_id
                    and lower(newer.title) = lower(articles.title)
                    and (newer.published_at, newer.id) > (articles.published_at, articles.id)
              )
            order by articles.published_at desc, articles.id desc
            limit :limit offset :skip
            """,
        )
            .param("topicId", topicId)
            .param("limit", limit)
            .param("skip", skip)
            .query { row: ResultSet, _: Int -> row.toArticle() }
            .list()
}
