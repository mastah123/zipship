package com.zipship.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.zipship.app.ui.build.InstallPrompt
import com.zipship.app.ui.build.LogScreen
import com.zipship.app.ui.history.HistoryScreen
import com.zipship.app.ui.importzip.DiffScreen
import com.zipship.app.ui.importzip.PickProjectScreen
import com.zipship.app.ui.lock.LockScreen
import com.zipship.app.ui.projects.HomeScreen
import com.zipship.app.ui.projects.ProjectFormScreen
import com.zipship.app.ui.settings.SettingsScreen
import com.zipship.app.ui.setup.SetupScreen

@Composable
fun AppRoot(model: AppViewModel) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        model.refreshPermissions()
        model.builds.resumeInterrupted()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.lock.onStart() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        model.imports.cancelCountdowns()
        model.lock.onStop()
    }

    if (model.lock.locked) LockScreen(model.lock) else AppContent(model)
}

@Composable
private fun AppContent(model: AppViewModel) {
    val screen = model.screen
    BackHandler(enabled = screen != Screen.Home && screen != Screen.Setup) { model.back() }

    when (screen) {
        Screen.Setup -> SetupScreen(model)
        Screen.Home -> HomeScreen(model)
        Screen.Settings -> SettingsScreen(model)
        is Screen.Form -> ProjectFormScreen(model, isNew = screen.projectId == null)
        Screen.PickProject -> PickProjectScreen(model)
        is Screen.Diff -> DiffScreen(model, screen.projectId, screen.path)
        is Screen.Log -> LogScreen(model, screen.projectId)
        is Screen.History -> HistoryScreen(model, screen.projectId)
    }
    InstallPrompt()
}
