package com.zipship.app.ui.settings

import com.zipship.app.ui.common.LoadingBar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun BackupCard(model: AppViewModel) {
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) model.backup.exportTo(uri)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.backup.importFrom(uri)
    }
    SectionCard("Backup") {
        Text("Saves your projects and their settings. Your GitHub token is never included.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { exporter.launch("zipship-backup.json") }) { Text("Export") }
            OutlinedButton(onClick = { importer.launch(arrayOf("*/*")) }) { Text("Import") }
        }
        if (model.backup.busy) LoadingBar("Working…")
        model.backup.message?.let { Text(it) }
    }
}
