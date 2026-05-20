package com.example.ecotracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserSettings(
    val userName: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val weeklyGoalKg: Float = 50f,
    val onboardingDone: Boolean = false,
    val reminderEnabled: Boolean = false,
)

/** App-wide DataStore instance (Preferences). */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ecotrack_settings")

/**
 * Persists user preferences using Jetpack DataStore — a second, key/value
 * persistence mechanism complementing the relational Room database.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("user_name")
        val THEME = stringPreferencesKey("theme_mode")
        val DYNAMIC = booleanPreferencesKey("dynamic_color")
        val GOAL = floatPreferencesKey("weekly_goal_kg")
        val ONBOARDING = booleanPreferencesKey("onboarding_done")
        val REMINDER = booleanPreferencesKey("reminder_enabled")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.NAME] ?: "",
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: "SYSTEM") }
                .getOrDefault(ThemeMode.SYSTEM),
            dynamicColor = prefs[Keys.DYNAMIC] ?: true,
            weeklyGoalKg = prefs[Keys.GOAL] ?: 50f,
            onboardingDone = prefs[Keys.ONBOARDING] ?: false,
            reminderEnabled = prefs[Keys.REMINDER] ?: false,
        )
    }

    suspend fun setUserName(name: String) = edit { it[Keys.NAME] = name }
    suspend fun setThemeMode(mode: ThemeMode) = edit { it[Keys.THEME] = mode.name }
    suspend fun setDynamicColor(enabled: Boolean) = edit { it[Keys.DYNAMIC] = enabled }
    suspend fun setWeeklyGoal(kg: Float) = edit { it[Keys.GOAL] = kg }
    suspend fun setOnboardingDone(done: Boolean) = edit { it[Keys.ONBOARDING] = done }
    suspend fun setReminderEnabled(enabled: Boolean) = edit { it[Keys.REMINDER] = enabled }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }
}
