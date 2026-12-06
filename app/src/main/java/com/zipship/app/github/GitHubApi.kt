package com.zipship.app.github

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class TokenInfo(val login: String, val expires: String?)

class GitHubApi(private val token: String) {

    fun tokenInfo(): TokenInfo {
        val response = get("/user")
        return TokenInfo(GitHubParser.login(response.body), response.expires)
    }

    fun repositories(): List<GitHubRepo> {
        val all = mutableListOf<GitHubRepo>()
        for (page in 1..MAX_PAGES) {
            val batch = GitHubParser.repos(get("/user/repos?per_page=100&sort=updated&page=$page").body)
            all += batch
            if (batch.size < 100) break
        }
        return all
    }

    private class Response(val body: String, val expires: String?)

    private fun get(path: String): Response {
        val connection = URL("https://api.github.com$path").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            val code = connection.responseCode
            if (code != 200) {
                throw IOException(
                    when (code) {
                        401 -> "GitHub rejected the token. It may be wrong or expired."
                        403, 429 -> "GitHub denied the request (permissions or rate limit)."
                        else -> "GitHub returned error $code."
                    },
                )
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return Response(body, connection.getHeaderField("github-authentication-token-expiration"))
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val MAX_PAGES = 10
    }
}
