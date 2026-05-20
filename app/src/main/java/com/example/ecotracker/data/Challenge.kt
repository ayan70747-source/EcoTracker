package com.example.ecotracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A gamified "Green Challenge" the user can complete to cut their footprint.
 * Persisted by Room in the `challenges` table.
 */
@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    /** Estimated CO2 saved (kg) when this challenge is completed. */
    val co2SavingKg: Double,
    val isCompleted: Boolean = false,
    /** Epoch millis when completed, or null if not yet done. */
    val completedAt: Long? = null,
)
