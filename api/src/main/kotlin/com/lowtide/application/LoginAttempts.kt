package com.lowtide.application

import com.lowtide.domain.TooManyAttemptsException
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Duration
import java.time.Instant

/**
 * Makes guessing slow: after 5 wrong attempts in a row, each new one needs a longer wait.
 * It is kept in memory, because there is one API, and nobody outside can restart it.
 */
@Component
class LoginAttempts(private val clock: Clock) {
    private var inARow = 0
    private var blockedUntil = Instant.MIN

    /**
     * Counts the attempt before the password is checked. If it counted only the wrong ones, after the check,
     * many attempts sent at the same moment would all pass.
     */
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
