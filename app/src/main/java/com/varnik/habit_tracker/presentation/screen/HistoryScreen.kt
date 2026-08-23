package com.varnik.habit_tracker.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varnik.habit_tracker.data.local.HabitHistory
import com.varnik.habit_tracker.presentation.components.AchievementCard
import com.varnik.habit_tracker.presentation.components.MonthlyCalendarView
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: HabitViewModel
) {

    val history by viewModel.history.collectAsState()

    val historyStats = remember(history) {
        HistoryStats(
            groupedHistory = history.groupBy { it.habitId },
            completedCount = history.count { it.isCompleted },
            bestStreak = calculateBestStreak(history)
        )
    }

    val groupedHistory = historyStats.groupedHistory
    val completedCount = historyStats.completedCount
    val bestStreak = historyStats.bestStreak

    val habitStats = remember(groupedHistory) {
        groupedHistory.mapValues { (_, habitHistory) ->
            HabitHistoryStats(
                title = habitHistory.firstOrNull()?.habitTitle ?: "Habit",
                completedDays = habitHistory.count { it.isCompleted },
                currentStreak = calculateCurrentStreak(habitHistory),
                bestStreak = calculateBestStreak(habitHistory),
                sortedHistory = habitHistory.sortedByDescending {
                    parseDate(it.date)?.time ?: Long.MIN_VALUE
                }
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 45.dp
                )
        ) {

            Text(
                text = "Habit History",
                fontSize = 30.sp,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Track your daily progress",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    bottom = 120.dp
                )
            ) {

                // =========================
                // MONTHLY CALENDAR
                // =========================

                item {

                    MonthlyCalendarView(
                        history = history,
                        onDateSelected = {
                            // Selected date handled by calendar
                        }
                    )
                }

                // =========================
                // EMPTY STATE
                // =========================

                if (history.isEmpty()) {

                    item {

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {

                                Text(
                                    text = "No history available yet.",
                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                Spacer(
                                    modifier = Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        "Complete a habit to start building your history.",
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                )
                            }
                        }
                    }

                } else {

                    // =========================
                    // ACHIEVEMENTS
                    // =========================

                    item {

                        Text(
                            text = "🏆 Achievements",
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "🆕",
                            title = "First Step",
                            description =
                                "Complete your first habit",
                            unlocked =
                                completedCount >= 1
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "🔥",
                            title = "3 Day Streak",
                            description =
                                "Complete habits for 3 consecutive days",
                            unlocked =
                                bestStreak >= 3
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "🔥",
                            title = "7 Day Streak",
                            description =
                                "Complete habits for 7 consecutive days",
                            unlocked =
                                bestStreak >= 7
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "🏆",
                            title = "30 Day Streak",
                            description =
                                "Complete habits for 30 consecutive days",
                            unlocked =
                                bestStreak >= 30
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "💯",
                            title = "10 Completions",
                            description =
                                "Complete habits 10 times",
                            unlocked =
                                completedCount >= 10
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        AchievementCard(
                            emoji = "👑",
                            title = "25 Completions",
                            description =
                                "Complete habits 25 times",
                            unlocked =
                                completedCount >= 25
                        )
                    }

                    // =========================
                    // HABIT STREAKS
                    // =========================

                    item {

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = "🔥 Habit Streaks",
                            style =
                                MaterialTheme.typography.titleLarge
                        )
                    }

                    groupedHistory.forEach { (habitId, _) ->

                        val stats = habitStats[habitId] ?: return@forEach

                        item(
                            key = "streak_$habitId"
                        ) {
                            HabitStreakCard(
                                title = stats.title,
                                completedDays = stats.completedDays,
                                currentStreak = stats.currentStreak,
                                bestStreak = stats.bestStreak
                            )
                        }

                        items(
                            items = stats.sortedHistory,
                            key = { historyItem ->
                                "${habitId}_${historyItem.id}"
                            }
                        ) { historyItem ->
                            HistoryCard(
                                history = historyItem
                            )
                        }
                    }
                }
            }
        }
    }
}


private data class HistoryStats(
    val groupedHistory: Map<Int, List<HabitHistory>>,
    val completedCount: Int,
    val bestStreak: Int
)

private data class HabitHistoryStats(
    val title: String,
    val completedDays: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val sortedHistory: List<HabitHistory>
)


