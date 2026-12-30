package com.lowtide.infrastructure

import org.springframework.stereotype.Component
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

fun interface AddressPolicy {
    fun allows(address: InetAddress): Boolean
}

@Component
class PublicAddressPolicy : AddressPolicy {

    override fun allows(address: InetAddress): Boolean =
        !address.isLoopbackAddress &&
            !address.isAnyLocalAddress &&
            !address.isLinkLocalAddress &&
            !address.isSiteLocalAddress &&
            !address.isMulticastAddress &&
            !isOtherPrivateRange(address)

    private fun isOtherPrivateRange(address: InetAddress): Boolean {
        val bytes = address.address.map { it.toInt() and 0xff }
        return when (address) {
            is Inet4Address -> bytes[0] == 0 || (bytes[0] == 100 && bytes[1] in 64..127)
            is Inet6Address -> bytes[0] and 0xfe == 0xfc
            else -> true
        }
    }
}
