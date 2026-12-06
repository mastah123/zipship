package com.zipship.app.model

data class Project(
    val id: String,
    val name: String,
    val repoUrl: String,
    val branch: String,
    val folder: String,
)
