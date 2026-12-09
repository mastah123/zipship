package com.zipsync.app.model

import com.zipsync.app.git.CommitEntry

/** Search of the commit list by message, author or short id. */
object HistoryFilter {
    fun apply(entries: List<CommitEntry>, query: String): List<CommitEntry> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return entries
        return entries.filter { entry ->
            val text = "${entry.message} ${entry.author} ${entry.shortId}".lowercase()
            words.all { it in text }
        }
    }
}
