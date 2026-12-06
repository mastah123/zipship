package com.zipship.app.ui.projects

import com.zipship.app.ui.common.SkeletonLines
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zipship.app.storage.FileAccess
import com.zipship.app.storage.Folders
import java.io.File

@Composable
fun FolderPickerDialog(start: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val root = remember { File(FileAccess.root) }
    var current by remember { mutableStateOf(File(start).takeIf { start.isNotBlank() && it.isDirectory } ?: root) }
    var newName by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    val children by produceState<List<File>?>(null, current) {
        value = null
        value = withContext(Dispatchers.IO) { Folders.children(current) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose folder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(current.path)
                if (current != root) {
                    TextButton(onClick = { current = current.parentFile ?: root }) { Text("↑ Up") }
                }
                if (children == null) SkeletonLines(3)
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    items(children.orEmpty(), key = { it.path }) { folder ->
                        TextButton(onClick = { current = folder }, modifier = Modifier.fillMaxWidth()) {
                            Text("📁 ${folder.name}")
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it; failed = false },
                        label = { Text("New folder") },
                        singleLine = true,
                        isError = failed,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        enabled = newName.isNotBlank(),
                        onClick = {
                            val created = Folders.create(current, newName)
                            if (created == null) failed = true else { current = created; newName = "" }
                        },
                    ) { Text("Create") }
                }
                if (failed) Text("Couldn't create that folder. Check the name.")
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(current.path) }, enabled = current != root) { Text("Use this folder") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
