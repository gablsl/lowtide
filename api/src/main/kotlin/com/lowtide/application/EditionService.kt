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
    /**
     * The edition is chosen when someone opens it, and not at a fixed hour. This way there is
     * always one after midnight, and the first visit of the day gets the newest articles.
     */
    fun today(): List<Article> {
        val today = LocalDate.ofInstant(clock.instant(), properties.edition.timeZone)
        fillFreePlaces(today)
        return editions.findArticles(today)
    }

    /** The articles already in the edition never move. A full edition doesn't change any more. */
    private fun fillFreePlaces(date: LocalDate) {
        val free = (1..properties.edition.size) - editions.findUsedPositions(date)
        if (free.isEmpty()) return

        val oldest = clock.instant() - properties.edition.maxAge
        val chosen = pickArticles(editions.findCandidates(date, oldest), free.size)
        free.zip(chosen).forEach { (position, article) -> editions.add(date, position, article.id) }
    }
}
