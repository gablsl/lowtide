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

@Configuration
@EnableWebSecurity
@ConditionalOnWebApplication
class SecurityConfig {

    @Bean
    fun security(http: HttpSecurity): SecurityFilterChain {
        http {
            authorizeHttpRequests {
                authorize(HttpMethod.GET, "/api/v1/account", permitAll)
                authorize(HttpMethod.POST, "/api/v1/account", permitAll)
                authorize(HttpMethod.POST, "/api/v1/session", permitAll)
                authorize("/actuator/health", permitAll)
                authorize({ it.dispatcherType == DispatcherType.ERROR }, permitAll)
                authorize(anyRequest, authenticated)
            }
            exceptionHandling { authenticationEntryPoint = notLoggedIn() }
            csrf { disable() }
            formLogin { disable() }
            httpBasic { disable() }
            logout { disable() }
            requestCache { requestCache = NullRequestCache() }
        }
        return http.build()
    }

    @Bean
    fun sessionIdResolver(): HttpSessionIdResolver = HeaderHttpSessionIdResolver.xAuthToken()

    private fun notLoggedIn() = AuthenticationEntryPoint { _, response, _ ->
        response.status = HttpStatus.UNAUTHORIZED.value()
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        response.writer.write("""{"title":"Unauthorized","status":401,"detail":"Log in first"}""")
    }
}
