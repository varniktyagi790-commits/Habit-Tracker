package com.varnik.habit_tracker.presentation.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.data.local.HabitHistory
import com.varnik.habit_tracker.presentation.components.AchievementCalculator
import com.varnik.habit_tracker.presentation.components.AchievementCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AnalyticsScreen(
    habits: List<Habit>,
    history: List<HabitHistory>
) {

    val completedHistory =
        history.filter { it.isCompleted }

    val totalCompleted =
        completedHistory.size

    val totalHistory =
        history.size

    val completionPercentage =
        if (totalHistory == 0) {
            0
        } else {
            (totalCompleted * 100) / totalHistory
        }

    val currentStreak =
        calculateCurrentStreak(completedHistory)

    val bestStreak =
        calculateBestStreak(completedHistory)

    val completedHabits =
        habits.count { it.isCompleted }

    val pendingHabits =
        habits.count { !it.isCompleted }

    val bestHabit =
        habits.maxByOrNull { habit ->
            history.count {
                it.habitId == habit.id && it.isCompleted
            }
        }

    val bestHabitCount =
        bestHabit?.let { habit ->
            completedHistory.count {
                it.habitId == habit.id
            }
        } ?: 0

    val consistencyText =
        when {
            completionPercentage >= 80 -> "Excellent"
            completionPercentage >= 60 -> "Very Good"
            completionPercentage >= 40 -> "Good"
            completionPercentage >= 20 -> "Getting Better"
            else -> "Let's Get Started"
        }

    val insight =
        when {
            habits.isEmpty() ->
                "Add your first habit to start building a consistent routine."

            currentStreak >= 7 ->
                "Amazing! You are on a $currentStreak day streak. Keep protecting it."

            completionPercentage >= 80 ->
                "Excellent consistency. Your routine is becoming a strong habit."

            pendingHabits > completedHabits ->
                "You have more pending habits today. Complete one small habit now."

            else ->
                "Keep showing up every day. Small progress builds long-term consistency."
        }

    val achievements =
        AchievementCalculator.calculate(
            history = history,
            bestStreak = bestStreak
        )

    val unlockedAchievements =
        achievements.count { it.unlocked }

    val last7Days =
        getLast7Days()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp),

        contentPadding =
            PaddingValues(
                top = 20.dp,
                bottom = 28.dp
            )
    ) {

        // =====================================================
        // HEADER
        // =====================================================

        item {

            Text(
                text = "Analytics",
                fontSize = 30.sp,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = "Your habit performance at a glance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // =====================================================
        // HERO PROGRESS
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Overall Progress",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "$totalCompleted completed activities",

                                style = MaterialTheme.typography.bodyMedium,

                                color =
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                            )
                        }

                        Surface(
                            modifier = Modifier.size(76.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = "$completionPercentage%",
                                    style =
                                        MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    LinearProgressIndicator(
                        progress = {
                            completionPercentage / 100f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp),
                        trackColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = consistencyText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // =====================================================
        // QUICK STATS
        // =====================================================

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "🔥",
                    label = "Current",
                    value = "$currentStreak"
                )

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "🏆",
                    label = "Best",
                    value = "$bestStreak"
                )

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "✅",
                    label = "Done",
                    value = "$completedHabits"
                )
            }
        }

        // =====================================================
        // WEEKLY ACTIVITY
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Weekly Activity",
                                style =
                                    MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = "Last 7 days",
                                style =
                                    MaterialTheme.typography.bodySmall,
                                color =
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                            )
                        }

                        Text(
                            text = "$completedHabits/${habits.size}",
                            style =
                                MaterialTheme.typography.labelLarge,
                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),
                        verticalAlignment =
                            Alignment.Bottom
                    ) {

                        last7Days.forEach { day ->

                            val count =
                                completedHistory.count {
                                    it.date == day.date
                                }

                            val maxCount =
                                habits.size.coerceAtLeast(1)

                            val target =
                                (count.toFloat() /
                                        maxCount)
                                    .coerceIn(0f, 1f)

                            AnimatedBar(
                                label = day.label,
                                count = count,
                                target = target
                            )
                        }
                    }
                }
            }
        }

        // =====================================================
        // HABIT STATUS
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Habit Status",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    StatusRow(
                        title = "Completed today",
                        value = completedHabits,
                        total = habits.size,
                        icon = "✅"
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    StatusRow(
                        title = "Still pending",
                        value = pendingHabits,
                        total = habits.size,
                        icon = "⏳"
                    )
                }
            }
        }

        // =====================================================
        // BEST HABIT
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "⭐ Best Performing Habit",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    if (bestHabit != null && bestHabitCount > 0) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color =
                                    MaterialTheme.colorScheme
                                        .primaryContainer
                            ) {

                                Box(
                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Text(
                                        text = "🎯",
                                        fontSize = 22.sp
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = bestHabit.title,
                                    style =
                                        MaterialTheme.typography
                                            .titleMedium
                                )

                                Text(
                                    text =
                                        "$bestHabitCount completed activities",

                                    style =
                                        MaterialTheme.typography.bodySmall,

                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                )
                            }

                            Text(
                                text = "TOP",
                                style =
                                    MaterialTheme.typography.labelSmall,
                                color =
                                    MaterialTheme.colorScheme.primary
                            )
                        }

                    } else {

                        Text(
                            text =
                                "Complete a habit to see your top performer.",

                            style =
                                MaterialTheme.typography.bodyMedium,

                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )
                    }
                }
            }
        }

        // =====================================================
        // ACHIEVEMENTS
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "🏆 Achievements",
                                style =
                                    MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text =
                                    "$unlockedAchievements of ${achievements.size} unlocked",

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color =
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color =
                                MaterialTheme.colorScheme
                                    .primaryContainer
                        ) {

                            Text(
                                text = "$unlockedAchievements/${achievements.size}",
                                modifier = Modifier.padding(
                                    horizontal = 11.dp,
                                    vertical = 7.dp
                                ),
                                style =
                                    MaterialTheme.typography.labelMedium,
                                color =
                                    MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    achievements.forEach { achievement ->

                        AchievementCard(
                            achievement = achievement
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )
                    }
                }
            }
        }

        // =====================================================
        // SMART INSIGHT
        // =====================================================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme
                            .primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "💡 Smart Insight",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = insight,
                        style =
                            MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

