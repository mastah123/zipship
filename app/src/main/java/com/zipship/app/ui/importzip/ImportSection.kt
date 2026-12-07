package com.zipship.app.ui.importzip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.zipship.app.model.CommitMode
import com.zipship.app.model.ImportSteps
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.CommitMessageNote
import com.zipship.app.ui.common.EmptyState
import com.zipship.app.ui.common.LoadingBar
import com.zipship.app.ui.common.ModeChips
import com.zipship.app.ui.common.SectionCard
import com.zipship.app.ui.common.ShowSnackbar

val ZIP_TYPES = arrayOf(
    "application/zip", "application/x-zip-compressed", "application/x-zip",
    "multipart/x-zip", "application/octet-stream",
)

/** The Import tab: step tracker and current stage, then the options for the next zip. */
@Composable
fun ImportSection(
    model: AppViewModel,
    project: Project,
    host: SnackbarHostState,
    mode: CommitMode,
    onMode: (CommitMode) -> Unit,
    dryRun: Boolean,
    onDryRun: (Boolean) -> Unit,
) {
    val session = model.imports.session(project.id)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (session != null) {
            SectionCard(session.zip.name) {
                when (val stage = session.stage) {
                    is ImportStage.Working -> {
                        StepTracker(ImportSteps.forProgress(stage.step))
                        LoadingBar(stage.step)
                        Text("Keep ZipShip open until this finishes.")
                    }
                    is ImportStage.Review -> {
                        StepTracker(ImportSteps.REVIEW)
                        ReviewView(model, session, stage)
                    }
                    is ImportStage.Blocked -> {
                        StepTracker(1, problem = true)
                        BlockedView(model.imports, session, stage)
                    }
                    is ImportStage.Failed -> {
                        Text(stage.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = { model.imports.retry(session) }) { Text("Try again") }
                        TextButton(onClick = { model.imports.dismiss(project.id) }) { Text("Cancel import") }
                    }
                    is ImportStage.Done -> {
                        StepTracker(ImportSteps.names.size)
                        Text(stage.message)
                        ShowSnackbar(host, stage.message) { model.imports.dismiss(project.id) }
                        TextButton(onClick = { model.imports.dismiss(project.id) }) { Text("Done") }
                    }
                }
            }
        }
        if (session?.busy != true) {
            SectionCard("Options") {
                ModeChips(mode, onSelect = onMode)
                DryRunToggle(dryRun, onDryRun)
                if (model.incoming.loading) LoadingBar("Reading zip…")
                if (mode == CommitMode.AUTO) {
                    Text("Auto pushes after a 5-second countdown.")
                    CommitMessageNote()
                }
            }
        }
        if (session == null) {
            EmptyState(
                icon = Icons.Default.Add,
                title = "No zip yet",
                text = "Share a zip from Claude to ZipShip, or tap Import zip above.",
            )
        }
    }
}
