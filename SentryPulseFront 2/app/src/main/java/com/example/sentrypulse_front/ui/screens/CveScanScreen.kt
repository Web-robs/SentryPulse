package com.example.sentrypulse_front.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.viewmodel.DependenciesViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun CveScanScreen(
    viewModel: DependenciesViewModel = viewModel(),
    onBack: () -> Unit
) {
    val config = ModuleConfigs.dependencyCves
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
            val onlyCvss = toggleValues["cvss_filter"] == true
            val filtered = if (onlyCvss)
                s.data.filter { it.severity?.uppercase() in setOf("CRITICAL", "HIGH") }
            else s.data
            ScanScreenState.Done(
                findings = filtered.map { pkg ->
                    Finding(
                        id = pkg.cve_id ?: "",
                        title = "${pkg.name ?: "Unknown"} v${pkg.version ?: "?"}",
                        severity = pkg.severity ?: "UNKNOWN",
                        meta = buildString {
                            append("${pkg.ecosystem ?: ""} · ")
                            if (!pkg.fixed_version.isNullOrBlank()) append("fixed in ${pkg.fixed_version}")
                            else append("no fix available")
                        },
                        source = "osv"
                    )
                },
                target = "${fieldValues["package"] ?: ""}@${fieldValues["version"] ?: ""}",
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
                val name = (fieldValues["package"] ?: "").trim()
                val ecosystem = (fieldValues["ecosystem"] ?: "").trim()
                val version = (fieldValues["version"] ?: "").trim()
                if (name.isNotBlank() && ecosystem.isNotBlank() && version.isNotBlank()) {
                    viewModel.reset()
                    viewModel.addPackage(name, ecosystem, version)
                    scanStartMs.longValue = System.currentTimeMillis()
                    viewModel.scan()
                }
            },
            onBack = onBack
        )
        is ScanScreenState.Scanning -> ModuleScanningScreen(
            config = config,
            target = "${fieldValues["package"] ?: ""}@${fieldValues["version"] ?: ""}",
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
            target = "${fieldValues["package"] ?: ""}@${fieldValues["version"] ?: ""}",
            error = screenState.message,
            onCancel = { viewModel.reset() },
            onBack = onBack
        )
    }
}
