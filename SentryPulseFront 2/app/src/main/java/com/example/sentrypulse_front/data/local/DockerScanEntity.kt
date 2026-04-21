package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "docker_scans")
data class DockerScanEntity(
    @PrimaryKey val image: String,
    val total: Int,
    val vulnerabilitiesJson: String
)
