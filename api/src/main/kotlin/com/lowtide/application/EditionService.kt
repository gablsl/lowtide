package com.lowtide.application

import com.lowtide.LowtideProperties
import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import org.springframework.stereotype.Service

@Service
class EditionService(
    private val articles: ArticleRepository,
    private val properties: LowtideProperties,
) {
    fun today(): List<Article> = articles.findEdition(properties.edition.size)
}
