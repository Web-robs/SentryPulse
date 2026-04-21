package com.example.sentrypulse_front.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.viewmodel.IpCheckViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun IpMonitorScreen(
    viewModel: IpCheckViewModel = viewModel(),
    onBack: () -> Unit
) {
    val config = ModuleConfigs.ipMonitor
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
            val result = s.data
            val score = result.abuse_score ?: 0
            val threshold = (fieldValues["threshold"]?.trim()?.toIntOrNull()) ?: 75
            val severity = when {
                score >= 80 -> "CRITICAL"
                score >= 50 -> "HIGH"
                score >= 20 -> "MEDIUM"
                else -> "CLEAN"
            }
            val findings = if (score >= threshold) {
                listOf(
                    Finding(
                        id = "ABUSE-${score}",
                        title = result.ip ?: "Unknown IP",
                        severity = severity,
                        meta = "Score $score/100 · ${result.country ?: "Unknown"} · ${result.isp ?: "Unknown ISP"} · ${result.total_reports ?: 0} reports",
                        source = "abuseipdb"
                    )
                )
            } else emptyList()

            ScanScreenState.Done(
                findings = findings,
                target = (fieldValues["ip"] ?: "").trim(),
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
                val ip = (fieldValues["ip"] ?: "").trim()
                if (ip.isNotBlank()) {
                    scanStartMs.longValue = System.currentTimeMillis()
                    viewModel.check(ip)
                }
            },
            onBack = onBack
        )
        is ScanScreenState.Scanning -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["ip"] ?: "").trim(),
            onCancel = { viewModel.reset() },
            onBack = onBack
        )
        is ScanScreenState.Done -> ModuleResultsScreen(
            config = config,
            state = screenState,
            onRescan = { viewModel.reset() },
            onBack = onBack
        )
        is ScanScreenState.Error -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["ip"] ?: "").trim(),
            error = screenState.message,
            onCancel = { viewModel.reset() },
            onBack = onBack
        )
    }
}
