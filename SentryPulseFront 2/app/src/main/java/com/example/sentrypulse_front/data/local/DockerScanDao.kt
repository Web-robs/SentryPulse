package com.example.sentrypulse_front.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DockerScanDao {
    @Query("SELECT * FROM docker_scans WHERE image = :image LIMIT 1")
    suspend fun get(image: String): DockerScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DockerScanEntity)

    @Query("DELETE FROM docker_scans")
    suspend fun deleteAll()
}
