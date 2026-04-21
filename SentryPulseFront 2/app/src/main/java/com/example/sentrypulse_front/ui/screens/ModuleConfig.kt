package com.example.sentrypulse_front.ui.screens

import androidx.compose.ui.graphics.vector.ImageVector

data class ScanField(
    val key: String,
    val label: String,
    val placeholder: String,
    val prefix: String = "",
    val hint: String = "",
    val isMono: Boolean = true,
    val isPassword: Boolean = false
)

data class ScanToggle(
    val key: String,
    val label: String,
    val description: String,
    val defaultOn: Boolean = true
)

data class RecentTarget(
    val primary: String,
    val secondary: String,
    val severity: String = "LOW"
)

data class ModuleConfig(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val poweredBy: String,
    val heroTitle: String,
    val heroDescription: String,
    val fields: List<ScanField>,
    val options: List<ScanToggle>,
    val recent: List<RecentTarget>,
    val scanLogs: List<String>,
    val cta: String
)
