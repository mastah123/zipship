package com.zipship.app.ui.projects

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipship.app.model.Project
import com.zipship.app.model.RepoUrl
import com.zipship.app.ui.build.ProjectStatus
import com.zipship.app.ui.common.InfoChip

/** Project name, repo and branch chips, status, the menu and the one main Import zip button. */
@Composable
fun ProjectHeader(
    project: Project,
    status: ProjectStatus?,
    canImport: Boolean,
    fileAccess: Boolean,
    menu: @Composable () -> Unit,
    onImport: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    project.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                menu()
            }
            val repo = RepoUrl.parse(project.repoUrl)?.let { "${it.owner}/${it.repo}" } ?: project.repoUrl
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(repo)
                InfoChip("Branch ${project.branch}")
                status?.let { InfoChip(it.label, it.icon, it.color) }
            }
            Button(onClick = onImport, enabled = canImport, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Import zip", Modifier.padding(start = 8.dp))
            }
            if (!fileAccess) Text("Allow All files access in Settings to import.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