// =====================================================
// HABIT STREAK CARD
// =====================================================

@Composable
private fun HabitStreakCard(
    title: String,
    completedDays: Int,
    currentStreak: Int,
    bestStreak: Int
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = "🎯 $title",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Column {

                    Text(
                        text = "🔥 Current",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "$currentStreak days",
                        style =
                            MaterialTheme.typography.titleMedium
                    )
                }

                Column {

                    Text(
                        text = "🏆 Best",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "$bestStreak days",
                        style =
                            MaterialTheme.typography.titleMedium
                    )
                }

                Column {

                    Text(
                        text = "✅ Done",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "$completedDays days",
                        style =
                            MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}


// =====================================================
// HISTORY CARD
// =====================================================

@Composable
private fun HistoryCard(
    history: HabitHistory
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column {

                Text(
                    text = history.habitTitle,
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "📅 ${history.date}",
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text =
                    if (history.isCompleted) {
                        "✅"
                    } else {
                        "❌"
                    },
                fontSize = 24.sp
            )
        }
    }
}


// =====================================================
// CURRENT STREAK
// =====================================================

private fun calculateCurrentStreak(
    history: List<HabitHistory>
): Int {

    val completedDates =
        history
            .asSequence()
            .filter {
                it.isCompleted
            }
            .mapNotNull {
                parseDate(it.date)
            }
            .distinct()
            .sortedDescending()
            .toList()

    if (completedDates.isEmpty()) {
        return 0
    }

    val today =
        Calendar.getInstance()

    val latest =
        Calendar.getInstance().apply {
            time = completedDates.first()
        }

    if (
        daysBetween(
            latest,
            today
        ) > 1
    ) {
        return 0
    }

    var streak = 1

    for (
    i in 1 until completedDates.size
    ) {

        val newer =
            Calendar.getInstance().apply {
                time = completedDates[i - 1]
            }

        val older =
            Calendar.getInstance().apply {
                time = completedDates[i]
            }

        if (
            daysBetween(
                older,
                newer
            ) == 1
        ) {

            streak++

        } else {

            break
        }
    }

    return streak
}


// =====================================================
// BEST STREAK
// =====================================================

private fun calculateBestStreak(
    history: List<HabitHistory>
): Int {

    val completedDates =
        history
            .asSequence()
            .filter {
                it.isCompleted
            }
            .mapNotNull {
                parseDate(it.date)
            }
            .distinct()
            .sorted()
            .toList()

    if (completedDates.isEmpty()) {
        return 0
    }

    var best = 1
    var current = 1

    for (
    i in 1 until completedDates.size
    ) {

        val previous =
            Calendar.getInstance().apply {
                time = completedDates[i - 1]
            }

        val currentDate =
            Calendar.getInstance().apply {
                time = completedDates[i]
            }

        if (
            daysBetween(
                previous,
                currentDate
            ) == 1
        ) {

            current++

            best =
                maxOf(
                    best,
                    current
                )

        } else {

            current = 1
        }
    }

    return best
}


// =====================================================
// DATE PARSER
// =====================================================

private fun parseDate(
    date: String
): java.util.Date? {

    return try {

        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).parse(date)

    } catch (
        _: Exception
    ) {

        null
    }
}


// =====================================================
// DAYS BETWEEN
// =====================================================

private fun daysBetween(
    first: Calendar,
    second: Calendar
): Int {

    val firstDay =
        Calendar.getInstance().apply {

            time = first.time

            set(
                Calendar.HOUR_OF_DAY,
                0
            )

            set(
                Calendar.MINUTE,
                0
            )

            set(
                Calendar.SECOND,
                0
            )

            set(
                Calendar.MILLISECOND,
                0
            )
        }

    val secondDay =
        Calendar.getInstance().apply {

            time = second.time

            set(
                Calendar.HOUR_OF_DAY,
                0
            )

            set(
                Calendar.MINUTE,
                0
            )

            set(
                Calendar.SECOND,
                0
            )

            set(
                Calendar.MILLISECOND,
                0
            )
        }

    val difference =
        kotlin.math.abs(
            firstDay.timeInMillis -
                    secondDay.timeInMillis
        )

    return (
            difference /
                    (24L * 60L * 60L * 1000L)
            ).toInt()
}