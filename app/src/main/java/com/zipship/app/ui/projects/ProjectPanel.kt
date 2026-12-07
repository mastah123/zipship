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
import com.zipship.app.ui.history.HistoryTab
import com.zipship.app.ui.build.BuildSection
import com.zipship.app.ui.build.ProjectStatus
import com.zipship.app.ui.common.ShowSnackbar
import com.zipship.app.ui.importzip.ImportSection
import com.zipship.app.ui.importzip.ZIP_TYPES

/** One project: header, then Details, Import, Build and History tabs. */
@Composable
fun ProjectPanel(
    model: AppViewModel,
    project: Project,
    status: ProjectStatus?,
    record: BuildRecord?,
    host: SnackbarHostState,
) {
    val session = model.imports.session(project.id)
    var tab by rememberSaveable(project.id) { mutableIntStateOf(TAB_IMPORT) }
    var mode by rememberSaveable(project.id, project.settings.commitMode) { mutableStateOf(project.settings.commitMode) }
    var dryRun by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.pickZip(project.id, uri, mode, dryRun)
    }

    ShowSnackbar(host, model.builds.messages[project.id] ?: model.builds.infos[project.id]) {
        model.builds.consumeMessages(project.id)
    }
    ShowSnackbar(host, model.incoming.error) { model.incoming.clearError() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TabRow(selectedTabIndex = tab) {
            TABS.forEachIndexed { index, name ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(name) })
            }
        }
        when (tab) {
            TAB_DETAILS -> DetailsSection(
                project = project,
                fileAccess = model.fileAccess,
                record = record,
                canEdit = session?.busy != true,
                onEdit = { model.show(Screen.Form(project.id)) },
                onOpenBuild = { tab = TAB_BUILD },
                captureVersion = model.builds::captureVersion,
            )
            TAB_IMPORT -> {
                ProjectHeader(
                    project = project,
                    status = status,
                    canImport = model.fileAccess && !model.incoming.loading && session?.busy != true,
                    fileAccess = model.fileAccess,
                    onImport = { picker.launch(ZIP_TYPES) },
                )
                ImportSection(model, project, host, mode, { mode = it }, dryRun, { dryRun = it })
            }
            TAB_BUILD -> BuildSection(model, project, record)
            else -> HistoryTab(model, project, host)
        }
    }
}

private val TABS = listOf("Details", "Import", "Build", "History")
private const val TAB_DETAILS = 0
private const val TAB_IMPORT = 1
private const val TAB_BUILD = 2
