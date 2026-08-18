package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.ArchLinuxLogo
import com.example.ui.components.CyberButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BackgroundCard
import com.example.ui.theme.BackgroundSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaylandGold
import com.example.viewmodel.MainViewModel

@Composable
fun ShortcutsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Direct Text Typing Streamer Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Teclado",
                        tint = AccentSky,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TRANSMISIÓN DE TEXTO DIRECTA",
                        color = AccentSky,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Escribe aquí para enviar a Linux...", color = TextMuted, fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("text_stream_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentSky,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = AccentSky
                        ),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    CyberButton(
                        text = "Enviar",
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendText(inputText)
                                viewModel.sendKey("ENTER")
                                inputText = ""
                            }
                        },
                        icon = {
                            Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color(0xFF0F1113), modifier = Modifier.size(14.dp))
                        },
                        testTag = "send_text_btn"
                    )
                }
            }
        }

        // Multimedia Audio & Playback Controller
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CONTROL MULTIMEDIA & AUDIO",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberButton(
                        text = "🔉 -Vol",
                        onClick = { viewModel.sendCommand("VOL_DOWN") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "vol_down_btn"
                    )
                    CyberButton(
                        text = "🔇 Mute",
                        onClick = { viewModel.sendCommand("VOL_MUTE") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "vol_mute_btn"
                    )
                    CyberButton(
                        text = "🔊 +Vol",
                        onClick = { viewModel.sendCommand("VOL_UP") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "vol_up_btn"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberButton(
                        text = "⏮️ Anterior",
                        onClick = { viewModel.sendCommand("MEDIA_PREV") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "media_prev_btn"
                    )
                    CyberButton(
                        text = "⏯️ Play/Pausa",
                        onClick = { viewModel.sendCommand("MEDIA_PLAY") },
                        isPrimary = true,
                        modifier = Modifier.weight(1.3f),
                        testTag = "media_play_btn"
                    )
                    CyberButton(
                        text = "⏭️ Siguiente",
                        onClick = { viewModel.sendCommand("MEDIA_NEXT") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "media_next_btn"
                    )
                }
            }
        }

        // Wayland Workspaces Switcher
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ESPACIOS DE TRABAJO (HYPRLAND / SWAY)",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (ws in 1..5) {
                        CyberButton(
                            text = "WS $ws",
                            onClick = { viewModel.sendCommand("WORKSPACE:$ws") },
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            testTag = "ws_btn_$ws"
                        )
                    }
                }
            }
        }

        // Arch Linux Desktop Shortcuts Grid
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ATAJOS CLAVE ARCH WAYLAND",
                        color = AccentSky,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    ArchLinuxLogo(size = 20.dp)
                }

                val shortcuts = viewModel.archShortcuts.take(8)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (chunk in shortcuts.chunked(2)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (sc in chunk) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF141519))
                                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "${sc.iconEmoji} ${sc.title}",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = sc.keyCombo,
                                            color = AccentSky,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        CyberButton(
                                            text = "Ejecutar",
                                            onClick = { viewModel.sendCommand(sc.payload) },
                                            isPrimary = false,
                                            modifier = Modifier.fillMaxWidth().height(32.dp),
                                            testTag = "shortcut_${sc.id}"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Virtual Presentation D-Pad
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "D-PAD / PRESENTACIÓN",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                // Up
                CyberButton(
                    text = "▲ ARRIBA",
                    onClick = { viewModel.sendKey("UP") },
                    isPrimary = false,
                    modifier = Modifier.width(130.dp),
                    testTag = "dpad_up"
                )

                // Left, Center/Enter, Right
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberButton(
                        text = "◀ IZQ",
                        onClick = { viewModel.sendKey("LEFT") },
                        isPrimary = false,
                        modifier = Modifier.width(90.dp),
                        testTag = "dpad_left"
                    )
                    CyberButton(
                        text = "ENTER",
                        onClick = { viewModel.sendKey("ENTER") },
                        isPrimary = true,
                        modifier = Modifier.width(90.dp),
                        testTag = "dpad_enter"
                    )
                    CyberButton(
                        text = "DER ▶",
                        onClick = { viewModel.sendKey("RIGHT") },
                        isPrimary = false,
                        modifier = Modifier.width(90.dp),
                        testTag = "dpad_right"
                    )
                }

                // Down
                CyberButton(
                    text = "▼ ABAJO",
                    onClick = { viewModel.sendKey("DOWN") },
                    isPrimary = false,
                    modifier = Modifier.width(130.dp),
                    testTag = "dpad_down"
                )
            }
        }
    }
}
