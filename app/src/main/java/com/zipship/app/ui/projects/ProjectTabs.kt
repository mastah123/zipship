package com.zipship.app.ui.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipship.app.model.Project
import com.zipship.app.ui.build.ProjectStatus

@Composable
fun ProjectTabs(
    open: List<Project>,
    activeId: String?,
    status: (String) -> ProjectStatus?,
    onSelect: (String) -> Unit,
) {
    val selected = open.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
    ScrollableTabRow(selectedTabIndex = selected, edgePadding = 8.dp) {
        open.forEachIndexed { index, project ->
            Tab(
                selected = index == selected,
                onClick = { onSelect(project.id) },
                text = {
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
                    }
                },
            )
        }
    }
}
