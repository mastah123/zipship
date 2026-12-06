package com.zipship.app.ui.build

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zipship.app.build.ApkHistory
import com.zipship.app.install.ApkInstaller
import java.text.DateFormat
import java.util.Date

/** The last few downloaded builds, so an earlier one can be installed again. */
@Composable
fun ApkHistoryList(projectId: String, currentPaths: List<String>) {
    val context = LocalContext.current
    val older = remember(projectId, currentPaths) {
        ApkHistory.list(context.filesDir, projectId).filter { it.path !in currentPaths }
    }
    if (older.isEmpty()) return
    Text("Earlier builds", style = MaterialTheme.typography.labelLarge)
    older.forEach { entry ->
        val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.builtAt))
        OutlinedButton(onClick = { ApkInstaller.install(context, entry.path) }, modifier = Modifier.fillMaxWidth()) {
            Text("Install ${entry.sha} · $date")
        }
    }
}
