package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LiveSensorData
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GyroVisualizerCanvas(
    sensorData: LiveSensorData,
    modifier: Modifier = Modifier,
    isPointerActive: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF070D1A))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = (h * 0.40f)

            // Draw cybernetic grid
            val gridSpacing = 24.dp.toPx()
            var gx = 0f
            while (gx < w) {
                drawLine(
                    color = Color(0xFF132038).copy(alpha = 0.4f),
                    start = Offset(gx, 0f),
                    end = Offset(gx, h),
                    strokeWidth = 1f
                )
                gx += gridSpacing
            }
            var gy = 0f
            while (gy < h) {
                drawLine(
                    color = Color(0xFF132038).copy(alpha = 0.4f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f
                )
                gy += gridSpacing
            }

            // Radial backdrop glow
            val glowColor = if (isPointerActive) NeonEmerald.copy(alpha = 0.22f) else ArchCyan.copy(alpha = 0.12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = center,
                    radius = radius * 1.5f
                ),
                radius = radius * 1.5f,
                center = center
            )

            // Outer radar orbital rings
            drawCircle(
                color = if (isPointerActive) NeonEmerald.copy(alpha = 0.6f) else ArchCyan.copy(alpha = 0.35f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            drawCircle(
                color = ArchCyan.copy(alpha = 0.15f),
                radius = radius * 0.65f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            if (isPointerActive) {
                drawCircle(
                    color = NeonEmerald.copy(alpha = 0.3f),
                    radius = radius * pulseAnim,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Artificial Horizon (Rotated by Roll and Pitch)
            val pitchOffset = (sensorData.pitchDeg / 90f) * (radius * 0.6f)
            rotate(degrees = sensorData.rollDeg, pivot = center) {
                // Horizon line
                val horizonY = center.y + pitchOffset
                drawLine(
                    color = if (isPointerActive) NeonEmerald else ArchCyan,
                    start = Offset(center.x - radius * 0.75f, horizonY),
                    end = Offset(center.x + radius * 0.75f, horizonY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Pitch ladder markers
                drawLine(
                    color = ArchCyan.copy(alpha = 0.5f),
                    start = Offset(center.x - 15.dp.toPx(), horizonY - 20.dp.toPx()),
                    end = Offset(center.x + 15.dp.toPx(), horizonY - 20.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = ArchCyan.copy(alpha = 0.5f),
                    start = Offset(center.x - 15.dp.toPx(), horizonY + 20.dp.toPx()),
                    end = Offset(center.x + 15.dp.toPx(), horizonY + 20.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // Dynamic Aim Reticle (Moved by live gyro velocity)
            val reticleX = (center.x + sensorData.gyroZ * -18.dp.toPx()).coerceIn(center.x - radius * 0.7f, center.x + radius * 0.7f)
            val reticleY = (center.y + sensorData.gyroX * -18.dp.toPx()).coerceIn(center.y - radius * 0.7f, center.y + radius * 0.7f)
            val reticleCenter = Offset(reticleX, reticleY)

            // Reticle Crosshair
            val reticleColor = if (isPointerActive) NeonCoral else ArchCyan
            val reticleSize = 12.dp.toPx()

            drawLine(
                color = reticleColor,
                start = Offset(reticleCenter.x - reticleSize, reticleCenter.y),
                end = Offset(reticleCenter.x + reticleSize, reticleCenter.y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = reticleColor,
                start = Offset(reticleCenter.x, reticleCenter.y - reticleSize),
                end = Offset(reticleCenter.x, reticleCenter.y + reticleSize),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = reticleColor,
                radius = 3.5.dp.toPx(),
                center = reticleCenter
            )

            // Angle tick marks along perimeter
            for (deg in 0 until 360 step 30) {
                val rad = Math.toRadians(deg.toDouble())
                val p1 = Offset(
                    (center.x + (radius - 5.dp.toPx()) * cos(rad)).toFloat(),
                    (center.y + (radius - 5.dp.toPx()) * sin(rad)).toFloat()
                )
                val p2 = Offset(
                    (center.x + radius * cos(rad)).toFloat(),
                    (center.y + radius * sin(rad)).toFloat()
                )
                drawLine(
                    color = ArchCyan.copy(alpha = 0.4f),
                    start = p1,
                    end = p2,
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // Live HUD stats overlay in corners
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            // Top Left: Attitude
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = "ROLL: %+.1f°".format(sensorData.rollDeg),
                    color = ArchCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "PITCH: %+.1f°".format(sensorData.pitchDeg),
                    color = ArchCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // Top Right: Motion Velocity
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "GYRO: %+.2f / %+.2f".format(sensorData.gyroZ, sensorData.gyroX),
                    color = NeonViolet,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isPointerActive) "STATUS: TRANSMITIENDO" else "STATUS: EN REPOSO",
                    color = if (isPointerActive) NeonEmerald else TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom Center: Live Sent Vector
            if (isPointerActive) {
                Text(
                    text = "DX: %+.1f  DY: %+.1f".format(sensorData.deltaSentX, sensorData.deltaSentY),
                    color = NeonCoral,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
