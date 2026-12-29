package com.lowtide.infrastructure

import com.lowtide.LowtideProperties
import com.lowtide.domain.PageFetcher
import com.lowtide.domain.PageUnavailableException
import org.springframework.stereotype.Component
import java.io.IOException
import java.io.InputStream
import java.net.InetAddress
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/** Downloads from the internet with limits: only public addresses, a maximum time and a maximum size. */
@Component
class HttpPageFetcher(
    properties: LowtideProperties,
    private val addresses: AddressPolicy,
) : PageFetcher {

    private val limits = properties.fetcher

    // Redirects are followed by hand, because each new address has to be checked too.
    private val http = HttpClient.newBuilder()
        .connectTimeout(limits.connectTimeout)
        .followRedirects(HttpClient.Redirect.NEVER)
        .build()

    override fun fetch(url: String): ByteArray =
        try {
            fetch(URI.create(url), redirectsLeft = MAX_REDIRECTS)
        } catch (e: IOException) {
            throw PageUnavailableException("Couldn't open $url")
        } catch (e: IllegalArgumentException) {
            throw PageUnavailableException("$url is not a valid address")
        }

    private fun fetch(uri: URI, redirectsLeft: Int): ByteArray {
        checkAddress(uri)
        val request = HttpRequest.newBuilder(uri)
            .timeout(limits.requestTimeout)
            .header("User-Agent", "Lowtide/1.0 (personal feed reader)")
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofInputStream())

        return response.body().use { body ->
            when (response.statusCode()) {
                200 -> readLimited(body, uri)
                in REDIRECTS -> {
                    if (redirectsLeft == 0) throw PageUnavailableException("$uri redirects too many times")
                    val location = response.headers().firstValue("Location")
                        .orElseThrow { PageUnavailableException("$uri redirects to nowhere") }
                    fetch(uri.resolve(location), redirectsLeft - 1)
                }
                else -> throw PageUnavailableException("$uri answered with status ${response.statusCode()}")
            }
        }
    }

    private fun checkAddress(uri: URI) {
        if (uri.scheme !in listOf("http", "https") || uri.host == null) {
            throw PageUnavailableException("$uri is not a valid address")
        }
        if (!InetAddress.getAllByName(uri.host).all(addresses::allows)) {
            throw PageUnavailableException("$uri is a private address")
        }
    }

    private fun readLimited(body: InputStream, uri: URI): ByteArray {
        val max = limits.maxSize.toBytes().toInt()
        val content = body.readNBytes(max + 1)
        if (content.size > max) throw PageUnavailableException("$uri is too big")
        return content
    }

    private companion object {
        const val MAX_REDIRECTS = 5
        val REDIRECTS = setOf(301, 302, 303, 307, 308)
    }
}
