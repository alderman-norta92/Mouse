package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TrackpadIcon
import com.example.ui.components.TrackpadSurface
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MainViewModel

@Composable
fun TrackpadScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val config by viewModel.config.collectAsState()
    val pingMs by viewModel.lastPingMs.collectAsState()
    val packetsSent by viewModel.packetsSent.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Top Bar Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                label = if (pingMs >= 0) "LATENCIA: ${pingMs}ms" else "SINCRONIZADO",
                color = if (pingMs in 0..15) NeonEmerald else ArchCyan
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "0.8x" to 0.8f,
                    "1.2x" to 1.2f,
                    "1.8x" to 1.8f,
                    "2.5x" to 2.5f
                ).forEach { (label, sens) ->
                    val isSelected = kotlin.math.abs(config.trackpadSensitivity - sens) < 0.1f
                    CyberButton(
                        text = label,
                        onClick = {
                            viewModel.updateConfig { it.copy(trackpadSensitivity = sens) }
                        },
                        isPrimary = isSelected,
                        modifier = Modifier.height(34.dp),
                        testTag = "trackpad_sens_$label"
                    )
                }
            }
        }

        // Full Multi-touch Trackpad View
        TrackpadSurface(
            onMove = { dx, dy -> viewModel.sendMouseMove(dx, dy) },
            onScroll = { dx, dy -> viewModel.sendScroll(dx, dy) },
            onButton = { btn, st -> viewModel.sendMouseButton(btn, st) },
            config = config,
            modifier = Modifier.weight(1f)
        )

        // Gesture Tips Footer
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "👆 1 Tap = Clic",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "✌️ 2 Dedos = Scroll",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "⚡ Rueda Lateral",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
