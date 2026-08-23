package com.varnik.habit_tracker.presentation.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.data.local.HabitHistory
import com.varnik.habit_tracker.presentation.components.AchievementCalculator
import com.varnik.habit_tracker.presentation.components.AchievementCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    navController: NavController,
    habit: Habit,
    history: List<HabitHistory>
) {
    val habitHistory = history.filter { it.habitId == habit.id }

    val completedDates = habitHistory
        .filter { it.isCompleted }
        .mapNotNull { parseDate(it.date) }
        .distinct()
        .sortedDescending()

    val completedDays = completedDates.size
    val totalDays = habitHistory.size

    val completionPercentage =
        if (totalDays == 0) 0 else (completedDays * 100) / totalDays

    val currentStreak = calculateCurrentStreak(completedDates)
    val bestStreak = calculateBestStreak(completedDates)

    val achievements = AchievementCalculator.calculate(
        history = history,
        bestStreak = bestStreak
    )
    val unlockedAchievements = achievements.count { it.unlocked }

    val priorityColor = when (habit.priority.lowercase()) {
        "high" -> MaterialTheme.colorScheme.error
        "medium" -> MaterialTheme.colorScheme.tertiary
        "low" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primary
    }

    val animatedProgress by animateFloatAsState(
        targetValue = completionPercentage / 100f,
        animationSpec = tween(700),
        label = "detail_progress"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Habit Details",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.popBackStack() }
                        ) {
                            Text(
                                text = "‹",
                                fontSize = 32.sp
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = {
                                navController.navigate(
                                    "editHabit/${habit.id}"
                                )
                            }
                        ) {
                            Text("Edit")
                        }
                    }
                )
            }
        ) { paddingValues ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(
                    top = 8.dp,
                    bottom = 28.dp
                )
            ) {

                // =========================
                // HERO
                // =========================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "🎯",
                                        fontSize = 28.sp
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.headlineSmall
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        text = if (habit.description.isBlank())
                                            "No description added"
                                        else
                                            habit.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = priorityColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = habit.priority,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 8.dp
                                        ),
                                        color = priorityColor,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusChip(
                                    text = if (habit.isCompleted)
                                        "✓ Completed"
                                    else
                                        "○ Pending",
                                    success = habit.isCompleted
                                )

                                if (habit.dueDate.isNotBlank()) {
                                    StatusChip(
                                        text = "📅 ${habit.dueDate}",
                                        success = false
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================
                // STREAKS
                // =========================
                item {
                    Text(
                        text = "🔥 Streak Summary",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DetailStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🔥",
                            value = currentStreak.toString(),
                            label = "Current"
                        )

                        DetailStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🏆",
                            value = bestStreak.toString(),
                            label = "Best"
                        )

                        DetailStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "✅",
                            value = completedDays.toString(),
                            label = "Completed"
                        )
                    }
                }

                // =========================
                // PROGRESS
                // =========================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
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
                                        text = "📊 Progress",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = "$completedDays of $totalDays days completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "$completionPercentage%",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                // =========================
                // REMINDER
                // =========================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = "🔔 Reminder",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = when {
                                    habit.reminderTime.isBlank() ->
                                        "No reminder configured"

                                    habit.reminderEnabled ->
                                        "Daily reminder at ${habit.reminderTime}"

                                    else ->
                                        "Reminder is turned off"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // =========================
                // 30 DAY ACTIVITY
                // =========================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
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
                                        text = "Consistency",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text(
                                        text = "Your last 30 days",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "🔥 $completedDays",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            val today = Calendar.getInstance()
                            val formatter = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            )

                            val completedDateSet = habitHistory
                                .filter { it.isCompleted }
                                .map { it.date }
                                .toSet()

                            Column(
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                for (row in 0 until 5) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        for (column in 0 until 6) {
                                            val dayIndex = row * 6 + column

                                            val calendar =
                                                today.clone() as Calendar

                                            calendar.add(
                                                Calendar.DAY_OF_MONTH,
                                                -(29 - dayIndex)
                                            )

                                            val date =
                                                formatter.format(calendar.time)

                                            ActivityCell(
                                                completed =
                                                    completedDateSet.contains(date),
                                                delayMillis = dayIndex * 25
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Less",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(Modifier.width(7.dp))

                                LegendCell(false)

                                Spacer(Modifier.width(5.dp))

                                LegendCell(true)

                                Spacer(Modifier.width(7.dp))

                                Text(
                                    text = "More",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // =========================
                // ACHIEVEMENTS
                // =========================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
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
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text(
                                        text =
                                            "$unlockedAchievements of ${achievements.size} unlocked",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text =
                                            "$unlockedAchievements/${achievements.size}",
                                        modifier = Modifier.padding(
                                            horizontal = 11.dp,
                                            vertical = 7.dp
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            achievements.forEach { achievement ->
                                AchievementCard(achievement = achievement)

                                Spacer(Modifier.height(10.dp))
                            }
                        }
                    }
                }

                // =========================
                // RECENT ACTIVITY
                // =========================
                item {
                    Text(
                        text = "📅 Recent Activity",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                if (habitHistory.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "No activity recorded yet.",
                                modifier = Modifier.padding(18.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = habitHistory
                            .sortedByDescending { parseDate(it.date) }
                            .take(30)
                    ) { item ->
                        HistoryRow(item)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    text: String,
    success: Boolean
) {
    val color =
        if (success)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 7.dp
            ),
            color = color,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun DetailStatCard(
    modifier: Modifier,
    emoji: String,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 22.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RowScope.ActivityCell(
    completed: Boolean,
    delayMillis: Int
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delayMillis.toLong())
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.65f,
        animationSpec = tween(300),
        label = "activity_cell"
    )

    Surface(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .scale(scale),
        shape = RoundedCornerShape(8.dp),
        color =
            if (completed)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun LegendCell(completed: Boolean) {
    Surface(
        modifier = Modifier.size(14.dp),
        shape = RoundedCornerShape(4.dp),
        color =
            if (completed)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant
    ) {}
}

@Composable
private fun HistoryRow(history: HabitHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "📅 ${history.date}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text =
                        if (history.isCompleted)
                            "Completed"
                        else
                            "Not completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (history.isCompleted) "✅" else "❌",
                fontSize = 22.sp
            )
        }
    }
}

private fun parseDate(date: String): java.util.Date? {
    return try {
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }.parse(date)
    } catch (_: Exception) {
        null
    }
}

private fun calculateCurrentStreak(
    dates: List<java.util.Date>
): Int {
    if (dates.isEmpty()) return 0

    val today = Calendar.getInstance()
    val latest = Calendar.getInstance().apply {
        time = dates.first()
    }

    if (daysBetween(latest, today) > 1) return 0

    var streak = 1

    for (i in 1 until dates.size) {
        val newer = Calendar.getInstance().apply {
            time = dates[i - 1]
        }

        val older = Calendar.getInstance().apply {
            time = dates[i]
        }

        if (daysBetween(older, newer) == 1) {
            streak++
        } else {
            break
        }
    }

    return streak
}

private fun calculateBestStreak(
    datesDescending: List<java.util.Date>
): Int {
    if (datesDescending.isEmpty()) return 0

    val dates = datesDescending.sorted()

    var best = 1
    var current = 1

    for (i in 1 until dates.size) {
        val previous = Calendar.getInstance().apply {
            time = dates[i - 1]
        }

        val currentDate = Calendar.getInstance().apply {
            time = dates[i]
        }

        if (daysBetween(previous, currentDate) == 1) {
            current++
            if (current > best) best = current
        } else {
            current = 1
        }
    }

    return best
}

private fun daysBetween(
    first: Calendar,
    second: Calendar
): Int {
    val firstDay = Calendar.getInstance().apply {
        time = first.time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val secondDay = Calendar.getInstance().apply {
        time = second.time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return (
            kotlin.math.abs(
                firstDay.timeInMillis - secondDay.timeInMillis
            ) / (24L * 60L * 60L * 1000L)
            ).toInt()
}
