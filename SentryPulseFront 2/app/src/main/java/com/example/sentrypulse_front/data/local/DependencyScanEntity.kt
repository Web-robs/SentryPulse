package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dependency_scans")
data class DependencyScanEntity(
    @PrimaryKey val packagesKey: String,
    val resultsJson: String
)
