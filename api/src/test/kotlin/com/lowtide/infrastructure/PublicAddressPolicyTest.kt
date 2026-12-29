package com.lowtide.infrastructure

import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PublicAddressPolicyTest {

    private fun allows(ip: String) = PublicAddressPolicy().allows(InetAddress.getByName(ip))

    @Test
    fun `allows the public internet`() {
        for (ip in listOf("8.8.8.8", "100.63.0.1", "2606:4700::1111")) assertTrue(allows(ip), ip)
    }

    @Test
    fun `refuses private addresses`() {
        val private = listOf(
            "127.0.0.1", "0.0.0.0", "10.0.0.5", "172.18.0.2", "192.168.1.1", "100.64.0.1",
            "169.254.169.254", // where cloud providers keep the secrets of a server
            "::1", "fe80::1", "fd00::1", "::ffff:127.0.0.1",
        )
        for (ip in private) assertFalse(allows(ip), ip)
    }
}
