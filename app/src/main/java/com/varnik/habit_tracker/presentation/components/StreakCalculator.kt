package com.varnik.habit_tracker.presentation.components

import com.varnik.habit_tracker.data.local.HabitHistory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class StreakInfo(
    val currentStreak: Int,
    val bestStreak: Int
)

object StreakCalculator {

    private val dateFormat = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).apply {
        isLenient = false
    }

    fun calculate(
        history: List<HabitHistory>,
        habitId: Int
    ): StreakInfo {

        val completedDates = history
            .asSequence()
            .filter {
                it.habitId == habitId &&
                        it.isCompleted
            }
            .mapNotNull {
                try {
                    dateFormat.parse(it.date)
                } catch (_: Exception) {
                    null
                }
            }
            .map {
                normalizeDate(it.time)
            }
            .distinct()
            .sortedDescending()
            .toList()

        if (completedDates.isEmpty()) {
            return StreakInfo(
                currentStreak = 0,
                bestStreak = 0
            )
        }

        val bestStreak =
            calculateBestStreak(completedDates)

        val currentStreak =
            calculateCurrentStreak(completedDates)

        return StreakInfo(
            currentStreak = currentStreak,
            bestStreak = bestStreak
        )
    }

    private fun calculateCurrentStreak(
        dates: List<Long>
    ): Int {

        val today = normalizeDate(
            System.currentTimeMillis()
        )

        val yesterday = Calendar.getInstance().apply {
            timeInMillis = today
            add(Calendar.DAY_OF_MONTH, -1)
        }.timeInMillis

        // A streak is active only when the latest
        // completion is today or yesterday.
        if (dates.first() != today &&
            dates.first() != yesterday
        ) {
            return 0
        }

        var streak = 1

        for (index in 0 until dates.lastIndex) {

            val expectedPrevious =
                Calendar.getInstance().apply {
                    timeInMillis = dates[index]
                    add(Calendar.DAY_OF_MONTH, -1)
                }.timeInMillis

            if (dates[index + 1] == expectedPrevious) {
                streak++
            } else {
                break
            }
        }

        return streak
    }

    private fun calculateBestStreak(
        dates: List<Long>
    ): Int {

        if (dates.isEmpty()) return 0

        var best = 1
        var current = 1

        for (index in 0 until dates.lastIndex) {

            val expectedPrevious =
                Calendar.getInstance().apply {
                    timeInMillis = dates[index]
                    add(Calendar.DAY_OF_MONTH, -1)
                }.timeInMillis

            if (dates[index + 1] == expectedPrevious) {
                current++
                best = maxOf(best, current)
            } else {
                current = 1
            }
        }

        return best
    }

    private fun normalizeDate(
        millis: Long
    ): Long {

        return Calendar.getInstance().apply {
            timeInMillis = millis

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
