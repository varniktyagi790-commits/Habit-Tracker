package com.varnik.habit_tracker.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varnik.habit_tracker.data.local.HabitHistory

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val progress: Int,
    val target: Int
) {
    val unlocked: Boolean
        get() = progress >= target

    val progressText: String
        get() = if (unlocked) "Unlocked" else "$progress / $target"
}

object AchievementCalculator {

    fun calculate(
        history: List<HabitHistory>,
        bestStreak: Int = calculateBestStreak(history)
    ): List<Achievement> {

        val completed = history.filter { it.isCompleted }
        val totalCompleted = completed.size

        return listOf(
            Achievement(
                id = "first_step",
                title = "First Step",
                description = "Complete your first habit",
                icon = "🌱",
                progress = totalCompleted.coerceAtMost(1),
                target = 1
            ),
            Achievement(
                id = "ten_completions",
                title = "Getting Consistent",
                description = "Complete 10 habit activities",
                icon = "✅",
                progress = totalCompleted.coerceAtMost(10),
                target = 10
            ),
            Achievement(
                id = "fifty_completions",
                title = "Habit Builder",
                description = "Complete 50 habit activities",
                icon = "🚀",
                progress = totalCompleted.coerceAtMost(50),
                target = 50
            ),
            Achievement(
                id = "hundred_completions",
                title = "Century",
                description = "Complete 100 habit activities",
                icon = "👑",
                progress = totalCompleted.coerceAtMost(100),
                target = 100
            ),
            Achievement(
                id = "three_day_streak",
                title = "3 Day Streak",
                description = "Reach a 3 day streak",
                icon = "🔥",
                progress = bestStreak.coerceAtMost(3),
                target = 3
            ),
            Achievement(
                id = "seven_day_streak",
                title = "7 Day Streak",
                description = "Reach a 7 day streak",
                icon = "🔥",
                progress = bestStreak.coerceAtMost(7),
                target = 7
            ),
            Achievement(
                id = "fourteen_day_streak",
                title = "14 Day Streak",
                description = "Reach a 14 day streak",
                icon = "🏆",
                progress = bestStreak.coerceAtMost(14),
                target = 14
            ),
            Achievement(
                id = "thirty_day_streak",
                title = "30 Day Streak",
                description = "Reach a 30 day streak",
                icon = "💎",
                progress = bestStreak.coerceAtMost(30),
                target = 30
            )
        )
    }

    private fun calculateBestStreak(
        history: List<HabitHistory>
    ): Int {

        val formatter = java.text.SimpleDateFormat(
            "dd/MM/yyyy",
            java.util.Locale.getDefault()
        )

        val dates = history
            .filter { it.isCompleted }
            .mapNotNull {
                try {
                    formatter.parse(it.date)?.let { date ->
                        java.util.Calendar.getInstance().apply {
                            time = date
                            set(java.util.Calendar.HOUR_OF_DAY, 0)
                            set(java.util.Calendar.MINUTE, 0)
                            set(java.util.Calendar.SECOND, 0)
                            set(java.util.Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    }
                } catch (_: Exception) {
                    null
                }
            }
            .distinct()
            .sorted()

        if (dates.isEmpty()) return 0

        var best = 1
        var current = 1

        for (i in 1 until dates.size) {
            val previous = java.util.Calendar.getInstance().apply {
                timeInMillis = dates[i - 1]
            }

            val currentDate = java.util.Calendar.getInstance().apply {
                timeInMillis = dates[i]
            }

            val dayDifference =
                (currentDate.timeInMillis - previous.timeInMillis) /
                        (24L * 60L * 60L * 1000L)

            if (dayDifference == 1L) {
                current++
                best = maxOf(best, current)
            } else {
                current = 1
            }
        }

        return best
    }
}

@Composable
fun AchievementCard(
    achievement: Achievement,
    modifier: Modifier = Modifier
) {

    val progress =
        if (achievement.target == 0) {
            0f
        } else {
            achievement.progress.toFloat() /
                    achievement.target.toFloat()
        }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                if (achievement.unlocked)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text =
                            if (achievement.unlocked)
                                achievement.icon
                            else
                                "🔒",
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme
                            .onSurfaceVariant
                )

                Spacer(Modifier.height(9.dp))

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                text = achievement.progressText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
