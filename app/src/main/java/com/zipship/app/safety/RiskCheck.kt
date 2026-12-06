package com.zipship.app.safety

import com.zipship.app.git.ChangePlan
import com.zipship.app.git.ChangeType
import com.zipship.app.model.ProjectSettings

/** Reasons to stop and ask, even in Auto mode. */
object RiskCheck {
    private const val PERCENT_MINIMUM = 5

    fun warnings(plan: ChangePlan, settings: ProjectSettings): List<String> {
        val result = mutableListOf<String>()
        val deleted = plan.count(ChangeType.DELETED)
        val percent = if (plan.trackedFiles == 0) 0 else deleted * 100 / plan.trackedFiles
        if (deleted > settings.maxDeletedFiles ||
            (deleted >= PERCENT_MINIMUM && percent > settings.maxDeletedPercent)
        ) {
            result += "Mass deletion: $deleted files ($percent% of the repository)"
        }
        val workflows = plan.changes.filter { it.path.startsWith(".github/workflows/", ignoreCase = true) }
        if (workflows.isNotEmpty()) result += "Workflow changes: ${workflows.joinToString { it.path }}"
        result += plan.secrets
        return result
    }
}
