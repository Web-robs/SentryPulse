package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SeverityChip(severity: String, modifier: Modifier = Modifier) {
    val color = chipColor(severity)
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = severity.uppercase(),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        )
    }
}

fun chipColor(severity: String): Color = when (severity.uppercase()) {
    "CRITICAL" -> Color(0xFFEF4444)
    "HIGH"     -> Color(0xFFFB923C)
    "MEDIUM"   -> Color(0xFFFACC15)
    "LOW"      -> Color(0xFF60A5FA)
    "CLEAN"    -> Color(0xFF4ADE80)
    else       -> Color(0xFF9E9E9E)
}
