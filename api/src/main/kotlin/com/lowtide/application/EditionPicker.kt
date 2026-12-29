package com.lowtide.application

import com.lowtide.domain.Article

/**
 * Chooses articles in turns, so a topic with many sources doesn't hide the others,
 * and a source that posts every day doesn't hide one that posts once a month.
 */
fun pickArticles(candidates: List<Article>, places: Int): List<Article> {
    // The topic is typed by hand, so "Games" and "games" are the same one.
    val topics = candidates.groupBy { it.topic.lowercase() }.values
    val sourcesTookTurns = topics.map { articles ->
        takeTurns(articles.groupBy { it.feedId }.values.map { feed -> feed.sortedByDescending { it.publishedAt } })
    }
    return takeTurns(sourcesTookTurns).take(places)
}

/** The first article of each group, then the second of each, and so on. In each turn, the newest goes first. */
private fun takeTurns(groups: List<List<Article>>): List<Article> {
    val turns = groups.maxOfOrNull { it.size } ?: 0
    return (0 until turns).flatMap { turn ->
        groups.mapNotNull { it.getOrNull(turn) }.sortedByDescending { it.publishedAt }
    }
}
