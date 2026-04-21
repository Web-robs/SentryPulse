package com.example.sentrypulse_front.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.viewmodel.SecretsViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun SecretScanScreen(
    viewModel: SecretsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val config = ModuleConfigs.secretScanning
    val vmState by viewModel.state.collectAsState()
    val scanStartMs = remember { mutableLongStateOf(0L) }

    val fieldValues = remember { mutableStateMapOf<String, String>() }
    val toggleValues = remember {
        mutableStateMapOf(*config.options.map { it.key to it.defaultOn }.toTypedArray())
    }

    val screenState: ScanScreenState = when (val s = vmState) {
        is UiState.Idle -> ScanScreenState.Idle
        is UiState.Loading -> ScanScreenState.Scanning
        is UiState.Success -> ScanScreenState.Done(
            findings = s.data.map { alert ->
                Finding(
                    id = alert.source ?: "",
                    title = alert.title ?: "Exposed secret",
                    severity = alert.severity ?: "CRITICAL",
                    meta = alert.description ?: "",
                    source = "github"
                )
            },
            target = (fieldValues["repo"] ?: "").trim(),
            durationMs = System.currentTimeMillis() - scanStartMs.longValue
        )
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
                    viewModel.scan(repo)
                }
            },
            onBack = onBack
        )
        is ScanScreenState.Scanning -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["repo"] ?: "").trim(),
            onCancel = { /* SecretsViewModel has no reset; just navigate back */ onBack() },
            onBack = onBack
        )
        is ScanScreenState.Done -> ModuleResultsScreen(
            config = config,
            state = screenState,
            onRescan = { onBack() },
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
