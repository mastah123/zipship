package com.zipship.app.ui.projects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.zipship.app.build.BuildRecord
import com.zipship.app.model.Project
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.Screen
import com.zipship.app.ui.build.BuildSection
import com.zipship.app.ui.build.ProjectStatus
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.ShowSnackbar
import com.zipship.app.ui.importzip.ImportSection
import com.zipship.app.ui.importzip.ZIP_TYPES

/** One project: header, then Import and Build tabs. */
@Composable
fun ProjectPanel(
    model: AppViewModel,
    project: Project,
    status: ProjectStatus?,
    record: BuildRecord?,
    host: SnackbarHostState,
) {
    val library = model.library
    val session = model.imports.session(project.id)
    var tab by rememberSaveable(project.id) { mutableIntStateOf(0) }
    var mode by rememberSaveable(project.id, project.settings.commitMode) { mutableStateOf(project.settings.commitMode) }
    var dryRun by rememberSaveable { mutableStateOf(false) }
    var details by rememberSaveable(project.id) { mutableStateOf(false) }
    var confirmRemove by rememberSaveable(project.id) { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.pickZip(project.id, uri, mode, dryRun)
    }

    ShowSnackbar(host, model.builds.messages[project.id] ?: model.builds.infos[project.id]) {
        model.builds.consumeMessages(project.id)
    }
    ShowSnackbar(host, model.incoming.error) { model.incoming.clearError() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ProjectHeader(
            project = project,
            status = status,
            canImport = model.fileAccess && !model.incoming.loading && session?.busy != true,
            fileAccess = model.fileAccess,
            menu = {
                ProjectMenu(
                    project = project,
                    busy = session?.busy == true,
                    onDetails = { details = true },
                    onHistory = { model.show(Screen.History) },
                    onPin = { model.update(library.togglePin(project.id)) },
                    onMove = { model.update(library.move(project.id, it)) },
                    onEdit = { model.show(Screen.Form(project.id)) },
                    onClose = { model.update(library.close(project.id)) },
                    onRemove = { confirmRemove = true },
                )
            },
            onImport = { tab = 0; picker.launch(ZIP_TYPES) },
        )
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Import") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Build") })
        }
        if (tab == 0) {
            ImportSection(model, project, host, mode, { mode = it }, dryRun, { dryRun = it })
        } else {
            BuildSection(model, project, record)
        }
    }

    if (details) CloneDetailsDialog(project, model.fileAccess) { details = false }
    if (confirmRemove) {
        ConfirmDialog(
            title = "Remove project?",
            text = "\"${project.name}\" is removed from ZipShip. Its folder and files stay on your phone.",
            action = "Remove",
            onConfirm = { confirmRemove = false; model.removeProject(project.id) },
            onDismiss = { confirmRemove = false },
        )
    }
}
