package com.zipship.app.ui.projects

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zipship.app.git.ErrorText
import com.zipship.app.git.RepoManager
import com.zipship.app.git.RepoStatus
import com.zipship.app.model.Project
import com.zipship.app.ui.common.SkeletonLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Repo, folder and the live state of the local clone. */
@Composable
fun CloneDetailsDialog(project: Project, fileAccess: Boolean, onDismiss: () -> Unit) {
    var refresh by remember { mutableIntStateOf(0) }
    val status by produceState<Result<RepoStatus>?>(null, project, fileAccess, refresh) {
        value = null
        if (fileAccess) value = withContext(Dispatchers.IO) { runCatching { RepoManager(null).status(File(project.folder)) } }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clone details") },
        text = {
            Column {
                Text(project.repoUrl)
                Text("Branch: ${project.branch}")
                Text("Folder: ${project.folder}")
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
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            TextButton(onClick = { refresh++ }, enabled = fileAccess && status != null) { Text("Refresh") }
        },
    )
}
