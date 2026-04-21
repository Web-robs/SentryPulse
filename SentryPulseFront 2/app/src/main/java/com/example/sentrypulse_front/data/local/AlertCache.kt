package com.example.sentrypulse_front.data.local

import kotlinx.coroutines.flow.Flow

class AlertCache(private val dao: AlertDao) {

    fun getAlerts(): Flow<List<AlertEntity>> = dao.getAllAlerts()

    suspend fun saveAlerts(alerts: List<AlertEntity>) {
        dao.deleteAll()
        dao.insertAll(alerts)
    }
}
