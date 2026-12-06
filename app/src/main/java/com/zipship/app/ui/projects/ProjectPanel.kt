package com.zipship.app.ui.projects

import com.zipship.app.ui.common.SkeletonLines
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zipship.app.git.ErrorText
import com.zipship.app.git.RepoManager
import com.zipship.app.git.RepoStatus
import com.zipship.app.model.Project
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.SectionCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ProjectPanel(
    project: Project,
    fileAccess: Boolean,
    busy: Boolean,
    revision: Any?,
    importSection: @Composable () -> Unit,
    buildSection: @Composable () -> Unit,
    onEdit: () -> Unit,
    onClose: () -> Unit,
    onRemove: () -> Unit,
    onHistory: () -> Unit,
    onPin: () -> Unit,
    onMove: (Int) -> Unit,
) {
    var refresh by remember { mutableIntStateOf(0) }
    var confirmRemove by remember(project.id) { mutableStateOf(false) }
    val status by produceState<Result<RepoStatus>?>(null, project, fileAccess, refresh, revision) {
        value = null
        value = withContext(Dispatchers.IO) { runCatching { RepoManager(null).status(File(project.folder)) } }
    }

    SectionCard(project.name) {
        Text(project.repoUrl)
        Text("Branch: ${project.branch}")
        Text("Folder: ${project.folder}")
    }
    importSection()
    buildSection()
    SectionCard("Local clone") {
        val result = status
        when {
            !fileAccess -> Text("Allow All files access in Settings to read this folder.")
            result == null -> SkeletonLines(3)
            else -> result.fold(
                onSuccess = {
                    Text("Current branch: ${it.branch}")
                    Text("Last commit: ${it.lastCommit ?: "none yet"}")
                    Text("Uncommitted files: ${it.changedFiles}")
                },
                onFailure = { Text(ErrorText.describe(it, null)) },
            )
        }
        OutlinedButton(onClick = { refresh++ }, enabled = fileAccess && result != null) { Text("Refresh") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onEdit, enabled = !busy) { Text("Edit") }
        TextButton(onClick = onClose) { Text("Close tab") }
        TextButton(onClick = { confirmRemove = true }, enabled = !busy) { Text("Remove") }
    }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onHistory, enabled = fileAccess) { Text("History") }
        TextButton(onClick = onPin) { Text(if (project.pinned) "Unpin" else "Pin") }
        TextButton(onClick = { onMove(-1) }) { Text("Move left") }
        TextButton(onClick = { onMove(1) }) { Text("Move right") }
    }

    if (confirmRemove) {
        ConfirmDialog(
            title = "Remove project?",
            text = "\"${project.name}\" is removed from ZipShip. Its folder and files stay on your phone.",
            action = "Remove",
            onConfirm = { confirmRemove = false; onRemove() },
            onDismiss = { confirmRemove = false },
        )
    }
}
