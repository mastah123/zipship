package com.zipship.app.data

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.zipship.app.model.CommitMode
import com.zipship.app.model.Project
import com.zipship.app.model.ProjectSettings

object LibraryCodec {
    fun encode(library: ProjectLibrary): String {
        val root = JsonObject()
        val projects = JsonArray()
        library.projects.forEach { p ->
            projects.add(JsonObject().apply {
                addProperty("id", p.id)
                addProperty("name", p.name)
                addProperty("repoUrl", p.repoUrl)
                addProperty("branch", p.branch)
                addProperty("folder", p.folder)
                add("settings", encodeSettings(p.settings))
            })
        }
        root.add("projects", projects)
        root.add("openIds", JsonArray().apply { library.openIds.forEach { add(it) } })
        library.activeId?.let { root.addProperty("activeId", it) }
        return root.toString()
    }

    /** Throws if the text is not a valid library. */
    fun decode(text: String): ProjectLibrary {
        val root = JsonParser.parseString(text).asJsonObject
        val projects = root.getAsJsonArray("projects").map { element ->
            val o = element.asJsonObject
            fun field(name: String) = o.get(name).asString
            val settings = o.getAsJsonObject("settings")?.let(::decodeSettings) ?: ProjectSettings()
            Project(field("id"), field("name"), field("repoUrl"), field("branch"), field("folder"), settings)
        }
        val known = projects.map { it.id }.toSet()
        val openIds = root.getAsJsonArray("openIds").map { it.asString }.filter { it in known }
        val activeId = root.get("activeId")?.asString?.takeIf { it in openIds } ?: openIds.firstOrNull()
        return ProjectLibrary(projects, openIds, activeId)
    }

    private fun encodeSettings(s: ProjectSettings) = JsonObject().apply {
        addProperty("commitMode", s.commitMode.name)
        addProperty("cleanExtract", s.cleanExtract)
        add("keepList", JsonArray().apply { s.keepList.forEach { add(it) } })
        addProperty("defaultMessage", s.defaultMessage)
        addProperty("maxDeletedFiles", s.maxDeletedFiles)
        addProperty("maxDeletedPercent", s.maxDeletedPercent)
    }

    private fun decodeSettings(o: JsonObject): ProjectSettings {
        val defaults = ProjectSettings()
        return ProjectSettings(
            commitMode = o.get("commitMode")?.asString?.let(CommitMode::valueOf) ?: defaults.commitMode,
            cleanExtract = o.get("cleanExtract")?.asBoolean ?: defaults.cleanExtract,
            keepList = o.getAsJsonArray("keepList")?.map { it.asString } ?: defaults.keepList,
            defaultMessage = o.get("defaultMessage")?.asString ?: defaults.defaultMessage,
            maxDeletedFiles = o.get("maxDeletedFiles")?.asInt ?: defaults.maxDeletedFiles,
            maxDeletedPercent = o.get("maxDeletedPercent")?.asInt ?: defaults.maxDeletedPercent,
        )
    }
}
