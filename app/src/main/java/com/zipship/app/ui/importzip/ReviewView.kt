package com.zipship.app.ui.importzip

import com.zipship.app.ui.common.CommitMessageNote
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.zipship.app.ui.common.InfoChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zipship.app.git.ChangeType
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.Screen

private const val PAGE = 100

@Composable
fun ReviewView(model: AppViewModel, session: ImportSession, review: ImportStage.Review) {
    val plan = review.plan
    var shown by remember(plan) { mutableIntStateOf(PAGE) }
    val detected = plan.suggestedMessage?.takeIf { it.isNotBlank() }
    // Manual review only: with Auto the countdown is already running. Warnings must still be checked by hand.
    var askCommit by rememberSaveable(session.projectId, plan.treeId) {
        mutableStateOf(detected != null && !session.dryRun && review.warnings.isEmpty() && session.countdown == null)
    }

    if (session.dryRun) Text("Dry run. Nothing was changed and nothing will be pushed.")
    Text(plan.summary, style = MaterialTheme.typography.titleSmall)
    if (plan.skipped.isNotEmpty()) {
        Text("Not overwritten (ignored files already on phone): ${plan.skipped.joinToString()}")
    }
    review.warnings.forEach { Text("⚠ $it", color = MaterialTheme.colorScheme.error) }

    if (session.dryRun) {
        TextButton(onClick = { model.imports.dismiss(session.projectId) }) { Text("Close preview") }
    } else {
        if (review.warnings.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().toggleable(session.acknowledged, role = Role.Checkbox) {
                    session.acknowledged = it
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(checked = session.acknowledged, onCheckedChange = null)
                Text("I checked these warnings")
            }
        }
        if (detected != null) InfoChip("Commit message detected", Icons.Default.Check)
        CommitMessageNote()
        OutlinedTextField(
            value = session.message,
            onValueChange = { model.imports.cancelCountdown(session); session.message = it },
            label = { Text("Commit message") },
            placeholder = { Text("Describe this update…") },
            supportingText = { Text("Blank uses the project's default message.") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        val seconds = session.countdown
        if (seconds != null) {
            Text("Pushing automatically in $seconds s")
            OutlinedButton(onClick = { model.imports.cancelCountdown(session) }) { Text("Cancel auto push") }
        }
        Button(
            onClick = { model.imports.publish(session) },
            enabled = review.warnings.isEmpty() || session.acknowledged,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Commit & Push") }
        TextButton(onClick = { model.imports.dismiss(session.projectId) }) { Text("Cancel import") }
    }

    plan.changes.take(shown).forEach { change ->
        val mark = when (change.type) {
            ChangeType.ADDED -> "Added"
            ChangeType.CHANGED -> "Changed"
            ChangeType.DELETED -> "Deleted"
        }
        TextButton(
            onClick = {
                model.imports.cancelCountdown(session)
                model.show(Screen.Diff(session.projectId, change.path))
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("$mark · ${change.path}  +${change.linesAdded} −${change.linesRemoved}", Modifier.fillMaxWidth())
        }
    }
    if (plan.changes.size > shown) {
        OutlinedButton(onClick = { shown += PAGE }) { Text("Show more (${plan.changes.size - shown})") }
    }

    if (askCommit && detected != null) {
        AlertDialog(
            onDismissRequest = { askCommit = false },
            title = { Text("Commit message detected") },
            text = { Text("COMMIT_MESSAGE.txt says:\n\n\"$detected\"\n\nCommit and push now with this message?") },
            confirmButton = {
                TextButton(onClick = { askCommit = false; model.imports.publish(session) }) { Text("Commit & push") }
            },
            dismissButton = { TextButton(onClick = { askCommit = false }) { Text("Review first") } },
        )
    }
}
