package com.varnik.habit_tracker.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.varnik.habit_tracker.data.local.Habit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatisticsScreen(
    habits: List<Habit>
) {
    val total = habits.size
    val completed = habits.count { it.isCompleted }
    val pending = habits.count { !it.isCompleted }
    val overdue = habits.count { isHabitOverdue(it) }

    val high = habits.count { it.priority.equals("High", ignoreCase = true) }
    val medium = habits.count { it.priority.equals("Medium", ignoreCase = true) }
    val low = habits.count { it.priority.equals("Low", ignoreCase = true) }

    val completionPercent =
        if (total == 0) 0 else (completed * 100 / total)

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
                    top = 45.dp,
                    bottom = 24.dp
                )
        ) {
            Text(
                text = "📊 Statistics",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "A clear overview of your habit progress",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp)
                ) {
                    Text(
                        text = "Overall Completion",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "$completionPercent%",
                        style = MaterialTheme.typography.displaySmall
                    )

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = {
                            completionPercent / 100f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "$completed of $total habits completed",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Quick Statistics",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "📋",
                    value = total,
                    label = "Total"
                )

                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "✅",
                    value = completed,
                    label = "Done"
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "⏳",
                    value = pending,
                    label = "Pending"
                )

                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    icon = "🔴",
                    value = overdue,
                    label = "Overdue"
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "Completion Analysis",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(12.dp))

            AnalysisCard(
                title = "✅ Completed Habits",
                value = "$completed / $total",
                progress = if (total == 0) 0f else completed.toFloat() / total
            )

            Spacer(Modifier.height(10.dp))

            AnalysisCard(
                title = "⏳ Pending Habits",
                value = "$pending / $total",
                progress = if (total == 0) 0f else pending.toFloat() / total
            )

            Spacer(Modifier.height(26.dp))

            Text(
                text = "Priority Analysis",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(12.dp))

            PriorityRow("🔴 High", high, total, Color(0xFFFF5252))
            PriorityRow("🟠 Medium", medium, total, Color(0xFFFFA000))
            PriorityRow("🟢 Low", low, total, Color(0xFF7BC043))
        }
    }
}

@Composable
private fun SmallStatCard(
    modifier: Modifier = Modifier,
    icon: String,
    value: Int,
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
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalysisCard(
    title: String,
    value: String,
    progress: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = {
                    progress.coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
    }
}

@Composable
private fun PriorityRow(
    title: String,
    count: Int,
    total: Int,
    color: Color
) {
    val percentage =
        if (total == 0) 0 else count * 100 / total

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "$count  •  $percentage%",
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = {
                    if (total == 0) 0f
                    else count.toFloat() / total
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
            )
        }
    }
}

private fun isHabitOverdue(habit: Habit): Boolean {
    if (habit.isCompleted || habit.dueDate.isBlank()) {
        return false
    }

    return try {
        val formatter = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        val date = formatter.parse(habit.dueDate)
            ?: return false

        val calendar = Calendar.getInstance().apply {
            time = date

            if (habit.reminderTime.isNotBlank()) {
                val parts = habit.reminderTime.split(":")
                if (parts.size == 2) {
                    set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                    set(Calendar.MINUTE, parts[1].toInt())
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
            } else {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
        }

        calendar.timeInMillis < System.currentTimeMillis()
    } catch (_: Exception) {
        false
    }
}
