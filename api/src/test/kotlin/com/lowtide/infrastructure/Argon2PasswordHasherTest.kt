package com.lowtide.infrastructure

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class Argon2PasswordHasherTest {

    private val hasher = Argon2PasswordHasher()

    @Test
    fun `uses Argon2id, and a different salt each time`() {
        val hash = hasher.hash("calm water at dusk")

        assertTrue(hash.startsWith("\$argon2id\$v=19\$m=19456,t=2,p=1\$"), hash)
        assertNotEquals(hash, hasher.hash("calm water at dusk"))
        assertTrue(hasher.matches("calm water at dusk", hash))
        assertFalse(hasher.matches("calm water at dawn", hash))
    }

    @Test
    fun `accents written in two ways are the same password`() {
        assertTrue(hasher.matches("praia c\u0327alma", hasher.hash("praia \u00e7alma")))
    }
}
