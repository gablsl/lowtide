package com.lowtide.application

import com.lowtide.domain.TooManyAttemptsException
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Component
class LoginAttempts(private val clock: Clock) {
    private var inARow = 0
    private var blockedUntil = Instant.MIN

    @Synchronized
    fun start() {
        val now = clock.instant()
        if (now < blockedUntil) throw TooManyAttemptsException()
        inARow++
        if (inARow >= FREE_ATTEMPTS) {
            val doublings = (inARow - FREE_ATTEMPTS).coerceAtMost(4)
            blockedUntil = now + minOf(Duration.ofMinutes(1L shl doublings), LONGEST_WAIT)
        }
    }

    @Synchronized
    fun succeeded() {
        inARow = 0
        blockedUntil = Instant.MIN
    }

    private companion object {
        const val FREE_ATTEMPTS = 5
        val LONGEST_WAIT: Duration = Duration.ofMinutes(15)
    }
}
