package com.example.ecotracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.ActivityLog
import com.example.ecotracker.data.ActivityRepository
import com.example.ecotracker.data.Challenge
import com.example.ecotracker.data.ChallengeRepository
import com.example.ecotracker.data.Equivalency
import com.example.ecotracker.data.EquivalenciesCalculator
import com.example.ecotracker.data.InsightGenerator
import com.example.ecotracker.data.SettingsRepository
import com.example.ecotracker.data.UserSettings
import com.example.ecotracker.data.gamification.EcoProgress
import com.example.ecotracker.data.gamification.GamificationCalculator
import com.example.ecotracker.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** One bar in the weekly chart. */
data class DailyFootprint(val dayLabel: String, val co2Kg: Double)

data class HomeUiState(
    val userName: String = "",
    val todayCo2: Double = 0.0,
    val weekCo2: Double = 0.0,
    val weeklyGoalKg: Double = 50.0,
    val categoryBreakdown: Map<ActivityCategory, Double> = emptyMap(),
    val weeklyBars: List<DailyFootprint> = emptyList(),
    val challengesCompleted: Int = 0,
    val totalChallenges: Int = 0,
    val co2Saved: Double = 0.0,
    val progress: EcoProgress = EcoProgress(),
    val equivalencies: List<Equivalency> = emptyList(),
    val insight: String = "",
) {
    val goalProgress: Float
        get() = if (weeklyGoalKg <= 0) 0f else (weekCo2 / weeklyGoalKg).toFloat().coerceIn(0f, 1f)

    val overGoal: Boolean get() = weekCo2 > weeklyGoalKg
}

class HomeViewModel(
    activityRepository: ActivityRepository,
    challengeRepository: ChallengeRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val weekStart = DateUtils.startOfDayAgo(6)

    val uiState: StateFlow<HomeUiState> =
        combine(
            activityRepository.allLogs,
            challengeRepository.allChallenges,
            settingsRepository.settings,
        ) { allLogs, challenges, settings ->
            buildState(allLogs, challenges, settings)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    private fun buildState(
        allLogs: List<ActivityLog>,
        challenges: List<Challenge>,
        settings: UserSettings,
    ): HomeUiState {
        val todayStart = DateUtils.startOfToday()
        val weekLogs = allLogs.filter { it.timestamp >= weekStart }
        val todayCo2 = allLogs.filter { it.timestamp >= todayStart }.sumOf { it.co2Kg }
        val weekCo2 = weekLogs.sumOf { it.co2Kg }

        val breakdown = weekLogs
            .groupBy { it.categoryEnum }
            .mapValues { (_, logs) -> logs.sumOf { it.co2Kg } }

        val completed = challenges.filter { it.isCompleted }
        val co2Saved = completed.sumOf { it.co2SavingKg }
        val progress = GamificationCalculator.calculate(allLogs, challenges, co2Saved)

        return HomeUiState(
            userName = settings.userName,
            todayCo2 = todayCo2,
            weekCo2 = weekCo2,
            weeklyGoalKg = settings.weeklyGoalKg.toDouble(),
            categoryBreakdown = breakdown,
            weeklyBars = buildWeeklyBars(weekLogs),
            challengesCompleted = completed.size,
            totalChallenges = challenges.size,
            co2Saved = co2Saved,
            progress = progress,
            equivalencies = EquivalenciesCalculator.forCo2(weekCo2),
            insight = InsightGenerator.generate(
                weekCo2 = weekCo2,
                weeklyGoalKg = settings.weeklyGoalKg.toDouble(),
                breakdown = breakdown,
                streakDays = progress.streakDays,
            ),
        )
    }

    /** Buckets the last 7 days (oldest first) into one bar per day. */
    private fun buildWeeklyBars(weekLogs: List<ActivityLog>): List<DailyFootprint> {
        return (6 downTo 0).map { daysAgo ->
            val dayStart = DateUtils.startOfDayAgo(daysAgo)
            val dayEnd = DateUtils.startOfDayAgo(daysAgo - 1)
            val total = weekLogs
                .filter { it.timestamp in dayStart until dayEnd }
                .sumOf { it.co2Kg }
            DailyFootprint(DateUtils.shortDayLabel(dayStart), total)
        }
    }
}
