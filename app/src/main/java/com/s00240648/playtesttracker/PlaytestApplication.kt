package com.s00240648.playtesttracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.s00240648.playtesttracker.data.AppContainer
import com.s00240648.playtesttracker.data.DefaultAppContainer

class PlaytestApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            DIGEST_CHANNEL_ID,
            "Bug Digest",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily summary of open high-severity bugs"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val DIGEST_CHANNEL_ID = "bug_digest_channel"
    }
}