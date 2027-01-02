package com.lowtide.application

import com.lowtide.domain.Article
import com.lowtide.domain.ArticleNotFoundException
import com.lowtide.domain.ArticleRepository
import org.springframework.stereotype.Service

data class FavoritesPage(val articles: List<Article>, val hasOlder: Boolean)

@Service
class ArticleService(private val articles: ArticleRepository) {

    fun setRead(id: Long, read: Boolean) {
        if (!articles.setRead(id, read)) throw ArticleNotFoundException(id)
    }

    fun setFavorite(id: Long, favorite: Boolean) {
        if (!articles.setFavorite(id, favorite)) throw ArticleNotFoundException(id)
    }

    fun favorites(page: Int): FavoritesPage {
        val skip = (page.coerceAtLeast(1) - 1L) * PAGE_SIZE
        val found = articles.findFavorites(skip, PAGE_SIZE + 1)
        return FavoritesPage(found.take(PAGE_SIZE), hasOlder = found.size > PAGE_SIZE)
    }

    companion object {
        const val PAGE_SIZE = 30
    }
}
