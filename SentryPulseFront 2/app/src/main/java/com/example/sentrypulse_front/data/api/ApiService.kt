package com.example.sentrypulse_front.data.api

import retrofit2.http.*

interface ApiService {

    @POST("auth/token")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("alerts")
    suspend fun getAlerts(
        @Header("Authorization") token: String,
        @Query("severity") severity: String? = null,
        @Query("source") source: String? = null,
        @Query("resolved") resolved: Boolean? = null,
        @Query("limit") limit: Int = 50
    ): List<AlertResponse>

    @GET("github/secrets")
    suspend fun getSecrets(
        @Header("Authorization") token: String,
        @Query("repo") repo: String
    ): List<SecretAlert>

    @GET("github/pipeline")
    suspend fun getPipeline(
        @Header("Authorization") token: String,
        @Query("repo") repo: String
    ): List<WorkflowRun>

    @POST("scan/dependencies")
    suspend fun scanDependencies(
        @Header("Authorization") token: String,
        @Body request: DependencyScanRequest
    ): List<VulnerablePackage>

    @POST("security/check-ip")
    suspend fun checkIp(
        @Header("Authorization") token: String,
        @Body request: IpCheckRequest
    ): IpCheckResponse

    @POST("docker/scan")
    suspend fun scanDocker(
        @Header("Authorization") token: String,
        @Body request: DockerScanRequest
    ): DockerScanResponse

    @POST("ai/remediate")
    suspend fun remediate(
        @Header("Authorization") token: String,
        @Body request: RemediateRequest
    ): RemediateResponse

    @GET("health")
    suspend fun health(): Map<String, String>
}
