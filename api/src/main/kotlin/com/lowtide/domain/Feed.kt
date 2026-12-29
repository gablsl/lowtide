package com.lowtide.domain

import java.time.Instant

/** A source the reader follows. It always belongs to a topic. */
data class Feed(
    val id: Long,
    val name: String,
    val topic: Topic,
    val url: String,
    val enabled: Boolean,
    val lastCheckedAt: Instant?,
    val lastError: String?,
)

data class NewFeed(val name: String, val topicId: Long, val url: String)
