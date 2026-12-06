package com.zipship.app.ui.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.zipship.app.BuildInfo
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ScreenScaffold

@Composable
fun SettingsScreen(model: AppViewModel) {
    ScreenScaffold("Settings", onBack = model::back) {
        FileAccessCard(model.fileAccess)
        TokenCard(model)
        NotificationCard(model)
        DownloadCard(model)
        LockCard(model)
        BackupCard(model)
        Text("ZipShip ${BuildInfo.versionName()}")
    }
}
