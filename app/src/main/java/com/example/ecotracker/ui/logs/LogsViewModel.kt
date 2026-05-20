package com.example.ecotracker.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.ActivityLog
import com.example.ecotracker.data.ActivityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LogsViewModel(private val activityRepository: ActivityRepository) : ViewModel() {

    val logs: StateFlow<List<ActivityLog>> = activityRepository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun addActivity(
        category: ActivityCategory,
        optionLabel: String,
        amount: Double,
        timestamp: Long,
    ) {
        viewModelScope.launch {
            activityRepository.addActivity(category, optionLabel, amount, timestamp)
        }
    }

    fun updateActivity(
        id: Long,
        category: ActivityCategory,
        optionLabel: String,
        amount: Double,
        timestamp: Long,
    ) {
        viewModelScope.launch {
            activityRepository.updateActivity(id, category, optionLabel, amount, timestamp)
        }
    }

    suspend fun getById(id: Long): ActivityLog? = activityRepository.getById(id)

    fun deleteLog(log: ActivityLog) {
        viewModelScope.launch { activityRepository.delete(log) }
    }

    /** Re-inserts a previously deleted log (undo Snackbar action). */
    fun restoreLog(log: ActivityLog) {
        viewModelScope.launch { activityRepository.restore(log) }
    }
}
