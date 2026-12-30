package com.lowtide

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.util.unit.DataSize
import java.time.Duration
import java.time.ZoneId

/** The values under `lowtide` in application.yml. */
@ConfigurationProperties("lowtide")
data class LowtideProperties(
    val edition: Edition,
    val ingestion: Ingestion,
    val fetcher: Fetcher,
    val account: Account,
) {
    /** With a setup code, only who knows it can create the account. */
    data class Account(val setupCode: String)

    data class Edition(val size: Int, val maxAge: Duration, val timeZone: ZoneId)

    data class Ingestion(val interval: Duration, val articlesPerFeed: Int)

    data class Fetcher(val connectTimeout: Duration, val requestTimeout: Duration, val maxSize: DataSize)
}
