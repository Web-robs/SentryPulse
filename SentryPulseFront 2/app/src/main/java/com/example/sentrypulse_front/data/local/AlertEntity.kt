package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val source: String,
    val severity: String,
    val title: String,
    val description: String?,
    val timestamp: String?,
    val resolved: Boolean
)
