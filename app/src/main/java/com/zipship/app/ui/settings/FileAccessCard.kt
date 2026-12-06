package com.zipship.app.ui.settings

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zipship.app.storage.FileAccess
import com.zipship.app.ui.common.SectionCard

@Composable
fun FileAccessCard(granted: Boolean) {
    val context = LocalContext.current
    SectionCard("All files access") {
        Text(if (granted) "✓ Allowed" else "Needed to clone and update project folders on your phone.")
        if (granted) {
            OutlinedButton(onClick = { FileAccess.openSettings(context) }) { Text("Manage") }
        } else {
            Button(onClick = { FileAccess.openSettings(context) }) { Text("Allow") }
        }
    }
}
