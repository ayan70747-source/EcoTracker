package com.example.ecotracker.data.gamification

import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.ActivityLog
import com.example.ecotracker.data.Challenge
import com.example.ecotracker.util.DateUtils

/** A level the user progresses through as they earn Eco-Points. */
data class EcoLevel(val title: String, val minPoints: Int)

/** A single unlockable achievement badge. */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
)

/** The full gamification snapshot shown across the UI. */
data class EcoProgress(
    val points: Int = 0,
    val level: EcoLevel = LEVELS.first(),
    val nextLevel: EcoLevel? = LEVELS.getOrNull(1),
    val progressToNext: Float = 0f,
    val streakDays: Int = 0,
    val achievements: List<Achievement> = emptyList(),
) {
    val unlockedCount: Int get() = achievements.count { it.unlocked }
}

val LEVELS = listOf(
    EcoLevel("Seedling", 0),
    EcoLevel("Sprout", 100),
    EcoLevel("Sapling", 300),
    EcoLevel("Tree", 600),
    EcoLevel("Forest Guardian", 1000),
)

/**
 * Pure, side-effect-free gamification logic — fully unit-testable on the JVM.
 * Points: +10 per logged activity, +25 per completed challenge, +5 per streak day.
 */
object GamificationCalculator {

    fun calculate(
        logs: List<ActivityLog>,
        challenges: List<Challenge>,
        co2Saved: Double,
        now: Long = System.currentTimeMillis(),
    ): EcoProgress {
        val completedChallenges = challenges.count { it.isCompleted }
        val streak = calculateStreak(logs.map { it.timestamp }, now)
        val points = logs.size * 10 + completedChallenges * 25 + streak * 5

        val level = levelFor(points)
        val next = nextLevelAfter(level)
        val progress = if (next == null) 1f
        else (points - level.minPoints).toFloat() / (next.minPoints - level.minPoints)

        return EcoProgress(
            points = points,
            level = level,
            nextLevel = next,
            progressToNext = progress.coerceIn(0f, 1f),
            streakDays = streak,
            achievements = evaluateAchievements(logs, completedChallenges, streak, co2Saved),
        )
    }

    fun levelFor(points: Int): EcoLevel =
        LEVELS.last { points >= it.minPoints }

    private fun nextLevelAfter(level: EcoLevel): EcoLevel? {
        val index = LEVELS.indexOf(level)
        return LEVELS.getOrNull(index + 1)
    }

    /** Consecutive days (ending today, or yesterday if nothing logged yet today) with a log. */
    fun calculateStreak(timestamps: List<Long>, now: Long): Int {
        if (timestamps.isEmpty()) return 0
        val days = timestamps.map { DateUtils.startOfDay(it) }.toHashSet()
        val today = DateUtils.startOfDay(now)
        var cursor = if (days.contains(today)) today else today - DateUtils.DAY_MILLIS
        var streak = 0
        while (days.contains(cursor)) {
            streak++
            cursor -= DateUtils.DAY_MILLIS
        }
        return streak
    }

    private fun evaluateAchievements(
        logs: List<ActivityLog>,
        completedChallenges: Int,
        streak: Int,
        co2Saved: Double,
    ): List<Achievement> {
        val categoriesUsed = logs.map { it.categoryEnum }.toSet()
        return listOf(
            Achievement("first_log", "First Step", "Log your first activity", logs.isNotEmpty()),
            Achievement("logs_10", "Getting Started", "Log 10 activities", logs.size >= 10),
            Achievement("logs_50", "Eco Veteran", "Log 50 activities", logs.size >= 50),
            Achievement("all_categories", "Well Rounded", "Log transport, diet and energy", categoriesUsed.size == ActivityCategory.entries.size),
            Achievement("streak_3", "On a Roll", "Keep a 3-day streak", streak >= 3),
            Achievement("streak_7", "Week Warrior", "Keep a 7-day streak", streak >= 7),
            Achievement("challenge_1", "Challenger", "Complete a Green Challenge", completedChallenges >= 1),
            Achievement("challenge_5", "Green Champion", "Complete 5 Green Challenges", completedChallenges >= 5),
            Achievement("saver_10", "Carbon Saver", "Save 10 kg of CO2", co2Saved >= 10.0),
        )
    }
}
