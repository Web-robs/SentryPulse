package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentrypulse_front.ui.theme.JetBrainsMono

data class AlertRowData(
    val title: String,
    val severity: ScanSeverity,
    val source: String,
    val time: String,
    val detail: String? = null
)

@Composable
fun AlertRow(
    data: AlertRowData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (data.severity) {
        ScanSeverity.CRITICAL -> Color(0xFFEF4444)
        ScanSeverity.HIGH     -> Color(0xFFFB923C)
        ScanSeverity.MEDIUM   -> Color(0xFFFACC15)
        ScanSeverity.CLEAN    -> Color(0xFF4ADE80)
        ScanSeverity.SCANNING -> Color(0xFF60A5FA)
    }

    val severityLabel = when (data.severity) {
        ScanSeverity.CRITICAL -> "CRITICAL"
        ScanSeverity.HIGH     -> "HIGH"
        ScanSeverity.MEDIUM   -> "MEDIUM"
        ScanSeverity.CLEAN    -> "CLEAN"
        ScanSeverity.SCANNING -> "SCANNING"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x06FFFFFF))
            .border(1.dp, Color(0x0FFFFFFF), RoundedCornerShape(12.dp))
            // Left severity bar drawn via drawBehind
            .drawBehind {
                drawRect(
                    color = accentColor,
                    topLeft = Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height)
                )
            }
            .clip(RoundedCornerShape(12.dp)) // re-clip to hide overflow of the left bar
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Icon tile
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
        }

        // Text block
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = data.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Meta line
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = severityLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = accentColor
                )
                Text("·", fontSize = 11.sp, color = Color(0x59FFFFFF))
                Text(
                    text = data.source,
                    fontSize = 11.sp,
                    color = Color(0x59FFFFFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text("·", fontSize = 11.sp, color = Color(0x59FFFFFF))
                Text(
                    text = data.time,
                    fontSize = 11.sp,
                    color = Color(0x59FFFFFF)
                )
            }
            // Optional detail chip
            if (data.detail != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x59000000))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = data.detail,
                        fontSize = 11.sp,
                        fontFamily = JetBrainsMono,
                        color = Color(0x8CFFFFFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color(0x40FFFFFF),
            modifier = Modifier.size(16.dp)
        )
    }
}
