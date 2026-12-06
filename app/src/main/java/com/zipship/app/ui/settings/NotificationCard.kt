package com.zipship.app.ui.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun NotificationCard(model: AppViewModel) {
    val context = LocalContext.current
    fun openSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
        )
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        model.refreshPermissions()
        if (!granted) openSettings()
    }
    SectionCard("Notifications") {
        if (model.notifications) {
            Text("✓ Allowed")
            OutlinedButton(onClick = ::openSettings) { Text("Manage") }
        } else {
            Text("Get told when a build passes, fails or is ready to install.")
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        request.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        openSettings()
                    }
                },
            ) { Text("Allow") }
        }
    }
}
