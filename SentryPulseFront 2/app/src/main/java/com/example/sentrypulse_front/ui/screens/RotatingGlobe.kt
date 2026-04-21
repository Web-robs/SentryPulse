package com.example.sentrypulse_front.ui.screens

import android.graphics.RectF
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RotatingGlobe(
    modifier: Modifier = Modifier,
    globeSize: Dp = 260.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "globe")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globeAngle"
    )

    Canvas(modifier = modifier.size(globeSize)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val R = size.width / 2f * 0.88f

        // Atmosphere radial glow (fades to transparent at ~70%)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color(0x40EF4444),
                0.7f to Color(0x00000000),
                center = Offset(cx, cy),
                radius = R * 1.4f
            ),
            radius = R * 1.4f,
            center = Offset(cx, cy)
        )

        // Sphere outline
        drawCircle(
            color = Color(0xFFEF4444),
            radius = R,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Static latitude rings at ±{18, 36, 54, 72} degrees
        val latDegrees = listOf(18f, 36f, 54f, 72f)
        for (deg in latDegrees) {
            val theta = Math.toRadians(deg.toDouble()).toFloat()
            val cosT = cos(theta)
            val sinT = sin(theta)
            for (sign in listOf(-1f, 1f)) {
                val yCenter = cy + sign * R * sinT
                val rx = R * cosT
                val ry = rx * 0.28f
                drawOval(
                    color = Color(0xB3DC2626), // #DC2626 at 70% opacity
                    topLeft = Offset(cx - rx, yCenter - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
        }

        // Equator ring
        val eqRy = R * 0.28f
        drawOval(
            color = Color(0xFFFF3333),
            topLeft = Offset(cx - R, cy - eqRy),
            size = Size(R * 2f, eqRy * 2f),
            style = Stroke(width = 1.dp.toPx())
        )

        // 8 animated meridians — gradient via native canvas paint
        val nativeCanvas = drawContext.canvas.nativeCanvas
        val meridianStrokeWidth = 0.9.dp.toPx()

        for (i in 0 until 8) {
            val phase = (i * PI / 4).toFloat()
            val rx = R * cos(angle + phase)
            val absRx = abs(rx)
            if (absRx < 1f) continue

            val gradPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = meridianStrokeWidth
                shader = android.graphics.LinearGradient(
                    cx, cy - R,
                    cx, cy + R,
                    intArrayOf(
                        android.graphics.Color.argb(51, 255, 68, 68),   // 20% #FF4444
                        android.graphics.Color.argb(255, 255, 34, 34),  // 100% #FF2222
                        android.graphics.Color.argb(51, 255, 68, 68)    // 20% #FF4444
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            nativeCanvas.drawOval(
                RectF(cx - absRx, cy - R, cx + absRx, cy + R),
                gradPaint
            )
        }

        // Pole dots
        val poleR = 3.dp.toPx()
        drawCircle(color = Color(0xFFFF5555), radius = poleR, center = Offset(cx, cy - R))
        drawCircle(color = Color(0xFFFF5555), radius = poleR, center = Offset(cx, cy + R))
    }
}
