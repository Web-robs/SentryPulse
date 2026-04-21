package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ScanProgressCard(
    target: String,
    scanLogs: List<String>,
    modifier: Modifier = Modifier
) {
    var targetProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "progress"
    )
    val displayedLogs = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        for (i in 1..9) {
            delay(400L)
            targetProgress = i * 0.1f
        }
    }
    LaunchedEffect(Unit) {
        for ((i, log) in scanLogs.withIndex()) {
            delay(if (i == 0) 300L else 700L)
            displayedLogs.add(log)
        }
    }

    val progressPct = (animatedProgress * 100).toInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = Color(0x14FFFFFF),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = Color(0xFFEF4444),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "$progressPct%",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF4444),
                fontFamily = FontFamily.Monospace
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Scanning in progress",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF0F0F0)
            )
            if (target.isNotBlank()) {
                Text(
                    text = target,
                    fontSize = 11.sp,
                    color = Color(0x80FFFFFF),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        if (displayedLogs.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x73000000), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                    .padding(12.dp)
                    .heightIn(max = 180.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                displayedLogs.forEachIndexed { index, log ->
                    val isLast = index == displayedLogs.lastIndex
                    val (prefix, color) = when {
                        log.startsWith("✓") -> "✓" to Color(0xE64ADE80)
                        isLast -> "›" to Color(0xFFEF4444)
                        else -> "·" to Color(0x4DFFFFFF)
                    }
                    val displayText = if (log.startsWith("✓") || log.startsWith("›") || log.startsWith("·"))
                        log else "$prefix $log"
                    Text(
                        text = displayText,
                        fontSize = 10.sp,
                        color = color,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
