package com.example.sentrypulse_front.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface IpCheckDao {
    @Query("SELECT * FROM ip_checks WHERE ip = :ip LIMIT 1")
    suspend fun get(ip: String): IpCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IpCheckEntity)

    @Query("DELETE FROM ip_checks")
    suspend fun deleteAll()
}
