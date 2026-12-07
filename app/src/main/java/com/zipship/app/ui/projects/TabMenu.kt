package com.zipship.app.ui.projects

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.zipship.app.model.Project

enum class TabAction { PIN, MOVE_LEFT, MOVE_RIGHT, CLOSE, EDIT }

/** The dropdown that opens when the active project tab is tapped again. */
@Composable
fun TabMenu(
    expanded: Boolean,
    project: Project,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onAction: (TabAction) -> Unit,
) {
    @Composable
    fun Item(text: String, action: TabAction, enabled: Boolean = true) {
        DropdownMenuItem(
            text = { Text(text) },
            enabled = enabled,
            onClick = { onDismiss(); onAction(action) },
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Item(if (project.pinned) "Unpin tab" else "Pin tab", TabAction.PIN)
        Item("Move tab left", TabAction.MOVE_LEFT)
        Item("Move tab right", TabAction.MOVE_RIGHT)
        Item("Close tab", TabAction.CLOSE)
        Item("Edit project", TabAction.EDIT, enabled = canEdit)
    }
}
