package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
fun FindingRow(finding: Finding, modifier: Modifier = Modifier) {
    val severityColor = chipColor(finding.severity)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Color(0x07FFFFFF), RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(
                    severityColor,
                    RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp)
                )
        )

        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeverityChip(finding.severity)
                if (finding.id.isNotBlank()) {
                    Text(
                        text = finding.id,
                        fontSize = 11.sp,
                        color = Color(0xFFEF4444),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                text = finding.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF0F0F0)
            )

            if (finding.meta.isNotBlank()) {
                Text(
                    text = finding.meta,
                    fontSize = 11.sp,
                    color = Color(0x80FFFFFF),
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }

            if (!finding.snippet.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .background(Color(0x14FFFFFF), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = finding.snippet,
                        fontSize = 10.sp,
                        color = Color(0xFF4ADE80),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
