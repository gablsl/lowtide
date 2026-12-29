package com.lowtide.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TopicTest {

    @Test
    fun `makes an address from the name`() {
        assertEquals("kotlin-spring", slugOf("Kotlin & Spring"))
        assertEquals("ciencia-e-educacao", slugOf(" Ciência e Educação "))
        assertEquals("web-3", slugOf("--Web 3!"))
    }

    @Test
    fun `refuses a name without letters or numbers`() {
        assertFailsWith<InvalidTopicNameException> { slugOf(" & ") }
    }
}
