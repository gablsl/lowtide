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

/** The address works, but we can't get articles from it. */
class UnreadableFeedException(message: String) : LowtideException(message)

class PageUnavailableException(message: String) : LowtideException(message)
