package com.lowtide.application

import com.lowtide.domain.TooManyAttemptsException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LoginAttemptsTest {

    private var now = Instant.parse("2026-12-30T12:00:00Z")
    private val attempts = LoginAttempts(object : Clock() {
        override fun instant() = now
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
    })

    private fun wait(duration: Duration) {
        now += duration
    }

    @Test
    fun `blocks after 5 attempts, and opens again after a minute`() {
        repeat(5) { attempts.start() }

        assertFailsWith<TooManyAttemptsException> { attempts.start() }
        wait(Duration.ofSeconds(59))
        assertFailsWith<TooManyAttemptsException> { attempts.start() }
        wait(Duration.ofSeconds(1))
        attempts.start()
    }

    @Test
    fun `each wrong attempt makes the next wait longer, up to 15 minutes`() {
        repeat(5) { attempts.start() }
        for (minutes in listOf(1L, 2L, 4L, 8L, 15L, 15L, 15L)) {
            wait(Duration.ofMinutes(minutes).minusSeconds(1))
            assertFailsWith<TooManyAttemptsException>("$minutes minutes") { attempts.start() }
            wait(Duration.ofSeconds(1))
            attempts.start()
        }
    }

    @Test
    fun `a right password starts the count again`() {
        repeat(4) { attempts.start() }
        attempts.succeeded()

        repeat(5) { attempts.start() }
    }

    @Test
    fun `attempts sent at the same moment don't pass the limit`() {
        val passed = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            executor.invokeAll(List(200) { Callable { runCatching { attempts.start() }.isSuccess } }).count { it.get() }
        }

        assertEquals(5, passed)
    }
}
