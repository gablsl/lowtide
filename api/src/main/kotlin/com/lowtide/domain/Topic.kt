package com.lowtide.domain

import java.text.Normalizer

/** A subject that groups sources. The slug is its name in a web address: "Kotlin & Spring" is "kotlin-spring". */
data class Topic(val id: Long, val name: String, val slug: String)

private val ACCENTS = Regex("\\p{M}")
private val NOT_LETTERS_OR_NUMBERS = Regex("[^a-z0-9]+")

/** Throws [InvalidTopicNameException] when nothing in the name can be used in an address. */
fun slugOf(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFD) // separates each accent from its letter
        .replace(ACCENTS, "")
        .lowercase()
        .replace(NOT_LETTERS_OR_NUMBERS, "-")
        .trim('-')
        .ifEmpty { throw InvalidTopicNameException() }
