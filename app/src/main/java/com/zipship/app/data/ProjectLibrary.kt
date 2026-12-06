package com.zipship.app.data

import com.zipship.app.model.Project

/** Saved projects plus the tabs that are currently open. */
data class ProjectLibrary(
    val projects: List<Project> = emptyList(),
    val openIds: List<String> = emptyList(),
    val activeId: String? = null,
) {
    val openProjects: List<Project> get() = openIds.mapNotNull { find(it) }
    val active: Project? get() = activeId?.let { find(it) }

    fun find(id: String): Project? = projects.firstOrNull { it.id == id }

    fun save(project: Project): ProjectLibrary {
        val exists = find(project.id) != null
        val updated = if (exists) {
            projects.map { if (it.id == project.id) project else it }
        } else {
            projects + project
        }
        return copy(projects = updated).open(project.id)
    }

    fun open(id: String): ProjectLibrary {
        if (find(id) == null) return this
        return copy(openIds = if (id in openIds) openIds else openIds + id, activeId = id)
    }

    fun close(id: String): ProjectLibrary {
        val index = openIds.indexOf(id)
        if (index < 0) return this
        val remaining = openIds - id
        val next = if (activeId == id) remaining.getOrNull(index.coerceAtMost(remaining.lastIndex)) else activeId
        return copy(openIds = remaining, activeId = next)
    }

    fun remove(id: String): ProjectLibrary =
        close(id).let { it.copy(projects = it.projects.filterNot { p -> p.id == id }) }
}
