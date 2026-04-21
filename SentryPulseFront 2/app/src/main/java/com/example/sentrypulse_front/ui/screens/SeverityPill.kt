package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ScanSeverity { CRITICAL, HIGH, MEDIUM, CLEAN, SCANNING }

@Composable
fun SeverityPill(
    severity: ScanSeverity,
    modifier: Modifier = Modifier
) {
    val (label, textColor, bgColor, borderColor) = when (severity) {
        ScanSeverity.CRITICAL  -> Quadruple("CRITICAL",  Color(0xFFEF4444), Color(0x1FEF4444), Color(0x4DEF4444))
        ScanSeverity.HIGH      -> Quadruple("HIGH",      Color(0xFFFB923C), Color(0x1FFB923C), Color(0x4DFB923C))
        ScanSeverity.MEDIUM    -> Quadruple("MEDIUM",    Color(0xFFFACC15), Color(0x1FFACC15), Color(0x4DFACC15))
        ScanSeverity.CLEAN     -> Quadruple("CLEAN",     Color(0xFF4ADE80), Color(0x1F4ADE80), Color(0x4D4ADE80))
        ScanSeverity.SCANNING  -> Quadruple("SCANNING",  Color(0xFF60A5FA), Color(0x1F60A5FA), Color(0x4D60A5FA))
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(100.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (severity == ScanSeverity.SCANNING) {
            PulsingDot(color = textColor, size = 5.dp)
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun PulsingDot(color: Color, size: androidx.compose.ui.unit.Dp = 6.dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "dot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
private operator fun <A, B, C, D> Quadruple<A, B, C, D>.component1() = a
private operator fun <A, B, C, D> Quadruple<A, B, C, D>.component2() = b
private operator fun <A, B, C, D> Quadruple<A, B, C, D>.component3() = c
private operator fun <A, B, C, D> Quadruple<A, B, C, D>.component4() = d
