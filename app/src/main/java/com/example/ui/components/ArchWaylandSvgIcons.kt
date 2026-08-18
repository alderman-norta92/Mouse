package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArchBlue
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.WaylandGold

@Composable
fun ArchLinuxLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = ArchCyan
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Arch Linux iconic swoosh triangle
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.42f, h * 0.28f, w * 0.35f, h * 0.45f, w * 0.10f, h * 0.90f)
            cubicTo(w * 0.28f, h * 0.82f, w * 0.38f, h * 0.78f, w * 0.48f, h * 0.76f)
            cubicTo(w * 0.44f, h * 0.65f, w * 0.45f, h * 0.55f, w * 0.50f, h * 0.42f)
            cubicTo(w * 0.55f, h * 0.55f, w * 0.56f, h * 0.65f, w * 0.52f, h * 0.76f)
            cubicTo(w * 0.62f, h * 0.78f, w * 0.72f, h * 0.82f, w * 0.90f, h * 0.90f)
            cubicTo(w * 0.65f, h * 0.45f, w * 0.58f, h * 0.28f, w * 0.50f, h * 0.08f)
            close()
        }

        // Glowing gradient fill
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(tint, ArchBlue, Color(0xFF0284C7)),
                start = Offset(w * 0.5f, 0f),
                end = Offset(w * 0.5f, h)
            )
        )
    }
}

@Composable
fun WaylandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = WaylandGold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Wayland 'W' icon with layered polygon wings
        val leftWing = Path().apply {
            moveTo(w * 0.12f, h * 0.20f)
            lineTo(w * 0.32f, h * 0.82f)
            lineTo(w * 0.44f, h * 0.82f)
            lineTo(w * 0.24f, h * 0.20f)
            close()
        }

        val rightWing = Path().apply {
            moveTo(w * 0.88f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.82f)
            lineTo(w * 0.56f, h * 0.82f)
            lineTo(w * 0.76f, h * 0.20f)
            close()
        }

        val centerPillar = Path().apply {
            moveTo(w * 0.38f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.72f)
            lineTo(w * 0.62f, h * 0.30f)
            lineTo(w * 0.52f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.48f, h * 0.30f)
            close()
        }

        drawPath(leftWing, brush = Brush.verticalGradient(listOf(tint, Color(0xFFFB923C))))
        drawPath(rightWing, brush = Brush.verticalGradient(listOf(tint, Color(0xFFFB923C))))
        drawPath(centerPillar, brush = Brush.verticalGradient(listOf(Color.White, tint)))
    }
}

@Composable
fun AirMouseIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = ArchCyan,
    isActive: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer gyroscope orbit ring
        drawCircle(
            color = if (isActive) NeonEmerald else tint.copy(alpha = 0.5f),
            radius = w * 0.44f,
            style = Stroke(width = 2.dp.toPx())
        )

        // Mouse body
        val mousePath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            cubicTo(w * 0.68f, h * 0.22f, w * 0.72f, h * 0.38f, w * 0.72f, h * 0.60f)
            cubicTo(w * 0.72f, h * 0.75f, w * 0.62f, h * 0.82f, w * 0.5f, h * 0.82f)
            cubicTo(w * 0.38f, h * 0.82f, w * 0.28f, h * 0.75f, w * 0.28f, h * 0.60f)
            cubicTo(w * 0.28f, h * 0.38f, w * 0.32f, h * 0.22f, w * 0.5f, h * 0.22f)
            close()
        }

        drawPath(
            path = mousePath,
            brush = Brush.verticalGradient(
                listOf(if (isActive) NeonEmerald else tint, Color(0xFF0369A1))
            )
        )

        // Center scroll wheel
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.46f, h * 0.32f),
            size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.16f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
        )

        // Orbital beam
        drawLine(
            color = if (isActive) NeonCoral else NeonViolet,
            start = Offset(w * 0.10f, h * 0.5f),
            end = Offset(w * 0.90f, h * 0.5f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun TrackpadIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = ArchCyan
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer rounded trackpad frame
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.1f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.7f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Bottom button divider
        drawLine(
            color = tint.copy(alpha = 0.5f),
            start = Offset(w * 0.1f, h * 0.65f),
            end = Offset(w * 0.9f, h * 0.65f),
            strokeWidth = 1.5.dp.toPx()
        )

        // Middle button vertical split
        drawLine(
            color = tint.copy(alpha = 0.5f),
            start = Offset(w * 0.5f, h * 0.65f),
            end = Offset(w * 0.5f, h * 0.85f),
            strokeWidth = 1.5.dp.toPx()
        )

        // Finger touch point
        drawCircle(
            color = ArchCyan,
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.38f)
        )
    }
}
