package com.lowtide.infrastructure

import com.lowtide.domain.Article
import java.sql.ResultSet
import java.time.OffsetDateTime

internal fun ResultSet.toArticle() = Article(
    id = getLong("id"),
    feedId = getObject("feed_id") as Long?,
    source = getString("source"),
    topic = getString("topic"),
    title = getString("title"),
    url = getString("url"),
    excerpt = getString("excerpt"),
    imageUrl = getString("image_url"),
    publishedAt = getObject("published_at", OffsetDateTime::class.java).toInstant(),
    read = getObject("read_at") != null,
    favorite = getObject("favorited_at") != null,
)
