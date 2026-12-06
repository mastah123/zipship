package com.zipship.app.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zipship.app.data.AppStore
import com.zipship.app.data.ProjectLibrary
import com.zipship.app.data.TokenVault
import com.zipship.app.model.CommitMode
import com.zipship.app.share.IncomingZip
import com.zipship.app.share.ShareTargets
import com.zipship.app.ui.importzip.ImportController
import com.zipship.app.ui.importzip.IncomingController
import com.zipship.app.storage.FileAccess
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Setup : Screen
    data object Home : Screen
    data object Settings : Screen
    data object PickProject : Screen
    data class Form(val projectId: String?) : Screen
    data class Diff(val projectId: String, val path: String) : Screen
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
            imports.dismiss(project.id)
            update(library.save(project))
            finishSetup()
        },
    )
    val imports = ImportController(application, viewModelScope, { vault.load() }, { library.find(it) })
    val incoming = IncomingController(application, viewModelScope)

    init {
        ShareTargets.publish(application, library)
    }

    fun receive(uri: Uri, projectId: String?) {
        val target = projectId?.let { library.find(it) }
        screen = if (target == null) Screen.PickProject else Screen.Home
        incoming.receive(uri) { zip ->
            if (target != null) {
                importInto(target.id, zip, null)
                // The project is still busy with an earlier zip, so let the user choose.
                if (incoming.pending != null) screen = Screen.PickProject
            }
        }
        if (target != null) update(library.open(target.id))
    }

    fun openProject(id: String) {
        if (library.find(id) == null) return
        update(library.open(id))
        screen = Screen.Home
    }

    fun importInto(projectId: String, zip: IncomingZip, mode: CommitMode?) {
        val project = library.find(projectId) ?: return
        if (!imports.start(project, zip, mode ?: project.settings.commitMode)) return
        incoming.taken(zip)
        update(library.open(projectId))
        screen = Screen.Home
    }

    fun pickZip(projectId: String, uri: Uri, mode: CommitMode?) {
        incoming.receive(uri) { importInto(projectId, it, mode) }
    }

    fun removeProject(id: String) {
        imports.dismiss(id)
        update(library.remove(id))
    }

    fun refreshPermissions() {
        fileAccess = FileAccess.isGranted()
    }

    fun update(next: ProjectLibrary) {
        library = next
        store.saveLibrary(next)
        ShareTargets.publish(getApplication(), next)
    }

    fun show(next: Screen) {
        if (next is Screen.Form) form.start(next.projectId)
        screen = next
    }

    fun finishSetup() {
        store.setupDone = true
        screen = if (incoming.pending != null) Screen.PickProject else Screen.Home
    }

    fun back() {
        if (form.busy) return
        screen = when {
            (screen is Screen.Form || screen == Screen.Settings) && incoming.pending != null -> Screen.PickProject
            store.setupDone -> {
                if (screen == Screen.PickProject) incoming.discard()
                Screen.Home
            }
            else -> {
                if (screen == Screen.PickProject) incoming.discard()
                Screen.Setup
            }
        }
    }

    fun checkSavedToken() {
        viewModelScope.launch { tokens.check() }
    }
}
