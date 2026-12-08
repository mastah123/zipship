package com.zipsync.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.common.LoadingBar
import com.zipsync.app.ui.common.SectionCard

@Composable
fun BackupCard(model: AppViewModel) {
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) model.backup.exportTo(uri)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.backup.importFrom(uri)
    }
    SectionCard("Backup") {
        SettingRow(
            icon = Icons.AutoMirrored.Filled.Send,
            title = "Back up projects",
            text = "Saves your projects and their settings. Your GitHub token is never included.",
        ) { Button(onClick = { exporter.launch("zipsync-backup.json") }) { Text("Export") } }
        SettingRow(
            icon = Icons.Default.Refresh,
            title = "Restore from a backup",
            text = "Adds the projects from a backup file to the ones you have.",
        ) { OutlinedButton(onClick = { importer.launch(arrayOf("*/*")) }) { Text("Import") } }
        if (model.backup.busy) LoadingBar("Working…")
        model.backup.message?.let { SettingNote(it) }
    }
}
