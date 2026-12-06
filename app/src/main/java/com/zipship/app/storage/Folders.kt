package com.zipship.app.storage

import java.io.File

object Folders {
    fun children(folder: File): List<File> =
        folder.listFiles { file -> file.isDirectory && file.name != ".git" }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()

    /** Returns the new folder, or null if the name is invalid or it could not be created. */
    fun create(parent: File, name: String): File? {
        val clean = name.trim()
        if (clean.isEmpty() || clean == "." || clean == ".." || clean.any { it in "/\\:*?\"<>|" }) return null
        val folder = File(parent, clean)
        return folder.takeIf { !it.exists() && it.mkdir() }
    }
}
