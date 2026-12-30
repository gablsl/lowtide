package com.lowtide.web

import com.lowtide.domain.AccountAlreadyExistsException
import com.lowtide.domain.AccountNotFoundException
import com.lowtide.domain.ArticleNotFoundException
import com.lowtide.domain.FeedAlreadyExistsException
import com.lowtide.domain.FeedNotFoundException
import com.lowtide.domain.InvalidEmailException
import com.lowtide.domain.InvalidTopicNameException
import com.lowtide.domain.LowtideException
import com.lowtide.domain.PageUnavailableException
import com.lowtide.domain.TooManyAttemptsException
import com.lowtide.domain.TopicAlreadyExistsException
import com.lowtide.domain.TopicInUseException
import com.lowtide.domain.TopicNotFoundException
import com.lowtide.domain.UnreadableFeedException
import com.lowtide.domain.WeakPasswordException
import com.lowtide.domain.WrongCredentialsException
import com.lowtide.domain.WrongSetupCodeException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

/**
 * Turns errors into the standard "problem detail" format (RFC 9457).
 * The parent class does the same for Spring's own errors, such as an invalid body.
 */
@RestControllerAdvice
class ApiExceptionHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(LowtideException::class)
    fun onLowtideException(error: LowtideException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(statusOf(error), error.message)

    // No "else": if someone adds a new exception, the compiler asks for its status here.
    private fun statusOf(error: LowtideException): HttpStatus = when (error) {
        is FeedNotFoundException, is TopicNotFoundException, is ArticleNotFoundException,
        is AccountNotFoundException,
        -> HttpStatus.NOT_FOUND
        is FeedAlreadyExistsException, is TopicAlreadyExistsException, is TopicInUseException,
        is AccountAlreadyExistsException,
        -> HttpStatus.CONFLICT
        is InvalidTopicNameException, is InvalidEmailException, is WeakPasswordException -> HttpStatus.BAD_REQUEST
        is WrongCredentialsException -> HttpStatus.UNAUTHORIZED
        is WrongSetupCodeException -> HttpStatus.FORBIDDEN
        is TooManyAttemptsException -> HttpStatus.TOO_MANY_REQUESTS
        is UnreadableFeedException, is PageUnavailableException -> HttpStatus.UNPROCESSABLE_CONTENT
    }
}
