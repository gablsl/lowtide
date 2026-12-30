package com.lowtide.domain

import java.text.Normalizer

data class Topic(val id: Long, val name: String, val slug: String)

private val ACCENTS = Regex("\\p{M}")
private val NOT_LETTERS_OR_NUMBERS = Regex("[^a-z0-9]+")

fun slugOf(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        .lowercase()
        .replace(NOT_LETTERS_OR_NUMBERS, "-")
        .trim('-')
        .ifEmpty { throw InvalidTopicNameException() }
