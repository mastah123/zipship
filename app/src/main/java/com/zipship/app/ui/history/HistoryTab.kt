package com.zipship.app.ui.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zipship.app.build.BuildHub
import com.zipship.app.git.CommitEntry
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.EmptyState
import com.zipship.app.ui.common.LoadingBar
import com.zipship.app.ui.common.ShowSnackbar
import com.zipship.app.ui.common.SkeletonList

/** The History tab: the project's commits with build results, undo and push. */
@Composable
fun HistoryTab(model: AppViewModel, project: Project, host: SnackbarHostState) {
    val history = model.history
    val results by BuildHub.results.collectAsStateWithLifecycle()
    var undoing by remember { mutableStateOf<CommitEntry?>(null) }
    val entries = history.entries

    LaunchedEffect(project.id) { history.open(project.id) }
    ShowSnackbar(host, history.message) { history.clearMessage() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (history.busy) LoadingBar(history.step.ifBlank { "Working…" })
        if (entries == null) SkeletonList(4)
        if (entries != null && entries.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Filled.List,
                title = "No commits yet",
                text = "Commits you push from ZipShip appear here.",
            )
        }
        entries.orEmpty().forEachIndexed { index, entry ->
            CommitRow(
                entry = entry,
                isLatest = index == 0,
                result = results[project.id]?.get(entry.id),
                busy = history.busy,
                onUndo = { undoing = entry },
                onPush = { history.push(project) },
                onCheck = { history.check(project, entry.id) },
            )
        }
    }

    val pending = undoing
    if (pending != null) {
        ConfirmDialog(
            title = "Undo this commit?",
            text = "ZipShip adds a new commit that reverses \"${pending.message}\", updates the files and pushes it. " +
                "History is not rewritten.",
            action = "Undo",
            onConfirm = { undoing = null; history.undo(project) },
            onDismiss = { undoing = null },
        )
    }
}
