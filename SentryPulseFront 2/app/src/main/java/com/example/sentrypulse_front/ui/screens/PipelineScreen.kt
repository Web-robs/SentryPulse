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
import com.example.sentrypulse_front.data.api.WorkflowRun
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.PipelineViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PipelineScreen(
    viewModel: PipelineViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var repo by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CI/CD Pipeline", color = OnBackground, fontWeight = FontWeight.SemiBold) },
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
                    onClick = { if (repo.isNotBlank()) viewModel.check(repo.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                    enabled = state !is UiState.Loading,
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Check")
                }
            }

            when (val s = state) {
                is UiState.Loading -> CenteredLoading()
                is UiState.Error -> CenteredError(s.message) { viewModel.check(repo.trim()) }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        CenteredEmpty("No workflow runs found")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(s.data) { run -> WorkflowRunCard(run) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun WorkflowRunCard(run: WorkflowRun) {
    val conclusionColor = conclusionColor(run.conclusion)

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
                    .background(conclusionColor, RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = run.name ?: "Workflow",
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackground,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(run.conclusion ?: run.status ?: "unknown", conclusionColor)
                }
                run.created_at?.let {
                    Text(it.take(10), fontSize = 11.sp, color = OnSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = label.uppercase(), color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

private fun conclusionColor(conclusion: String?): Color = when (conclusion?.lowercase()) {
    "success" -> StatusSuccess
    "failure" -> StatusFailure
    "cancelled", "skipped" -> SeverityUnknown
    "in_progress" -> StatusRunning
    else -> StatusPending
}
