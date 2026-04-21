package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentrypulse_front.ui.theme.JetBrainsMono

data class ScanCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val count: String,
    val countLabel: String,
    val severity: ScanSeverity,
    val sparklineData: List<Float> = listOf(1f, 3f, 2f, 5f, 4f, 6f, 5f, 8f)
)

@Composable
fun ScanCard(
    data: ScanCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "cardScale")

    val accentColor = when (data.severity) {
        ScanSeverity.CRITICAL -> Color(0xFFEF4444)
        ScanSeverity.HIGH     -> Color(0xFFFB923C)
        ScanSeverity.MEDIUM   -> Color(0xFFFACC15)
        ScanSeverity.CLEAN    -> Color(0xFF4ADE80)
        ScanSeverity.SCANNING -> Color(0xFF60A5FA)
    }

    val countColor = when (data.severity) {
        ScanSeverity.CRITICAL -> Color(0xFFEF4444)
        ScanSeverity.CLEAN    -> Color(0xFF4ADE80)
        else                  -> Color.White
    }

    val sparkColor = when (data.severity) {
        ScanSeverity.CRITICAL -> Color(0xFFEF4444)
        else                  -> Color(0x59FFFFFF)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x0AFFFFFF), Color(0x03FFFFFF))
                )
            )
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .padding(14.dp)
    ) {
        // Corner blur accent glow behind icon area
        Box(
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.TopStart)
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent)
                    )
                )
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Icon tile + severity pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Icon tile
                val iconBg = if (data.severity == ScanSeverity.CRITICAL)
                    Color(0x1FEF4444) else Color(0x14FFFFFF)
                val iconBorder = if (data.severity == ScanSeverity.CRITICAL)
                    Color(0x4DEF4444) else Color(0x14FFFFFF)
                val iconTint = if (data.severity == ScanSeverity.CRITICAL)
                    Color(0xFFEF4444) else Color(0x8CFFFFFF)

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg)
                        .border(1.dp, iconBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                SeverityPill(severity = data.severity)
            }

            // Title + subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = data.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = data.subtitle,
                    fontSize = 11.sp,
                    color = Color(0x73FFFFFF)
                )
            }

            // Count + sparkline row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = data.count,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        color = countColor
                    )
                    Text(
                        text = data.countLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0x59FFFFFF),
                        letterSpacing = 0.6.sp
                    )
                }

                Sparkline(
                    data = data.sparklineData,
                    color = sparkColor,
                    modifier = Modifier
                        .width(60.dp)
                        .height(20.dp)
                )
            }
        }
    }
}
