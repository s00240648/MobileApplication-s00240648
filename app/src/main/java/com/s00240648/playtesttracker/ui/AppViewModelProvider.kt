package com.s00240648.playtesttracker.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.s00240648.playtesttracker.PlaytestApplication
import com.s00240648.playtesttracker.ui.bugdetail.BugDetailViewModel
import com.s00240648.playtesttracker.ui.bugedit.BugEditViewModel
import com.s00240648.playtesttracker.ui.projectdetail.ProjectDetailViewModel
import com.s00240648.playtesttracker.ui.projects.ProjectsViewModel
import com.s00240648.playtesttracker.ui.settings.SettingsViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            ProjectsViewModel(app().container.projectRepository)
        }
        initializer {
            ProjectDetailViewModel(
                createSavedStateHandle(),
                app().container.projectRepository,
                app().container.bugRepository
            )
        }
        initializer {
            BugEditViewModel(
                createSavedStateHandle(),
                app().container.bugRepository
            )
        }
        initializer {
            BugDetailViewModel(
                createSavedStateHandle(),
                app().container.bugRepository
            )
        }
        initializer {
            SettingsViewModel(
                app().container.settingsRepository,
                app().applicationContext
            )
        }
    }
}

fun CreationExtras.app(): PlaytestApplication =
    (this[APPLICATION_KEY] as PlaytestApplication)
