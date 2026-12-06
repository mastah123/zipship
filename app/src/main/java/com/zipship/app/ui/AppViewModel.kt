package com.zipship.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zipship.app.data.AppStore
import com.zipship.app.data.ProjectLibrary
import com.zipship.app.data.TokenVault
import com.zipship.app.storage.FileAccess
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Setup : Screen
    data object Home : Screen
    data object Settings : Screen
    data class Form(val projectId: String?) : Screen
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = AppStore(application)
    private val vault = TokenVault(application)

    var library by mutableStateOf(store.loadLibrary())
        private set
    var screen by mutableStateOf<Screen>(if (store.setupDone) Screen.Home else Screen.Setup)
        private set
    var fileAccess by mutableStateOf(FileAccess.isGranted())
        private set

    val tokens = TokenController(vault, viewModelScope)
    val form = FormController(
        scope = viewModelScope,
        token = { vault.load() },
        library = { library },
        onSaved = { project ->
            update(library.save(project))
            finishSetup()
        },
    )

    fun refreshPermissions() {
        fileAccess = FileAccess.isGranted()
    }

    fun update(next: ProjectLibrary) {
        library = next
        store.saveLibrary(next)
    }

    fun show(next: Screen) {
        if (next is Screen.Form) form.start(next.projectId)
        screen = next
    }

    fun finishSetup() {
        store.setupDone = true
        screen = Screen.Home
    }

    fun back() {
        if (form.busy) return
        screen = if (store.setupDone) Screen.Home else Screen.Setup
    }

    fun checkSavedToken() {
        viewModelScope.launch { tokens.check() }
    }
}
