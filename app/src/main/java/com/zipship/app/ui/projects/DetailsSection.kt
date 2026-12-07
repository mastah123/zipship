package com.zipship.app.ui.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import com.zipship.app.install.ApkVersion
import com.zipship.app.install.VersionCompare
import com.zipship.app.ui.build.rememberInstalledVersion
import com.zipship.app.ui.common.ButtonLabel
import java.text.DateFormat
import java.util.Date
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.zipship.app.build.BuildRecord
import com.zipship.app.git.ErrorText
import com.zipship.app.git.RepoManager
import com.zipship.app.git.RepoStatus
import com.zipship.app.model.Project
import com.zipship.app.model.SettingsSummary
import com.zipship.app.ui.build.ProjectStatus
import com.zipship.app.ui.common.InfoChip
import com.zipship.app.ui.common.SectionCard
import com.zipship.app.ui.common.SkeletonLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** The Details tab: clone state, project settings and the latest build. */
@Composable
fun DetailsSection(
    project: Project,
    fileAccess: Boolean,
    record: BuildRecord?,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onOpenBuild: () -> Unit,
    captureVersion: (BuildRecord) -> Unit,
) {
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(record?.sha, record?.apks) { record?.let(captureVersion) }
    val status by produceState<Result<RepoStatus>?>(null, project, fileAccess, refresh) {
        value = null
        if (fileAccess) value = withContext(Dispatchers.IO) { runCatching { RepoManager(null).status(File(project.folder)) } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionCard("Latest build") {
            val chip = ProjectStatus.of(record, false)
            if (record == null) {
                Text("No build yet.")
            } else {
                if (chip != null) InfoChip(chip.label, chip.icon, chip.color)
                val date = remember(record.startedAt) {
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(record.startedAt))
                }
                Text("Commit ${record.sha.take(7)} · $date")
                if (record.packageName != null) {
                    val version = ApkVersion(record.packageName, record.versionName, record.versionCode)
                    Text("Version ${version.label}", style = MaterialTheme.typography.titleMedium)
                    // Android only lets ZipShip see its own installation, not other apps.
                    val installed = rememberInstalledVersion(record.packageName)
                    if (installed != null) {
                        Text("Installed ${installed.label} · ${VersionCompare.relation(installed.code, record.versionCode)}")
                    }
                } else {
                    Text("The version appears once the build's APK has been downloaded.")
                }
            }
            Button(onClick = onOpenBuild) { Text("Open Build tab") }
        }
        SectionCard("Local clone") {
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
            OutlinedButton(onClick = { refresh++ }, enabled = fileAccess && status != null) {
                ButtonLabel(Icons.Default.Refresh, "Refresh")
            }
        }
        SectionCard("Project settings") {
            SettingsSummary.lines(project.settings).forEach { (label, value) -> Text("$label: $value") }
            OutlinedButton(onClick = onEdit, enabled = canEdit) { ButtonLabel(Icons.Default.Edit, "Edit project") }
        }
    }
}
