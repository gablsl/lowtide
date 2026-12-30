package com.lowtide.application

import com.lowtide.domain.Article

fun pickArticles(candidates: List<Article>, places: Int): List<Article> {
    val topics = candidates.groupBy { it.topic }.values
    val sourcesTookTurns = topics.map { articles ->
        takeTurns(articles.groupBy { it.feedId }.values.map { feed -> feed.sortedByDescending { it.publishedAt } })
    }
    return takeTurns(sourcesTookTurns).take(places)
}

private fun takeTurns(groups: List<List<Article>>): List<Article> {
    val turns = groups.maxOfOrNull { it.size } ?: 0
    return (0 until turns).flatMap { turn ->
        groups.mapNotNull { it.getOrNull(turn) }.sortedByDescending { it.publishedAt }
    }
}
