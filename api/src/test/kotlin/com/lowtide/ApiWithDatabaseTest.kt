package com.lowtide

import com.lowtide.application.AccountService
import com.lowtide.domain.ArticleRepository
import com.lowtide.domain.FeedRepository
import com.lowtide.domain.NewArticle
import com.lowtide.domain.NewFeed
import com.lowtide.domain.TopicRepository
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import org.testcontainers.postgresql.PostgreSQLContainer
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The whole API with a real PostgreSQL, for what the fakes can't show: the security rules and the SQL. Needs Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiWithDatabaseTest(
    @Autowired private val jdbc: JdbcClient,
    @Autowired private val accounts: AccountService,
    @Autowired private val topics: TopicRepository,
    @Autowired private val feeds: FeedRepository,
    @Autowired private val articles: ArticleRepository,
    @Autowired @Qualifier("requestMappingHandlerMapping") private val mappings: RequestMappingHandlerMapping,
    @Value("\${local.server.port}") private val port: Int,
) {
    @TestConfiguration
    class Database {
        @Bean
        @ServiceConnection
        fun postgres() = PostgreSQLContainer("postgres:17-alpine")
    }

    private val email = "me@example.com"
    private val password = "calm water at dusk"
    private val http = HttpClient.newHttpClient()

    @BeforeEach
    fun startEmpty() {
        jdbc.sql("truncate account, spring_session, topics cascade").update()
    }

    private fun send(method: String, path: String, body: String? = null, token: String? = null): HttpResponse<String> {
        val content = body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody()
        val request = HttpRequest.newBuilder(URI("http://localhost:$port$path")).method(method, content)
            .header("Content-Type", "application/json")
        if (token != null) request.header("X-Auth-Token", token)
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun credentials(email: String, password: String) = """{"email": "$email", "password": "$password"}"""

    private fun tokenOf(answer: HttpResponse<String>): String {
        assertEquals(201, answer.statusCode(), answer.body())
        return Regex(""""token":"([^"]+)"""").find(answer.body())!!.groupValues[1]
    }

    private fun signUp() = tokenOf(send("POST", "/api/v1/account", credentials(email, password)))

    @Test
    fun `every endpoint is closed without a login, except three`() {
        val open = setOf("GET /api/v1/account", "POST /api/v1/account", "POST /api/v1/session")
        val all = mappings.handlerMethods.keys.flatMap { info ->
            info.methodsCondition.methods.flatMap { method ->
                info.pathPatternsCondition!!.patternValues.map { "$method $it" }
            }
        }.filter { "/api/" in it }
        assertTrue(all.containsAll(open) && all.size > 10, "$all")

        for (endpoint in all - open) {
            val (method, path) = endpoint.split(" ")
            val address = path.replace("{id}", "1").replace("{slug}", "games")
            assertEquals(401, send(method, address, "{}").statusCode(), endpoint)
            assertEquals(401, send(method, address, "{}", token = "made-up").statusCode(), endpoint)
        }
        assertEquals(401, send("GET", "/anything-else").statusCode())
        assertEquals(200, send("GET", "/actuator/health").statusCode())
    }

    @Test
    fun `strangers don't create sessions`() {
        send("GET", "/api/v1/account")
        send("GET", "/api/v1/edition")

        assertEquals(0, jdbc.sql("select count(*) from spring_session").query(Int::class.java).single())
    }

    @Test
    fun `signing up works once and logs in`() {
        assertTrue("\"exists\":false" in send("GET", "/api/v1/account").body())
        val token = signUp()

        assertEquals(200, send("GET", "/api/v1/edition", token = token).statusCode())
        assertTrue("\"exists\":true" in send("GET", "/api/v1/account").body())
        assertEquals(409, send("POST", "/api/v1/account", credentials("other@example.com", password)).statusCode())
        assertFalse(password in jdbc.sql("select password_hash from account").query(String::class.java).single())
    }

    @Test
    fun `logging out ends only that login`() {
        val phone = signUp()
        val computer = tokenOf(send("POST", "/api/v1/session", credentials(email, password)))

        assertEquals(204, send("DELETE", "/api/v1/session", token = phone).statusCode())
        assertEquals(401, send("GET", "/api/v1/session", token = phone).statusCode())
        assertEquals(204, send("GET", "/api/v1/session", token = computer).statusCode())
    }

    @Test
    fun `logging in again gives a new token, and the old one stops working`() {
        val old = signUp()
        val new = tokenOf(send("POST", "/api/v1/session", credentials(email, password), token = old))

        assertTrue(old != new)
        assertEquals(401, send("GET", "/api/v1/session", token = old).statusCode())
    }

    @Test
    fun `a wrong email and a wrong password get the same answer`() {
        signUp()
        val wrongPassword = send("POST", "/api/v1/session", credentials(email, "wrong"))
        val wrongEmail = send("POST", "/api/v1/session", credentials("you@example.com", password))

        assertEquals(401, wrongPassword.statusCode())
        assertEquals(wrongPassword.body(), wrongEmail.body())
        tokenOf(send("POST", "/api/v1/session", credentials(email, password)))
    }

    @Test
    fun `a new password logs out every device`() {
        val token = signUp()
        accounts.resetPassword("another calm evening")

        assertEquals(401, send("GET", "/api/v1/session", token = token).statusCode())
        tokenOf(send("POST", "/api/v1/session", credentials(email, "another calm evening")))
    }

    @Test
    fun `shows only the newest of the articles with the same title`() {
        val token = signUp()
        val topic = topics.add("Games", "games")!!
        val steam = feeds.add(NewFeed("Steam", topic.id, "https://steam.example/feed"))!!
        val other = feeds.add(NewFeed("Other", topic.id, "https://other.example/feed"))!!
        fun add(feedId: Long, title: String, url: String, daysAgo: Long) = articles.add(
            feedId,
            NewArticle(title, "https://example.com/$url", "", null, Instant.now().minusSeconds(daysAgo * 86_400)),
        )
        add(steam.id, "Update Released", "old", daysAgo = 5)
        add(steam.id, "update released", "new", daysAgo = 1)
        add(steam.id, "A new game", "game", daysAgo = 3)
        add(other.id, "Update Released", "other", daysAgo = 2)

        for (path in listOf("/api/v1/edition", "/api/v1/topics/games/articles")) {
            val urls = Regex("example\\.com/(\\w+)").findAll(send("GET", path, token = token).body()).map { it.groupValues[1] }
            assertEquals(setOf("new", "game", "other"), urls.toSet(), path)
        }
    }
}
