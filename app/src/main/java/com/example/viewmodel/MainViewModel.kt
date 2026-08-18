package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.ArchShortcut
import com.example.model.ButtonState
import com.example.model.ConnectionStatus
import com.example.model.GyroMode
import com.example.model.MouseButton
import com.example.model.MouseConfig
import com.example.network.NetworkScanner
import com.example.network.WaylandUdpClient
import com.example.sensor.AirMouseSensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val udpClient = WaylandUdpClient(viewModelScope)
    private val networkScanner = NetworkScanner(application)

    private val _config = MutableStateFlow(MouseConfig())
    val config = _config.asStateFlow()

    private val _currentTab = MutableStateFlow(0) // 0: Air Mouse, 1: Trackpad, 2: Shortcuts, 3: Server, 4: Settings
    val currentTab = _currentTab.asStateFlow()

    private val sensorManager = AirMouseSensorManager(application) { dx, dy ->
        udpClient.sendMouseMove(dx, dy)
    }

    val connectionStatus = udpClient.connectionStatus
    val lastPingMs = udpClient.lastPingMs
    val packetsSent = udpClient.packetsSent
    val statusMessage = udpClient.statusMessage
    val liveSensorData = sensorManager.liveData
    val isScanning = networkScanner.isScanning
    val discoveredServers = networkScanner.discoveredServers

    val archShortcuts = listOf(
        ArchShortcut("rofi", "Lanzador Apps", "Super / Win", "Abre Rofi / Wofi / Fuzzel / Tofi", "🚀", "ROFI"),
        ArchShortcut("terminal", "Terminal Kitty / Alacritty", "Super + Enter", "Abre emulador de terminal", "💻", "TERMINAL"),
        ArchShortcut("close", "Cerrar Ventana", "Super + Q", "Cierra la ventana activa en Wayland", "❌", "SUPER_Q"),
        ArchShortcut("screenshot", "Captura de Pantalla", "Super + Shift + S", "Grim + Slurp / Hyprshot", "📸", "SCREENSHOT"),
        ArchShortcut("ws1", "Espacio de Trabajo 1", "Super + 1", "Cambia al workspace 1", "1️⃣", "WORKSPACE:1"),
        ArchShortcut("ws2", "Espacio de Trabajo 2", "Super + 2", "Cambia al workspace 2", "2️⃣", "WORKSPACE:2"),
        ArchShortcut("ws3", "Espacio de Trabajo 3", "Super + 3", "Cambia al workspace 3", "3️⃣", "WORKSPACE:3"),
        ArchShortcut("ws4", "Espacio de Trabajo 4", "Super + 4", "Cambia al workspace 4", "4️⃣", "WORKSPACE:4"),
        ArchShortcut("vol_up", "Subir Volumen", "XF86AudioRaiseVolume", "Aumenta volumen en Pipewire / Pulse", "🔊", "VOL_UP"),
        ArchShortcut("vol_down", "Bajar Volumen", "XF86AudioLowerVolume", "Reduce volumen", "🔉", "VOL_DOWN"),
        ArchShortcut("vol_mute", "Silenciar", "XF86AudioMute", "Alterna mute", "🔇", "VOL_MUTE"),
        ArchShortcut("play", "Reproducir / Pausa", "XF86AudioPlay", "Controla Spotify, MPV, navegador", "⏯️", "MEDIA_PLAY"),
        ArchShortcut("next", "Siguiente Pista", "XF86AudioNext", "Pasa a la siguiente canción", "⏭️", "MEDIA_NEXT"),
        ArchShortcut("prev", "Pista Anterior", "XF86AudioPrev", "Vuelve a la canción previa", "⏮️", "MEDIA_PREV")
    )

    init {
        sensorManager.updateConfig(_config.value)
        sensorManager.start()
    }

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    fun connectServer(ip: String, port: Int = _config.value.serverPort) {
        _config.value = _config.value.copy(serverIp = ip, serverPort = port)
        udpClient.connect(ip, port)
    }

    fun disconnect() {
        udpClient.disconnect()
    }

    fun startLanScan() {
        viewModelScope.launch {
            networkScanner.scanLocalNetwork(_config.value.serverPort)
        }
    }

    // Air Mouse Clutch & Pointer Controls
    fun setClutchState(pressed: Boolean) {
        sensorManager.setClutch(pressed)
    }

    fun togglePointer() {
        sensorManager.togglePointer()
    }

    fun calibrateZeroGyro() {
        sensorManager.startZeroCalibration()
    }

    // Direct Mouse & Touch Actions
    fun sendMouseMove(dx: Float, dy: Float) {
        udpClient.sendMouseMove(dx, dy)
    }

    fun sendMouseButton(button: MouseButton, state: ButtonState) {
        udpClient.sendMouseButton(button, state)
    }

    fun sendScroll(dx: Float, dy: Float) {
        udpClient.sendScroll(dx, dy)
    }

    fun sendKey(keyName: String, state: Int = 2) {
        udpClient.sendKey(keyName, state)
    }

    fun sendCommand(cmdPayload: String) {
        udpClient.sendCommand(cmdPayload)
    }

    fun sendText(text: String) {
        if (text.isNotBlank()) {
            udpClient.sendText(text)
        }
    }

    // Settings Updates
    fun updateConfig(transform: (MouseConfig) -> MouseConfig) {
        val updated = transform(_config.value)
        _config.value = updated
        sensorManager.updateConfig(updated)
    }

    fun pauseSensors() {
        sensorManager.stop()
    }

    fun resumeSensors() {
        sensorManager.start()
    }

    override fun onCleared() {
        super.onCleared()
        sensorManager.stop()
        udpClient.disconnect()
    }
}
