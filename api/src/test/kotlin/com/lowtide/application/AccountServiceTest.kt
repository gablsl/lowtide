package com.lowtide.application

import com.lowtide.FakeAccountRepository
import com.lowtide.FakeLoginRepository
import com.lowtide.FakePasswordHasher
import com.lowtide.LowtideProperties
import com.lowtide.domain.AccountAlreadyExistsException
import com.lowtide.domain.AccountNotFoundException
import com.lowtide.domain.InvalidEmailException
import com.lowtide.domain.TooManyAttemptsException
import com.lowtide.domain.WeakPasswordException
import com.lowtide.domain.WrongCredentialsException
import com.lowtide.domain.WrongSetupCodeException
import com.lowtide.testProperties
import java.time.Clock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountServiceTest {

    private val password = "calm water at dusk"
    private val accounts = FakeAccountRepository()
    private val logins = FakeLoginRepository()
    private val hasher = FakePasswordHasher()
    private val service = service(setupCode = "")

    private fun service(setupCode: String) = AccountService(
        accounts,
        logins,
        hasher,
        LoginAttempts(Clock.systemUTC()),
        testProperties.copy(account = LowtideProperties.Account(setupCode)),
    )

    @Test
    fun `creates one account, and saves only the hash of the password`() {
        service.signUp(" Me@Example.com ", password, setupCode = null)

        assertEquals("me@example.com", accounts.find()?.email)
        assertEquals("hash of $password", accounts.find()?.passwordHash)
        assertFailsWith<AccountAlreadyExistsException> { service.signUp("other@example.com", password, null) }
        assertEquals("me@example.com", accounts.find()?.email)
    }

    @Test
    fun `with a setup code, only who knows it can sign up`() {
        val server = service(setupCode = "secret")

        assertFailsWith<WrongSetupCodeException> { server.signUp("me@example.com", password, null) }
        assertFailsWith<WrongSetupCodeException> { server.signUp("me@example.com", password, "wrong") }
        assertFalse(server.exists())
        server.signUp("me@example.com", password, "secret")
        assertTrue(server.exists())
    }

    @Test
    fun `the setup code can't be guessed quickly`() {
        val server = service(setupCode = "secret")
        repeat(5) { runCatching { server.signUp("me@example.com", password, "wrong") } }

        assertFailsWith<TooManyAttemptsException> { server.signUp("me@example.com", password, "secret") }
    }

    @Test
    fun `refuses weak passwords and wrong emails`() {
        val weak = listOf("short", "a".repeat(20), "1234567890123456", "PasswordPassword1", "me.and.you@example.com", "x1y2z3".repeat(30))
        for (each in weak) {
            assertFailsWith<WeakPasswordException>(each) { service.signUp("me.and.you@example.com", each, null) }
        }
        for (each in listOf("", "me", "me@", "@example.com", "a b@example.com")) {
            assertFailsWith<InvalidEmailException>(each) { service.signUp(each, password, null) }
        }
        assertFalse(service.exists())
    }

    @Test
    fun `accepts the right email and password`() {
        service.signUp("me@example.com", password, null)

        service.checkCredentials("ME@example.com ", password)
    }

    @Test
    fun `a wrong email and a wrong password look the same`() {
        service.signUp("me@example.com", password, null)
        val wrongPassword = assertFailsWith<WrongCredentialsException> { service.checkCredentials("me@example.com", "wrong") }
        val checks = hasher.checks
        val wrongEmail = assertFailsWith<WrongCredentialsException> { service.checkCredentials("you@example.com", password) }

        assertEquals(wrongPassword.message, wrongEmail.message)
        assertEquals(checks + 1, hasher.checks) // it also did the slow work, so the time is the same
    }

    @Test
    fun `nobody can log in before there is an account`() {
        assertFailsWith<WrongCredentialsException> { service.checkCredentials("me@example.com", "nobody has this password") }
    }

    @Test
    fun `a new password logs out every device`() {
        assertFailsWith<AccountNotFoundException> { service.resetPassword(password) }
        service.signUp("me@example.com", password, null)
        assertFailsWith<WeakPasswordException> { service.resetPassword("short") }
        assertFalse(logins.ended)

        service.resetPassword("another calm evening")
        assertTrue(logins.ended)
        assertFailsWith<WrongCredentialsException> { service.checkCredentials("me@example.com", password) }
        service.checkCredentials("me@example.com", "another calm evening")
    }
}
