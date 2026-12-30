package com.lowtide

import com.lowtide.domain.Account
import com.lowtide.domain.AccountRepository
import com.lowtide.domain.Article
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.EditionRepository
import com.lowtide.domain.Feed
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.LoginRepository
import com.lowtide.domain.NewArticle
import com.lowtide.domain.NewFeed
import com.lowtide.domain.PageFetcher
import com.lowtide.domain.PageUnavailableException
import com.lowtide.domain.PasswordHasher
import com.lowtide.domain.Topic
import com.lowtide.domain.TopicRepository
import org.springframework.util.unit.DataSize
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

/* Simple versions of the outside world, in memory. They make the tests fast and easy to read. */

val testProperties = LowtideProperties(
    edition = LowtideProperties.Edition(size = 10, maxAge = Duration.ofDays(14), timeZone = ZoneId.of("America/Sao_Paulo")),
    ingestion = LowtideProperties.Ingestion(interval = Duration.ofHours(1), articlesPerFeed = 2),
    fetcher = LowtideProperties.Fetcher(Duration.ofSeconds(1), Duration.ofSeconds(1), DataSize.ofBytes(100)),
    account = LowtideProperties.Account(setupCode = ""),
)

class FakeFeedRepository(
    vararg feeds: Feed,
    private val topics: FakeTopicRepository = FakeTopicRepository(),
) : FeedRepository {
    private val saved = ConcurrentHashMap(feeds.associateBy { it.id })

    override fun findAll() = saved.values.sortedBy { it.id }

    override fun findById(id: Long) = saved[id]

    override fun add(feed: NewFeed): Feed? {
        if (saved.values.any { it.url == feed.url }) return null
        return aFeed(id = saved.size + 1L, name = feed.name, topic = topics.use(feed.topicId), url = feed.url)
            .also { saved[it.id] = it }
    }

    override fun setEnabled(id: Long, enabled: Boolean) =
        saved.computeIfPresent(id) { _, feed -> feed.copy(enabled = enabled) }

    override fun setTopic(id: Long, topicId: Long) =
        saved.computeIfPresent(id) { _, feed -> feed.copy(topic = topics.use(topicId)) }

    override fun recordCheck(id: Long, error: String?) {
        saved.computeIfPresent(id) { _, feed -> feed.copy(lastError = error) }
    }

    override fun delete(id: Long) = saved.remove(id) != null
}

class FakeTopicRepository : TopicRepository {
    private val saved = mutableMapOf<Long, Topic>()
    private val withFeeds = mutableSetOf<Long>()
    private var lastId = 0L

    /** Called when a feed gets this topic. */
    fun use(id: Long): Topic = saved.getValue(id).also { withFeeds += id }

    override fun findAll() = saved.values.sortedBy { it.name }

    override fun findById(id: Long) = saved[id]

    override fun findBySlug(slug: String) = saved.values.find { it.slug == slug }

    override fun add(name: String, slug: String): Topic? {
        if (findBySlug(slug) != null) return null
        return Topic(++lastId, name, slug).also { saved[it.id] = it }
    }

    override fun rename(id: Long, name: String, slug: String) =
        saved.computeIfPresent(id) { _, topic -> topic.copy(name = name, slug = slug) }

    override fun hasFeeds(id: Long) = id in withFeeds

    override fun delete(id: Long) = saved.remove(id) != null
}

class FakeArticleRepository : ArticleRepository {
    val saved = ConcurrentHashMap<String, NewArticle>()

    override fun exists(url: String) = saved.containsKey(url)

    override fun add(feedId: Long, article: NewArticle) = saved.putIfAbsent(article.url, article) == null

    /** The tests put here the articles of each topic. */
    val byTopic = mutableMapOf<Long, List<Article>>()

    override fun setRead(id: Long, read: Boolean): Boolean {
        val exists = byTopic.values.flatten().any { it.id == id }
        byTopic.replaceAll { _, articles -> articles.map { if (it.id == id) it.copy(read = read) else it } }
        return exists
    }

    override fun findByTopic(topicId: Long, skip: Long, limit: Int) =
        byTopic[topicId].orEmpty().drop(skip.toInt()).take(limit)
}

class FakeEditionRepository(vararg articles: Article) : EditionRepository {
    /** The tests add and change articles here. */
    val articles = articles.associateBy { it.id }.toMutableMap()
    private val places = mutableMapOf<Pair<LocalDate, Int>, Long>()

    override fun findArticles(date: LocalDate) =
        findUsedPositions(date).sorted().map { articles.getValue(places.getValue(date to it)) }

    override fun findUsedPositions(date: LocalDate) = places.keys.filter { it.first == date }.map { it.second }.toSet()

    override fun findCandidates(date: LocalDate, oldest: Instant): List<Article> {
        val alreadyIn = findArticles(date)
        return articles.values.filter { !it.read && it.publishedAt >= oldest && it !in alreadyIn }
    }

    override fun add(date: LocalDate, position: Int, articleId: Long) {
        places.putIfAbsent(date to position, articleId)
    }
}

class FakeAccountRepository : AccountRepository {
    private var saved: Account? = null

    override fun find() = saved

    override fun create(email: String, passwordHash: String): Boolean {
        if (saved != null) return false
        saved = Account(email, passwordHash)
        return true
    }

    override fun changePassword(passwordHash: String) {
        saved = saved?.copy(passwordHash = passwordHash)
    }
}

class FakeLoginRepository : LoginRepository {
    var ended = false

    override fun endAll() {
        ended = true
    }
}

/** Fast, and counts the checks. The real one is slow on purpose. */
class FakePasswordHasher : PasswordHasher {
    var checks = 0

    override fun hash(password: String) = "hash of $password"

    override fun matches(password: String, hash: String): Boolean {
        checks++
        return hash == hash(password)
    }
}

/** Answers with the given pages. Any other address is unavailable. */
class FakePageFetcher(private val pages: Map<String, String>) : PageFetcher {
    override fun fetch(url: String): ByteArray =
        pages[url]?.toByteArray() ?: throw PageUnavailableException("Couldn't open $url")
}

fun aFeed(
    id: Long = 1,
    name: String = "Blog",
    topic: Topic = Topic(1, "Tech", "tech"),
    url: String = "https://blog.example/feed",
    enabled: Boolean = true,
) = Feed(id, name, topic, url, enabled, lastCheckedAt = null, lastError = null)

fun anArticle(id: Long, feedId: Long = 1, topic: String = "Tech", publishedAt: Instant) = Article(
    id, feedId, source = "Blog $feedId", topic, title = "Article $id", url = "https://blog.example/$id",
    excerpt = "", imageUrl = null, publishedAt, read = false,
)

/** An RSS feed with one article for each day given. */
fun rss(title: String, vararg days: Int): String {
    val items = days.joinToString("") { day ->
        """<item><title>Day $day</title><link>https://blog.example/$day</link>
           <pubDate>${"%02d".format(day)} Dec 2026 10:00:00 GMT</pubDate></item>"""
    }
    return "<rss><channel><title>$title</title>$items</channel></rss>"
}
