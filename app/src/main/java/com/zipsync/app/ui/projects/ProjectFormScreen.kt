package com.zipsync.app.ui.projects

import com.zipsync.app.ui.common.LoadingBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.common.ScreenScaffold

@Composable
fun ProjectFormScreen(model: AppViewModel, isNew: Boolean) {
    val form = model.form
    val draft = form.draft
    var pickingFolder by remember { mutableStateOf(false) }

    ScreenScaffold(if (isNew) "Add project" else "Edit project", onBack = model::back) {
        OutlinedButton(onClick = form::loadRepos, enabled = !form.busy && !form.loadingRepos) {
            Text("Choose from GitHub")
        }
        Field("Name", draft.name, !form.busy) { form.draft = draft.copy(name = it) }
        Field("Repository URL", draft.repoUrl, !form.busy) { form.draft = draft.copy(repoUrl = it) }
        Field("Branch", draft.branch, !form.busy) { form.draft = draft.copy(branch = it) }
        Text("Folder: ${draft.folder.ifBlank { "not chosen" }}")
        OutlinedButton(onClick = { pickingFolder = true }, enabled = !form.busy && model.fileAccess) {
            Text("Choose folder")
        }
        if (!model.fileAccess) Text("Allow All files access in Settings to choose a folder.")
        Text("Pick an existing clone of this repository, or an empty folder to clone into.")

        ProjectSettingsFields(form.settings, !form.busy) { form.settings = it }

        form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (form.busy) {
            LoadingBar(form.progress.ifBlank { "Working…" })
            OutlinedButton(onClick = form::cancel) { Text("Cancel") }
        } else {
            Button(onClick = form::submit, modifier = Modifier.fillMaxWidth()) { Text("Save project") }
        }
    }

    if (pickingFolder) {
        FolderPickerDialog(
            start = draft.folder,
            onPick = { form.draft = form.draft.copy(folder = it); pickingFolder = false },
            onDismiss = { pickingFolder = false },
        )
    }
    if (form.loadingRepos || form.repos != null) {
        RepoPickerDialog(form.repos, onPick = form::choose, onDismiss = form::closeRepos)
    }
}

@Composable
private fun Field(label: String, value: String, enabled: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    )
}
