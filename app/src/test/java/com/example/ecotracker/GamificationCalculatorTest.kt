package com.example.ecotracker

import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.ActivityLog
import com.example.ecotracker.data.Challenge
import com.example.ecotracker.data.gamification.GamificationCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationCalculatorTest {

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()

    private fun log(daysAgo: Int, category: ActivityCategory = ActivityCategory.TRANSPORT) =
        ActivityLog(
            id = daysAgo.toLong() + 1,
            category = category.name,
            activityType = "Test",
            amount = 1.0,
            unit = "x",
            co2Kg = 1.0,
            timestamp = now - daysAgo * day,
        )

    @Test
    fun pointsCombineLogsChallengesAndStreak() {
        val logs = listOf(log(0), log(1)) // 2 logs, 2-day streak
        val challenges = listOf(Challenge(title = "c", description = "", co2SavingKg = 1.0, isCompleted = true))
        val progress = GamificationCalculator.calculate(logs, challenges, co2Saved = 1.0, now = now)
        // 2*10 + 1*25 + streak(2)*5 = 20 + 25 + 10 = 55
        assertEquals(55, progress.points)
    }

    @Test
    fun streakCountsConsecutiveDays() {
        val logs = listOf(log(0), log(1), log(2)) // today, yesterday, day before
        val streak = GamificationCalculator.calculateStreak(logs.map { it.timestamp }, now)
        assertEquals(3, streak)
    }

    @Test
    fun streakBreaksOnGap() {
        val logs = listOf(log(0), log(2)) // today and 2 days ago (gap yesterday)
        val streak = GamificationCalculator.calculateStreak(logs.map { it.timestamp }, now)
        assertEquals(1, streak)
    }

    @Test
    fun emptyLogsGiveZeroStreak() {
        assertEquals(0, GamificationCalculator.calculateStreak(emptyList(), now))
    }

    @Test
    fun levelIncreasesWithPoints() {
        assertEquals("Seedling", GamificationCalculator.levelFor(0).title)
        assertEquals("Sprout", GamificationCalculator.levelFor(150).title)
        assertEquals("Forest Guardian", GamificationCalculator.levelFor(5000).title)
    }

    @Test
    fun firstLogAchievementUnlocks() {
        val progress = GamificationCalculator.calculate(listOf(log(0)), emptyList(), 0.0, now)
        val firstStep = progress.achievements.first { it.id == "first_log" }
        assertTrue(firstStep.unlocked)
    }

    @Test
    fun wellRoundedRequiresAllCategories() {
        val logs = listOf(
            log(0, ActivityCategory.TRANSPORT),
            log(1, ActivityCategory.DIET),
            log(2, ActivityCategory.ENERGY),
        )
        val progress = GamificationCalculator.calculate(logs, emptyList(), 0.0, now)
        assertTrue(progress.achievements.first { it.id == "all_categories" }.unlocked)
    }
}
