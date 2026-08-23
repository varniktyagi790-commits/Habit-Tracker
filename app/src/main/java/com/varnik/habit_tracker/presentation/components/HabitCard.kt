package com.varnik.habit_tracker.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.data.local.HabitHistory
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class HabitIconStyle(
    val icon: String,
    val background: Color,
    val foreground: Color
)

private fun habitIconStyle(title: String): HabitIconStyle {
    val value = title.lowercase(Locale.getDefault())

    return when {
        value.contains("study") ||
                value.contains("read") ||
                value.contains("book") ->
            HabitIconStyle(
                icon = "📚",
                background = Color(0xFF4B2AA8).copy(alpha = 0.28f),
                foreground = Color(0xFFB69CFF)
            )

        value.contains("exercise") ||
                value.contains("workout") ||
                value.contains("gym") ||
                value.contains("run") ->
            HabitIconStyle(
                icon = "🏃",
                background = Color(0xFF0E7A4F).copy(alpha = 0.26f),
                foreground = Color(0xFF6BE6A8)
            )

        value.contains("water") ||
                value.contains("drink") ->
            HabitIconStyle(
                icon = "💧",
                background = Color(0xFF1559A8).copy(alpha = 0.28f),
                foreground = Color(0xFF78B8FF)
            )

        value.contains("sleep") ||
                value.contains("rest") ->
            HabitIconStyle(
                icon = "😴",
                background = Color(0xFF4A376C).copy(alpha = 0.28f),
                foreground = Color(0xFFD2B7FF)
            )

        value.contains("meditat") ||
                value.contains("mindful") ->
            HabitIconStyle(
                icon = "🧘",
                background = Color(0xFF7A4C16).copy(alpha = 0.24f),
                foreground = Color(0xFFFFC56B)
            )

        value.contains("work") ||
                value.contains("office") ||
                value.contains("project") ->
            HabitIconStyle(
                icon = "💼",
                background = Color(0xFF304C72).copy(alpha = 0.28f),
                foreground = Color(0xFF9FC7FF)
            )

        value.contains("food") ||
                value.contains("diet") ||
                value.contains("eat") ->
            HabitIconStyle(
                icon = "🍎",
                background = Color(0xFF7E2E38).copy(alpha = 0.24f),
                foreground = Color(0xFFFF8F9A)
            )

        else ->
            HabitIconStyle(
                icon = "✅",
                background = Color(0xFF2B6C4A).copy(alpha = 0.24f),
                foreground = Color(0xFF8BE0AE)
            )
    }
}

@Composable
private fun HabitIcon(
    style: HabitIconStyle
) {
    Surface(
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(18.dp),
        color = style.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = style.icon,
                fontSize = 28.sp
            )
        }
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    history: List<HabitHistory>,
    onClick: () -> Unit,
    onCheckedChange: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(habit.id) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(30_000)
        }
    }

    val isOverdue = try {
        if (habit.dueDate.isBlank() || habit.isCompleted) false
        else {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                isLenient = false
            }
            val date = formatter.parse(habit.dueDate)
            if (date == null) false else {
                val calendar = Calendar.getInstance().apply { time = date }
                if (habit.reminderTime.isNotBlank()) {
                    val parts = habit.reminderTime.split(":")
                    if (parts.size == 2) {
                        calendar.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                        calendar.set(Calendar.MINUTE, parts[1].toInt())
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)
                    }
                } else {
                    calendar.set(Calendar.HOUR_OF_DAY, 23)
                    calendar.set(Calendar.MINUTE, 59)
                    calendar.set(Calendar.SECOND, 59)
                    calendar.set(Calendar.MILLISECOND, 999)
                }
                calendar.timeInMillis < currentTime
            }
        }
    } catch (_: Exception) { false }

    val streak = remember(history, habit.id) {
        StreakCalculator.calculate(history, habit.id)
    }

    val statusText = when {
        habit.isCompleted -> "Completed"
        isOverdue -> "Overdue"
        else -> "Pending"
    }

    val statusColor = when {
        habit.isCompleted -> Color(0xFF4CAF50)
        isOverdue -> Color(0xFFF44336)
        else -> MaterialTheme.colorScheme.primary
    }

    val priorityColor = when (habit.priority) {
        "High" -> Color(0xFFFF5252)
        "Medium" -> Color(0xFFFFA000)
        "Low" -> Color(0xFF7BC043)
        else -> MaterialTheme.colorScheme.primary
    }

    val iconStyle = habitIconStyle(habit.title)

    val progress by animateFloatAsState(
        targetValue = if (habit.isCompleted) 1f else 0f,
        label = "habitProgress"
    )
    val alpha by animateFloatAsState(
        targetValue = if (habit.isCompleted) .72f else 1f,
        label = "habitAlpha"
    )
    val titleColor by animateColorAsState(
        targetValue = if (habit.isCompleted)
            MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onSurface,
        label = "titleColor"
    )

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .alpha(alpha),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = habit.isCompleted,
                    onCheckedChange = { onCheckedChange() }
                )

                Spacer(Modifier.width(8.dp))

                HabitIcon(iconStyle)

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        habit.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = titleColor,
                        maxLines = 1,
                        textDecoration =
                            if (habit.isCompleted)
                                TextDecoration.LineThrough
                            else TextDecoration.None
                    )

                    if (habit.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            habit.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }

                Box(
                    Modifier
                        .size(11.dp)
                        .background(
                            priorityColor,
                            RoundedCornerShape(50)
                        )
                )
            }

            Spacer(Modifier.height(14.dp))

            // REAL STREAK
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "🔥 ${streak.currentStreak} day streak",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "🏆 Best ${streak.bestStreak}",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = priorityColor.copy(alpha = .12f)
                ) {
                    Text(
                        habit.priority,
                        Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        color = priorityColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusColor.copy(alpha = .12f)
                ) {
                    Text(
                        statusText,
                        Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        color = statusColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (habit.dueDate.isNotBlank()) {
                    Column {
                        Text(
                            "DUE DATE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(habit.dueDate, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (habit.reminderTime.isNotBlank()) {
                    Column {
                        Text(
                            "REMINDER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            habit.reminderTime,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(6.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit", fontWeight = FontWeight.Medium)
                }

                VerticalDivider(Modifier.height(24.dp))

                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Habit?") },
            text = {
                Text(
                    "Are you sure you want to delete \"${habit.title}\"? " +
                            "Its saved history will also be removed."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
