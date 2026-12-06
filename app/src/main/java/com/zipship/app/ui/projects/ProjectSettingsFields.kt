package com.zipship.app.ui.projects

import com.zipship.app.ui.common.CommitMessageNote
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.SettingsDraft
import com.zipship.app.ui.common.ModeChips

@Composable
fun ProjectSettingsFields(settings: SettingsDraft, enabled: Boolean, onChange: (SettingsDraft) -> Unit) {
    Text("Import settings", style = MaterialTheme.typography.titleMedium)
    ModeChips(settings.commitMode, enabled) { onChange(settings.copy(commitMode = it)) }
    CommitMessageNote()
    Row(
        Modifier.fillMaxWidth().toggleable(settings.cleanExtract, enabled, Role.Switch) {
            onChange(settings.copy(cleanExtract = it))
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Delete old files that are not in the zip", Modifier.weight(1f))
        Switch(checked = settings.cleanExtract, onCheckedChange = null, enabled = enabled)
    }
    OutlinedTextField(
        value = settings.keepList,
        onValueChange = { onChange(settings.copy(keepList = it)) },
        label = { Text("Never delete (one per line)") },
        enabled = enabled,
        minLines = 2,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = settings.defaultMessage,
        onValueChange = { onChange(settings.copy(defaultMessage = it)) },
        label = { Text("Default commit message") },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    )
    NumberField("Ask when deleting more than (files)", settings.maxFiles, enabled) {
        onChange(settings.copy(maxFiles = it))
    }
    NumberField("Or more than (% of files, 5 or more)", settings.maxPercent, enabled) {
        onChange(settings.copy(maxPercent = it))
    }
}

@Composable
private fun NumberField(label: String, value: String, enabled: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
