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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

@Composable
fun DownloadCard(model: AppViewModel) {
    SectionCard("Downloads") {
        Row(
            Modifier.fillMaxWidth().toggleable(model.downloadOnMobile, role = Role.Switch) {
                model.allowMobileDownloads(it)
            },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Download APKs on mobile data", Modifier.weight(1f))
            Switch(checked = model.downloadOnMobile, onCheckedChange = null)
        }
        Text("Off: ZipShip waits for Wi-Fi or another unmetered network.")
    }
}
