package com.zipship.app.ui.build

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

/** The Build pop-up: banner, steps and APKs scroll; the actions stay fixed at the bottom. */
@Composable
fun ColumnScope.BuildSection(model: AppViewModel, project: Project, record: BuildRecord?) {
    val builds = model.builds
    val busy = builds.isBusy(project.id)
    val canCheck = model.fileAccess && !busy && record?.state?.active != true
    var confirmClear by rememberSaveable(project.id) { mutableStateOf(false) }
    var deleting by rememberSaveable(project.id) { mutableStateOf(false) }
    val installed = rememberInstalled(record?.apks.orEmpty())

    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (record == null) {
            EmptyState(
                icon = Icons.Default.Build,
                title = "No build yet",
                text = "Push a zip, or check the latest commit of the clone.",
            )
        } else {
            BuildBanner(record)
            if (record.state.active) LoadingBar(sentence(record.state) + "…")
            record.note?.let { Text(it) }
            if (record.state == BuildState.FAILED) FailureView(model, record, busy)
            RunTimeline(record)
            record.apks.forEach { path -> ApkCard(record, path, installed, busy) { deleting = true } }
            if (record.downloadPending) {
                Button(onClick = { builds.downloadNow(record) }) { Text("Download now") }
            }
            if (record.state == BuildState.STOPPED || record.state == BuildState.NO_RUN) {
                Button(onClick = { builds.resume(record) }) { Text("Check again") }
            }
            ApkHistoryList(project.id, record.apks)
        }
    }

    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (record?.state == BuildState.PASSED) {
            OutlinedButton(onClick = { builds.redownload(record) }) { ButtonLabel(Icons.Default.Refresh, "Download again") }
        }
        OutlinedButton(onClick = { builds.checkLatest(project) }, enabled = canCheck) {
            ButtonLabel(Icons.Default.Refresh, "Check latest commit")
        }
        OutlinedButton(onClick = { confirmClear = true }, enabled = !busy && record?.state?.active != true) {
            ButtonLabel(Icons.Default.Delete, "Clear downloads")
        }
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
    if (deleting && record != null) {
        ConfirmDialog(
            title = "Delete the APK?",
            text = "The downloaded APK is removed from this phone. Use Download again to get it back.",
            action = "Delete",
            onConfirm = { deleting = false; builds.deleteApk(record) },
            onDismiss = { deleting = false },
        )
    }
}

internal fun sentence(state: BuildState) = when (state) {
    BuildState.WAITING -> "Waiting for GitHub"
    BuildState.RUNNING -> "Building"
    BuildState.DOWNLOADING -> "Downloading"
    BuildState.PASSED -> "Build passed"
    BuildState.FAILED -> "Build failed"
    BuildState.NO_RUN -> "No build found"
    BuildState.STOPPED -> "Not watching"
}
