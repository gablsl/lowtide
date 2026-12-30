package com.lowtide.infrastructure

import com.lowtide.domain.PasswordHasher
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.stereotype.Component
import java.text.Normalizer

/** Argon2id is slow and uses a lot of memory on purpose, so a stolen database is very hard to guess. */
@Component
class Argon2PasswordHasher : PasswordHasher {

    // The minimum that OWASP recommends: 19 MiB of memory, 2 rounds, 1 thread. The salt is random for each password.
    private val encoder = Argon2PasswordEncoder(16, 32, 1, 19_456, 2)

    override fun hash(password: String): String = encoder.encode(normalize(password))!!

    override fun matches(password: String, hash: String): Boolean = encoder.matches(normalize(password), hash)

    /** Some keyboards send "ç" as one character and others as two. This makes them equal. */
    private fun normalize(password: String) = Normalizer.normalize(password, Normalizer.Form.NFKC)
}
