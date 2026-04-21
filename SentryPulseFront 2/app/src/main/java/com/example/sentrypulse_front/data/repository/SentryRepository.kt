package com.example.sentrypulse_front.data.repository

import com.example.sentrypulse_front.data.api.*
import com.example.sentrypulse_front.data.local.AlertCache
import com.example.sentrypulse_front.data.local.AlertEntity
import com.example.sentrypulse_front.data.local.DependencyScanCache
import com.example.sentrypulse_front.data.local.DockerScanCache
import com.example.sentrypulse_front.data.local.IpCheckCache
import com.example.sentrypulse_front.data.local.PipelineRunCache
import com.example.sentrypulse_front.data.local.SecretScanCache
import com.example.sentrypulse_front.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

class SentryRepository(
    private val prefs: UserPreferences,
    private val alertCache: AlertCache,
    private val dockerScanCache: DockerScanCache,
    private val ipCheckCache: IpCheckCache,
    private val secretScanCache: SecretScanCache,
    private val pipelineRunCache: PipelineRunCache,
    private val dependencyScanCache: DependencyScanCache
) {
    private fun api(): ApiService = RetrofitClient.create(
        runCatching { kotlinx.coroutines.runBlocking { prefs.getBaseUrl() } }
            .getOrDefault(UserPreferences.DEFAULT_BASE_URL)
    )

    private suspend fun bearerToken(): String = "Bearer ${prefs.getToken()}"

    // ── Auth ──────────────────────────────────────────────────────────────────
    suspend fun login(baseUrl: String, username: String, password: String): Result<String> =
        runCatching {
            val service = RetrofitClient.create(baseUrl)
            val response = service.login(LoginRequest(username, password))
            prefs.saveCredentials(baseUrl, username, password)
            prefs.saveToken(response.access_token)
            response.access_token
        }

    suspend fun logout() = prefs.clearAll()

    // ── Alerts ────────────────────────────────────────────────────────────────
    fun getCachedAlerts(): Flow<List<AlertEntity>> = alertCache.getAlerts()

    suspend fun fetchAlerts(): Result<List<AlertEntity>> = runCatching {
        val alerts = api().getAlerts(bearerToken())
        val entities = alerts.map {
            AlertEntity(
                id = it.id ?: java.util.UUID.randomUUID().toString(),
                source = it.source ?: "unknown",
                severity = it.severity ?: "LOW",
                title = it.title ?: "No title",
                description = it.description,
                timestamp = it.timestamp,
                resolved = it.resolved ?: false
            )
        }
        alertCache.saveAlerts(entities)
        entities
    }

    // ── GitHub Secrets ────────────────────────────────────────────────────────
    suspend fun fetchSecrets(repo: String): Result<List<SecretAlert>> {
        return try {
            val result = api().getSecrets(bearerToken(), repo)
            secretScanCache.save(repo, result)
            Result.success(result)
        } catch (e: Exception) {
            val cached = secretScanCache.get(repo)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    // ── GitHub Pipeline ───────────────────────────────────────────────────────
    suspend fun fetchPipeline(repo: String): Result<List<WorkflowRun>> {
        return try {
            val result = api().getPipeline(bearerToken(), repo)
            pipelineRunCache.save(repo, result)
            Result.success(result)
        } catch (e: Exception) {
            val cached = pipelineRunCache.get(repo)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    // ── Dependency Scan ───────────────────────────────────────────────────────
    suspend fun scanDependencies(packages: List<PackageInput>): Result<List<VulnerablePackage>> {
        val cacheKey = packages.joinToString("|") { "${it.ecosystem}:${it.name}:${it.version}" }
        return try {
            val result = api().scanDependencies(bearerToken(), DependencyScanRequest(packages))
            dependencyScanCache.save(cacheKey, result)
            Result.success(result)
        } catch (e: Exception) {
            val cached = dependencyScanCache.get(cacheKey)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    // ── IP Check ──────────────────────────────────────────────────────────────
    suspend fun checkIp(ip: String): Result<IpCheckResponse> {
        return try {
            val result = api().checkIp(bearerToken(), IpCheckRequest(ip))
            ipCheckCache.save(ip, result)
            Result.success(result)
        } catch (e: Exception) {
            val cached = ipCheckCache.get(ip)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    // ── Docker Scan ───────────────────────────────────────────────────────────
    suspend fun scanDocker(image: String): Result<DockerScanResponse> {
        return try {
            val result = api().scanDocker(bearerToken(), DockerScanRequest(image))
            dockerScanCache.save(image, result)
            Result.success(result)
        } catch (e: Exception) {
            val cached = dockerScanCache.get(image)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    // ── AI Remediation ────────────────────────────────────────────────────────
    suspend fun remediate(
        source: String,
        severity: String,
        title: String,
        description: String
    ): Result<String> = runCatching {
        val response = api().remediate(
            bearerToken(),
            RemediateRequest(source, severity, title, description)
        )
        response.runbook ?: "No runbook generated."
    }
}
