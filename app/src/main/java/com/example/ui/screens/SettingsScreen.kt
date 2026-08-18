package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GyroMode
import com.example.model.MouseConfig
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberSlider
import com.example.ui.components.GlassCard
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

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val config by viewModel.config.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sensitivity Calibration Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Ajustes",
                        tint = ArchCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CALIBRACIÓN Y SENSIBILIDAD",
                        color = ArchCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Gyro Sensitivity
                CyberSlider(
                    value = config.gyroSensitivity,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(gyroSensitivity = it) } },
                    valueRange = 0.2f..4.0f,
                    label = "Sensibilidad Giroscopio (Aire)",
                    valueFormatted = "%.2fx".format(config.gyroSensitivity),
                    tintColor = ArchCyan
                )

                // Trackpad Sensitivity
                CyberSlider(
                    value = config.trackpadSensitivity,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(trackpadSensitivity = it) } },
                    valueRange = 0.2f..4.0f,
                    label = "Sensibilidad Trackpad Táctil",
                    valueFormatted = "%.2fx".format(config.trackpadSensitivity),
                    tintColor = NeonViolet
                )

                // Scroll Sensitivity
                CyberSlider(
                    value = config.scrollSensitivity,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(scrollSensitivity = it) } },
                    valueRange = 0.2f..3.0f,
                    label = "Sensibilidad Scroll / Rueda",
                    valueFormatted = "%.2fx".format(config.scrollSensitivity),
                    tintColor = NeonEmerald
                )

                // Deadzone Filter
                CyberSlider(
                    value = config.deadzone,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(deadzone = it) } },
                    valueRange = 0.000f..0.040f,
                    label = "Zona Muerta (Filtro de Temblor)",
                    valueFormatted = "%.3f".format(config.deadzone),
                    tintColor = WaylandGold
                )

                // Smoothing EMA
                CyberSlider(
                    value = config.smoothingFactor,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(smoothingFactor = it) } },
                    valueRange = 0.10f..0.90f,
                    label = "Suavizado Exponencial (EMA)",
                    valueFormatted = "%.2f".format(config.smoothingFactor),
                    tintColor = NeonCoral
                )
            }
        }

        // Gyro Activation Modes Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "MODO DE ACTIVACIÓN DEL RATÓN AÉREO",
                    color = NeonViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                GyroMode.values().forEach { mode ->
                    val isSelected = config.gyroMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF132B45) else GlassSurface)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ArchCyan else GlassBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                viewModel.updateConfig { it.copy(gyroMode = mode) }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                color = if (isSelected) ArchCyan else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = mode.description,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSelected) ArchCyan else Color.Transparent)
                                .border(2.dp, if (isSelected) ArchCyan else TextMuted, RoundedCornerShape(9.dp))
                        )
                    }
                }
            }
        }

        // Axes and Toggles Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "OPCIONES AVANZADAS DE CONTROL",
                    color = NeonEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                // Acceleration Curve
                SettingToggleRow(
                    title = "Aceleración Dinámica del Puntero",
                    desc = "Aumenta la velocidad en movimientos rápidos",
                    checked = config.mouseAcceleration,
                    onCheckedChange = { chk -> viewModel.updateConfig { it.copy(mouseAcceleration = chk) } }
                )

                // Invert X
                SettingToggleRow(
                    title = "Invertir Eje X (Horizontal)",
                    desc = "Invierte la dirección izquierda/derecha",
                    checked = config.invertX,
                    onCheckedChange = { chk -> viewModel.updateConfig { it.copy(invertX = chk) } }
                )

                // Invert Y
                SettingToggleRow(
                    title = "Invertir Eje Y (Vertical)",
                    desc = "Invierte la dirección arriba/abajo",
                    checked = config.invertY,
                    onCheckedChange = { chk -> viewModel.updateConfig { it.copy(invertY = chk) } }
                )

                // Haptic Feedback
                SettingToggleRow(
                    title = "Vibración y Respuesta Háptica",
                    desc = "Vibraciones al hacer clic y activar gatillo",
                    checked = config.hapticFeedback,
                    onCheckedChange = { chk -> viewModel.updateConfig { it.copy(hapticFeedback = chk) } }
                )
            }
        }

        // Reset Defaults Button
        CyberButton(
            text = "Restablecer Ajustes por Defecto",
            onClick = {
                viewModel.updateConfig { MouseConfig() }
            },
            isPrimary = false,
            modifier = Modifier.fillMaxWidth(),
            testTag = "reset_settings_btn",
            icon = {
                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        )
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(desc, color = TextMuted, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ArchCyan,
                checkedTrackColor = ArchBlue,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color(0xFF1E293B)
            )
        )
    }
}
