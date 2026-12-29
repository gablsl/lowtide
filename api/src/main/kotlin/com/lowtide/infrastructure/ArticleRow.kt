package com.lowtide.infrastructure

import com.lowtide.domain.Article
import java.sql.ResultSet
import java.time.OffsetDateTime

/** The query must also select the name of the feed as "source" and the name of the topic as "topic". */
internal fun ResultSet.toArticle() = Article(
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
