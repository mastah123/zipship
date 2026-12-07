package com.zipship.app.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipship.app.storage.FileAccess
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

/** All permissions in one place, each with its state and where to switch it on. */
@Composable
fun PermissionsCard(model: AppViewModel) {
    val context = LocalContext.current
    fun openNotificationSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
        )
    }
    fun openInstallSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
            )
        }
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        model.refreshPermissions()
        if (!granted) openNotificationSettings()
    }

    SectionCard("Permissions") {
        PermissionRow(
            title = "All files access",
            allowed = model.fileAccess,
            hint = "Needed to clone and update project folders. Tap Allow, then switch on \"Allow access to manage all files\".",
            onClick = { FileAccess.openSettings(context) },
        )
        PermissionRow(
            title = "Install apps",
            allowed = model.installApps,
            hint = "Lets ZipShip open Android's installer for downloaded APKs. Tap Allow, then switch on \"Allow from this source\".",
            onClick = ::openInstallSettings,
        )
        PermissionRow(
            title = "Notifications",
            allowed = model.notifications,
            hint = "Optional. Get told when a build passes, fails or is ready to install.",
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    request.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    openNotificationSettings()
                }
            },
        )
    }
}

@Composable
private fun PermissionRow(title: String, allowed: Boolean, hint: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (allowed) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = if (allowed) "Allowed" else "Not allowed",
            tint = if (allowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(24.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                if (allowed) "Allowed" else hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (allowed) TextButton(onClick = onClick) { Text("Manage") } else Button(onClick = onClick) { Text("Allow") }
    }
}
