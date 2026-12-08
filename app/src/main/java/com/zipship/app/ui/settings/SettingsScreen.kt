package com.zipship.app.ui.settings

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import com.zipship.app.model.ThemeMode
import com.zipship.app.ui.common.MoonIcon
import com.zipship.app.ui.common.SunIcon
import com.zipship.app.ui.theme.isDarkTheme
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
        actions = {
            // Tapping switches straight between light and dark.
            val dark = isDarkTheme(model.themeMode)
            IconButton(onClick = { model.chooseTheme(if (dark) ThemeMode.LIGHT else ThemeMode.DARK) }) {
                Icon(if (dark) SunIcon else MoonIcon, contentDescription = if (dark) "Switch to light theme" else "Switch to dark theme")
            }
        },
    ) {
        PermissionsCard(model)
        TokenCard(model)
        DownloadCard(model)
        LockCard(model)
        BackupCard(model)
        SettingNote("ZipShip ${BuildInfo.versionName()}")
    }
}
