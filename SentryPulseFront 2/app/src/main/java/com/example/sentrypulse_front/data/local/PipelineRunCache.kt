package com.example.sentrypulse_front.data.local

import com.example.sentrypulse_front.data.api.WorkflowRun
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PipelineRunCache(private val dao: PipelineRunDao) {
    private val gson = Gson()

    suspend fun get(repo: String): List<WorkflowRun>? {
        val entity = dao.get(repo) ?: return null
        val type = object : TypeToken<List<WorkflowRun>>() {}.type
        return gson.fromJson(entity.runsJson, type)
    }

    suspend fun save(repo: String, runs: List<WorkflowRun>) {
        dao.insert(PipelineRunEntity(repo = repo, runsJson = gson.toJson(runs)))
    }
}
