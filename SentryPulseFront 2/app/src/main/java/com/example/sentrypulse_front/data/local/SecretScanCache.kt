package com.example.sentrypulse_front.data.local

import com.example.sentrypulse_front.data.api.SecretAlert
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SecretScanCache(private val dao: SecretScanDao) {
    private val gson = Gson()

    suspend fun get(repo: String): List<SecretAlert>? {
        val entity = dao.get(repo) ?: return null
        val type = object : TypeToken<List<SecretAlert>>() {}.type
        return gson.fromJson(entity.resultsJson, type)
    }

    suspend fun save(repo: String, results: List<SecretAlert>) {
        dao.insert(SecretScanEntity(repo = repo, resultsJson = gson.toJson(results)))
    }
}
