package com.zipship.app.ui.build

import com.zipship.app.ui.common.LoadingBar
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zipship.app.build.BuildRecord
import com.zipship.app.build.BuildState
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun BuildSection(model: AppViewModel, project: Project, record: BuildRecord?) {
    val context = LocalContext.current
    val builds = model.builds
    val busy = builds.isBusy(project.id)

    SectionCard("Build") {
        if (record == null) {
            Text("Push a zip, or check the clone's latest commit.")
        } else {
            Text("Commit ${record.sha.take(7)} · ${label(record.state)}", style = MaterialTheme.typography.titleSmall)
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
        }
        builds.messages[project.id]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        builds.infos[project.id]?.let { Text(it) }
        OutlinedButton(
            onClick = { builds.checkLatest(project) },
            enabled = model.fileAccess && !busy && record?.state?.active != true,
        ) { Text("Check latest commit") }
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
