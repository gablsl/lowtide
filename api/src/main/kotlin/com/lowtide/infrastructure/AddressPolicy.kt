package com.lowtide.infrastructure

import org.springframework.stereotype.Component
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

/** Decides which machines the API can connect to. */
fun interface AddressPolicy {
    fun allows(address: InetAddress): Boolean
}

/**
 * Only allows the public internet. Without this, someone could add "http://db:5432" or the
 * private address of a cloud provider as a source, and use the API to look inside the server (SSRF).
 */
@Component
class PublicAddressPolicy : AddressPolicy {

    override fun allows(address: InetAddress): Boolean =
        !address.isLoopbackAddress &&
            !address.isAnyLocalAddress &&
            !address.isLinkLocalAddress &&
            !address.isSiteLocalAddress &&
            !address.isMulticastAddress &&
            !isOtherPrivateRange(address)

    /** Private ranges that Java doesn't check. */
    private fun isOtherPrivateRange(address: InetAddress): Boolean {
        val bytes = address.address.map { it.toInt() and 0xff }
        return when (address) {
            is Inet4Address -> bytes[0] == 0 || (bytes[0] == 100 && bytes[1] in 64..127) // 0.0.0.0/8, 100.64.0.0/10
            is Inet6Address -> bytes[0] and 0xfe == 0xfc // fc00::/7
            else -> true
        }
    }
}
