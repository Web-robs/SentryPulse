package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentrypulse_front.ui.theme.JetBrainsMono

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    onSettings: () -> Unit
) {
    // ── preserved navigation callbacks ──────────────────────────────────────
    var selectedTab by remember { mutableIntStateOf(0) }

    // Static summary data (home screen overview; live data lives in module screens)
    val scanCards = listOf(
        ScanCardData(
            title = "Secret Scanning",
            subtitle = "GitHub · 4 repos",
            icon = Icons.Outlined.Key,
            count = "2",
            countLabel = "LEAKED KEYS",
            severity = ScanSeverity.CRITICAL,
            sparklineData = listOf(0f, 1f, 0f, 2f, 1f, 2f, 3f, 2f)
        ),
        ScanCardData(
            title = "Dependency CVEs",
            subtitle = "OSV.dev · package.json",
            icon = Icons.Outlined.Shield,
            count = "17",
            countLabel = "VULNS FOUND",
            severity = ScanSeverity.HIGH,
            sparklineData = listOf(5f, 8f, 10f, 12f, 14f, 15f, 16f, 17f)
        ),
        ScanCardData(
            title = "CI / CD Health",
            subtitle = "GitHub Actions",
            icon = Icons.Outlined.Refresh,
            count = "1",
            countLabel = "FAILED RUN",
            severity = ScanSeverity.MEDIUM,
            sparklineData = listOf(0f, 0f, 1f, 0f, 0f, 1f, 0f, 1f)
        ),
        ScanCardData(
            title = "Docker Images",
            subtitle = "Trivy · 3 images",
            icon = Icons.Outlined.Layers,
            count = "0",
            countLabel = "ALL CLEAN",
            severity = ScanSeverity.CLEAN,
            sparklineData = listOf(3f, 2f, 2f, 1f, 1f, 0f, 0f, 0f)
        )
    )

    val alertRows = listOf(
        AlertRowData(
            title = "AWS_ACCESS_KEY leaked in public commit",
            severity = ScanSeverity.CRITICAL,
            source = "sentrypulse/api",
            time = "2m ago",
            detail = "AKIA••••••••7XBQ · .env.example:12"
        ),
        AlertRowData(
            title = "CVE-2024-21538 — cross-spawn ReDoS",
            severity = ScanSeverity.HIGH,
            source = "package-lock.json",
            time = "18m ago",
            detail = "cross-spawn < 7.0.5 · CVSS 7.5"
        ),
        AlertRowData(
            title = "Malicious IP hit /api/auth (47 attempts)",
            severity = ScanSeverity.HIGH,
            source = "AbuseIPDB",
            time = "1h ago",
            detail = "185.220.101.42"
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
    ) {
        // Globe top-right (same composable as login)
        RotatingGlobe(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-20).dp),
            globeSize = 64.dp
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                SentryBottomNav(
                    selectedIndex = selectedTab,
                    onTabSelected = { idx ->
                        selectedTab = idx
                        when (idx) {
                            2 -> onNavigate("alerts")
                            3 -> onSettings()
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── 1. Header ────────────────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SocLiveLabel()
                        Text(
                            text = "Welcome back, Admin",
                            fontSize = 13.sp,
                            color = Color(0x80FFFFFF)
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color(0xFFEF4444))) { append("3") }
                                append(" threats need your attention")
                            },
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp,
                            color = Color.White
                        )
                    }
                }

                // ── 2. Threat summary strip ──────────────────────────────────
                item {
                    ThreatSummaryStrip(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                // ── 3. Section header ────────────────────────────────────────
                item {
                    SectionHeader(
                        title = "SECURITY MODULES",
                        action = "+ Add source",
                        onAction = {},
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // ── 4. 2×2 scan card grid ────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ScanCard(
                                data = scanCards[0],
                                onClick = { onNavigate("scan/secret") },
                                modifier = Modifier.weight(1f)
                            )
                            ScanCard(
                                data = scanCards[1],
                                onClick = { onNavigate("scan/cve") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ScanCard(
                                data = scanCards[2],
                                onClick = { onNavigate("scan/cicd") },
                                modifier = Modifier.weight(1f)
                            )
                            ScanCard(
                                data = scanCards[3],
                                onClick = { onNavigate("scan/docker") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ── 5. Featured IP monitor card ──────────────────────────────
                item {
                    IpMonitorCard(
                        onClick = { onNavigate("scan/ip") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                // ── 6. Recent alerts section ─────────────────────────────────
                item {
                    SectionHeader(
                        title = "RECENT ALERTS",
                        action = "View all →",
                        onAction = { onNavigate("alerts") },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                items(alertRows.size) { idx ->
                    AlertRow(
                        data = alertRows[idx],
                        onClick = { onNavigate("alerts") },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

// ── SOC LIVE label with pulsing dot ─────────────────────────────────────────

@Composable
private fun SocLiveLabel() {
    val infiniteTransition = rememberInfiniteTransition(label = "socDot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    val dotScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFEF4444).copy(alpha = dotAlpha))
        )
        Text(
            text = "SOC · LIVE",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFEF4444),
            letterSpacing = 2.sp
        )
    }
}

// ── Threat summary strip ─────────────────────────────────────────────────────

@Composable
private fun ThreatSummaryStrip(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0x26EF4444), Color(0x147F1D1D))
                )
            )
            .border(1.dp, Color(0x40EF4444), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryStat("2",  "CRITICAL", Color(0xFFEF4444))
            SummaryStat("17", "HIGH",     Color(0xFFFB923C))
            SummaryStat("1",  "MEDIUM",   Color(0xFFFACC15))
            SummaryStat("12", "RESOLVED", Color(0xFF4ADE80))
        }
    }
}

// ── Section header ──────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(
    title: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0x8CFFFFFF),
            letterSpacing = 1.5.sp
        )
        Text(
            text = action,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFEF4444),
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onAction
            )
        )
    }
}

// ── Malicious IP Monitor featured card ──────────────────────────────────────

@Composable
private fun IpMonitorCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0x14EF4444), Color(0x05FFFFFF))
                )
            )
            .border(1.dp, Color(0x2DEF4444), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        // Small decorative globe behind right side
        RotatingGlobe(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 20.dp)
                .size(80.dp)
                // 40% opacity overlay
                .then(Modifier.background(Color(0x660A0A0A))),
            globeSize = 80.dp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon tile
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1FEF4444))
                        .border(1.dp, Color(0x4DEF4444), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Language,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Malicious IP Monitor",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        SeverityPill(ScanSeverity.SCANNING)
                    }
                    Text(
                        "AbuseIPDB · live",
                        fontSize = 11.sp,
                        color = Color(0x73FFFFFF)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text(
                                "47",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono,
                                color = Color(0xFFEF4444)
                            )
                            Text(
                                "BLOCKED TODAY",
                                fontSize = 9.sp,
                                color = Color(0x8CFFFFFF),
                                letterSpacing = 0.6.sp
                            )
                        }
                        Column {
                            Text(
                                "3",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono,
                                color = Color(0xFFFB923C)
                            )
                            Text(
                                "COUNTRIES",
                                fontSize = 9.sp,
                                color = Color(0x8CFFFFFF),
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }

            // Current blocked IP chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x33000000))
                    .border(1.dp, Color(0x40EF4444), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "185.220.101.42",
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMono,
                    color = Color(0xFFEF4444)
                )
            }
        }
    }
}
