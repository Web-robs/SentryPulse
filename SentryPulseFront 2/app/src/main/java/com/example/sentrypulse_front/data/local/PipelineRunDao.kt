package com.example.sentrypulse_front.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PipelineRunDao {
    @Query("SELECT * FROM pipeline_runs WHERE repo = :repo LIMIT 1")
    suspend fun get(repo: String): PipelineRunEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PipelineRunEntity)

    @Query("DELETE FROM pipeline_runs")
    suspend fun deleteAll()
}
