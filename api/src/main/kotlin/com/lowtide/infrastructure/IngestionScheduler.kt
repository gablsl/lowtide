package com.lowtide.infrastructure

import com.lowtide.application.IngestionService
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Profile
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@Profile("!$COMMAND_PROFILE") // the commands of the terminal shouldn't download news
class IngestionScheduler(private val ingestion: IngestionService) {

    private val log = LoggerFactory.getLogger(javaClass)

    /** Runs when the API starts, and then again after each interval. */
    @Scheduled(fixedDelayString = "\${lowtide.ingestion.interval}")
    fun refresh() {
        val results = ingestion.refreshAll()
        log.info("Checked {} feeds, {} new articles", results.size, results.sumOf { it.newArticles })
    }
}
