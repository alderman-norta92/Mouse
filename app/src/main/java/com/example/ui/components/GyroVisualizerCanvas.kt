package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LiveSensorData
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BackgroundSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GyroVisualizerCanvas(
    sensorData: LiveSensorData,
    modifier: Modifier = Modifier,
    isPointerActive: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orbit_spin")
    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitSpin"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(BackgroundSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Ambient backdrop radial glow from Immersive UI
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val glowRadius = size.height * 0.75f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isPointerActive) StatusGreen else AccentSky).copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
        }

        // Circular Gyro Sphere Container (w-56 h-56 style)
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(Color(0xFF13151A))
                .border(1.dp, Color(0x1AFFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Rotating Dashed Orbit Canvas & Live Horizon Reticle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val orbitRadius = size.width * 0.42f

                // Dashed rotating ring
                rotate(degrees = orbitRotation, pivot = center) {
                    drawCircle(
                        color = Color(0xFF334155).copy(alpha = 0.5f),
                        radius = orbitRadius,
                        center = center,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )
                }

                // Orbiting satellite dot
                val rad = Math.toRadians((orbitRotation + sensorData.rollDeg).toDouble())
                val satX = (center.x + orbitRadius * cos(rad)).toFloat()
                val satY = (center.y + orbitRadius * sin(rad)).toFloat()

                // Satellite glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentSky.copy(alpha = 0.6f), Color.Transparent),
                        center = Offset(satX, satY),
                        radius = 16.dp.toPx()
                    ),
                    radius = 16.dp.toPx(),
                    center = Offset(satX, satY)
                )
                // Satellite core
                drawCircle(
                    color = AccentSky,
                    radius = 4.dp.toPx(),
                    center = Offset(satX, satY)
                )

                // Artificial Horizon reticle
                val pitchOffset = (sensorData.pitchDeg / 90f) * (orbitRadius * 0.5f)
                rotate(degrees = sensorData.rollDeg, pivot = center) {
                    val hy = center.y + pitchOffset
                    drawLine(
                        color = (if (isPointerActive) StatusGreen else AccentSky).copy(alpha = 0.7f),
                        start = Offset(center.x - 24.dp.toPx(), hy),
                        end = Offset(center.x + 24.dp.toPx(), hy),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Dynamic aim point from live gyro velocity
                val reticleX = (center.x + sensorData.gyroZ * -14.dp.toPx()).coerceIn(center.x - orbitRadius * 0.7f, center.x + orbitRadius * 0.7f)
                val reticleY = (center.y + sensorData.gyroX * -14.dp.toPx()).coerceIn(center.y - orbitRadius * 0.7f, center.y + orbitRadius * 0.7f)

                if (isPointerActive) {
                    drawCircle(
                        color = StatusGreen,
                        radius = 3.dp.toPx(),
                        center = Offset(reticleX, reticleY)
                    )
                }
            }

            // Center Vibration Icon & State from Immersive UI
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = "Giroscopio",
                    tint = if (isPointerActive) StatusGreen else AccentSky,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = if (isPointerActive) "GYRO ACTIVO" else "GYRO REPOSO",
                    color = if (isPointerActive) StatusGreen else TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
        }

        // Live Telemetry Corner Overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Top Left: Attitude Pitch / Roll
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text(
                    text = "PITCH: %+.1f°".format(sensorData.pitchDeg),
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "ROLL: %+.1f°".format(sensorData.rollDeg),
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Top Right: Sensitivity Telemetry
            Column(modifier = Modifier.align(Alignment.TopEnd), horizontalAlignment = Alignment.End) {
                Text(
                    text = "GYRO: %+.2f".format(sensorData.gyroZ),
                    color = AccentSky,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                if (isPointerActive) {
                    Text(
                        text = "DX: %+.1f DY: %+.1f".format(sensorData.deltaSentX, sensorData.deltaSentY),
                        color = StatusGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
