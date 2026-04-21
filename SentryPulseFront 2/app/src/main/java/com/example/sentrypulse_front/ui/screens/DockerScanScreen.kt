package com.example.sentrypulse_front.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.viewmodel.DockerViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun DockerScanScreen(
    viewModel: DockerViewModel = viewModel(),
    onBack: () -> Unit
) {
    val config = ModuleConfigs.dockerImages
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
            val vulns = s.data.vulnerabilities ?: emptyList()
            ScanScreenState.Done(
                findings = vulns.map { v ->
                    Finding(
                        id = v.vulnerability_id ?: "",
                        title = v.title ?: v.package_name ?: "Unknown",
                        severity = v.severity ?: "UNKNOWN",
                        meta = buildString {
                            append(v.package_name ?: "")
                            if (!v.installed_version.isNullOrBlank()) append(" ${v.installed_version}")
                            if (!v.fixed_version.isNullOrBlank()) append(" · fixed in ${v.fixed_version}")
                        },
                        snippet = if (!v.fixed_version.isNullOrBlank() && !v.package_name.isNullOrBlank())
                            "apt-get install ${v.package_name}=${v.fixed_version}" else null,
                        source = "trivy"
                    )
                },
                target = s.data.image ?: "",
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
                val image = (fieldValues["image"] ?: "").trim()
                if (image.isNotBlank()) {
                    scanStartMs.longValue = System.currentTimeMillis()
                    viewModel.scan(image)
                }
            },
            onBack = onBack
        )
        is ScanScreenState.Scanning -> ModuleScanningScreen(
            config = config,
            target = (fieldValues["image"] ?: "").trim(),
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
            target = (fieldValues["image"] ?: "").trim(),
            error = screenState.message,
            onCancel = { viewModel.reset() },
            onBack = onBack
        )
    }
}
