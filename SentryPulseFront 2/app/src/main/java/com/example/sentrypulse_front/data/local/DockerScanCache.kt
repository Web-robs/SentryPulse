package com.example.sentrypulse_front.data.local

import com.example.sentrypulse_front.data.api.DockerScanResponse
import com.example.sentrypulse_front.data.api.DockerVulnerability
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DockerScanCache(private val dao: DockerScanDao) {
    private val gson = Gson()

    suspend fun get(image: String): DockerScanResponse? {
        val entity = dao.get(image) ?: return null
        val type = object : TypeToken<List<DockerVulnerability>>() {}.type
        val vulns: List<DockerVulnerability> = gson.fromJson(entity.vulnerabilitiesJson, type)
        return DockerScanResponse(image = entity.image, total = entity.total, vulnerabilities = vulns)
    }

    suspend fun save(image: String, response: DockerScanResponse) {
        val vulnsJson = gson.toJson(response.vulnerabilities ?: emptyList<DockerVulnerability>())
        dao.insert(DockerScanEntity(image = image, total = response.total ?: 0, vulnerabilitiesJson = vulnsJson))
    }
}
