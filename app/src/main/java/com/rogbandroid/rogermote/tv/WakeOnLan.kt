package com.rogbandroid.rogermote.tv

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

internal object WakeOnLan {
    fun send(macAddress: String) {
        val mac = macAddress
            .replace(":", "", ignoreCase = true)
            .replace("-", "", ignoreCase = true)
            .chunked(2)
            .map { it.toInt(16).toByte() }
            .toByteArray()
        val payload = ByteArray(6) { 0xFF.toByte() } + ByteArray(16 * mac.size) { index ->
            mac[index % mac.size]
        }
        DatagramSocket().use { socket ->
            socket.broadcast = true
            socket.send(
                DatagramPacket(
                    payload,
                    payload.size,
                    InetAddress.getByName("255.255.255.255"),
                    WOL_PORT,
                ),
            )
        }
    }

    private const val WOL_PORT = 9
}
