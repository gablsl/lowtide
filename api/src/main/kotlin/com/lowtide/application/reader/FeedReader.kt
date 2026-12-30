package com.lowtide.application.reader

import com.lowtide.domain.NewArticle
import com.lowtide.domain.PageFetcher
import com.lowtide.domain.PageUnavailableException
import com.lowtide.domain.UnreadableFeedException
import org.springframework.stereotype.Component

data class DiscoveredFeed(val url: String, val title: String, val articles: List<NewArticle>)

@Component
class FeedReader(
    private val fetcher: PageFetcher,
    private val feedParser: FeedParser,
    private val pageParser: PageParser,
) {
    fun read(url: String): ParsedFeed =
        feedParser.parse(fetcher.fetch(url)) ?: throw UnreadableFeedException("This address is not a feed any more")

    fun discover(address: String): DiscoveredFeed {
        val url = withProtocol(address.trim())
        val content = fetcher.fetch(url)
        feedParser.parse(content)?.let { return usable(url, it) }

        val feedUrl = pageParser.findFeedLink(content, url)
            ?: throw UnreadableFeedException("This site doesn't announce an RSS feed")
        return usable(feedUrl, read(feedUrl))
    }

    fun findCover(articleUrl: String): String? =
        try {
            pageParser.findCover(fetcher.fetch(articleUrl), articleUrl)
        } catch (_: PageUnavailableException) {
            null
        }

    private fun usable(url: String, feed: ParsedFeed): DiscoveredFeed {
        if (feed.articles.isEmpty()) throw UnreadableFeedException("The feed of this site has no articles we can read")
        return DiscoveredFeed(url, feed.title, feed.articles)
    }

    private fun withProtocol(address: String) = if ("://" in address) address else "https://$address"
}
