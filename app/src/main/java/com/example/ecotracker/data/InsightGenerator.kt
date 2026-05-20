package com.example.ecotracker.data

import java.util.Locale

/** Generates a single, context-aware tip from the user's weekly data. */
object InsightGenerator {

    fun generate(
        weekCo2: Double,
        weeklyGoalKg: Double,
        breakdown: Map<ActivityCategory, Double>,
        streakDays: Int,
    ): String {
        if (weekCo2 <= 0.0) {
            return "Log an activity to start building your weekly footprint and unlock insights."
        }

        val top = breakdown.maxByOrNull { it.value }
        val overBy = weekCo2 - weeklyGoalKg

        return when {
            overBy > 0 -> {
                val pct = top?.let { (it.value / weekCo2 * 100).toInt() } ?: 0
                "You're ${fmt(overBy)} kg over your weekly goal. ${top?.key?.displayName ?: "One area"} " +
                    "makes up $pct% of it — try a Green Challenge to cut back."
            }
            streakDays >= 3 ->
                "$streakDays-day logging streak! You're ${fmt(-overBy)} kg under your weekly goal — keep it up."
            else ->
                "Nice — you're ${fmt(-overBy)} kg under your weekly goal so far. Stay consistent to build a streak."
        }
    }

    private fun fmt(value: Double): String =
        String.format(Locale.getDefault(), "%.1f", kotlin.math.abs(value))
}
