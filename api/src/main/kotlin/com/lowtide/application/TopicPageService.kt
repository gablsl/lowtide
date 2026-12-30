package com.lowtide.application

import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.Topic
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.TopicRepository
import org.springframework.stereotype.Service

data class TopicPage(val topic: Topic, val articles: List<Article>, val hasOlder: Boolean)

@Service
class TopicPageService(private val topics: TopicRepository, private val articles: ArticleRepository) {

    fun find(slug: String, page: Int): TopicPage {
        val topic = topics.findBySlug(slug) ?: throw TopicNotFoundException(slug)
        val skip = (page.coerceAtLeast(1) - 1L) * PAGE_SIZE
        val found = articles.findByTopic(topic.id, skip, PAGE_SIZE + 1)
        return TopicPage(topic, found.take(PAGE_SIZE), hasOlder = found.size > PAGE_SIZE)
    }

    companion object {
        const val PAGE_SIZE = 30
    }
}
