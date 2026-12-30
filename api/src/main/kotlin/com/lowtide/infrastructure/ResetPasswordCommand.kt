package com.lowtide.infrastructure

import com.lowtide.application.AccountService
import com.lowtide.domain.LowtideException
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

const val COMMAND_PROFILE = "command"

/** Asks for the new password in the terminal, so it doesn't stay in the history of commands. */
@Component
@Profile(COMMAND_PROFILE)
class ResetPasswordCommand(private val accounts: AccountService) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val console = System.console() ?: return println("Run this in a terminal")
        val password = String(console.readPassword("New password: ") ?: return)
        val again = String(console.readPassword("The same password again: ") ?: return)
        if (password != again) return println("The two passwords are different. Nothing changed")
        try {
            accounts.resetPassword(password)
            println("The password changed, and every device was logged out")
        } catch (e: LowtideException) {
            println("${e.message}. Nothing changed")
        }
    }
}
