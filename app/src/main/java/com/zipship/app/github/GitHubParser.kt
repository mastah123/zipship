package com.zipship.app.github

import com.google.gson.JsonParser

data class GitHubRepo(val fullName: String, val cloneUrl: String, val defaultBranch: String, val isPrivate: Boolean)

object GitHubParser {
    fun login(body: String): String = JsonParser.parseString(body).asJsonObject.get("login").asString

    fun repos(body: String): List<GitHubRepo> = JsonParser.parseString(body).asJsonArray.map { element ->
        val o = element.asJsonObject
        GitHubRepo(
            fullName = o.get("full_name").asString,
            cloneUrl = o.get("clone_url").asString,
            defaultBranch = o.get("default_branch").asString,
            isPrivate = o.get("private").asBoolean,
        )
    }
}
