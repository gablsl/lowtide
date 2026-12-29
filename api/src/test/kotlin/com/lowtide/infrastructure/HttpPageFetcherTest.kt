package com.lowtide.infrastructure

import com.lowtide.domain.PageUnavailableException
import com.lowtide.testProperties
import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Uses a small real server on this computer. The size limit in the test properties is 100 bytes. */
class HttpPageFetcherTest {

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/ok") { it.sendResponseHeaders(200, 5); it.responseBody.use { out -> out.write("hello".toByteArray()) } }
        createContext("/big") { it.sendResponseHeaders(200, 101); it.responseBody.use { out -> out.write(ByteArray(101)) } }
        createContext("/moved") { it.responseHeaders.add("Location", "/ok"); it.sendResponseHeaders(301, -1); it.close() }
        createContext("/loop") { it.responseHeaders.add("Location", "/loop"); it.sendResponseHeaders(302, -1); it.close() }
        createContext("/gone") { it.sendResponseHeaders(404, -1); it.close() }
        start()
    }
    private val base = "http://127.0.0.1:${server.address.port}"
    private val fetcher = HttpPageFetcher(testProperties) { true }

    @AfterTest
    fun stop() = server.stop(0)

    private fun errorOf(url: String) = assertFailsWith<PageUnavailableException> { fetcher.fetch(url) }.message

    @Test
    fun `downloads a page and follows redirects`() {
        assertEquals("hello", fetcher.fetch("$base/ok").decodeToString())
        assertEquals("hello", fetcher.fetch("$base/moved").decodeToString())
    }

    @Test
    fun `gives up on pages that are too big, missing or endless`() {
        assertContains(errorOf("$base/big"), "too big")
        assertContains(errorOf("$base/gone"), "status 404")
        assertContains(errorOf("$base/loop"), "too many times")
    }

    @Test
    fun `refuses addresses that are not web pages`() {
        assertContains(errorOf("file:///etc/passwd"), "not a valid address")
        assertContains(errorOf("not an address"), "not a valid address")
    }

    @Test
    fun `asks the policy before it connects`() {
        val strict = HttpPageFetcher(testProperties, PublicAddressPolicy())

        val error = assertFailsWith<PageUnavailableException> { strict.fetch("$base/ok") }
        assertContains(error.message, "private address")
    }
}
