package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.data.api.IpCheckResponse
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.IpCheckViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpCheckScreen(
    viewModel: IpCheckViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var ip by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IP Checker", color = OnBackground, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface)
            )
        },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it },
                    label = { Text("IP Address") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sentryTextFieldColors()
                )
                Button(
                    onClick = { if (ip.isNotBlank()) viewModel.check(ip.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                    enabled = state !is UiState.Loading,
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Check")
                }
            }

            when (val s = state) {
                is UiState.Loading -> CenteredLoading()
                is UiState.Error -> CenteredError(s.message) { viewModel.check(ip.trim()) }
                is UiState.Success -> IpResultCard(s.data)
                else -> {}
            }
        }
    }
}

@Composable
private fun IpResultCard(result: IpCheckResponse) {
    val score = result.abuse_score ?: 0
    val threatColor = when {
        score >= 80 -> SeverityCritical
        score >= 50 -> SeverityHigh
        score >= 20 -> SeverityMedium
        else -> SeverityLow
    }
    val threatLabel = when {
        score >= 80 -> "CRITICAL THREAT"
        score >= 50 -> "HIGH RISK"
        score >= 20 -> "SUSPICIOUS"
        else -> "CLEAN"
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    result.ip ?: "Unknown IP",
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    fontSize = 18.sp
                )
                Box(
                    modifier = Modifier
                        .background(threatColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(threatLabel, color = threatColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Abuse score bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Abuse Score", color = OnSurfaceVariant, fontSize = 13.sp)
                    Text("$score / 100", color = threatColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = threatColor,
                    trackColor = SurfaceVariant
                )
            }

            HorizontalDivider(color = Divider)

            IpInfoRow("Country", result.country ?: "Unknown")
            IpInfoRow("ISP", result.isp ?: "Unknown")
            IpInfoRow("Total Reports", "${result.total_reports ?: 0}")
        }
    }
}

@Composable
private fun IpInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = OnSurfaceVariant, fontSize = 13.sp)
        Text(value, color = OnBackground, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
