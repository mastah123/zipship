package com.zipsync.app.share

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.zipsync.app.MainActivity
import com.zipsync.app.R
import com.zipsync.app.data.ProjectLibrary

/** Publishes projects as shortcuts that can appear directly in the Android share sheet. */
object ShareTargets {
    private const val CATEGORY = "com.zipsync.app.ZIP_TARGET"
    private const val LIMIT = 4

    fun publish(context: Context, library: ProjectLibrary) {
        val ordered = (listOfNotNull(library.active) + library.openProjects + library.projects).distinctBy { it.id }
        val shortcuts = ordered.take(LIMIT).mapIndexed { rank, project ->
            val intent = Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .putExtra(IntentReader.EXTRA_PROJECT, project.id)
            ShortcutInfoCompat.Builder(context, project.id)
                .setShortLabel(project.name)
                .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                .setCategories(setOf(CATEGORY))
                .setIntent(intent)
                .setLongLived(true)
                .setRank(rank)
                .build()
        }
        runCatching { ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts) }
    }
}
