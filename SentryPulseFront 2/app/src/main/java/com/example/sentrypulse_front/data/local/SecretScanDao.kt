package com.example.sentrypulse_front.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SecretScanDao {
    @Query("SELECT * FROM secret_scans WHERE repo = :repo LIMIT 1")
    suspend fun get(repo: String): SecretScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SecretScanEntity)

    @Query("DELETE FROM secret_scans")
    suspend fun deleteAll()
}
