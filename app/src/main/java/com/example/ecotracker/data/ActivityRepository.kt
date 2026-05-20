package com.example.ecotracker.data

import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for activity logs. Sits between the ViewModels and Room,
 * keeping the UI layer unaware of the persistence details (MVVM separation).
 */
class ActivityRepository(private val dao: ActivityLogDao) {

    val allLogs: Flow<List<ActivityLog>> = dao.getAllLogs()

    fun logsSince(since: Long): Flow<List<ActivityLog>> = dao.getLogsSince(since)

    /** Calculates CO2 from the raw input, then persists a new log. */
    suspend fun addActivity(
        category: ActivityCategory,
        optionLabel: String,
        amount: Double,
        timestamp: Long,
    ) {
        dao.insert(buildLog(id = 0, category, optionLabel, amount, timestamp))
    }

    /** Re-calculates CO2 and updates an existing log (edit flow). */
    suspend fun updateActivity(
        id: Long,
        category: ActivityCategory,
        optionLabel: String,
        amount: Double,
        timestamp: Long,
    ) {
        dao.update(buildLog(id, category, optionLabel, amount, timestamp))
    }

    suspend fun getById(id: Long): ActivityLog? = dao.getById(id)

    suspend fun getAllOnce(): List<ActivityLog> = dao.getAllOnce()

    suspend fun delete(log: ActivityLog) = dao.delete(log)

    /** Re-inserts a deleted log (used by the undo Snackbar). */
    suspend fun restore(log: ActivityLog) = dao.insert(log)

    suspend fun clearAll() = dao.deleteAll()

    private fun buildLog(
        id: Long,
        category: ActivityCategory,
        optionLabel: String,
        amount: Double,
        timestamp: Long,
    ): ActivityLog {
        val option = CarbonCalculator.optionFor(category, optionLabel)
        return ActivityLog(
            id = id,
            category = category.name,
            activityType = optionLabel,
            amount = amount,
            unit = option?.unit ?: "",
            co2Kg = CarbonCalculator.calculate(category, optionLabel, amount),
            timestamp = timestamp,
        )
    }
}
