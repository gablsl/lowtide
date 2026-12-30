package com.lowtide.infrastructure

import com.lowtide.domain.PasswordHasher
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.stereotype.Component
import java.text.Normalizer

@Component
class Argon2PasswordHasher : PasswordHasher {

    private val encoder = Argon2PasswordEncoder(16, 32, 1, 19_456, 2)

    override fun hash(password: String): String = encoder.encode(normalize(password))!!

    override fun matches(password: String, hash: String): Boolean = encoder.matches(normalize(password), hash)

    private fun normalize(password: String) = Normalizer.normalize(password, Normalizer.Form.NFKC)
}
