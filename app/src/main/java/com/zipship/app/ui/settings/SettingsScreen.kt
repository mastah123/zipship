package com.zipship.app.ui.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.zipship.app.BuildInfo
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.MainNavigation
import com.zipship.app.ui.common.ScreenScaffold

@Composable
fun SettingsScreen(model: AppViewModel) {
    ScreenScaffold(
        "Settings",
        onBack = if (model.incoming.pending != null) model::back else null,
        bottomBar = { MainNavigation(model) },
    ) {
        FileAccessCard(model.fileAccess)
        TokenCard(model)
        NotificationCard(model)
        DownloadCard(model)
        LockCard(model)
        BackupCard(model)
        Text("ZipShip ${BuildInfo.versionName()}")
    }
}
