package com.zipship.app.ui.settings

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun DownloadCard(model: AppViewModel) {
    SectionCard("Downloads") {
        SettingRow(
            icon = Icons.Default.Refresh,
            title = "Download APKs on mobile data",
            text = "Off: ZipShip waits for Wi-Fi or another unmetered network.",
            modifier = Modifier.toggleable(model.downloadOnMobile, role = Role.Switch) { model.allowMobileDownloads(it) },
        ) { Switch(checked = model.downloadOnMobile, onCheckedChange = null) }
    }
}
