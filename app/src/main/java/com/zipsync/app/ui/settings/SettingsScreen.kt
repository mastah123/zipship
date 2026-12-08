package com.zipsync.app.ui.settings

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import com.zipsync.app.model.ThemeMode
import com.zipsync.app.ui.common.MoonIcon
import com.zipsync.app.ui.common.SunIcon
import com.zipsync.app.ui.theme.isDarkTheme
import androidx.compose.runtime.Composable
import com.zipsync.app.BuildInfo
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.common.MainNavigation
import com.zipsync.app.ui.common.ScreenScaffold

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
        SettingNote("ZipSync ${BuildInfo.versionName()}")
    }
}
