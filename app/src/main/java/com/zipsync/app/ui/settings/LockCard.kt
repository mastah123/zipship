package com.zipsync.app.ui.settings

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.common.SectionCard

@Composable
fun LockCard(model: AppViewModel) {
    val context = LocalContext.current
    val lock = model.lock
    SectionCard("App lock") {
        SettingRow(
            icon = Icons.Default.Lock,
            title = "Ask for fingerprint or screen lock",
            text = "The app locks after 30 seconds away. Off by default.",
            modifier = Modifier.toggleable(lock.enabled, role = Role.Switch) { on ->
                if (on) lock.enable(context) else lock.disable(context)
            },
        ) { Switch(checked = lock.enabled, onCheckedChange = null) }
        lock.message?.let { SettingNote(it, MaterialTheme.colorScheme.error) }
    }
}
