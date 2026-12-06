package com.zipship.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zipship.app.ui.projects.HomeScreen
import com.zipship.app.ui.projects.ProjectFormScreen
import com.zipship.app.ui.settings.SettingsScreen
import com.zipship.app.ui.setup.SetupScreen

@Composable
fun AppRoot(model: AppViewModel = viewModel()) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.refreshPermissions() }

    val screen = model.screen
    BackHandler(enabled = screen is Screen.Form || screen is Screen.Settings) { model.back() }

    when (screen) {
        Screen.Setup -> SetupScreen(model)
        Screen.Home -> HomeScreen(model)
        Screen.Settings -> SettingsScreen(model)
        is Screen.Form -> ProjectFormScreen(model, isNew = screen.projectId == null)
    }
}
