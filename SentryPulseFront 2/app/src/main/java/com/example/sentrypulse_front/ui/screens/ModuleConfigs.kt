package com.example.sentrypulse_front.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

object ModuleConfigs {

    val secretScanning = ModuleConfig(
        title = "Secret Scanning",
        subtitle = "Detect leaked credentials",
        icon = Icons.Outlined.Key,
        poweredBy = "GitHub Secret Scanning API",
        heroTitle = "Leaked Credential Detection",
        heroDescription = "Scan your repository for exposed API keys, tokens, and credentials committed to source control.",
        fields = listOf(
            ScanField(
                key = "repo",
                label = "Repository",
                placeholder = "owner/repo",
                prefix = "github.com/",
                hint = "Requires admin access or security_events scope",
                isMono = true
            ),
            ScanField(
                key = "token",
                label = "GitHub Personal Access Token",
                placeholder = "ghp_xxxxxxxxxxxxxxxxxxxx",
                hint = "Requires security_events scope — stored securely",
                isMono = true,
                isPassword = true
            )
        ),
        options = listOf(
            ScanToggle("scan_history", "Scan history", "Include all commit history in the scan", defaultOn = true),
            ScanToggle("notify_leak", "Notify on new leak", "Alert when a new secret exposure is detected", defaultOn = true)
        ),
        recent = listOf(
            RecentTarget("myorg/api-gateway", "Last scanned 2h ago", "HIGH"),
            RecentTarget("myorg/mobile-app", "Last scanned 1d ago", "LOW"),
            RecentTarget("myorg/infra-config", "Last scanned 3d ago", "CRITICAL")
        ),
        scanLogs = listOf(
            "✓ Authenticated with GitHub API",
            "Fetching repository metadata",
            "✓ Repository access confirmed",
            "Scanning commit history for secrets",
            "Checking for API keys and tokens",
            "Analyzing environment variable exposures",
            "Finalizing results"
        ),
        cta = "Start Secret Scan"
    )

    val dependencyCves = ModuleConfig(
        title = "Dependency CVEs",
        subtitle = "OSV vulnerability database",
        icon = Icons.Outlined.BugReport,
        poweredBy = "OSV.dev",
        heroTitle = "Dependency Vulnerability Scan",
        heroDescription = "Check your project dependencies against the OSV database for known CVEs and security advisories.",
        fields = listOf(
            ScanField(
                key = "ecosystem",
                label = "Ecosystem",
                placeholder = "npm, PyPI, Go, Maven, RubyGems, crates.io",
                isMono = true
            ),
            ScanField(
                key = "package",
                label = "Package Name",
                placeholder = "e.g. lodash, requests, gin",
                isMono = true
            ),
            ScanField(
                key = "version",
                label = "Version",
                placeholder = "e.g. 4.17.20",
                isMono = true
            )
        ),
        options = listOf(
            ScanToggle("include_dev", "Include dev dependencies", "Scan devDependencies and test packages", defaultOn = false),
            ScanToggle("cvss_filter", "Only CVSS ≥ 7.0", "Filter to high-impact vulnerabilities only", defaultOn = true)
        ),
        recent = listOf(
            RecentTarget("lodash@4.17.20", "npm · 3 CVEs found", "HIGH"),
            RecentTarget("requests@2.25.0", "PyPI · Clean", "CLEAN"),
            RecentTarget("log4j@2.14.1", "Maven · CRITICAL", "CRITICAL")
        ),
        scanLogs = listOf(
            "✓ Connected to OSV.dev API",
            "Resolving package metadata",
            "✓ Package found in ecosystem",
            "Querying CVE database",
            "Checking transitive dependencies",
            "Calculating CVSS scores",
            "Finalizing vulnerability report"
        ),
        cta = "Scan Dependencies"
    )

