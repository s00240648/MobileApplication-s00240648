package com.s00240648.playtesttracker.work

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.s00240648.playtesttracker.MainActivity
import com.s00240648.playtesttracker.PlaytestApplication
import com.s00240648.playtesttracker.R
import com.s00240648.playtesttracker.data.PlaytestDatabase

class BugDigestWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = PlaytestDatabase.getDatabase(context)
            val bugs = db.bugDao().getOpenSevere()
            val count = bugs.size

            if (count > 0) {
                val message = "$count open High/Crash bug${if (count > 1) "s" else ""} need attention"
                showNotification(message)
            }

            Result.success(workDataOf("count" to count))
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(message: String) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PlaytestApplication.DIGEST_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Bug Digest")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
    }
}
