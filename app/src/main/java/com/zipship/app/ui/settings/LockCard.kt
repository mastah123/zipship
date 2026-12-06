package com.zipship.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun LockCard(model: AppViewModel) {
    val context = LocalContext.current
    val lock = model.lock
    SectionCard("App lock") {
        Row(
            Modifier.fillMaxWidth().toggleable(lock.enabled, role = Role.Switch) { on ->
                if (on) lock.enable(context) else lock.disable(context)
            },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Ask for fingerprint or screen lock", Modifier.weight(1f))
            Switch(checked = lock.enabled, onCheckedChange = null)
        }
        Text("The app locks after 30 seconds away. Off by default.")
        lock.message?.let { Text(it) }
    }
}
