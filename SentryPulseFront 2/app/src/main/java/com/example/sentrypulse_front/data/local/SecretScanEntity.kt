package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "secret_scans")
data class SecretScanEntity(
    @PrimaryKey val repo: String,
    val resultsJson: String
)
