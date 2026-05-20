package com.example.ecotracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One logged activity (a journey, a meal, an energy use) and the CO2 it produced.
 * Persisted by Room in the `activity_logs` table.
 */
@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** [ActivityCategory] name: TRANSPORT, DIET or ENERGY. */
    val category: String,
    /** The chosen option, e.g. "Car (Petrol)". */
    val activityType: String,
    /** Raw amount the user entered (km, meals or kWh). */
    val amount: Double,
    /** Unit of [amount]: "km", "meal" or "kWh". */
    val unit: String,
    /** Calculated emissions in kg CO2-e. */
    val co2Kg: Double,
    /** Epoch milliseconds when the activity occurred. */
    val timestamp: Long,
) {
    val categoryEnum: ActivityCategory get() = ActivityCategory.fromName(category)
}
