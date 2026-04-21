package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ip_checks")
data class IpCheckEntity(
    @PrimaryKey val ip: String,
    val abuseScore: Int?,
    val country: String?,
    val isp: String?,
    val totalReports: Int?
)
