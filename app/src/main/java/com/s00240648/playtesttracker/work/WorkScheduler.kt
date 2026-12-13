package com.s00240648.playtesttracker.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.UUID
import java.util.concurrent.TimeUnit

object WorkScheduler {
    private const val DIGEST_WORK_NAME = "bug_digest"

    fun scheduleDaily(context: Context) {
        val request = PeriodicWorkRequestBuilder<BugDigestWorker>(1, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder().setRequiresBatteryNotLow(true).build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DIGEST_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelDaily(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DIGEST_WORK_NAME)
    }

    fun runNow(context: Context): UUID {
        val request = OneTimeWorkRequestBuilder<BugDigestWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
        return request.id
    }
}
