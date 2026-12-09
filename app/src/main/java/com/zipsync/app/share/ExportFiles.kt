package com.zipsync.app.share

import android.content.Context
import java.io.File

/** Writes text the person wants to share, such as the commit list, into a shareable file. */
object ExportFiles {
    fun write(context: Context, name: String, text: String): File {
        val folder = File(context.filesDir, "exports").apply { mkdirs() }
        val safe = name.replace(Regex("[^A-Za-z0-9._-]+"), "-").trim('-').ifBlank { "export" }
        return File(folder, "$safe.txt").apply { writeText(text) }
    }
}
