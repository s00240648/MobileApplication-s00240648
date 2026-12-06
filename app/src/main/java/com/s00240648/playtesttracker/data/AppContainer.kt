package com.s00240648.playtesttracker.data

import android.content.Context

interface AppContainer {
    val projectRepository: ProjectRepository
    val bugRepository: BugRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database by lazy { PlaytestDatabase.getDatabase(context) }

    override val projectRepository: ProjectRepository by lazy {
        OfflineProjectRepository(database.projectDao())
    }

    override val bugRepository: BugRepository by lazy {
        OfflineBugRepository(database.bugDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(context)
    }
}
