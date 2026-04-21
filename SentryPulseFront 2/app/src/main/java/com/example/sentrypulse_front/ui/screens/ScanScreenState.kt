package com.example.sentrypulse_front.ui.screens

data class Finding(
    val id: String,
    val title: String,
    val severity: String,
    val meta: String,
    val snippet: String? = null,
    val source: String = ""
)

sealed class ScanScreenState {
    object Idle : ScanScreenState()
    object Scanning : ScanScreenState()
    data class Done(
        val findings: List<Finding>,
        val target: String = "",
        val durationMs: Long = 0L
    ) : ScanScreenState()
    data class Error(val message: String) : ScanScreenState()
}
