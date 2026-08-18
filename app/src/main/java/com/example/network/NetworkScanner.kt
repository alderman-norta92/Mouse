package com.example.network

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import com.example.model.DiscoveredServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets

class NetworkScanner(private val context: Context) {

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _discoveredServers = MutableStateFlow<List<DiscoveredServer>>(emptyList())
    val discoveredServers = _discoveredServers.asStateFlow()

    suspend fun scanLocalNetwork(targetPort: Int = 8888) = withContext(Dispatchers.IO) {
        if (_isScanning.value) return@withContext
        _isScanning.value = true
        _discoveredServers.value = emptyList()

        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket().apply {
                broadcast = true
                soTimeout = 800
            }

            val broadcastAddr = getBroadcastAddress() ?: InetAddress.getByName("255.255.255.255")
            val pingPayload = "PING:${System.currentTimeMillis()}".toByteArray(StandardCharsets.UTF_8)
            val packet = DatagramPacket(pingPayload, pingPayload.size, broadcastAddr, targetPort)

            // Send 3 discovery bursts
            for (i in 0 until 3) {
                try {
                    socket.send(packet)
                } catch (e: Exception) {
                    Log.w("NetworkScanner", "Broadcast send error: ${e.message}")
                }
            }

            val found = mutableListOf<DiscoveredServer>()
            val buffer = ByteArray(1024)
            val startTime = System.currentTimeMillis()

            // Listen for 2 seconds
            while (System.currentTimeMillis() - startTime < 2000) {
                try {
                    val recvPacket = DatagramPacket(buffer, buffer.size)
                    socket.receive(recvPacket)
                    val reply = String(recvPacket.data, 0, recvPacket.length, StandardCharsets.UTF_8).trim()
                    val senderIp = recvPacket.address.hostAddress ?: continue

                    var compositorName = "Wayland (Arch Linux)"
                    var serverName = "Arch Linux PC"
                    var ping = 1L

                    if (reply.startsWith("PONG:")) {
                        val ts = reply.removePrefix("PONG:").toLongOrNull()
                        if (ts != null) {
                            ping = (System.currentTimeMillis() - ts).coerceAtLeast(1L)
                        }
                    } else if (reply.startsWith("INFO:")) {
                        val parts = reply.removePrefix("INFO:").split(";")
                        if (parts.isNotEmpty()) serverName = parts[0]
                        if (parts.size > 1) compositorName = parts[1]
                    }

                    val server = DiscoveredServer(
                        ip = senderIp,
                        port = recvPacket.port,
                        name = serverName,
                        compositor = compositorName,
                        pingMs = ping
                    )

                    if (found.none { it.ip == senderIp }) {
                        found.add(server)
                        _discoveredServers.value = found.toList()
                    }
                } catch (e: SocketTimeoutException) {
                    // Timeout is expected
                } catch (e: Exception) {
                    Log.w("NetworkScanner", "Receive error: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("NetworkScanner", "Scan error", e)
        } finally {
            try {
                socket?.close()
            } catch (e: Exception) {
                // Ignore
            }
            _isScanning.value = false
        }
    }

    private fun getBroadcastAddress(): InetAddress? {
        return try {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val dhcp = wifi?.dhcpInfo ?: return null
            val broadcast = (dhcp.ipAddress and dhcp.netmask) or dhcp.netmask.inv()
            val quads = ByteArray(4)
            for (k in 0..3) {
                quads[k] = (broadcast shr (k * 8) and 0xFF).toByte()
            }
            InetAddress.getByAddress(quads)
        } catch (e: Exception) {
            null
        }
    }
}
