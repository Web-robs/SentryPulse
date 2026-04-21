package com.example.sentrypulse_front.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.data.api.DockerVulnerability
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.DockerViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DockerScreen(
    viewModel: DockerViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var image by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Docker Scanner", color = OnBackground, fontWeight = FontWeight.SemiBold) },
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
                    value = image,
                    onValueChange = { image = it },
                    label = { Text("Image (e.g. nginx:latest)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sentryTextFieldColors()
                )
                Button(
                    onClick = { if (image.isNotBlank()) viewModel.scan(image.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                    enabled = state !is UiState.Loading,
                    modifier = Modifier.height(56.dp)
                ) {
                    if (state is UiState.Loading) {
                        CircularProgressIndicator(color = OnPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Scan")
                    }
                }
            }

            Text(
                "Note: Docker scan may take up to 2 minutes",
                fontSize = 11.sp,
                color = OnSurfaceVariant
            )

            when (val s = state) {
                is UiState.Error -> CenteredError(s.message) { viewModel.scan(image.trim()) }
                is UiState.Success -> {
                    val result = s.data
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Image: ${result.image}",
                            color = OnSurfaceVariant,
                            fontSize = 12.sp
                        )
                        Text(
                            "${result.total} vulnerability(s)",
                            color = if ((result.total ?: 0) > 0) SeverityHigh else StatusSuccess,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    val vulns = result.vulnerabilities ?: emptyList()
                    if (vulns.isEmpty()) {
                        CenteredEmpty("No vulnerabilities found")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(vulns) { vuln -> DockerVulnCard(vuln) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun DockerVulnCard(vuln: DockerVulnerability) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverityBadge(vuln.severity ?: "UNKNOWN")
                Text(vuln.vulnerability_id ?: "", fontSize = 11.sp, color = Primary)
            }
            Text(
                text = vuln.package_name ?: "Unknown package",
                fontWeight = FontWeight.SemiBold,
                color = OnBackground,
                fontSize = 14.sp
            )
            if (!vuln.title.isNullOrBlank()) {
                Text(vuln.title, color = OnSurfaceVariant, fontSize = 12.sp, maxLines = 2)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!vuln.installed_version.isNullOrBlank()) {
                    Text("Current: ${vuln.installed_version}", fontSize = 11.sp, color = OnSurfaceVariant)
                }
                if (!vuln.fixed_version.isNullOrBlank()) {
                    Text("Fixed: ${vuln.fixed_version}", fontSize = 11.sp, color = StatusSuccess)
                }
            }
        }
    }
}
