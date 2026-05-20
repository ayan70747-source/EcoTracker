package com.example.ecotracker.ui.settings

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotracker.data.ActivityRepository
import com.example.ecotracker.data.SettingsRepository
import com.example.ecotracker.data.ThemeMode
import com.example.ecotracker.data.UserSettings
import com.example.ecotracker.util.CsvExporter
import com.example.ecotracker.work.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val activityRepository: ActivityRepository,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings(),
        )

    fun setUserName(name: String) = viewModelScope.launch { settingsRepository.setUserName(name) }
    fun setOnboardingDone() = viewModelScope.launch { settingsRepository.setOnboardingDone(true) }

    fun completeOnboarding(name: String, goalKg: Float) = viewModelScope.launch {
        settingsRepository.setUserName(name.trim())
        settingsRepository.setWeeklyGoal(goalKg)
        settingsRepository.setOnboardingDone(true)
    }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    fun setWeeklyGoal(kg: Float) = viewModelScope.launch { settingsRepository.setWeeklyGoal(kg) }

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setReminderEnabled(enabled) }
        if (enabled) ReminderScheduler.schedule(context) else ReminderScheduler.cancel(context)
    }

    fun clearAllData() = viewModelScope.launch { activityRepository.clearAll() }

    /** Builds a CSV share intent on a background coroutine, then hands it back via [onReady]. */
    fun exportCsv(context: Context, onReady: (Intent?) -> Unit) {
        viewModelScope.launch {
            val logs = activityRepository.getAllOnce()
            onReady(CsvExporter.createShareIntent(context, logs))
        }
    }
}
