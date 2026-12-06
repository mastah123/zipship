package com.zipship.app.ui

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import com.zipship.app.build.BuildEvaluator
import com.zipship.app.build.BuildHub
import com.zipship.app.build.BuildRecord
import com.zipship.app.build.BuildState
import com.zipship.app.build.BuildWatchService
import com.zipship.app.git.ErrorText
import com.zipship.app.git.GitAccess
import com.zipship.app.github.ActionsApi
import com.zipship.app.model.Project
import com.zipship.app.model.RepoUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** User actions on builds. */
class BuildController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val token: () -> String?,
) {
    val messages = mutableStateMapOf<String, String>()
    private val busy = mutableStateMapOf<String, Boolean>()

    fun isBusy(projectId: String) = busy[projectId] == true

    fun watch(project: Project, sha: String) {
        val url = RepoUrl.parse(project.repoUrl) ?: return
        messages.remove(project.id)
        BuildHub.put(BuildRecord(project.id, project.name, url.owner, url.repo, sha, System.currentTimeMillis()))
        BuildWatchService.start(context, project.id)
    }

    /** Follows whatever commit the clone currently points at. */
    fun checkLatest(project: Project) = act(project.id) {
        val sha = withContext(Dispatchers.IO) {
            GitAccess.open(File(project.folder)).use { it.repository.resolve("HEAD")?.name }
        }
        if (sha == null) messages[project.id] = "This project has no commits yet." else watch(project, sha)
    }

    fun resume(record: BuildRecord) =
        restart(record.copy(state = BuildState.WAITING, note = null))

    fun downloadNow(record: BuildRecord) =
        restart(record.copy(state = BuildState.WAITING, allowMetered = true, downloadPending = false, note = null))

    fun rerun(record: BuildRecord) = act(record.projectId) {
        val current = token() ?: run {
            messages[record.projectId] = "Add a GitHub token in Settings."
            return@act
        }
        val failed = record.runs.filter(BuildEvaluator::failed)
        withContext(Dispatchers.IO) {
            val api = ActionsApi(current, record.owner, record.repo)
            failed.forEach { api.rerunFailed(it.id) }
        }
        restart(
            record.copy(
                state = BuildState.WAITING,
                failure = null,
                note = null,
                requiredAttempts = failed.associate { it.id.toString() to it.attempt + 1 },
            ),
        )
    }

    /** Restarts watches that Android interrupted. */
    fun resumeInterrupted() {
        BuildHub.records.value.values.filter { it.state.active }
            .forEach { BuildWatchService.start(context, it.projectId) }
    }

    private fun restart(record: BuildRecord) {
        messages.remove(record.projectId)
        BuildHub.put(record.copy(startedAt = System.currentTimeMillis()))
        BuildWatchService.start(context, record.projectId)
    }

    private fun act(projectId: String, block: suspend () -> Unit) {
        if (isBusy(projectId)) return
        busy[projectId] = true
        messages.remove(projectId)
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messages[projectId] = ErrorText.describe(e, token())
            } finally {
                busy[projectId] = false
            }
        }
    }
}
