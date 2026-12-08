package com.zipship.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zipship.app.model.ThemeMode
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.SectionCard

/** Light, dark, or follow the phone. */
@Composable
fun AppearanceCard(model: AppViewModel) {
    SectionCard("Appearance") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = model.themeMode == mode,
                    onClick = { model.chooseTheme(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier,
                )
            }
        }
        Text("System follows the phone's light or dark setting.")
    }
}
