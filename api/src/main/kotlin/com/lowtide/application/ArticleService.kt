package com.lowtide.application

import com.lowtide.domain.ArticleNotFoundException
import com.lowtide.domain.ArticleRepository
import org.springframework.stereotype.Service

@Service
class ArticleService(private val articles: ArticleRepository) {

    fun setRead(id: Long, read: Boolean) {
        if (!articles.setRead(id, read)) throw ArticleNotFoundException(id)
    }
}
