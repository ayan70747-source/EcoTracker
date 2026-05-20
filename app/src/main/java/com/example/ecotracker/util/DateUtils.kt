package com.example.ecotracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Calendar-based date helpers (avoids java.time so no core-library desugaring is
 * needed at minSdk 24). All "start of day" values are local-timezone midnight.
 */
object DateUtils {

    fun startOfToday(): Long = midnight(Calendar.getInstance())

    /** Local-timezone midnight for the day containing [timestamp]. */
    fun startOfDay(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return midnight(cal)
    }

    const val DAY_MILLIS: Long = 24L * 60 * 60 * 1000

    /** Midnight n days before today (n = 0 is today). */
    fun startOfDayAgo(daysAgo: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return midnight(cal)
    }

    /** Short weekday label such as "Mon" for the given timestamp. */
    fun shortDayLabel(timestamp: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time)
    }

    fun formatDateTime(timestamp: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            .format(timestamp)

    /** True if the timestamp falls on today's calendar date. */
    fun isToday(timestamp: Long): Boolean = timestamp >= startOfToday()

    private fun midnight(cal: Calendar): Long {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
