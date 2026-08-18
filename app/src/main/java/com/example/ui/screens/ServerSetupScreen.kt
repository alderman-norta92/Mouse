package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConnectionStatus
import com.example.server.WaylandServerScript
import com.example.ui.components.ArchLinuxLogo
import com.example.ui.components.CyberButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.WaylandLogo
import com.example.ui.components.triggerHapticFeedback
import com.example.ui.theme.ArchBlue
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaylandGold
import com.example.viewmodel.MainViewModel

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard?.setPrimaryClip(clip)
    triggerHapticFeedback(context, 1)
    Toast.makeText(context, "Copiado al portapapeles: $label", Toast.LENGTH_SHORT).show()
}

fun shareScriptIntent(context: Context, scriptText: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, scriptText)
        putExtra(Intent.EXTRA_TITLE, "arch_wayland_mouse_server.py")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Compartir Servidor Arch Wayland")
    context.startActivity(shareIntent)
}

@Composable
fun ServerSetupScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val pingMs by viewModel.lastPingMs.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val discoveredServers by viewModel.discoveredServers.collectAsState()

    var inputIp by remember(config.serverIp) { mutableStateOf(config.serverIp) }
    var inputPort by remember(config.serverPort) { mutableStateOf(config.serverPort.toString()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Connection Header Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArchLinuxLogo(size = 22.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CONEXIÓN ARCH WAYLAND",
                            color = ArchCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    StatusBadge(
                        label = when (connectionStatus) {
                            ConnectionStatus.CONNECTED -> if (pingMs >= 0) "CONECTADO (${pingMs}ms)" else "CONECTADO"
                            ConnectionStatus.CONNECTING -> "CONECTANDO..."
                            ConnectionStatus.ERROR -> "ERROR"
                            ConnectionStatus.DISCONNECTED -> "DESCONECTADO"
                        },
                        color = when (connectionStatus) {
                            ConnectionStatus.CONNECTED -> NeonEmerald
                            ConnectionStatus.CONNECTING -> NeonViolet
                            ConnectionStatus.ERROR -> NeonCoral
                            ConnectionStatus.DISCONNECTED -> TextMuted
                        }
                    )
                }

                Text(
                    text = statusMsg,
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                // IP and Port Fields
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputIp,
                        onValueChange = { inputIp = it },
                        label = { Text("IP de Arch Linux", color = TextMuted, fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(2f)
                            .testTag("server_ip_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArchCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputPort,
                        onValueChange = { inputPort = it },
                        label = { Text("Puerto", color = TextMuted, fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("server_port_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArchCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Connect / Disconnect Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberButton(
                        text = if (connectionStatus == ConnectionStatus.CONNECTED) "Reconectar" else "Conectar",
                        onClick = {
                            val portInt = inputPort.toIntOrNull() ?: 8888
                            viewModel.connectServer(inputIp, portInt)
                        },
                        isPrimary = true,
                        modifier = Modifier.weight(1f),
                        testTag = "connect_server_btn"
                    )

                    if (connectionStatus == ConnectionStatus.CONNECTED) {
                        CyberButton(
                            text = "Desconectar",
                            onClick = { viewModel.disconnect() },
                            isPrimary = false,
                            glowColor = NeonCoral,
                            modifier = Modifier.weight(1f),
                            testTag = "disconnect_server_btn"
                        )
                    }

                    CyberButton(
                        text = if (isScanning) "Buscando..." else "Escanear Red",
                        onClick = { viewModel.startLanScan() },
                        isPrimary = false,
                        enabled = !isScanning,
                        modifier = Modifier.weight(1f),
                        testTag = "scan_lan_btn",
                        icon = {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    color = ArchCyan,
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Search, contentDescription = "Escanear", tint = ArchCyan, modifier = Modifier.size(14.dp))
                            }
                        }
                    )
                }
            }
        }

        // Discovered Servers Card (if any)
        if (discoveredServers.isNotEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SERVIDORES DETECTADOS EN LA RED",
                        color = NeonEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    for (server in discoveredServers) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F2338))
                                .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable {
                                    inputIp = server.ip
                                    inputPort = server.port.toString()
                                    viewModel.connectServer(server.ip, server.port)
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(server.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${server.ip}:${server.port} • ${server.compositor}", color = TextSecondary, fontSize = 11.sp)
                            }
                            CyberButton(
                                text = "Usar",
                                onClick = {
                                    inputIp = server.ip
                                    inputPort = server.port.toString()
                                    viewModel.connectServer(server.ip, server.port)
                                },
                                isPrimary = true,
                                modifier = Modifier.height(32.dp),
                                testTag = "use_server_${server.ip}"
                            )
                        }
                    }
                }
            }
        }

        // Step-by-Step Arch Linux Setup Guide
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaylandLogo(size = 20.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GUÍA RÁPIDA DE INSTALACIÓN EN ARCH LINUX",
                        color = WaylandGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Step 1: Install packages
                StepCommandCard(
                    stepNumber = "1",
                    title = "Instalar paquetes necesarios",
                    desc = "python-evdev crea el ratón virtual en el kernel de Linux para Wayland",
                    command = WaylandServerScript.ARCH_PACKAGE_INSTALL
                )

                // Step 2: uinput permissions
                StepCommandCard(
                    stepNumber = "2",
                    title = "Configurar permisos de uinput",
                    desc = "Permite a tu usuario simular eventos de mouse sin ser root",
                    command = WaylandServerScript.UINPUT_SETUP_CMD
                )

                // Step 3: Run server
                StepCommandCard(
                    stepNumber = "3",
                    title = "Iniciar el servidor",
                    desc = "Guarda el script de abajo como arch_wayland_mouse_server.py y ejecútalo",
                    command = WaylandServerScript.RUN_SERVER_CMD
                )
            }
        }

        // Python Server Script Card with Copy & Share
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CÓDIGO COMPLETO DEL SERVIDOR PYTHON",
                        color = ArchCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CyberButton(
                            text = "Copiar",
                            onClick = {
                                copyToClipboard(context, "arch_wayland_mouse_server.py", WaylandServerScript.PYTHON_SERVER_SCRIPT)
                            },
                            isPrimary = false,
                            modifier = Modifier.height(32.dp),
                            testTag = "copy_server_script_btn",
                            icon = {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = ArchCyan, modifier = Modifier.size(13.dp))
                            }
                        )

                        CyberButton(
                            text = "Compartir",
                            onClick = {
                                shareScriptIntent(context, WaylandServerScript.PYTHON_SERVER_SCRIPT)
                            },
                            isPrimary = false,
                            modifier = Modifier.height(32.dp),
                            testTag = "share_server_script_btn",
                            icon = {
                                Icon(Icons.Default.Share, contentDescription = "Compartir", tint = NeonViolet, modifier = Modifier.size(13.dp))
                            }
                        )
                    }
                }

                // Script Code Preview Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF060B14))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = WaylandServerScript.PYTHON_SERVER_SCRIPT,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StepCommandCard(
    stepNumber: String,
    title: String,
    desc: String,
    command: String
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF091222))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASO $stepNumber: $title",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                CyberButton(
                    text = "Copiar",
                    onClick = { copyToClipboard(context, "Comando Paso $stepNumber", command) },
                    isPrimary = false,
                    modifier = Modifier.height(28.dp),
                    testTag = "copy_step_$stepNumber",
                    icon = {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = ArchCyan, modifier = Modifier.size(12.dp))
                    }
                )
            }
            Text(
                text = desc,
                color = TextMuted,
                fontSize = 10.sp
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF050912))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$ $command",
                    color = ArchCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
