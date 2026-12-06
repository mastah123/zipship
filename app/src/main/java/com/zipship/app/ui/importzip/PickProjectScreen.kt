package com.zipship.app.ui.importzip

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zipship.app.model.CommitMode
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.Screen
import com.zipship.app.ui.common.ModeChips
import com.zipship.app.ui.common.ScreenScaffold

@Composable
fun PickProjectScreen(model: AppViewModel) {
    val zip = model.incoming.pending
    var override by rememberSaveable { mutableStateOf<CommitMode?>(null) }

    ScreenScaffold("Choose project", onBack = model::back) {
        if (model.incoming.loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Reading zip…")
        }
        model.incoming.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (zip != null) {
            Text(zip.name, style = MaterialTheme.typography.titleMedium)
            Text("Commit mode for this import")
            FilterChip(selected = override == null, onClick = { override = null }, label = { Text("Project default") })
            ModeChips(override) { override = it }
            if (!model.fileAccess) Text("Allow All files access in Settings first.")
            val library = model.library
            (library.openProjects + library.projects).distinctBy { it.id }.forEach { project ->
                val busy = model.imports.session(project.id)?.busy == true
                Button(
                    onClick = { model.importInto(project.id, zip, override) },
                    enabled = model.fileAccess && !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (busy) "${project.name} (busy)" else project.name) }
            }
            OutlinedButton(onClick = { model.show(Screen.Form(null)) }) { Text("Add project") }
            if (!model.fileAccess) OutlinedButton(onClick = { model.show(Screen.Settings) }) { Text("Open Settings") }
        }
    }
}
