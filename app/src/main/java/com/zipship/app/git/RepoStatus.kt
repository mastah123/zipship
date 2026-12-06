package com.zipship.app.git

data class RepoStatus(
    val branch: String,
    val lastCommit: String?,
    val changedFiles: Int,
)
