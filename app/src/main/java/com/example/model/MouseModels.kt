package com.example.model

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class GyroMode(val label: String, val description: String) {
    HOLD_CLUTCH("Gatillo / Clutch", "Mover solo mientras mantienes presionado"),
    TOGGLE_LOCK("Alternar / Toggle", "Toca para activar/pausar puntero"),
    ALWAYS_ON("Siempre Activo", "Puntero sigue el movimiento constantemente")
}

enum class MouseButton(val code: Int) {
    LEFT(1),
    MIDDLE(2),
    RIGHT(3)
}

enum class ButtonState(val state: Int) {
    UP(0),
    DOWN(1),
    CLICK(2)
}

data class MouseConfig(
    val serverIp: String = "192.168.1.100",
    val serverPort: Int = 8888,
    val gyroSensitivity: Float = 1.6f,
    val trackpadSensitivity: Float = 1.2f,
    val scrollSensitivity: Float = 1.0f,
    val deadzone: Float = 0.012f,
    val smoothingFactor: Float = 0.60f,
    val invertX: Boolean = false,
    val invertY: Boolean = false,
    val hapticFeedback: Boolean = true,
    val gyroMode: GyroMode = GyroMode.HOLD_CLUTCH,
    val mouseAcceleration: Boolean = true
)

data class LiveSensorData(
    val gyroX: Float = 0f,
    val gyroY: Float = 0f,
    val gyroZ: Float = 0f,
    val accelX: Float = 0f,
    val accelY: Float = 0f,
    val accelZ: Float = 0f,
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f,
    val isClutchActive: Boolean = false,
    val deltaSentX: Float = 0f,
    val deltaSentY: Float = 0f,
    val packetsSentCount: Long = 0L,
    val lastPingMs: Long = -1L
)

data class DiscoveredServer(
    val ip: String,
    val port: Int = 8888,
    val name: String = "Arch Linux (Wayland)",
    val compositor: String = "Hyprland / Sway / GNOME",
    val pingMs: Long = 0L
)

data class ArchShortcut(
    val id: String,
    val title: String,
    val keyCombo: String,
    val description: String,
    val iconEmoji: String,
    val payload: String // Command payload sent to server
)
