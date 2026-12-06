package com.zipship.app.ui.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zipship.app.build.BuildHub
import com.zipship.app.git.RepoManager
import com.zipship.app.ui.build.BuildSection
import com.zipship.app.ui.build.ProjectStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.Screen
import com.zipship.app.ui.common.SectionCard
import com.zipship.app.ui.importzip.ImportSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(model: AppViewModel) {
    val library = model.library
    val active = library.active
    val records by BuildHub.records.collectAsStateWithLifecycle()
    val stages = library.openProjects.map { model.imports.session(it.id)?.stage }
    val uncommitted by produceState(emptySet<String>(), library.openProjects, stages, model.fileAccess) {
        value = withContext(Dispatchers.IO) {
            library.openProjects
                .filter { runCatching { RepoManager(null).status(File(it.folder)).changedFiles > 0 }.getOrDefault(false) }
                .map { it.id }
                .toSet()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZipShip") },
                actions = {
                    IconButton(onClick = { model.show(Screen.Form(null)) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add project")
                    }
                    IconButton(onClick = { model.show(Screen.Settings) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (library.openProjects.isNotEmpty()) {
                ProjectTabs(
                    library.openProjects,
                    library.activeId,
                    status = { ProjectStatus.of(records[it], it in uncommitted) },
                ) { model.update(library.open(it)) }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (active != null) {
                    key(active.id) {
                        ProjectPanel(
                            project = active,
                            fileAccess = model.fileAccess,
                            busy = model.imports.session(active.id)?.busy == true,
                            revision = model.imports.session(active.id)?.stage,
                            importSection = { ImportSection(model, active) },
                            buildSection = { BuildSection(model, active, records[active.id]) },
                            onEdit = { model.show(Screen.Form(active.id)) },
                            onClose = { model.update(library.close(active.id)) },
                            onRemove = { model.removeProject(active.id) },
                            onHistory = { model.show(Screen.History(active.id)) },
                            onPin = { model.update(library.togglePin(active.id)) },
                            onMove = { model.update(library.move(active.id, it)) },
                        )
                    }
                }
                val closed = library.projects.filterNot { it.id in library.openIds }.sortedByDescending { it.pinned }
                if (closed.isNotEmpty()) {
                    SectionCard("Saved projects") {
                        closed.forEach { project ->
                            OutlinedButton(
                                onClick = { model.update(library.open(project.id)) },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Open ${project.name}") }
                        }
                    }
                }
                if (library.projects.isEmpty()) {
                    Text("No projects yet.")
                    OutlinedButton(onClick = { model.show(Screen.Form(null)) }) { Text("Add project") }
                }
            }
        }
    }
}
