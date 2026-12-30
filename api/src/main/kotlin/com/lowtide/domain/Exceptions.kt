package com.lowtide.domain

/** Errors we expect. Their messages are written for the person using the site. */
sealed class LowtideException(override val message: String) : RuntimeException(message)

class FeedNotFoundException(id: Long) : LowtideException("There is no source with id $id")

class FeedAlreadyExistsException : LowtideException("You already follow this source")

class ArticleNotFoundException(id: Long) : LowtideException("There is no article with id $id")

/** Topics are searched by id or by slug. */
class TopicNotFoundException(idOrSlug: Any) : LowtideException("There is no topic \"$idOrSlug\"")

class TopicAlreadyExistsException : LowtideException("You already have a topic with this name, or one too similar")

class TopicInUseException : LowtideException("This topic still has sources. Move or remove them first")

class InvalidTopicNameException : LowtideException("Use at least one letter from A to Z or one number in the topic")

class AccountAlreadyExistsException : LowtideException("This Lowtide already has an owner")

class AccountNotFoundException : LowtideException("There is no account yet. Open the page to create it")

class InvalidEmailException : LowtideException("This doesn't look like an email address")

class WeakPasswordException(message: String) : LowtideException(message)

class WrongCredentialsException : LowtideException("Wrong email or password")

class WrongSetupCodeException : LowtideException("Wrong setup code")

class TooManyAttemptsException : LowtideException("Too many attempts. Wait a few minutes and try again")

/** The address works, but we can't get articles from it. */
class UnreadableFeedException(message: String) : LowtideException(message)

class PageUnavailableException(message: String) : LowtideException(message)
