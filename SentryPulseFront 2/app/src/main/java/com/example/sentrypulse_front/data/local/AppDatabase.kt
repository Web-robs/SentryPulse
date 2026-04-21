package com.example.sentrypulse_front.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AlertEntity::class,
        DockerScanEntity::class,
        IpCheckEntity::class,
        SecretScanEntity::class,
        PipelineRunEntity::class,
        DependencyScanEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alertDao(): AlertDao
    abstract fun dockerScanDao(): DockerScanDao
    abstract fun ipCheckDao(): IpCheckDao
    abstract fun secretScanDao(): SecretScanDao
    abstract fun pipelineRunDao(): PipelineRunDao
    abstract fun dependencyScanDao(): DependencyScanDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sentrypulse.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
