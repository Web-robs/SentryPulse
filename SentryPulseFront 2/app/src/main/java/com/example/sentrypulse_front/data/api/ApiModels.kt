package com.example.sentrypulse_front.data.api

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────────────────────────────
data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val access_token: String, val token_type: String)

// ── Alerts ────────────────────────────────────────────────────────────────────
data class AlertResponse(
    @SerializedName("_id") val id: String?,
    val source: String?,
    val severity: String?,
    val title: String?,
    val description: String?,
    val timestamp: String?,
    val resolved: Boolean?
)

// ── GitHub Secrets ────────────────────────────────────────────────────────────
data class SecretAlert(
    val source: String?,
    val severity: String?,
    val title: String?,
    val description: String?,
    val timestamp: String?,
    val resolved: Boolean?
)

// ── GitHub Pipeline ───────────────────────────────────────────────────────────
data class WorkflowRun(
    val id: Long?,
    val name: String?,
    val status: String?,
    val conclusion: String?,
    val created_at: String?
)

// ── Dependency Scan ───────────────────────────────────────────────────────────
data class PackageInput(val name: String, val ecosystem: String, val version: String)
data class DependencyScanRequest(val packages: List<PackageInput>)
data class VulnerablePackage(
    val name: String?,
    val version: String?,
    val ecosystem: String?,
    val cve_id: String?,
    val severity: String?,
    val fixed_version: String?
)

// ── IP Check ──────────────────────────────────────────────────────────────────
data class IpCheckRequest(val ip: String)
data class IpCheckResponse(
    val ip: String?,
    val abuse_score: Int?,
    val country: String?,
    val isp: String?,
    val total_reports: Int?
)

// ── Docker Scan ───────────────────────────────────────────────────────────────
data class DockerScanRequest(val image: String)
data class DockerVulnerability(
    val vulnerability_id: String?,
    val package_name: String?,
    val installed_version: String?,
    val fixed_version: String?,
    val severity: String?,
    val title: String?
)
data class DockerScanResponse(
    val image: String?,
    val total: Int?,
    val vulnerabilities: List<DockerVulnerability>?
)

// ── AI Remediation ────────────────────────────────────────────────────────────
data class RemediateRequest(
    val source: String,
    val severity: String,
    val title: String,
    val description: String
)
data class RemediateResponse(val runbook: String?)
