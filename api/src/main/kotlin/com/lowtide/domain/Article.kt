package com.lowtide.domain

import java.time.Instant

data class Article(
    val id: Long,
    val feedId: Long,
    val source: String,
    val topic: String,
    val title: String,
    val url: String,
    val excerpt: String,
    val imageUrl: String?,
    val publishedAt: Instant,
    val read: Boolean,
)

/** An article found in a feed, before it is saved. */
data class NewArticle(
    val title: String,
    val url: String,
    val excerpt: String,
    val imageUrl: String?,
    val publishedAt: Instant,
)
