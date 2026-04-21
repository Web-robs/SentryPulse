package com.example.sentrypulse_front.data.local

import com.example.sentrypulse_front.data.api.VulnerablePackage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DependencyScanCache(private val dao: DependencyScanDao) {
    private val gson = Gson()

    suspend fun get(key: String): List<VulnerablePackage>? {
        val entity = dao.get(key) ?: return null
        val type = object : TypeToken<List<VulnerablePackage>>() {}.type
        return gson.fromJson(entity.resultsJson, type)
    }

    suspend fun save(key: String, results: List<VulnerablePackage>) {
        dao.insert(DependencyScanEntity(packagesKey = key, resultsJson = gson.toJson(results)))
    }
}
