package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModuleResultsScreen(
    config: ModuleConfig,
    state: ScanScreenState.Done,
    onRescan: () -> Unit,
    onBack: () -> Unit
) {
    val findings = state.findings
    val severityCounts = listOf("CRITICAL", "HIGH", "MEDIUM", "LOW")
        .map { sev -> sev to findings.count { it.severity.uppercase() == sev } }
        .filter { it.second > 0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .background(Brush.radialGradient(listOf(Color(0x38EF4444), Color.Transparent)))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            ModuleTopBar(config = config, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SummaryBanner(
                        count = findings.size,
                        severityCounts = severityCounts,
                        target = state.target,
                        durationMs = state.durationMs
                    )
                }

                item { GeminiRunbookButton() }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${findings.size} FINDINGS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0x59FFFFFF),
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Filter",
                            fontSize = 12.sp,
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (findings.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No findings — all clear",
                                fontSize = 14.sp,
                                color = Color(0xFF4ADE80)
                            )
                        }
                    }
                } else {
                    items(findings) { finding -> FindingRow(finding) }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = Color(0x59EF4444),
                                spotColor = Color(0x59EF4444)
                            )
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onRescan
                            )
                            .height(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "RE-SCAN",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun SummaryBanner(
    count: Int,
    severityCounts: List<Pair<String, Int>>,
    target: String,
    durationMs: Long
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0x1AEF4444), Color(0x05FFFFFF))),
                RoundedCornerShape(16.dp)
            )
            .border(1.dp, Color(0x38EF4444), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$count",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444),
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "FINDINGS",
                    fontSize = 10.sp,
                    color = Color(0x80FFFFFF),
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                severityCounts.forEach { (sev, cnt) ->
                    SeverityChip(severity = "$cnt $sev")
                }
                if (count == 0) {
                    SeverityChip(severity = "CLEAN")
                }
                Spacer(Modifier.height(4.dp))
                val seconds = if (durationMs > 0) "%.1f".format(durationMs / 1000f) else "—"
                Text(
                    text = "Scanned now · ${seconds}s",
                    fontSize = 10.sp,
                    color = Color(0x59FFFFFF),
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun GeminiRunbookButton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0x2EEF4444), Color(0x0FEF4444))),
                RoundedCornerShape(100.dp)
            )
            .border(1.dp, Color(0x38EF4444), RoundedCornerShape(100.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0x2EEF4444), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Generate Gemini Runbook",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF0F0F0)
            )
            Text(
                text = "Step-by-step remediation for all findings",
                fontSize = 11.sp,
                color = Color(0x80FFFFFF)
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Color(0x59FFFFFF),
            modifier = Modifier.size(16.dp)
        )
    }
}
