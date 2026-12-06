package com.zipship.app.ui.projects

import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipship.app.model.Project

@Composable
fun ProjectTabs(open: List<Project>, activeId: String?, onSelect: (String) -> Unit) {
    val selected = open.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
    ScrollableTabRow(selectedTabIndex = selected, edgePadding = 8.dp) {
        open.forEachIndexed { index, project ->
            Tab(
                selected = index == selected,
                onClick = { onSelect(project.id) },
                text = { Text(project.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}
