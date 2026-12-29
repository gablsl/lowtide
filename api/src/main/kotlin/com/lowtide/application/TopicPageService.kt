package com.lowtide.application

import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.Topic
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.TopicRepository
import org.springframework.stereotype.Service

data class TopicPage(val topic: Topic, val articles: List<Article>, val hasOlder: Boolean)

/** All the saved articles of a topic, one page at a time. */
@Service
class TopicPageService(private val topics: TopicRepository, private val articles: ArticleRepository) {

    /** The first page is 1. A smaller number also gives the first page, because it can come from a typed address. */
    fun find(slug: String, page: Int): TopicPage {
        val topic = topics.findBySlug(slug) ?: throw TopicNotFoundException(slug)
        val skip = (page.coerceAtLeast(1) - 1L) * PAGE_SIZE
        // One more than we show tells us if there is another page, without counting everything.
        val found = articles.findByTopic(topic.id, skip, PAGE_SIZE + 1)
        return TopicPage(topic, found.take(PAGE_SIZE), hasOlder = found.size > PAGE_SIZE)
    }

    companion object {
        const val PAGE_SIZE = 30
    }
}
