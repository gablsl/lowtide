package com.lowtide.application.reader

import org.jsoup.Jsoup
import org.springframework.stereotype.Component
import java.io.ByteArrayInputStream

/** Reads the information that pages announce in their `<head>`, which only programs see. */
@Component
class PageParser {

    /** The image for link previews: the one WhatsApp or LinkedIn show. */
    fun findCover(html: ByteArray, pageUrl: String): String? =
        parse(html, pageUrl)
            .selectFirst("meta[property=og:image], meta[name=twitter:image]")
            ?.absUrl("content")
            ?.let(::httpUrlOrNull)

    fun findFeedLink(html: ByteArray, pageUrl: String): String? =
        parse(html, pageUrl)
            .selectFirst("link[rel=alternate][type=application/rss+xml], link[rel=alternate][type=application/atom+xml]")
            ?.absUrl("href")
            ?.let(::httpUrlOrNull)

    private fun parse(html: ByteArray, pageUrl: String) = Jsoup.parse(ByteArrayInputStream(html), null, pageUrl)
}
