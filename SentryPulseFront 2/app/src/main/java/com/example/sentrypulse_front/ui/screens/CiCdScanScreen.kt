package com.example.sentrypulse_front.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.viewmodel.PipelineViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun CiCdScanScreen(
    viewModel: PipelineViewModel = viewModel(),
    onBack: () -> Unit
) {
    val config = ModuleConfigs.ciCdHealth
    val vmState by viewModel.state.collectAsState()
    val scanStartMs = remember { mutableLongStateOf(0L) }

    val fieldValues = remember { mutableStateMapOf<String, String>() }
    val toggleValues = remember {
        mutableStateMapOf(*config.options.map { it.key to it.defaultOn }.toTypedArray())
    }

    val screenState: ScanScreenState = when (val s = vmState) {
        is UiState.Idle -> ScanScreenState.Idle
        is UiState.Loading -> ScanScreenState.Scanning
        is UiState.Success -> {
            val runs = s.data
            val findings = runs.mapNotNull { run ->
                val conclusion = run.conclusion?.lowercase()
                val status = run.status?.lowercase()
                val severity = when {
                    conclusion == "failure" -> "HIGH"
                    conclusion == "timed_out" -> "CRITICAL"
                    status == "in_progress" -> "LOW"
                    else -> return@mapNotNull null
                }
                Finding(
                    id = run.id?.toString() ?: "",
                    title = run.name ?: "Workflow run",
                    severity = severity,
                    meta = "${run.status ?: ""} · ${run.conclusion ?: "—"} · ${run.created_at?.take(10) ?: ""}",
                    source = "github-actions"
                )
            }
            ScanScreenState.Done(
                findings = findings,
                target = (fieldValues["repo"] ?: "").trim(),
                durationMs = System.currentTimeMillis() - scanStartMs.longValue
            )
        }
        is UiState.Error -> ScanScreenState.Error(s.message)
    }

    when (screenState) {
        is ScanScreenState.Idle -> ModuleInputScreen(
            config = config,
            fieldValues = fieldValues,
            onFieldChange = { k, v -> fieldValues[k] = v },
            toggleValues = toggleValues,
            onToggleChange = { k, v -> toggleValues[k] = v },
            onScan = {
                val repo = (fieldValues["repo"] ?: "").trim()
                if (repo.isNotBlank()) {
                    scanStartMs.longValue = System.currentTimeMillis()
                    viewModel.check(repo)
                }
            },
            onBack = onBack
        )
        is ScanScreenState.Scanning -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["repo"] ?: "").trim(),
            onCancel = onBack,
            onBack = onBack
        )
        is ScanScreenState.Done -> ModuleResultsScreen(
            config = config,
            state = screenState,
            onRescan = onBack,
            onBack = onBack
        )
        is ScanScreenState.Error -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["repo"] ?: "").trim(),
            error = screenState.message,
            onCancel = onBack,
            onBack = onBack
        )
    }
}
