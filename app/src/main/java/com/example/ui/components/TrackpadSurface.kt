package com.example.ui.components

import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ButtonState
import com.example.model.MouseButton
import com.example.model.MouseConfig
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BackgroundCard
import com.example.ui.theme.BackgroundSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.sqrt

data class TouchPoint(val id: Int, val x: Float, val y: Float)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TrackpadSurface(
    onMove: (dx: Float, dy: Float) -> Unit,
    onScroll: (dx: Float, dy: Float) -> Unit,
    onButton: (button: MouseButton, state: ButtonState) -> Unit,
    config: MouseConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val touchPoints = remember { mutableStateListOf<TouchPoint>() }
    var lastX by remember { mutableStateOf(0f) }
    var lastY by remember { mutableStateOf(0f) }
    var lastTwoFingerY by remember { mutableStateOf(0f) }
    var touchDownTime by remember { mutableStateOf(0L) }
    var touchDownX by remember { mutableStateOf(0f) }
    var touchDownY by remember { mutableStateOf(0f) }
    var hasMovedSignificantly by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(BackgroundSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .padding(10.dp)
    ) {
        // Main Trackpad Area + Kinetic Scroll Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Main Touch Surface Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF111317))
                    .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                    .pointerInteropFilter { event ->
                        val pointerCount = event.pointerCount

                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                lastX = event.x
                                lastY = event.y
                                touchDownX = event.x
                                touchDownY = event.y
                                touchDownTime = System.currentTimeMillis()
                                hasMovedSignificantly = false

                                touchPoints.clear()
                                touchPoints.add(TouchPoint(0, event.x, event.y))
                                triggerHapticFeedback(context, 0)
                                true
                            }

                            MotionEvent.ACTION_POINTER_DOWN -> {
                                touchPoints.clear()
                                for (i in 0 until pointerCount) {
                                    touchPoints.add(TouchPoint(event.getPointerId(i), event.getX(i), event.getY(i)))
                                }
                                if (pointerCount == 2) {
                                    lastTwoFingerY = (event.getY(0) + event.getY(1)) / 2f
                                }
                                true
                            }

                            MotionEvent.ACTION_MOVE -> {
                                touchPoints.clear()
                                for (i in 0 until pointerCount) {
                                    touchPoints.add(TouchPoint(event.getPointerId(i), event.getX(i), event.getY(i)))
                                }

                                if (pointerCount == 1) {
                                    val dx = (event.x - lastX) * config.trackpadSensitivity * 1.5f
                                    val dy = (event.y - lastY) * config.trackpadSensitivity * 1.5f

                                    val distFromStart = sqrt((event.x - touchDownX) * (event.x - touchDownX) + (event.y - touchDownY) * (event.y - touchDownY))
                                    if (distFromStart > 8f) {
                                        hasMovedSignificantly = true
                                    }

                                    if (abs(dx) > 0.05f || abs(dy) > 0.05f) {
                                        onMove(
                                            if (config.invertX) -dx else dx,
                                            if (config.invertY) -dy else dy
                                        )
                                    }
                                    lastX = event.x
                                    lastY = event.y
                                } else if (pointerCount == 2) {
                                    hasMovedSignificantly = true
                                    val currentTwoY = (event.getY(0) + event.getY(1)) / 2f
                                    val scrollDelta = (currentTwoY - lastTwoFingerY) * 0.4f * config.scrollSensitivity
                                    if (abs(scrollDelta) > 0.1f) {
                                        onScroll(0f, scrollDelta)
                                        lastTwoFingerY = currentTwoY
                                    }
                                }
                                true
                            }

                            MotionEvent.ACTION_POINTER_UP -> {
                                touchPoints.clear()
                                true
                            }

                            MotionEvent.ACTION_UP -> {
                                val pressDuration = System.currentTimeMillis() - touchDownTime
                                if (!hasMovedSignificantly && pressDuration < 280) {
                                    triggerHapticFeedback(context, 1)
                                    onButton(MouseButton.LEFT, ButtonState.CLICK)
                                }
                                touchPoints.clear()
                                true
                            }

                            MotionEvent.ACTION_CANCEL -> {
                                touchPoints.clear()
                                true
                            }

                            else -> false
                        }
                    }
            ) {
                // Background Trackpad Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle dot grid
                    val step = 36.dp.toPx()
                    var px = step
                    while (px < w) {
                        var py = step
                        while (py < h) {
                            drawCircle(
                                color = Color(0xFF262930).copy(alpha = 0.5f),
                                radius = 1.dp.toPx(),
                                center = Offset(px, py)
                            )
                            py += step
                        }
                        px += step
                    }

                    // Render active touch rings
                    for (tp in touchPoints) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(AccentSky.copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(tp.x, tp.y),
                                radius = 40.dp.toPx()
                            ),
                            radius = 40.dp.toPx(),
                            center = Offset(tp.x, tp.y)
                        )
                        drawCircle(
                            color = AccentSky,
                            radius = 18.dp.toPx(),
                            center = Offset(tp.x, tp.y),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                if (touchPoints.isEmpty()) {
                    Text(
                        text = "TOUCHPAD DE PRECISIÓN\n1 Dedo: Puntero & Clic • 2 Dedos: Scroll",
                        color = TextMuted.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Dedicated Kinetic Scroll Gutter
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BackgroundCard)
                    .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val scrollSpeed = -(dragAmount.y * 0.35f * config.scrollSensitivity)
                            if (abs(scrollSpeed) > 0.05f) {
                                triggerHapticFeedback(context, 0)
                                onScroll(0f, scrollSpeed)
                            }
                        }
                    }
            ) {
                // Top highlight hairline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, AccentSky.copy(alpha = 0.3f), Color.Transparent)
                            )
                        )
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    var ty = 20.dp.toPx()
                    while (ty < h - 20.dp.toPx()) {
                        drawLine(
                            color = AccentSky.copy(alpha = 0.3f),
                            start = Offset(w * 0.3f, ty),
                            end = Offset(w * 0.7f, ty),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        ty += 14.dp.toPx()
                    }
                }

                Text(
                    text = "SCROLL",
                    color = AccentSky,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big Pill Mouse Click Buttons (rounded-[32px] from Immersive UI)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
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
                                onButton(MouseButton.LEFT, ButtonState.DOWN)
                                tryAwaitRelease()
                                onButton(MouseButton.LEFT, ButtonState.UP)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Top highlight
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

            Spacer(modifier = Modifier.width(8.dp))

            // Middle Click Pill
            Box(
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(32.dp))
                    .background(BackgroundCard)
                    .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                triggerHapticFeedback(context, 1)
                                onButton(MouseButton.MIDDLE, ButtonState.DOWN)
                                tryAwaitRelease()
                                onButton(MouseButton.MIDDLE, ButtonState.UP)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Middle",
                    color = TextMuted,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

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
                                onButton(MouseButton.RIGHT, ButtonState.DOWN)
                                tryAwaitRelease()
                                onButton(MouseButton.RIGHT, ButtonState.UP)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Top highlight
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
    }
}
