package com.example.ecotracker.ui.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotracker.data.ActivityRepository
import com.example.ecotracker.data.ChallengeRepository
import com.example.ecotracker.data.gamification.EcoProgress
import com.example.ecotracker.data.gamification.GamificationCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class AchievementsViewModel(
    activityRepository: ActivityRepository,
    challengeRepository: ChallengeRepository,
) : ViewModel() {

    val progress: StateFlow<EcoProgress> =
        combine(
            activityRepository.allLogs,
            challengeRepository.allChallenges,
        ) { logs, challenges ->
            val co2Saved = challenges.filter { it.isCompleted }.sumOf { it.co2SavingKg }
            GamificationCalculator.calculate(logs, challenges, co2Saved)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EcoProgress(),
        )
}
