package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.RemediateViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemediateScreen(
    source: String,
    severity: String,
    title: String,
    description: String,
    viewModel: RemediateViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    DisposableEffect(Unit) {
        onDispose { viewModel.reset() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Remediation", color = OnBackground, fontWeight = FontWeight.SemiBold) },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Alert summary card
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeverityBadge(severity)
                        Text(source, fontSize = 11.sp, color = OnSurfaceVariant)
                    }
                    Text(title, fontWeight = FontWeight.SemiBold, color = OnBackground, fontSize = 15.sp)
                    if (description.isNotBlank()) {
                        Text(description, color = OnSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }

            // Runbook
            when (val s = state) {
                is UiState.Idle -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = { viewModel.remediate(source, severity, title, description) },
                            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text("Generate Runbook with AI", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(color = Primary)
                            Text("Generating remediation runbook...", color = OnSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                }
                is UiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.message, color = SeverityCritical, fontSize = 13.sp)
                        Button(
                            onClick = { viewModel.remediate(source, severity, title, description) },
                            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Try Again")
                        }
                    }
                }
                is UiState.Success -> {
                    Text(
                        "Remediation Runbook",
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                        fontSize = 16.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceVariant, RoundedCornerShape(10.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = s.data,
                            color = OnBackground,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Default
                        )
                    }
                }
            }
        }
    }
}
