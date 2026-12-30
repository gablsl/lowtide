package com.lowtide.web

import com.lowtide.application.AccountService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class AccountController(private val accounts: AccountService) {

    private val securityContexts = HttpSessionSecurityContextRepository()

    /** Open to everyone: the page needs it to choose between "Log in" and "Sign up". */
    @GetMapping("/account")
    fun status() = AccountStatusResponse(exists = accounts.exists(), needsSetupCode = accounts.needsSetupCode())

    @PostMapping("/account")
    @ResponseStatus(HttpStatus.CREATED)
    fun signUp(
        @RequestBody body: SignUpRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): LoginResponse {
        accounts.signUp(body.email, body.password, body.setupCode)
        return startSession(request, response)
    }

    @PostMapping("/session")
    @ResponseStatus(HttpStatus.CREATED)
    fun logIn(@RequestBody body: LoginRequest, request: HttpServletRequest, response: HttpServletResponse): LoginResponse {
        accounts.checkCredentials(body.email, body.password)
        return startSession(request, response)
    }

    /** Answers 204 when the login is still good. Without one, the security rules already answered 401. */
    @GetMapping("/session")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun check() = Unit

    @DeleteMapping("/session")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logOut(request: HttpServletRequest) {
        request.getSession(false)?.invalidate()
    }

    /** Always a new session: if someone planted an old token before the login, it stays useless. */
    private fun startSession(request: HttpServletRequest, response: HttpServletResponse): LoginResponse {
        request.getSession(false)?.invalidate()
        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = UsernamePasswordAuthenticationToken.authenticated("owner", null, emptyList())
        securityContexts.saveContext(context, request, response)
        return LoginResponse(token = request.session.id)
    }
}
