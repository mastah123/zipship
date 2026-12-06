package com.zipship.app.github

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.zipship.app.build.ArtifactInfo
import com.zipship.app.build.JobInfo
import com.zipship.app.build.RunInfo

object ActionsParser {
    fun runs(body: String): List<RunInfo> = list(body, "workflow_runs") {
        RunInfo(
            id = it.get("id").asLong,
            name = it.text("name") ?: "Workflow",
            status = it.get("status").asString,
            conclusion = it.text("conclusion"),
            attempt = it.get("run_attempt")?.asInt ?: 1,
            url = it.text("html_url").orEmpty(),
        )
    }

    fun jobs(body: String): List<JobInfo> = list(body, "jobs") { job ->
        val step = job.getAsJsonArray("steps")?.map { it.asJsonObject }
            ?.firstOrNull { it.text("conclusion") == "failure" }
        val conclusion = job.text("conclusion")
        JobInfo(
            id = job.get("id").asLong,
            name = job.get("name").asString,
            failed = conclusion == "failure" || conclusion == "timed_out" || conclusion == "cancelled",
            failedStep = step?.text("name"),
        )
    }

    fun artifacts(body: String): List<ArtifactInfo> = list(body, "artifacts") {
        ArtifactInfo(
            it.get("id").asLong, it.get("name").asString,
            it.get("size_in_bytes").asLong, it.get("expired").asBoolean,
        )
    }

    private fun <T> list(body: String, key: String, map: (JsonObject) -> T): List<T> =
        JsonParser.parseString(body).asJsonObject.getAsJsonArray(key).map { map(it.asJsonObject) }

    private fun JsonObject.text(name: String): String? = get(name)?.takeUnless { it.isJsonNull }?.asString
}
