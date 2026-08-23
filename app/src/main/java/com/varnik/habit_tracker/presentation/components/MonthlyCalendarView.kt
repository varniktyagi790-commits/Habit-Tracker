package com.varnik.habit_tracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varnik.habit_tracker.data.local.HabitHistory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MonthlyCalendarView(
    history: List<HabitHistory>,
    modifier: Modifier = Modifier,
    onDateSelected: (String) -> Unit = {}
) {
    var month by remember {
        mutableStateOf(Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        })
    }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    val formatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }
    val monthFormatter = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    }

    val completedDates = remember(history) {
        history.filter { it.isCompleted }.map { it.date }.toSet()
    }
    val activityDates = remember(history) {
        history.groupBy { it.date }
            .mapValues { (_, records) -> records.count { it.isCompleted } }
    }
    val today = formatter.format(Calendar.getInstance().time)

    val days = remember(month.timeInMillis, history) {
        val first = month.clone() as Calendar
        val leading = (first.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
        val count = first.getActualMaximum(Calendar.DAY_OF_MONTH)
        buildList {
            repeat(leading) { add(null) }
            for (d in 1..count) {
                add((month.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, d)
                })
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(Modifier.padding(18.dp)) {

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Calendar", style = MaterialTheme.typography.titleLarge)
                    Text(
                        monthFormatter.format(month.time),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    month = (month.clone() as Calendar).apply {
                        add(Calendar.MONTH, -1)
                    }
                }) { Text("‹", fontSize = 28.sp) }
                IconButton(onClick = {
                    month = (month.clone() as Calendar).apply {
                        add(Calendar.MONTH, 1)
                    }
                }) { Text("›", fontSize = 28.sp) }
            }

            Spacer(Modifier.height(14.dp))

            Row(Modifier.fillMaxWidth()) {
                listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun").forEach {
                    Text(
                        it,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Fixed 7-column calendar grid. Using regular Rows/Columns here avoids
            // a nested LazyVerticalGrid inside the HistoryScreen's LazyColumn.
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                days.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        week.forEach { calendar ->
                            if (calendar == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val date = formatter.format(calendar.time)
                                CalendarDay(
                                    modifier = Modifier.weight(1f),
                                    day = calendar.get(Calendar.DAY_OF_MONTH),
                                    completed = completedDates.contains(date),
                                    isToday = date == today,
                                    selected = date == selectedDate,
                                    activityCount = activityDates[date] ?: 0,
                                    onClick = {
                                        selectedDate = date
                                        onDateSelected(date)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Legend(MaterialTheme.colorScheme.primary, "Completed")
                Legend(MaterialTheme.colorScheme.surfaceVariant, "No activity")
                Legend(MaterialTheme.colorScheme.secondary, "Today")
            }

            selectedDate?.let { date ->
                Spacer(Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Text("Selected: $date", style = MaterialTheme.typography.titleMedium)

                val records = history.filter { it.date == date }
                if (records.isEmpty()) {
                    Text(
                        "No habit activity on this date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    records.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                item.habitTitle,
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                if (item.isCompleted) "✓" else "—",
                                color = if (item.isCompleted)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    modifier: Modifier = Modifier,
    day: Int,
    completed: Boolean,
    isToday: Boolean,
    selected: Boolean,
    activityCount: Int,
    onClick: () -> Unit
) {
    val background = when {
        completed -> MaterialTheme.colorScheme.primary
        selected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Box(
        modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .background(background, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                day.toString(),
                fontSize = 13.sp,
                color = if (completed)
                    MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            )
            if (activityCount > 0) {
                Spacer(Modifier.height(2.dp))
                Box(
                    Modifier.size(4.dp).background(
                        if (completed) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.primary,
                        CircleShape
                    )
                )
            }
        }

        if (isToday) {
            Box(
                Modifier.align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(5.dp)
                    .background(
                        MaterialTheme.colorScheme.secondary,
                        CircleShape
                    )
            )
        }
    }
}

@Composable
private fun Legend(
    color: androidx.compose.ui.graphics.Color,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(9.dp).background(color, CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}
