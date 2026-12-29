package com.lowtide.application

import com.lowtide.domain.Topic
import com.lowtide.domain.TopicAlreadyExistsException
import com.lowtide.domain.TopicInUseException
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.TopicRepository
import com.lowtide.domain.slugOf
import org.springframework.stereotype.Service

@Service
class TopicService(private val topics: TopicRepository) {

    fun list(): List<Topic> = topics.findAll()

    fun create(name: String): Topic =
        topics.add(name.trim(), slugOf(name)) ?: throw TopicAlreadyExistsException()

    /** The address changes with the name, so the two always match. */
    fun rename(id: Long, name: String): Topic {
        val slug = slugOf(name)
        if (topics.findById(id) == null) throw TopicNotFoundException(id)
        val sameSlug = topics.findBySlug(slug)
        // The same topic can keep its slug, for example from "games" to "Games".
        if (sameSlug != null && sameSlug.id != id) throw TopicAlreadyExistsException()
        return topics.rename(id, name.trim(), slug) ?: throw TopicNotFoundException(id)
    }

    fun delete(id: Long) {
        if (topics.hasFeeds(id)) throw TopicInUseException()
        if (!topics.delete(id)) throw TopicNotFoundException(id)
    }
}
