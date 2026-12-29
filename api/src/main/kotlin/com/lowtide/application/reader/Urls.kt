package com.lowtide.application.reader

/** Only http(s) addresses are accepted, because the page shows them as links and images. */
internal fun httpUrlOrNull(value: String?): String? =
    value?.trim()?.takeIf { it.startsWith("https://") || it.startsWith("http://") }

internal fun removeTracking(url: String): String {
    val query = url.substringAfter('?', "")
    if (query.isEmpty()) return url
    val kept = query.split('&').filterNot { it.startsWith("utm_") || it.startsWith("source=rss") }
    val base = url.substringBefore('?')
    return if (kept.isEmpty()) base else base + "?" + kept.joinToString("&")
}
