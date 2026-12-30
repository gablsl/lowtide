package com.lowtide.web

import jakarta.servlet.DispatcherType
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.savedrequest.NullRequestCache
import org.springframework.session.web.http.HeaderHttpSessionIdResolver
import org.springframework.session.web.http.HttpSessionIdResolver

/** Everything is closed, except the few addresses listed here. A new endpoint starts closed too. */
@Configuration
@EnableWebSecurity
@ConditionalOnWebApplication
class SecurityConfig {

    @Bean
    fun security(http: HttpSecurity): SecurityFilterChain {
        http {
            authorizeHttpRequests {
                authorize(HttpMethod.GET, "/api/v1/account", permitAll) // is there an account?
                authorize(HttpMethod.POST, "/api/v1/account", permitAll) // sign up
                authorize(HttpMethod.POST, "/api/v1/session", permitAll) // log in
                authorize("/actuator/health", permitAll)
                authorize({ it.dispatcherType == DispatcherType.ERROR }, permitAll) // the error of an open address
                authorize(anyRequest, authenticated)
            }
            exceptionHandling { authenticationEntryPoint = notLoggedIn() }
            // CSRF tricks a browser into sending its cookies. This API reads the login from a header that only
            // the Next.js server sends, so a browser never sends it by itself. Next.js protects the browser side.
            csrf { disable() }
            // Our own endpoints replace these. The request cache would also create a session for every stranger.
            formLogin { disable() }
            httpBasic { disable() }
            logout { disable() }
            requestCache { requestCache = NullRequestCache() }
        }
        return http.build()
    }

    /** The login travels in the X-Auth-Token header, and not in a cookie. */
    @Bean
    fun sessionIdResolver(): HttpSessionIdResolver = HeaderHttpSessionIdResolver.xAuthToken()

    private fun notLoggedIn() = AuthenticationEntryPoint { _, response, _ ->
        response.status = HttpStatus.UNAUTHORIZED.value()
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        response.writer.write("""{"title":"Unauthorized","status":401,"detail":"Log in first"}""")
    }
}
