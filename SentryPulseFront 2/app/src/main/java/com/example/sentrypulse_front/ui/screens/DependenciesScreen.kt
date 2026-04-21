package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sentrypulse_front.data.api.PackageInput
import com.example.sentrypulse_front.data.api.VulnerablePackage
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.DependenciesViewModel
import com.example.sentrypulse_front.viewmodel.UiState

private val ECOSYSTEMS = listOf("PyPI", "npm", "Maven", "Go", "NuGet", "RubyGems", "crates.io", "Packagist")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DependenciesScreen(
    viewModel: DependenciesViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val packages by viewModel.packages.collectAsState()

    var name by remember { mutableStateOf("") }
    var ecosystem by remember { mutableStateOf("PyPI") }
    var version by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dependency Scanner", color = OnBackground, fontWeight = FontWeight.SemiBold) },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Add package row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Package") },
                    singleLine = true,
                    modifier = Modifier.weight(1.5f),
                    colors = sentryTextFieldColors()
                )
                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it },
                    label = { Text("Version") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sentryTextFieldColors()
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = ecosystem,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Ecosystem") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier.menuAnchor(),
                        colors = sentryTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        ECOSYSTEMS.forEach { eco ->
                            DropdownMenuItem(
                                text = { Text(eco) },
                                onClick = { ecosystem = eco; dropdownExpanded = false }
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        if (name.isNotBlank() && version.isNotBlank()) {
                            viewModel.addPackage(name.trim(), ecosystem, version.trim())
                            name = ""
                            version = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant, contentColor = Primary),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Add")
                }
            }

            // Package list
            if (packages.isNotEmpty()) {
                packages.forEachIndexed { idx, pkg ->
                    PackageChip(pkg = pkg, onRemove = { viewModel.removePackage(idx) })
                }
                Button(
                    onClick = { viewModel.scan() },
                    enabled = state !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary)
                ) {
                    if (state is UiState.Loading) {
                        CircularProgressIndicator(color = OnPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Scan ${packages.size} package(s)")
                    }
                }
            }

            // Results
            when (val s = state) {
                is UiState.Error -> CenteredError(s.message) { viewModel.scan() }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        CenteredEmpty("No vulnerabilities found")
                    } else {
                        Text("${s.data.size} vulnerability(s) found", color = SeverityHigh, fontWeight = FontWeight.SemiBold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(s.data) { vuln -> VulnCard(vuln) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun PackageChip(pkg: PackageInput, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("${pkg.name} (${pkg.ecosystem}) v${pkg.version}", color = OnBackground, fontSize = 13.sp)
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Remove", tint = OnSurfaceVariant)
        }
    }
}

@Composable
private fun VulnCard(vuln: VulnerablePackage) {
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
                Text(vuln.cve_id ?: "", fontSize = 11.sp, color = Primary)
            }
            Text(
                text = "${vuln.name} v${vuln.version}",
                fontWeight = FontWeight.SemiBold,
                color = OnBackground,
                fontSize = 14.sp
            )
            if (!vuln.fixed_version.isNullOrBlank()) {
                Text("Fixed in: ${vuln.fixed_version}", fontSize = 12.sp, color = StatusSuccess)
            }
        }
    }
}
