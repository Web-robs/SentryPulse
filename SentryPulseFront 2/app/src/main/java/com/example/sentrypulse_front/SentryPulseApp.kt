package com.example.sentrypulse_front

import android.app.Application
import com.example.sentrypulse_front.data.local.AlertCache
import com.example.sentrypulse_front.data.local.AppDatabase
import com.example.sentrypulse_front.data.local.DependencyScanCache
import com.example.sentrypulse_front.data.local.DockerScanCache
import com.example.sentrypulse_front.data.local.IpCheckCache
import com.example.sentrypulse_front.data.local.PipelineRunCache
import com.example.sentrypulse_front.data.local.SecretScanCache
import com.example.sentrypulse_front.data.preferences.UserPreferences
import com.example.sentrypulse_front.data.repository.SentryRepository

class SentryPulseApp : Application() {
    val preferences: UserPreferences by lazy { UserPreferences(this) }
    private val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val alertCache: AlertCache by lazy { AlertCache(database.alertDao()) }
    val dockerScanCache: DockerScanCache by lazy { DockerScanCache(database.dockerScanDao()) }
    val ipCheckCache: IpCheckCache by lazy { IpCheckCache(database.ipCheckDao()) }
    val secretScanCache: SecretScanCache by lazy { SecretScanCache(database.secretScanDao()) }
    val pipelineRunCache: PipelineRunCache by lazy { PipelineRunCache(database.pipelineRunDao()) }
    val dependencyScanCache: DependencyScanCache by lazy { DependencyScanCache(database.dependencyScanDao()) }
    val repository: SentryRepository by lazy {
        SentryRepository(
            preferences,
            alertCache,
            dockerScanCache,
            ipCheckCache,
            secretScanCache,
            pipelineRunCache,
            dependencyScanCache
        )
    }
}
