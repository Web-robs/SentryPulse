package com.example.sentrypulse_front.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pipeline_runs")
data class PipelineRunEntity(
    @PrimaryKey val repo: String,
    val runsJson: String
)
