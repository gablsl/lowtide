package com.lowtide.domain

import java.time.Instant

/** A source the reader follows. */
data class Feed(
    val id: Long,
    val name: String,
    val topic: String,
    val url: String,
    val enabled: Boolean,
    val lastCheckedAt: Instant?,
    val lastError: String?,
)

data class NewFeed(val name: String, val topic: String, val url: String)
