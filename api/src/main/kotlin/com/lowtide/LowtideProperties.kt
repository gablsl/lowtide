package com.lowtide

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.util.unit.DataSize
import java.time.Duration

/** The values under `lowtide` in application.yml. */
@ConfigurationProperties("lowtide")
data class LowtideProperties(
    val edition: Edition,
    val ingestion: Ingestion,
    val fetcher: Fetcher,
) {
    data class Edition(val size: Int)

    data class Ingestion(val interval: Duration, val articlesPerFeed: Int)

    data class Fetcher(val connectTimeout: Duration, val requestTimeout: Duration, val maxSize: DataSize)
}
