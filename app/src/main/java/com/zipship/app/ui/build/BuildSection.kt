package com.zipship.app.ui.build

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipship.app.build.BuildRecord
import com.zipship.app.build.BuildState
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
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

    if (record == null) {
        EmptyState(
            icon = Icons.Default.Build,
            title = "No build yet",
            text = "Push a zip, or check the latest commit of the clone.",
            action = "Check latest commit",
            actionEnabled = canCheck,
            onAction = { builds.checkLatest(project) },
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
            ApkHistoryList(project.id, record.apks)
            if (record.state == BuildState.PASSED && record.apks.isNotEmpty()) {
                OutlinedButton(onClick = { builds.redownload(record) }) { Text("Download again") }
            }
            if (record.downloadPending) {
                Button(onClick = { builds.downloadNow(record) }) { Text("Download now") }
            }
            if (record.state == BuildState.STOPPED || record.state == BuildState.NO_RUN) {
                Button(onClick = { builds.resume(record) }) { Text("Check again") }
            }
            OutlinedButton(onClick = { builds.checkLatest(project) }, enabled = canCheck) { Text("Check latest commit") }
        }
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
