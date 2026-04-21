package com.example.sentrypulse_front.data.local

import com.example.sentrypulse_front.data.api.IpCheckResponse

class IpCheckCache(private val dao: IpCheckDao) {

    suspend fun get(ip: String): IpCheckResponse? {
        val entity = dao.get(ip) ?: return null
        return IpCheckResponse(
            ip = entity.ip,
            abuse_score = entity.abuseScore,
            country = entity.country,
            isp = entity.isp,
            total_reports = entity.totalReports
        )
    }

    suspend fun save(ip: String, response: IpCheckResponse) {
        dao.insert(IpCheckEntity(
            ip = ip,
            abuseScore = response.abuse_score,
            country = response.country,
            isp = response.isp,
            totalReports = response.total_reports
        ))
    }
}
