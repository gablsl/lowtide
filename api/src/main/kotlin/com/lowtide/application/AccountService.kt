package com.lowtide.application

import com.lowtide.LowtideProperties
import com.lowtide.domain.AccountAlreadyExistsException
import com.lowtide.domain.AccountNotFoundException
import com.lowtide.domain.AccountRepository
import com.lowtide.domain.InvalidEmailException
import com.lowtide.domain.LoginRepository
import com.lowtide.domain.PasswordHasher
import com.lowtide.domain.WeakPasswordException
import com.lowtide.domain.WrongCredentialsException
import com.lowtide.domain.WrongSetupCodeException
import org.springframework.stereotype.Service
import java.security.MessageDigest

@Service
class AccountService(
    private val accounts: AccountRepository,
    private val logins: LoginRepository,
    private val hasher: PasswordHasher,
    private val attempts: LoginAttempts,
    private val properties: LowtideProperties,
) {
    private val hashOfNobody by lazy { hasher.hash("nobody has this password") }

    fun exists(): Boolean = accounts.find() != null

    fun needsSetupCode(): Boolean = properties.account.setupCode.isNotBlank()

    fun signUp(email: String, password: String, setupCode: String?) {
        if (exists()) throw AccountAlreadyExistsException()
        if (needsSetupCode()) checkSetupCode(setupCode.orEmpty())
        val cleanEmail = clean(email)
        if (!EMAIL.matches(cleanEmail) || cleanEmail.length > 254) throw InvalidEmailException()
        checkStrength(password, cleanEmail)
        if (!accounts.create(cleanEmail, hasher.hash(password))) throw AccountAlreadyExistsException()
    }

    fun checkCredentials(email: String, password: String) {
        attempts.start()
        val account = accounts.find()
        val rightEmail = account?.email == clean(email)
        val hash = if (account != null && rightEmail) account.passwordHash else hashOfNobody
        val rightPassword = password.length <= MAX_PASSWORD && hasher.matches(password, hash)
        if (!rightEmail || !rightPassword) throw WrongCredentialsException()
        attempts.succeeded()
    }

    fun resetPassword(password: String) {
        val account = accounts.find() ?: throw AccountNotFoundException()
        checkStrength(password, account.email)
        accounts.changePassword(hasher.hash(password))
        logins.endAll()
    }

    private fun checkSetupCode(code: String) {
        attempts.start()
        val right = MessageDigest.isEqual(code.toByteArray(), properties.account.setupCode.toByteArray())
        if (!right) throw WrongSetupCodeException()
        attempts.succeeded()
    }

    private fun checkStrength(password: String, email: String) {
        if (password.length < MIN_PASSWORD) throw WeakPasswordException("Use at least $MIN_PASSWORD characters. A few random words work well")
        if (password.length > MAX_PASSWORD) throw WeakPasswordException("Use at most $MAX_PASSWORD characters")
        val lowercase = password.lowercase()
        val isEasyToGuess = lowercase.toSet().size < 6 || lowercase == email || EASY.any { lowercase.startsWith(it) }
        if (isEasyToGuess) throw WeakPasswordException("This password is too easy to guess")
    }

    private fun clean(email: String) = email.trim().lowercase()

    private companion object {
        const val MIN_PASSWORD = 15
        const val MAX_PASSWORD = 128
        val EMAIL = Regex("""[^\s@]+@[^\s@]+""")
        val EASY = listOf("1234567890", "qwertyuiop", "passwordpassword", "abcdefghij", "lowtidelowtide")
    }
}
