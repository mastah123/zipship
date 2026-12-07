package com.zipship.app.ui.build

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zipship.app.build.BuildHub
import com.zipship.app.build.BuildRecord
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.InfoChip

/** Pops up once when a downloaded build is ready, and again to offer deleting the APK once it is installed. */
@Composable
fun InstallPrompt(model: AppViewModel) {
    val records by BuildHub.records.collectAsStateWithLifecycle()
    val ready = records.values.firstOrNull { it.apks.isNotEmpty() && !it.prompted && !it.state.active }
    if (ready != null) {
        ReadyDialog(model, ready)
        return
    }
    records.values.filter { it.apks.isNotEmpty() && it.prompted && !it.deleteAsked && !it.state.active }
        .forEach { key(it.projectId) { InstalledDialog(model, it) } }
}

@Composable
private fun ReadyDialog(model: AppViewModel, ready: BuildRecord) {
    val dismiss = { BuildHub.markPrompted(ready.projectId) }
    val installed = rememberInstalled(ready.apks)
    var confirmDelete by remember { mutableStateOf(false) }
    // Already installed: skip straight to asking about deleting the APK.
    LaunchedEffect(installed) { if (installed) dismiss() }

    AlertDialog(
        onDismissRequest = dismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ready to install", Modifier.weight(1f))
                IconButton(onClick = dismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
        },
        text = {
            Column(
                Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${ready.projectName} · commit ${ready.sha.take(7)}")
                ApkList(ready.apks)
            }
        },
        confirmButton = { TextButton(onClick = { confirmDelete = true }) { Text("Delete APK") } },
    )
    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete the APK?",
            text = "The downloaded APK is removed from this phone. You can download it again from the Build tab.",
            action = "Delete",
            onConfirm = { confirmDelete = false; model.builds.deleteApk(ready); dismiss() },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun InstalledDialog(model: AppViewModel, record: BuildRecord) {
    if (!rememberInstalled(record.apks)) return
    val keep = { model.builds.keepApk(record.projectId) }
    AlertDialog(
        onDismissRequest = keep,
        icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
        title = { Text("App installed") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip("${record.projectName} · commit ${record.sha.take(7)}")
                Text("Delete the downloaded APK to free space? You can download it again from the Build tab.")
            }
        },
        confirmButton = { TextButton(onClick = { model.builds.deleteApk(record) }) { Text("Delete APK") } },
        dismissButton = { TextButton(onClick = keep) { Text("Keep") } },
    )
}
