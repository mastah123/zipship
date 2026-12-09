package com.zipsync.app.ui.settings

import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.common.SectionCard

@Composable
fun DownloadCard(model: AppViewModel) {
    SectionCard("Builds and downloads") {
        SettingRow(
            icon = Icons.Default.Refresh,
            title = "Download APKs on mobile data",
            text = "Off: ZipSync waits for Wi-Fi or another unmetered network.",
            modifier = Modifier.toggleable(model.downloadOnMobile, role = Role.Switch) { model.allowMobileDownloads(it) },
        ) { Switch(checked = model.downloadOnMobile, onCheckedChange = null) }
        SettingRow(
            icon = Icons.Default.Build,
            title = "Re-run failed builds once",
            text = "If a build fails because of a network problem, not a code error, ZipSync re-runs it one time.",
            modifier = Modifier.toggleable(model.autoRerun, role = Role.Switch) { model.chooseAutoRerun(it) },
        ) { Switch(checked = model.autoRerun, onCheckedChange = null) }
        SettingRow(
            icon = Icons.Default.Refresh,
            title = "Recheck when the network returns",
            text = "Resumes builds that stopped, pushes again after a lost connection, and refreshes the history.",
            modifier = Modifier.toggleable(model.autoRecheck, role = Role.Switch) { model.chooseAutoRecheck(it) },
        ) { Switch(checked = model.autoRecheck, onCheckedChange = null) }
        SettingRow(
            icon = Icons.Default.Info,
            title = "Vibration and sound",
            text = "A short buzz when a push finishes, and a buzz with a tone when a build finishes.",
            modifier = Modifier.toggleable(model.feedback, role = Role.Switch) { model.chooseFeedback(it) },
        ) { Switch(checked = model.feedback, onCheckedChange = null) }
        SettingRow(
            icon = Icons.Default.Delete,
            title = "Keep recent builds",
            text = "How many downloaded builds are kept per project. Older ones are deleted after the next download.",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { count ->
                FilterChip(
                    selected = model.keepBuilds == count,
                    onClick = { model.chooseKeepBuilds(count) },
                    label = { Text(if (count == 1) "Latest only" else "Latest $count") },
                )
            }
        }
    }
}
