package com.example.ecotracker.di

import android.content.Context
import com.example.ecotracker.data.ActivityRepository
import com.example.ecotracker.data.ChallengeRepository
import com.example.ecotracker.data.EcoTrackDatabase
import com.example.ecotracker.data.SettingsRepository

/**
 * Manual dependency-injection container. Builds the database once and exposes the
 * repositories the ViewModels depend on, owned by [EcoTrackerApplication].
 */
class AppContainer(context: Context) {
    private val database = EcoTrackDatabase.getDatabase(context)

    val activityRepository: ActivityRepository = ActivityRepository(database.activityLogDao())
    val challengeRepository: ChallengeRepository = ChallengeRepository(database.challengeDao())
    val settingsRepository: SettingsRepository = SettingsRepository(context.applicationContext)
}
