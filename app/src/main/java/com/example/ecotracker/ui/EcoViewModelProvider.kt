package com.example.ecotracker.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ecotracker.EcoTrackerApplication
import com.example.ecotracker.ui.achievements.AchievementsViewModel
import com.example.ecotracker.ui.challenges.ChallengesViewModel
import com.example.ecotracker.ui.home.HomeViewModel
import com.example.ecotracker.ui.logs.LogsViewModel
import com.example.ecotracker.ui.settings.SettingsViewModel

/** Factory that wires repositories from [AppContainer] into every ViewModel. */
object EcoViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                activityRepository = container().activityRepository,
                challengeRepository = container().challengeRepository,
                settingsRepository = container().settingsRepository,
            )
        }
        initializer {
            LogsViewModel(activityRepository = container().activityRepository)
        }
        initializer {
            ChallengesViewModel(challengeRepository = container().challengeRepository)
        }
        initializer {
            AchievementsViewModel(
                activityRepository = container().activityRepository,
                challengeRepository = container().challengeRepository,
            )
        }
        initializer {
            SettingsViewModel(
                settingsRepository = container().settingsRepository,
                activityRepository = container().activityRepository,
            )
        }
    }
}

private fun CreationExtras.container() =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as EcoTrackerApplication).container
