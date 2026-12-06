package com.zipship.app.ui.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipship.app.git.CommitEntry
import java.text.DateFormat
import java.util.Date

@Composable
fun CommitRow(
    entry: CommitEntry,
    isLatest: Boolean,
    result: String?,
    busy: Boolean,
    onUndo: () -> Unit,
    onPush: () -> Unit,
    onCheck: () -> Unit,
) {
    val date = remember(entry.time) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.time))
    }
    val status = when {
        !entry.pushed -> "Not pushed"
        result == "passed" -> "Build passed"
        result == "failed" -> "Build failed"
        else -> "Build not checked"
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(entry.message, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${entry.shortId} · $date · $status", style = MaterialTheme.typography.bodySmall)
            Row {
                if (isLatest && !entry.pushed) TextButton(onClick = onPush, enabled = !busy) { Text("Push") }
                if (entry.pushed && result == null) TextButton(onClick = onCheck, enabled = !busy) { Text("Check build") }
                if (isLatest) TextButton(onClick = onUndo, enabled = !busy) { Text("Undo…") }
            }
        }
    }
}
