package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.data.api.SecretAlert
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.SecretsViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretsScreen(
    viewModel: SecretsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var repo by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secret Scanning", color = OnBackground, fontWeight = FontWeight.SemiBold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = repo,
                    onValueChange = { repo = it },
                    label = { Text("owner/repo") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sentryTextFieldColors()
                )
                Button(
                    onClick = { if (repo.isNotBlank()) viewModel.scan(repo.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                    enabled = state !is UiState.Loading,
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Scan")
                }
            }

            when (val s = state) {
                is UiState.Loading -> CenteredLoading()
                is UiState.Error -> CenteredError(s.message) { viewModel.scan(repo.trim()) }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        CenteredEmpty("No leaked secrets found")
                    } else {
                        Text("${s.data.size} secret(s) found", color = SeverityCritical, fontWeight = FontWeight.SemiBold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(s.data) { alert -> SecretCard(alert) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun SecretCard(alert: SecretAlert) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SeverityBadge(alert.severity ?: "CRITICAL")
                alert.timestamp?.let {
                    Text(it.take(10), fontSize = 11.sp, color = OnSurfaceVariant)
                }
            }
            Text(
                text = alert.title ?: "Unknown secret type",
                fontWeight = FontWeight.SemiBold,
                color = OnBackground,
                fontSize = 14.sp
            )
            if (!alert.description.isNullOrBlank()) {
                Text(text = alert.description, color = OnSurfaceVariant, fontSize = 12.sp, maxLines = 2)
            }
        }
    }
}
