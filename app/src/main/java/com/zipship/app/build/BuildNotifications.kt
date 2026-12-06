package com.zipship.app.build

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.zipship.app.MainActivity
import com.zipship.app.R
import com.zipship.app.share.IntentReader

object BuildNotifications {
    const val WATCH_ID = 1
    private const val WATCH = "watching"
    private const val RESULT = "results"

    fun createChannels(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannels(
            listOf(
                NotificationChannel(WATCH, "Build watching", NotificationManager.IMPORTANCE_LOW),
                NotificationChannel(RESULT, "Build results", NotificationManager.IMPORTANCE_DEFAULT),
            ),
        )
    }

    fun watching(context: Context, count: Int): Notification =
        NotificationCompat.Builder(context, WATCH)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (count > 1) "Watching $count builds" else "Watching build")
            .setOngoing(true)
            .setContentIntent(open(context, null))
            .build()

    fun result(context: Context, record: BuildRecord) {
        val text = when {
            record.state == BuildState.FAILED -> "Build failed"
            record.apks.isNotEmpty() -> "Ready to install"
            record.state == BuildState.PASSED -> record.note ?: "Build passed"
            else -> record.note ?: "Build watching stopped"
        }
        val notification = NotificationCompat.Builder(context, RESULT)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(record.projectName)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(open(context, record.projectId))
            .build()
        // Silently does nothing when notifications are not allowed.
        context.getSystemService(NotificationManager::class.java).notify(record.projectId, 2, notification)
    }

    private fun open(context: Context, projectId: String?): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        projectId?.let { intent.putExtra(IntentReader.EXTRA_PROJECT, it) }
        return PendingIntent.getActivity(
            context, projectId?.hashCode() ?: 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