    val ciCdHealth = ModuleConfig(
        title = "CI/CD Health",
        subtitle = "GitHub Actions monitor",
        icon = Icons.Outlined.Speed,
        poweredBy = "GitHub Actions API",
        heroTitle = "Pipeline Health Monitor",
        heroDescription = "Monitor your GitHub Actions workflows for failures, duration spikes, and configuration issues.",
        fields = listOf(
            ScanField(
                key = "repo",
                label = "Repository",
                placeholder = "owner/repo",
                prefix = "github.com/",
                hint = "Requires Actions read permission",
                isMono = true
            ),
            ScanField(
                key = "workflow",
                label = "Workflow (optional)",
                placeholder = "deploy.yml — leave blank for all workflows",
                isMono = true
            )
        ),
        options = listOf(
            ScanToggle("alert_failure", "Alert on failure", "Notify when a workflow run fails", defaultOn = true),
            ScanToggle("alert_duration", "Alert on duration spike", "Notify when runtime exceeds baseline by 2×", defaultOn = false)
        ),
        recent = listOf(
            RecentTarget("myorg/api-gateway", "deploy.yml · Failed 12m ago", "HIGH"),
            RecentTarget("myorg/mobile-app", "ci.yml · Passing", "CLEAN"),
            RecentTarget("myorg/infra-config", "lint.yml · Slow (8.4m)", "MEDIUM")
        ),
        scanLogs = listOf(
            "✓ Authenticated with GitHub API",
            "Fetching workflow runs",
            "✓ Workflows retrieved",
            "Analyzing run durations",
            "Checking failure patterns",
            "Computing health scores",
            "Finalizing pipeline report"
        ),
        cta = "Check Pipeline"
    )

    val dockerImages = ModuleConfig(
        title = "Docker Images",
        subtitle = "Trivy vulnerability scanner",
        icon = Icons.Outlined.Dns,
        poweredBy = "Trivy",
        heroTitle = "Container Image Scanning",
        heroDescription = "Scan Docker images for OS package vulnerabilities, application dependency CVEs, and misconfigurations.",
        fields = listOf(
            ScanField(
                key = "image",
                label = "Image Reference",
                placeholder = "registry/image:tag",
                hint = "Default registry: docker.io",
                isMono = true
            ),
            ScanField(
                key = "registry_auth",
                label = "Registry Auth (optional)",
                placeholder = "username:token",
                isMono = true,
                isPassword = true
            )
        ),
        options = listOf(
            ScanToggle("scan_os", "Scan OS packages", "Include OS-level package vulnerabilities", defaultOn = true),
            ScanToggle("scan_app", "Scan app dependencies", "Include application-level CVEs", defaultOn = true),
            ScanToggle("include_misconfigs", "Include misconfigurations", "Check Dockerfile and config for security issues", defaultOn = false)
        ),
        recent = listOf(
            RecentTarget("nginx:latest", "12 vulnerabilities found", "HIGH"),
            RecentTarget("node:18-alpine", "3 vulnerabilities found", "MEDIUM"),
            RecentTarget("python:3.11-slim", "Clean", "CLEAN")
        ),
        scanLogs = listOf(
            "✓ Trivy scanner initialized",
            "Pulling image manifest",
            "✓ Image layers retrieved",
            "Scanning OS packages",
            "Checking application dependencies",
            "Cross-referencing CVE database",
            "Analyzing image configuration",
            "Generating vulnerability report"
        ),
        cta = "Scan Image"
    )

    val ipMonitor = ModuleConfig(
        title = "IP Monitor",
        subtitle = "AbuseIPDB threat intelligence",
        icon = Icons.Outlined.Security,
        poweredBy = "AbuseIPDB",
        heroTitle = "Malicious IP Detection",
        heroDescription = "Check IP addresses against the AbuseIPDB threat intelligence database to identify malicious actors and known attackers.",
        fields = listOf(
            ScanField(
                key = "ip",
                label = "IP Address",
                placeholder = "e.g. 192.168.1.1",
                isMono = true
            ),
            ScanField(
                key = "threshold",
                label = "Abuse Confidence Threshold",
                placeholder = "75",
                hint = "Score 0–100. IPs above this threshold are flagged",
                isMono = true
            )
        ),
        options = listOf(
            ScanToggle("auto_block", "Auto-block at threshold", "Automatically block IPs exceeding the confidence threshold", defaultOn = false),
            ScanToggle("ignore_crawlers", "Ignore known crawlers", "Exclude legitimate search engine bots from alerts", defaultOn = true)
        ),
        recent = listOf(
            RecentTarget("185.220.101.45", "Tor exit node · Score 100", "CRITICAL"),
            RecentTarget("45.142.212.100", "Known scanner · Score 87", "HIGH"),
            RecentTarget("8.8.8.8", "Google DNS · Score 0", "CLEAN")
        ),
        scanLogs = listOf(
            "✓ Connected to AbuseIPDB API",
            "Resolving IP geolocation",
            "✓ IP metadata retrieved",
            "Querying abuse reports",
            "Checking threat intelligence feeds",
            "Computing confidence score",
            "Finalizing threat assessment"
        ),
        cta = "Check IP"
    )
}
