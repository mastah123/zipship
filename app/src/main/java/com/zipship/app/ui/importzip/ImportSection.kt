package com.zipship.app.ui.importzip

import com.zipship.app.ui.common.CommitMessageNote
import com.zipship.app.ui.common.LoadingBar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zipship.app.model.CommitMode
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ModeChips
import com.zipship.app.ui.common.SectionCard

val ZIP_TYPES = arrayOf(
    "application/zip", "application/x-zip-compressed", "application/x-zip",
    "multipart/x-zip", "application/octet-stream",
)

@Composable
fun ImportSection(model: AppViewModel, project: Project) {
    val session = model.imports.session(project.id)
    var mode by rememberSaveable(project.id, project.settings.commitMode) {
        mutableStateOf(project.settings.commitMode)
    }
    var dryRun by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.pickZip(project.id, uri, mode, dryRun)
    }

    SectionCard("Import zip") {
        if (session != null) {
            Text(session.zip.name, style = MaterialTheme.typography.labelLarge)
            when (val stage = session.stage) {
                is ImportStage.Working -> {
                    LoadingBar(stage.step)
                    Text("Keep ZipShip open until this finishes.")
                }
                is ImportStage.Review -> ReviewView(model, session, stage)
                is ImportStage.Blocked -> BlockedView(model.imports, session, stage)
                is ImportStage.Failed -> {
                    Text(stage.message, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = { model.imports.retry(session) }) { Text("Try again") }
                    TextButton(onClick = { model.imports.dismiss(project.id) }) { Text("Cancel import") }
                }
                is ImportStage.Done -> {
                    Text(stage.message)
                    TextButton(onClick = { model.imports.dismiss(project.id) }) { Text("Done") }
                }
            }
        }
        if (session?.busy != true) {
            ModeChips(mode) { mode = it }
            DryRunToggle(dryRun) { dryRun = it }
            if (model.incoming.loading) LoadingBar("Reading zip…")
            model.incoming.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { picker.launch(ZIP_TYPES) },
                enabled = model.fileAccess && !model.incoming.loading,
            ) { Text(if (session == null) "Choose zip" else "Choose another zip") }
            if (mode == CommitMode.AUTO) {
                Text("Auto pushes after a 5-second countdown.")
                CommitMessageNote()
            }
        }
    }
}
