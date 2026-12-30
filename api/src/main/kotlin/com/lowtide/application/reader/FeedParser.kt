package com.lowtide.application.reader

import com.lowtide.domain.NewArticle
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import org.springframework.stereotype.Component
import java.io.ByteArrayInputStream
import java.time.DateTimeException
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class ParsedFeed(val title: String, val articles: List<NewArticle>)

@Component
class FeedParser {

    fun parse(xml: ByteArray): ParsedFeed? {
        val document = Jsoup.parse(ByteArrayInputStream(xml), null, "", Parser.xmlParser())
        val items = document.getElementsByTag("item") + document.getElementsByTag("entry")
        if (items.isEmpty()) return null

        val title = document.getElementsByTag("title").first()?.wholeText()?.let { Jsoup.parse(it).text() }
        return ParsedFeed(title.orEmpty().ifBlank { "Untitled" }, items.mapNotNull(::toArticle))
    }

    private fun toArticle(item: Element): NewArticle? {
        val title = Jsoup.parse(item.childText("title") ?: return null).text()
        val url = findUrl(item) ?: return null
        val publishedAt = findDate(item) ?: return null
        if (title.isBlank()) return null

        val bodies = listOf("description", "summary", "content:encoded", "content")
            .mapNotNull { item.childText(it) }
            .map { Jsoup.parse(it) }

        return NewArticle(
            title = title,
            url = url,
            excerpt = bodies.firstNotNullOfOrNull(::excerptOf) ?: "",
            imageUrl = findImage(item, bodies),
            publishedAt = publishedAt,
        )
    }

    private fun findUrl(item: Element): String? {
        val links = item.children().filter { it.tagName() == "link" }
        val rss = links.firstOrNull { it.text().isNotBlank() }?.text()
        val atom = links.firstOrNull { it.attr("rel") in listOf("", "alternate") }?.attr("href")
        return httpUrlOrNull(rss ?: atom)?.let(::removeTracking)
    }

    private fun findDate(item: Element): Instant? {
        val text = item.childText("pubDate") ?: item.childText("published") ?: item.childText("updated")
        return text?.let(::parseDate)
    }

    private fun parseDate(text: String): Instant? =
        try {
            ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
        } catch (_: DateTimeException) {
            try {
                OffsetDateTime.parse(text).toInstant()
            } catch (_: DateTimeException) {
                null
            }
        }

    private fun findImage(item: Element, bodies: List<Document>): String? {
        val fromFeed = item.childText("featuredImage")
            ?: item.childAttribute("media:thumbnail", "url")
            ?: item.childAttribute("media:content", "url")
        return httpUrlOrNull(fromFeed) ?: bodies.firstNotNullOfOrNull { body ->
            body.select("img")
                .filterNot { it.attr("width") == "1" || it.attr("height") == "1" }
                .firstNotNullOfOrNull { httpUrlOrNull(it.attr("src")) }
        }
    }

    private fun excerptOf(body: Document): String? {
        val copy = body.clone()
        copy.select("figure, script, style, iframe").remove()
        copy.select("p").filter { it.text().startsWith("The post ") && "appeared first on" in it.text() }
            .forEach { it.remove() }
        copy.selectFirst("p")?.takeIf { AUTHORS.matches(it.text()) }?.remove()
        return shorten(copy.text()).takeIf { it.isNotBlank() }
    }

    private fun shorten(text: String): String {
        if (text.length <= MAX_EXCERPT) return text
        return text.take(MAX_EXCERPT).substringBeforeLast(' ').trimEnd('.', ',', ';', ':', ' ') + "…"
    }

    private fun Element.childText(tag: String): String? =
        children().firstOrNull { it.tagName() == tag }?.wholeText()?.trim()?.takeIf { it.isNotEmpty() }

    private fun Element.childAttribute(tag: String, attribute: String): String? =
        children().firstOrNull { it.tagName() == tag }?.attr(attribute)

    private companion object {
        const val MAX_EXCERPT = 200

        val AUTHORS = Regex("By:? [^.]+")
    }
}
