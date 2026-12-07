package com.zipship.app.ui.projects

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zipship.app.model.Project

/** Everything that used to be a row of text buttons under the project. */
@Composable
fun ProjectMenu(
    project: Project,
    busy: Boolean,
    onDetails: () -> Unit,
    onHistory: () -> Unit,
    onPin: () -> Unit,
    onMove: (Int) -> Unit,
    onEdit: () -> Unit,
    onClose: () -> Unit,
    onRemove: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    fun item(text: String, enabled: Boolean = true, action: () -> Unit): @Composable () -> Unit = {
        DropdownMenuItem(text = { Text(text) }, enabled = enabled, onClick = { open = false; action() })
    }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Project menu") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            item("Clone details", action = onDetails)()
            item("History", action = onHistory)()
            item(if (project.pinned) "Unpin tab" else "Pin tab", action = onPin)()
            item("Move tab left") { onMove(-1) }()
            item("Move tab right") { onMove(1) }()
            HorizontalDivider()
            item("Edit project", enabled = !busy, action = onEdit)()
            item("Close tab", action = onClose)()
            item("Remove project", enabled = !busy, action = onRemove)()
        }
    }
}
