package com.zipsync.app.model

enum class CommitMode { MANUAL, AUTO }

data class ProjectSettings(
    val commitMode: CommitMode = CommitMode.MANUAL,
    val cleanExtract: Boolean = true,
    val keepList: List<String> = listOf(".github/"),
    val defaultMessage: String = "Update from zip",
    val maxDeletedFiles: Int = 20,
    val maxDeletedPercent: Int = 25,
)

data class Project(
    val id: String,
    val name: String,
    val repoUrl: String,
    val branch: String,
    val folder: String,
    val settings: ProjectSettings = ProjectSettings(),
    val pinned: Boolean = false,
)
