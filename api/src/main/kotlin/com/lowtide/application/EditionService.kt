package com.lowtide.application

import com.lowtide.LowtideProperties
import com.lowtide.domain.Article
import com.lowtide.domain.EditionRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate

@Service
class EditionService(
    private val editions: EditionRepository,
    private val properties: LowtideProperties,
    private val clock: Clock,
) {
    fun today(): List<Article> {
        val today = LocalDate.ofInstant(clock.instant(), properties.edition.timeZone)
        fillFreePlaces(today)
        return editions.findArticles(today)
    }

    private fun fillFreePlaces(date: LocalDate) {
        val free = (1..properties.edition.size) - editions.findUsedPositions(date)
        if (free.isEmpty()) return

        val oldest = clock.instant() - properties.edition.maxAge
        val chosen = pickArticles(editions.findCandidates(date, oldest), free.size)
        free.zip(chosen).forEach { (position, article) -> editions.add(date, position, article.id) }
    }
}
