package com.example.network

import android.util.Log
import com.example.model.ButtonState
import com.example.model.ConnectionStatus
import com.example.model.MouseButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicLong

class WaylandUdpClient(
    private val scope: CoroutineScope
) {
    private var socket: DatagramSocket? = null
    private var targetAddress: InetAddress? = null
    private var targetPort: Int = 8888

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus = _connectionStatus.asStateFlow()

    private val _lastPingMs = MutableStateFlow<Long>(-1L)
    val lastPingMs = _lastPingMs.asStateFlow()

    private val _packetsSent = MutableStateFlow(0L)
    val packetsSent = _packetsSent.asStateFlow()

    private val _statusMessage = MutableStateFlow("Listo para conectar")
    val statusMessage = _statusMessage.asStateFlow()

    // Outbound packet channel with drop oldest to prevent buffer buildup
    private val outboundChannel = Channel<String>(capacity = 128)
    private var senderJob: Job? = null
    private var listenerJob: Job? = null
    private var pingJob: Job? = null

    private val packetsCounter = AtomicLong(0)

    fun connect(ip: String, port: Int) {
        disconnect()
        _connectionStatus.value = ConnectionStatus.CONNECTING
        _statusMessage.value = "Conectando a $ip:$port..."

        scope.launch(Dispatchers.IO) {
            try {
                targetAddress = InetAddress.getByName(ip.trim())
                targetPort = port

                val sock = DatagramSocket().apply {
                    soTimeout = 2000
                    reuseAddress = true
                }
                socket = sock

                // Start sender loop
                senderJob = scope.launch(Dispatchers.IO) {
                    for (packetText in outboundChannel) {
                        try {
                            val bytes = packetText.toByteArray(StandardCharsets.UTF_8)
                            val addr = targetAddress ?: continue
                            val packet = DatagramPacket(bytes, bytes.size, addr, targetPort)
                            socket?.send(packet)
                            val count = packetsCounter.incrementAndGet()
                            if (count % 20L == 0L) {
                                _packetsSent.value = count
                            }
                        } catch (e: Exception) {
                            Log.w("WaylandUdpClient", "Error sending UDP packet: ${e.message}")
                        }
                    }
                }

                // Start listener loop for PONG and status replies
                listenerJob = scope.launch(Dispatchers.IO) {
                    val buffer = ByteArray(1024)
                    while (isActive && socket != null && !socket!!.isClosed) {
                        try {
                            val packet = DatagramPacket(buffer, buffer.size)
                            socket?.receive(packet)
                            val response = String(packet.data, 0, packet.length, StandardCharsets.UTF_8).trim()
                            handleServerResponse(response)
                        } catch (e: SocketTimeoutException) {
                            // Timeout is normal in UDP listening
                        } catch (e: Exception) {
                            if (isActive) {
                                Log.w("WaylandUdpClient", "UDP receive exception: ${e.message}")
                            }
                        }
                    }
                }

                // Start periodic Ping
                pingJob = scope.launch(Dispatchers.IO) {
                    sendRawImmediate("PING:${System.currentTimeMillis()}")
                    while (isActive) {
                        delay(2500)
                        sendRawImmediate("PING:${System.currentTimeMillis()}")
                    }
                }

                _connectionStatus.value = ConnectionStatus.CONNECTED
                _statusMessage.value = "Conectado a Arch Wayland ($ip:$port)"

            } catch (e: Exception) {
                Log.e("WaylandUdpClient", "Connection failed", e)
                _connectionStatus.value = ConnectionStatus.ERROR
                _statusMessage.value = "Error al conectar: ${e.localizedMessage ?: "Comprueba la IP"}"
            }
        }
    }

    private fun handleServerResponse(response: String) {
        if (response.startsWith("PONG:")) {
            try {
                val payload = response.removePrefix("PONG:")
                val timestampStr = payload.split(":").firstOrNull() ?: payload
                val sentTime = timestampStr.toLongOrNull()
                if (sentTime != null) {
                    val rtt = System.currentTimeMillis() - sentTime
                    _lastPingMs.value = rtt.coerceAtLeast(0L)
                } else {
                    _lastPingMs.value = 1L
                }
                if (_connectionStatus.value != ConnectionStatus.CONNECTED) {
                    _connectionStatus.value = ConnectionStatus.CONNECTED
                }
            } catch (e: Exception) {
                _lastPingMs.value = 1L
            }
        } else if (response.startsWith("INFO:")) {
            _statusMessage.value = response.removePrefix("INFO:")
        }
    }

    fun sendMouseMove(dx: Float, dy: Float) {
        if (_connectionStatus.value == ConnectionStatus.DISCONNECTED) return
        // Format with 2 decimals to minimize packet size
        val msg = "M:%.2f:%.2f".format(java.util.Locale.US, dx, dy)
        outboundChannel.trySend(msg)
    }

    fun sendMouseButton(button: MouseButton, state: ButtonState) {
        val msg = "B:${button.code}:${state.state}"
        sendReliable(msg)
    }

    fun sendScroll(dx: Float, dy: Float) {
        if (_connectionStatus.value == ConnectionStatus.DISCONNECTED) return
        val msg = "S:%.2f:%.2f".format(java.util.Locale.US, dx, dy)
        outboundChannel.trySend(msg)
    }

    fun sendKey(keyName: String, state: Int) {
        val msg = "K:$keyName:$state"
        sendReliable(msg)
    }

    fun sendCommand(command: String) {
        val msg = "CMD:$command"
        sendReliable(msg)
    }

    fun sendText(text: String) {
        val msg = "T:$text"
        sendReliable(msg)
    }

    private fun sendReliable(msg: String) {
        // Queue to channel and also send immediate burst to prevent packet drop
        outboundChannel.trySend(msg)
        scope.launch(Dispatchers.IO) {
            sendRawImmediate(msg)
        }
    }

    private fun sendRawImmediate(msg: String) {
        try {
            val bytes = msg.toByteArray(StandardCharsets.UTF_8)
            val addr = targetAddress ?: return
            val packet = DatagramPacket(bytes, bytes.size, addr, targetPort)
            socket?.send(packet)
            val count = packetsCounter.incrementAndGet()
            _packetsSent.value = count
        } catch (e: Exception) {
            Log.w("WaylandUdpClient", "Immediate send error: ${e.message}")
        }
    }

    fun disconnect() {
        pingJob?.cancel()
        pingJob = null
        listenerJob?.cancel()
        listenerJob = null
        senderJob?.cancel()
        senderJob = null

        try {
            socket?.close()
        } catch (e: Exception) {
            // Ignore
        }
        socket = null
        targetAddress = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        _lastPingMs.value = -1L
        _statusMessage.value = "Desconectado"
    }
}
