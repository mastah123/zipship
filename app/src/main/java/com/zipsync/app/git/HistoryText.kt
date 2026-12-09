package com.zipsync.app.git

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** The commit list as plain text, for sharing. */
object HistoryText {
    fun format(projectName: String, entries: List<CommitEntry>): String {
        val dates = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        return buildString {
            appendLine("$projectName: ${entries.size} commits (times in UTC)")
            appendLine()
            entries.forEach { entry ->
                val stats = if (entry.added >= 0) " (+${entry.added} -${entry.removed})" else ""
                val state = if (entry.pushed) "" else " [not pushed]"
                appendLine("${entry.shortId}  ${dates.format(Date(entry.time))}  ${entry.message.lineSequence().first()}$stats$state")
                if (entry.author.isNotBlank()) appendLine("         by ${entry.author}")
            }
        }
    }
}
