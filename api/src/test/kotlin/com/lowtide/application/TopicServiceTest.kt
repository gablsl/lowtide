package com.lowtide.application

import com.lowtide.FakeTopicRepository
import com.lowtide.domain.TopicAlreadyExistsException
import com.lowtide.domain.TopicInUseException
import com.lowtide.domain.TopicNotFoundException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TopicServiceTest {

    private val topics = FakeTopicRepository()
    private val service = TopicService(topics)

    @Test
    fun `creates a topic once, even when it is written differently`() {
        assertEquals("Games", service.create(" Games ").name)

        assertFailsWith<TopicAlreadyExistsException> { service.create("games") }
        assertEquals(1, service.list().size)
    }

    @Test
    fun `renames a topic and its address`() {
        val id = service.create("games").id

        assertEquals("Games", service.rename(id, "Games").name)
        assertEquals("video-games", service.rename(id, "Video games").slug)
    }

    @Test
    fun `doesn't rename a topic to the name of another one`() {
        service.create("Games")
        val travel = service.create("Travel")

        assertFailsWith<TopicAlreadyExistsException> { service.rename(travel.id, "games") }
        assertEquals("Travel", topics.findById(travel.id)?.name)
    }

    @Test
    fun `deletes only a topic without sources`() {
        val empty = service.create("Empty")
        val used = service.create("Used")
        topics.use(used.id)

        service.delete(empty.id)
        assertFailsWith<TopicInUseException> { service.delete(used.id) }
        assertEquals(listOf(used), service.list())
    }

    @Test
    fun `fails when the topic doesn't exist`() {
        assertFailsWith<TopicNotFoundException> { service.rename(99, "Games") }
        assertFailsWith<TopicNotFoundException> { service.delete(99) }
    }
}
