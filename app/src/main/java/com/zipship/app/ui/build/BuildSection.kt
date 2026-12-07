package com.zipship.app.ui.build

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipship.app.build.BuildRecord
import com.zipship.app.build.BuildState
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ButtonLabel
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.EmptyState
import com.zipship.app.ui.common.InfoChip
import com.zipship.app.ui.common.LoadingBar
import com.zipship.app.ui.common.SectionCard

/** The Build tab: the latest build's status, runs, APKs and actions. */
@Composable
fun BuildSection(model: AppViewModel, project: Project, record: BuildRecord?) {
    val context = LocalContext.current
    val builds = model.builds
    val busy = builds.isBusy(project.id)
    val canCheck = model.fileAccess && !busy && record?.state?.active != true

    var confirmClear by rememberSaveable(project.id) { mutableStateOf(false) }
    var confirmDelete by rememberSaveable(project.id) { mutableStateOf(false) }
    val installed = rememberInstalled(record?.apks.orEmpty())

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (record == null) {
            EmptyState(
                icon = Icons.Default.Build,
                title = "No build yet",
                text = "Push a zip, or check the latest commit of the clone.",
                action = "Check latest commit",
                actionEnabled = canCheck,
                onAction = { builds.checkLatest(project) },
            )
        } else {
            SectionCard("Commit ${record.sha.take(7)}") {
                val status = ProjectStatus.of(record, false)
                if (status != null) {
                    InfoChip(status.label, status.icon, status.color)
                } else {
                    InfoChip(label(record.state).replaceFirstChar { it.uppercase() }, Icons.Default.Info)
                }
                if (record.state.active) LoadingBar(label(record.state).replaceFirstChar { it.uppercase() } + "…")
                record.runs.forEach { run ->
                    TextButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(run.url))) }
                        },
                        enabled = run.url.startsWith("https://"),
                    ) { Text("${run.name}: ${run.conclusion ?: run.status} ↗") }
                }
                record.note?.let { Text(it) }
                if (record.state == BuildState.FAILED) FailureView(model, record, busy)
                ApkList(record.apks)
                if (installed) {
                    InfoChip("Already installed", Icons.Default.CheckCircle)
                    OutlinedButton(onClick = { confirmDelete = true }, enabled = !busy) { ButtonLabel(Icons.Default.Delete, "Delete APK") }
                }
                ApkHistoryList(project.id, record.apks)
                if (record.state == BuildState.PASSED) {
                    OutlinedButton(onClick = { builds.redownload(record) }) { ButtonLabel(Icons.Default.Refresh, "Download again") }
                }
                if (record.downloadPending) {
                    Button(onClick = { builds.downloadNow(record) }) { Text("Download now") }
                }
                if (record.state == BuildState.STOPPED || record.state == BuildState.NO_RUN) {
                    Button(onClick = { builds.resume(record) }) { Text("Check again") }
                }
                OutlinedButton(onClick = { builds.checkLatest(project) }, enabled = canCheck) { ButtonLabel(Icons.Default.Refresh, "Check latest commit") }
            }
        }
        OutlinedButton(
            onClick = { confirmClear = true },
            enabled = !busy && record?.state?.active != true,
        ) { ButtonLabel(Icons.Default.Delete, "Clear downloads") }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Clear downloads?",
            text = "Deletes every downloaded APK of \"${project.name}\", including saved earlier builds. " +
                "Build results and commit history are kept.",
            action = "Clear",
            onConfirm = { confirmClear = false; builds.clearDownloads(project.id) },
            onDismiss = { confirmClear = false },
        )
    }
    if (confirmDelete && record != null) {
        ConfirmDialog(
            title = "Delete the APK?",
            text = "The downloaded APK is removed from this phone. Use Download again to get it back.",
            action = "Delete",
            onConfirm = { confirmDelete = false; builds.deleteApk(record) },
            onDismiss = { confirmDelete = false },
        )
    }
}

private fun label(state: BuildState) = when (state) {
    BuildState.WAITING -> "waiting for GitHub"
    BuildState.RUNNING -> "running"
    BuildState.DOWNLOADING -> "downloading"
    BuildState.PASSED -> "passed"
    BuildState.FAILED -> "failed"
    BuildState.NO_RUN -> "no run"
    BuildState.STOPPED -> "not watching"
}
