package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.data.local.AlertEntity
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.AlertsViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    viewModel: AlertsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerts", color = OnBackground, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.refresh() }) {
                        Text("Refresh", color = Primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface)
            )
        },
        containerColor = Background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is UiState.Loading -> CenteredLoading()
                is UiState.Error -> CenteredError(s.message) { viewModel.refresh() }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        CenteredEmpty("No alerts found")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(s.data) { alert ->
                                AlertCard(alert = alert)
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun AlertCard(alert: AlertEntity) {
    val severityColor = severityColor(alert.severity)

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(severityColor, RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
            )
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeverityBadge(alert.severity)
                    Text(
                        text = alert.source,
                        fontSize = 11.sp,
                        color = OnSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = alert.title,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground,
                    fontSize = 14.sp
                )
                if (!alert.description.isNullOrBlank()) {
                    Text(
                        text = alert.description,
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }
                alert.timestamp?.let {
                    Text(text = it.take(10), fontSize = 11.sp, color = OnSurfaceVariant)
                }
            }
        }
    }
}

// ── Shared composables ────────────────────────────────────────────────────────

@Composable
fun SeverityBadge(severity: String) {
    val color = severityColor(severity)
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = severity, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

fun severityColor(severity: String): Color = when (severity.uppercase()) {
    "CRITICAL" -> SeverityCritical
    "HIGH" -> SeverityHigh
    "MEDIUM" -> SeverityMedium
    "LOW" -> SeverityLow
    else -> SeverityUnknown
}

@Composable
fun CenteredLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Primary)
    }
}

@Composable
fun CenteredError(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message, color = SeverityCritical, fontSize = 14.sp)
            TextButton(onClick = onRetry) { Text("Retry", color = Primary) }
        }
    }
}

@Composable
fun CenteredEmpty(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = OnSurfaceVariant, fontSize = 14.sp)
    }
}
