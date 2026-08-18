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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentSky
import com.example.ui.theme.ArchBlue
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.StatusCoral
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.WaylandGold

@Composable
fun ArchLinuxLogo(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val archPath = Path().apply {
            moveTo(w * 0.50f, h * 0.05f)
            cubicTo(w * 0.44f, h * 0.18f, w * 0.35f, h * 0.40f, w * 0.30f, h * 0.52f)
            cubicTo(w * 0.35f, h * 0.55f, w * 0.42f, h * 0.58f, w * 0.50f, h * 0.60f)
            cubicTo(w * 0.38f, h * 0.63f, w * 0.22f, h * 0.68f, w * 0.05f, h * 0.95f)
            cubicTo(w * 0.22f, h * 0.85f, w * 0.34f, h * 0.78f, w * 0.44f, h * 0.72f)
            cubicTo(w * 0.41f, h * 0.80f, w * 0.37f, h * 0.90f, w * 0.34f, h * 0.95f)
            cubicTo(w * 0.44f, h * 0.88f, w * 0.52f, h * 0.82f, w * 0.57f, h * 0.77f)
            cubicTo(w * 0.65f, h * 0.83f, w * 0.76f, h * 0.90f, w * 0.95f, h * 0.95f)
            cubicTo(w * 0.78f, h * 0.68f, w * 0.62f, h * 0.63f, w * 0.50f, h * 0.60f)
            cubicTo(w * 0.58f, h * 0.58f, w * 0.65f, h * 0.55f, w * 0.70f, h * 0.52f)
            cubicTo(w * 0.65f, h * 0.40f, w * 0.56f, h * 0.18f, w * 0.50f, h * 0.05f)
            close()
        }

        drawPath(
            path = archPath,
            brush = Brush.verticalGradient(
                colors = listOf(ArchCyan, ArchBlue, Color(0xFF0F4C81))
            ),
            style = Fill
        )

        drawPath(
            path = archPath,
            color = ArchCyan.copy(alpha = 0.8f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun WaylandLogo(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val wPath = Path().apply {
            moveTo(w * 0.12f, h * 0.20f)
            lineTo(w * 0.28f, h * 0.80f)
            lineTo(w * 0.45f, h * 0.40f)
            lineTo(w * 0.55f, h * 0.40f)
            lineTo(w * 0.72f, h * 0.80f)
            lineTo(w * 0.88f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.20f)
            lineTo(w * 0.64f, h * 0.60f)
            lineTo(w * 0.54f, h * 0.30f)
            lineTo(w * 0.46f, h * 0.30f)
            lineTo(w * 0.36f, h * 0.60f)
            lineTo(w * 0.26f, h * 0.20f)
            close()
        }

        drawPath(
            path = wPath,
            brush = Brush.verticalGradient(
                colors = listOf(WaylandGold, Color(0xFFD4A31C))
            ),
            style = Fill
        )

        drawPath(
            path = wPath,
            color = WaylandGold.copy(alpha = 0.9f),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun AirMouseIcon(
    size: Dp = 28.dp,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)

        val glowColor = if (isActive) StatusGreen else AccentSky

        drawCircle(
            color = glowColor.copy(alpha = 0.2f),
            radius = w * 0.45f,
            center = center
        )

        val mouseBody = Path().apply {
            moveTo(w * 0.30f, h * 0.25f)
            cubicTo(w * 0.30f, h * 0.15f, w * 0.70f, h * 0.15f, w * 0.70f, h * 0.25f)
            lineTo(w * 0.70f, h * 0.75f)
            cubicTo(w * 0.70f, h * 0.90f, w * 0.30f, h * 0.90f, w * 0.30f, h * 0.75f)
            close()
        }

        drawPath(
            path = mouseBody,
            brush = Brush.verticalGradient(
                colors = listOf(glowColor, Color(0xFF0F172A))
            ),
            style = Stroke(width = 2.dp.toPx())
        )

        drawLine(
            color = glowColor,
            start = Offset(w * 0.50f, h * 0.22f),
            end = Offset(w * 0.50f, h * 0.42f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (isActive) {
            drawCircle(
                color = StatusGreen,
                radius = 3.dp.toPx(),
                center = Offset(w * 0.50f, h * 0.32f)
            )
        }
    }
}

@Composable
fun TrackpadIcon(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawRoundRect(
            brush = Brush.linearGradient(listOf(StatusCoral, AccentIndigo)),
            topLeft = Offset(w * 0.10f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.80f, h * 0.70f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        drawLine(
            color = AccentSky,
            start = Offset(w * 0.50f, h * 0.65f),
            end = Offset(w * 0.50f, h * 0.85f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
