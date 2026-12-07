package com.zipship.app.ui.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipship.app.model.Project
import com.zipship.app.ui.build.ProjectStatus

/** Open projects as tabs. Tapping the active one again opens its menu. */
@Composable
fun ProjectTabs(
    open: List<Project>,
    activeId: String?,
    status: (String) -> ProjectStatus?,
    canEdit: (String) -> Boolean,
    onSelect: (String) -> Unit,
    onAction: (Project, TabAction) -> Unit,
) {
    val selected = open.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
    var menuFor by remember { mutableStateOf<String?>(null) }
    ScrollableTabRow(selectedTabIndex = selected, edgePadding = 8.dp) {
        open.forEachIndexed { index, project ->
            val isActive = index == selected
            Tab(
                selected = isActive,
                onClick = { if (isActive) menuFor = project.id else onSelect(project.id) },
                text = {
                    Box {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            status(project.id)?.let { dot ->
                                Box(
                                    Modifier.size(8.dp).background(dot.color, CircleShape)
                                        .semantics { contentDescription = dot.description },
                                )
                            }
                            Text(project.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (isActive) Icon(Icons.Default.ArrowDropDown, contentDescription = "Tab menu")
                        }
                        TabMenu(
                            expanded = menuFor == project.id && isActive,
                            project = project,
                            canEdit = canEdit(project.id),
                            onDismiss = { menuFor = null },
                            onAction = { onAction(project, it) },
                        )
                    }
                },
            )
        }
    }
}
