package com.zipship.app.ui.history

import com.zipship.app.ui.common.SkeletonList
import com.zipship.app.ui.common.LoadingBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.zipship.app.ui.Screen
import com.zipship.app.ui.common.EmptyState
import com.zipship.app.ui.common.MainNavigation
import com.zipship.app.ui.common.ShowSnackbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zipship.app.build.BuildHub
import com.zipship.app.git.CommitEntry
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(model: AppViewModel) {
    val project = model.library.active
    val projectId = project?.id.orEmpty()
    val host = remember { SnackbarHostState() }
    val history = model.history
    val results by BuildHub.results.collectAsStateWithLifecycle()
    var undoing by remember { mutableStateOf<CommitEntry?>(null) }
    val entries = history.entries

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project?.name ?: "History") },
            )
        },
        bottomBar = { MainNavigation(model) },
        snackbarHost = { SnackbarHost(host) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (project == null) {
                item {
                    EmptyState(
                        icon = Icons.AutoMirrored.Filled.List,
                        title = "No project open",
                        text = "Open a project to see its commits.",
                        action = "Go to projects",
                        onAction = { model.show(Screen.Home) },
                    )
                }
                return@LazyColumn
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (history.busy) LoadingBar(history.step.ifBlank { "Working…" })
                }
            }
            if (entries == null) item { SkeletonList(4) }
            if (entries != null && entries.isEmpty()) item {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "No commits yet",
                    text = "Commits you push from ZipShip appear here.",
                )
            }
            itemsIndexed(entries.orEmpty(), key = { _, entry -> entry.id }) { index, entry ->
                if (project != null) {
                    CommitRow(
                        entry = entry,
                        isLatest = index == 0,
                        result = results[projectId]?.get(entry.id),
                        busy = history.busy,
                        onUndo = { undoing = entry },
                        onPush = { history.push(project) },
                        onCheck = { history.check(project, entry.id) },
                    )
                }
            }
        }
    }

    ShowSnackbar(host, history.message) { history.clearMessage() }

    val pending = undoing
    if (pending != null && project != null) {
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
