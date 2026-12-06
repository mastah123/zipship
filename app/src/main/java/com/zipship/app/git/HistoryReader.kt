package com.zipship.app.git

import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.revwalk.RevWalk
import java.io.File

data class CommitEntry(val id: String, val message: String, val time: Long, val pushed: Boolean) {
    val shortId: String get() = id.take(7)
}

object HistoryReader {
    fun read(folder: File, branch: String, limit: Int = 30): List<CommitEntry> {
        GitAccess.open(folder).use { git ->
            val repository = git.repository
            if (repository.resolve(Constants.HEAD) == null) return emptyList()
            val remote = repository.resolve(Syncer.remoteRef(branch))
            RevWalk(repository).use { walk ->
                return git.log().setMaxCount(limit).call().map { commit ->
                    val pushed = remote != null &&
                        walk.isMergedInto(walk.parseCommit(commit), walk.parseCommit(remote))
                    CommitEntry(commit.name, commit.shortMessage, commit.commitTime * 1000L, pushed)
                }
            }
        }
    }
}
