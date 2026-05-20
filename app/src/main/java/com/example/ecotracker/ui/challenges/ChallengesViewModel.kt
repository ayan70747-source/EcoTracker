package com.example.ecotracker.ui.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotracker.data.Challenge
import com.example.ecotracker.data.ChallengeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChallengesViewModel(
    private val challengeRepository: ChallengeRepository,
) : ViewModel() {

    init {
        // Populate the default challenge set on first launch.
        viewModelScope.launch { challengeRepository.seedIfEmpty() }
    }

    val challenges: StateFlow<List<Challenge>> = challengeRepository.allChallenges
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun setCompleted(challenge: Challenge, completed: Boolean) {
        viewModelScope.launch {
            challengeRepository.setCompleted(challenge, completed)
        }
    }
}
