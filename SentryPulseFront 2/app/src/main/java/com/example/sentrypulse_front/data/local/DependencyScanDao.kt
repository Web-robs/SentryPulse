package com.example.sentrypulse_front.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DependencyScanDao {
    @Query("SELECT * FROM dependency_scans WHERE packagesKey = :key LIMIT 1")
    suspend fun get(key: String): DependencyScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DependencyScanEntity)

    @Query("DELETE FROM dependency_scans")
    suspend fun deleteAll()
}