// =====================================================
// MODERN STAT CARD
// =====================================================

@Composable
private fun ModernStatCard(
    modifier: Modifier,
    icon: String,
    label: String,
    value: String
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Text(
                text = icon,
                fontSize = 20.sp
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = value,
                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                text = label,
                style =
                    MaterialTheme.typography.labelSmall,
                color =
                    MaterialTheme.colorScheme
                        .onSurfaceVariant
            )
        }
    }
}

// =====================================================
// ANIMATED WEEKLY BAR
// =====================================================

@Composable
private fun RowScope.AnimatedBar(
    label: String,
    count: Int,
    target: Float
) {

    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec =
            tween(
                durationMillis = 650
            ),
        label = "weekly_bar"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Bottom
    ) {

        if (count > 0) {

            Text(
                text = count.toString(),
                style =
                    MaterialTheme.typography.labelSmall
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .weight(1f),
            contentAlignment = Alignment.BottomCenter
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedProgress)
                    .clip(
                        RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp
                        )
                    )
                    .background(
                        MaterialTheme.colorScheme.primary
                    )
            )
        }

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = label,
            style =
                MaterialTheme.typography.labelSmall,
            color =
                MaterialTheme.colorScheme
                    .onSurfaceVariant
        )
    }
}

// =====================================================
// STATUS ROW
// =====================================================

@Composable
private fun StatusRow(
    title: String,
    value: Int,
    total: Int,
    icon: String
) {

    val percentage =
        if (total == 0) {
            0
        } else {
            (value * 100) / total
        }

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style =
                    MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "$value / $total",
                style =
                    MaterialTheme.typography.labelLarge
            )
        }

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        LinearProgressIndicator(
            progress = {
                percentage / 100f
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp),
            trackColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

// =====================================================
// LAST 7 DAYS
// =====================================================

private data class DayData(
    val label: String,
    val date: String
)

private fun getLast7Days(): List<DayData> {

    val formatter =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

    val dayFormatter =
        SimpleDateFormat(
            "EEE",
            Locale.getDefault()
        )

    val calendar =
        Calendar.getInstance()

    val result =
        mutableListOf<DayData>()

    for (i in 6 downTo 0) {

        val day =
            calendar.clone() as Calendar

        day.add(
            Calendar.DAY_OF_MONTH,
            -i
        )

        result.add(
            DayData(
                label =
                    dayFormatter
                        .format(day.time),

                date =
                    formatter
                        .format(day.time)
            )
        )
    }

    return result
}

// =====================================================
// CURRENT STREAK
// =====================================================

private fun calculateCurrentStreak(
    history: List<HabitHistory>
): Int {

    val formatter =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

    val dates =
        history
            .mapNotNull {
                try {
                    formatter.parse(it.date)
                } catch (
                    e: Exception
                ) {
                    null
                }
            }
            .distinct()
            .sortedDescending()

    if (dates.isEmpty()) {
        return 0
    }

    val today =
        Calendar.getInstance()

    val latest =
        Calendar.getInstance()

    latest.time =
        dates.first()

    if (
        daysBetween(
            latest,
            today
        ) > 1
    ) {
        return 0
    }

    var streak = 1

    for (i in 1 until dates.size) {

        val newer =
            Calendar.getInstance()

        newer.time =
            dates[i - 1]

        val older =
            Calendar.getInstance()

        older.time =
            dates[i]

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

    val formatter =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

    val dates =
        history
            .mapNotNull {
                try {
                    formatter.parse(it.date)
                } catch (
                    e: Exception
                ) {
                    null
                }
            }
            .distinct()
            .sorted()

    if (dates.isEmpty()) {
        return 0
    }

    var best = 1
    var current = 1

    for (i in 1 until dates.size) {

        val previous =
            Calendar.getInstance()

        previous.time =
            dates[i - 1]

        val currentDate =
            Calendar.getInstance()

        currentDate.time =
            dates[i]

        if (
            daysBetween(
                previous,
                currentDate
            ) == 1
        ) {

            current++

            if (current > best) {
                best = current
            }

        } else {

            current = 1
        }
    }

    return best
}

// =====================================================
// DAYS BETWEEN
// =====================================================

private fun daysBetween(
    first: Calendar,
    second: Calendar
): Int {

    val firstDay =
        Calendar.getInstance()

    firstDay.time =
        first.time

    firstDay.set(
        Calendar.HOUR_OF_DAY,
        0
    )

    firstDay.set(
        Calendar.MINUTE,
        0
    )

    firstDay.set(
        Calendar.SECOND,
        0
    )

    firstDay.set(
        Calendar.MILLISECOND,
        0
    )

    val secondDay =
        Calendar.getInstance()

    secondDay.time =
        second.time

    secondDay.set(
        Calendar.HOUR_OF_DAY,
        0
    )

    secondDay.set(
        Calendar.MINUTE,
        0
    )

    secondDay.set(
        Calendar.SECOND,
        0
    )

    secondDay.set(
        Calendar.MILLISECOND,
        0
    )

    return kotlin.math.abs(
        (
                firstDay.timeInMillis -
                        secondDay.timeInMillis
                ) /
                (24L * 60L * 60L * 1000L)
    ).toInt()
}