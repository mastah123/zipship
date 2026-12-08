package com.zipsync.app.ui.build

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** The vertical 3-dot menu of the Build pop-up; it opens right below the dots. Download again only shows after a passed build. */
@Composable
fun BuildMenu(
    canRedownload: Boolean,
    canCheck: Boolean,
    canClear: Boolean,
    onRedownload: () -> Unit,
    onCheck: () -> Unit,
    onClear: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Build actions") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (canRedownload) {
                DropdownMenuItem(
                    text = { Text("Download again") },
                    leadingIcon = { Icon(Icons.Default.Refresh, null) },
                    onClick = { open = false; onRedownload() },
                )
            }
            DropdownMenuItem(
                text = { Text("Check latest commit") },
                leadingIcon = { Icon(Icons.Default.Refresh, null) },
                enabled = canCheck,
                onClick = { open = false; onCheck() },
            )
            DropdownMenuItem(
                text = { Text("Clear downloads") },
                leadingIcon = { Icon(Icons.Default.Delete, null) },
                enabled = canClear,
                onClick = { open = false; onClear() },
            )
        }
    }
}
