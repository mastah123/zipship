package com.zipship.app.ui.build

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zipship.app.build.BuildHub

/** Pops up once when a downloaded build is ready. */
@Composable
fun InstallPrompt() {
    val records by BuildHub.records.collectAsStateWithLifecycle()
    val ready = records.values.firstOrNull { it.apks.isNotEmpty() && !it.prompted && !it.state.active } ?: return
    val dismiss = { BuildHub.markPrompted(ready.projectId) }

    AlertDialog(
        onDismissRequest = dismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ready to install", Modifier.weight(1f))
                IconButton(onClick = dismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
        },
        text = {
            Column(
                Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${ready.projectName} · commit ${ready.sha.take(7)}")
                ApkList(ready.apks)
            }
        },
        confirmButton = {},
    )
}
