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
                ProjectTabs(library.openProjects, library.activeId) { model.update(library.open(it)) }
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
                            onEdit = { model.show(Screen.Form(active.id)) },
                            onClose = { model.update(library.close(active.id)) },
                            onRemove = { model.removeProject(active.id) },
                        )
                    }
                }
                val closed = library.projects.filterNot { it.id in library.openIds }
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
