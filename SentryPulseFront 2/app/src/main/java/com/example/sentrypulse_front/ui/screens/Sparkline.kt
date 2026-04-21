package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun Sparkline(
    data: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (data.size < 2) return

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minV = data.min()
        val maxV = data.max()
        val range = (maxV - minV).coerceAtLeast(0.001f)

        fun xAt(i: Int) = i / (data.size - 1).toFloat() * w
        fun yAt(v: Float) = h - ((v - minV) / range) * h * 0.85f - h * 0.075f

        val path = Path().apply {
            moveTo(xAt(0), yAt(data[0]))
            for (i in 1 until data.size) {
                val cx = (xAt(i - 1) + xAt(i)) / 2f
                cubicTo(cx, yAt(data[i - 1]), cx, yAt(data[i]), xAt(i), yAt(data[i]))
            }
        }

        drawPath(path, color = color, style = Stroke(width = 1.5f))
    }
}
