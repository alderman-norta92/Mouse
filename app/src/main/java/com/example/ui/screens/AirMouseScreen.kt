package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ButtonState
import com.example.model.GyroMode
import com.example.model.MouseButton
import com.example.ui.components.AirMouseIcon
import com.example.ui.components.ArchLinuxLogo
import com.example.ui.components.CyberButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GyroVisualizerCanvas
import com.example.ui.components.StatusBadge
import com.example.ui.components.triggerHapticFeedback
import com.example.ui.theme.ArchBlue
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.BackgroundCard
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaylandGold
import com.example.viewmodel.MainViewModel
import kotlin.math.abs

@Composable
fun AirMouseScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val liveData by viewModel.liveSensorData.collectAsState()
    val config by viewModel.config.collectAsState()
    val isPointerActive = liveData.isClutchActive

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Gyro HUD Visualizer
        GyroVisualizerCanvas(
            sensorData = liveData,
            isPointerActive = isPointerActive,
            modifier = Modifier.fillMaxWidth()
        )

        // Gyro Calibration & Mode Switch Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                label = when (config.gyroMode) {
                    GyroMode.HOLD_CLUTCH -> "MODO GATILLO"
                    GyroMode.TOGGLE_LOCK -> if (isPointerActive) "GYRO ACTIVO" else "GYRO PAUSA"
                    GyroMode.ALWAYS_ON -> "SIEMPRE ACTIVO"
                },
                color = if (isPointerActive) NeonEmerald else TextMuted
            )

            CyberButton(
                text = "Calibrar Cero",
                onClick = { viewModel.calibrateZeroGyro() },
                isPrimary = false,
                testTag = "calibrate_zero_btn",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = "Calibrar Cero",
                        tint = ArchCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        // Main Ergonomic Air Mouse Clutch / Trigger Zone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isPointerActive) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF0F3D3E), Color(0xFF071F28), Color(0xFF06131D))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF131D30), Color(0xFF0B1220))
                        )
                    }
                )
                .border(
                    width = if (isPointerActive) 2.dp else 1.dp,
                    color = if (isPointerActive) NeonEmerald else GlassBorder,
                    shape = RoundedCornerShape(24.dp)
                )
                .pointerInput(config.gyroMode) {
                    when (config.gyroMode) {
                        GyroMode.HOLD_CLUTCH -> {
                            detectTapGestures(
                                onPress = {
                                    triggerHapticFeedback(context, 2)
                                    viewModel.setClutchState(true)
                                    tryAwaitRelease()
                                    triggerHapticFeedback(context, 0)
                                    viewModel.setClutchState(false)
                                }
                            )
                        }
                        GyroMode.TOGGLE_LOCK -> {
                            detectTapGestures(
                                onTap = {
                                    triggerHapticFeedback(context, 2)
                                    viewModel.togglePointer()
                                }
                            )
                        }
                        GyroMode.ALWAYS_ON -> {
                            // Always on
                        }
                    }
                }
                .testTag("air_mouse_clutch_area"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isPointerActive) NeonEmerald.copy(alpha = 0.2f) else GlassSurface)
                        .border(1.dp, if (isPointerActive) NeonEmerald else ArchCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPointerActive) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Estado Puntero",
                        tint = if (isPointerActive) NeonEmerald else ArchCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (config.gyroMode) {
                        GyroMode.HOLD_CLUTCH -> if (isPointerActive) "TRANSMITIENDO MOVIMIENTO..." else "MANTÉN PRESIONADO PARA MOVER"
                        GyroMode.TOGGLE_LOCK -> if (isPointerActive) "PUNTERO ACTIVO (TOCA PARA PAUSAR)" else "PUNTERO PAUSADO (TOCA PARA ACTIVAR)"
                        GyroMode.ALWAYS_ON -> "PUNTERO EN VIVO"
                    },
                    color = if (isPointerActive) NeonEmerald else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Gira tu mano en el aire para dirigir el ratón en Wayland",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // Physical Mouse Buttons (Left, Middle, Right) + Kinetic Scroll Gutter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Click
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF132845), Color(0xFF091424))))
                    .border(1.dp, ArchCyan.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                triggerHapticFeedback(context, 1)
                                viewModel.sendMouseButton(MouseButton.LEFT, ButtonState.DOWN)
                                tryAwaitRelease()
                                viewModel.sendMouseButton(MouseButton.LEFT, ButtonState.UP)
                            }
                        )
                    }
                    .testTag("air_left_click"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CLIC IZQ", color = ArchCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Principal", color = TextMuted, fontSize = 10.sp)
                }
            }

            // Center Scroll Strip + Middle Click
            Column(
                modifier = Modifier
                    .width(76.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Scroll Up/Down Drag Gutter
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0E1A2D))
                        .border(1.dp, NeonViolet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val scrollAmount = -(dragAmount.y * 0.35f * config.scrollSensitivity)
                                if (abs(scrollAmount) > 0.05f) {
                                    triggerHapticFeedback(context, 0)
                                    viewModel.sendScroll(0f, scrollAmount)
                                }
                            }
                        }
                        .testTag("air_scroll_strip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "↕ RUEDA",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Middle Click Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF131F33))
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    triggerHapticFeedback(context, 1)
                                    viewModel.sendMouseButton(MouseButton.MIDDLE, ButtonState.DOWN)
                                    tryAwaitRelease()
                                    viewModel.sendMouseButton(MouseButton.MIDDLE, ButtonState.UP)
                                }
                            )
                        }
                        .testTag("air_middle_click"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("MEDIO", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Right Click
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF132845), Color(0xFF091424))))
                    .border(1.dp, NeonCoral.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                triggerHapticFeedback(context, 1)
                                viewModel.sendMouseButton(MouseButton.RIGHT, ButtonState.DOWN)
                                tryAwaitRelease()
                                viewModel.sendMouseButton(MouseButton.RIGHT, ButtonState.UP)
                            }
                        )
                    }
                    .testTag("air_right_click"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CLIC DER", color = NeonCoral, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Menú Contextual", color = TextMuted, fontSize = 10.sp)
                }
            }
        }

        // Quick Wayland Arch Actions Row
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACCIONES RÁPIDAS ARCH WAYLAND",
                    color = ArchCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberButton(
                        text = "Super",
                        onClick = { viewModel.sendCommand("ROFI") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_super_btn"
                    )
                    CyberButton(
                        text = "Esc",
                        onClick = { viewModel.sendKey("ESC") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_esc_btn"
                    )
                    CyberButton(
                        text = "Enter",
                        onClick = { viewModel.sendKey("ENTER") },
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_enter_btn"
                    )
                    CyberButton(
                        text = "Play/Pausa",
                        onClick = { viewModel.sendCommand("MEDIA_PLAY") },
                        isPrimary = false,
                        modifier = Modifier.weight(1.2f),
                        testTag = "quick_play_btn"
                    )
                }
            }
        }
    }
}
