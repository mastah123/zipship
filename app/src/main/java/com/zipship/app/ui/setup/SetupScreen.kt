package com.zipship.app.ui.setup

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.Screen
import com.zipship.app.ui.common.ScreenScaffold
import com.zipship.app.ui.common.SectionCard
import com.zipship.app.ui.settings.FileAccessCard
import com.zipship.app.ui.settings.NotificationCard
import com.zipship.app.ui.settings.TokenCard

@Composable
fun SetupScreen(model: AppViewModel) {
    ScreenScaffold("Set up ZipShip") {
        Text("Complete these steps. Notifications are optional.")
        FileAccessCard(model.fileAccess)
        TokenCard(model)
        NotificationCard(model)
        SectionCard("First repository") {
            Text("Add a repository and choose its folder.")
            Button(
                onClick = { model.show(Screen.Form(null)) },
                enabled = model.fileAccess && model.tokens.saved,
            ) { Text("Add repository") }
        }
        TextButton(onClick = model::finishSetup) { Text("Skip for now") }
    }
}
