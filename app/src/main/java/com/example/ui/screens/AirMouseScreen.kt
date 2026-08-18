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
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberSlider
import com.example.ui.components.GlassCard
import com.example.ui.components.GyroVisualizerCanvas
import com.example.ui.components.StatusBadge
import com.example.ui.components.triggerHapticFeedback
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BackgroundCard
import com.example.ui.theme.BackgroundSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Gyro HUD Visualizer (Immersive Orbital Sphere)
        GyroVisualizerCanvas(
            sensorData = liveData,
            isPointerActive = isPointerActive,
            modifier = Modifier.fillMaxWidth()
        )

        // Gyro Mode / Calibrate Zero Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                label = when (config.gyroMode) {
                    GyroMode.HOLD_CLUTCH -> "GATILLO TÁCTIL"
                    GyroMode.TOGGLE_LOCK -> if (isPointerActive) "BLOQUEO ACTIVO" else "PAUSA"
                    GyroMode.ALWAYS_ON -> "SIEMPRE ACTIVO"
                },
                color = if (isPointerActive) StatusGreen else TextMuted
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
                        tint = AccentSky,
                        modifier = Modifier.size(15.dp)
                    )
                }
            )
        }

        // Main Ergonomic Air Mouse Clutch / Trigger Zone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isPointerActive) {
                        Brush.verticalGradient(
                            listOf(Color(0xFF162524), Color(0xFF111D1E))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(BackgroundCard, Color(0xFF141418))
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isPointerActive) StatusGreen else GlassBorder,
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
            // Top highlight reflection
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, if (isPointerActive) StatusGreen.copy(alpha = 0.3f) else AccentSky.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isPointerActive) StatusGreen.copy(alpha = 0.2f) else Color(0xFF16181D))
                        .border(1.dp, if (isPointerActive) StatusGreen else GlassBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPointerActive) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Estado Puntero",
                        tint = if (isPointerActive) StatusGreen else AccentSky,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = when (config.gyroMode) {
                            GyroMode.HOLD_CLUTCH -> if (isPointerActive) "TRANSMITIENDO MOVIMIENTO..." else "MANTÉN AQUÍ PARA MOVER"
                            GyroMode.TOGGLE_LOCK -> if (isPointerActive) "PUNTERO ACTIVO (TOCA PARA PAUSAR)" else "PUNTERO EN PAUSA"
                            GyroMode.ALWAYS_ON -> "PUNTERO CONTINUO ACTIVO"
                        },
                        color = if (isPointerActive) StatusGreen else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = "Mueve tu dispositivo en el aire para desplazar el cursor",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Dual Big Pill Click Buttons (from Immersive UI template) + Center Scroll Wheel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Click Pill
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(32.dp))
                    .background(BackgroundCard)
                    .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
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
                // Top gradient hairline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, AccentSky.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )
                Text(
                    text = "Left Click",
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }

            // Center Scroll Strip
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(BackgroundCard)
                    .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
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
                    text = "↕",
                    color = AccentSky,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Right Click Pill
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(32.dp))
                    .background(BackgroundCard)
                    .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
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
                // Top gradient hairline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, AccentSky.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )
                Text(
                    text = "Right Click",
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }

        // Quick Sensitivity Slider Bar (matching template)
        CyberSlider(
            value = config.gyroSensitivity,
            onValueChange = { viewModel.updateConfig { c -> c.copy(gyroSensitivity = it) } },
            valueRange = 0.2f..3.0f,
            label = "Sensibilidad Giroscopio",
            valueFormatted = "%.2fx".format(config.gyroSensitivity),
            tintColor = AccentSky
        )

        // Quick Keys Row
        GlassCard(modifier = Modifier.fillMaxWidth()) {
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
                    text = "Play",
                    onClick = { viewModel.sendCommand("MEDIA_PLAY") },
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_play_btn"
                )
            }
        }
    }
}
