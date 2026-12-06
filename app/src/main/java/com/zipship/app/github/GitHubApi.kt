package com.zipship.app.github

data class TokenInfo(val login: String, val expires: String?)

class GitHubApi(token: String) {
    private val http = GitHubHttp(token)

    fun tokenInfo(): TokenInfo {
        val response = http.get("/user")
        return TokenInfo(GitHubParser.login(response.body), response.tokenExpires)
    }

    fun repositories(): List<GitHubRepo> {
        val all = mutableListOf<GitHubRepo>()
        for (page in 1..MAX_PAGES) {
            val batch = GitHubParser.repos(http.get("/user/repos?per_page=100&sort=updated&page=$page").body)
            all += batch
            if (batch.size < 100) break
        }
        return all
    }

    private companion object {
        const val MAX_PAGES = 10
    }
}
