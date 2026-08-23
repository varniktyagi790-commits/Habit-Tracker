package com.varnik.habit_tracker.presentation.components

import androidx.compose.foundation.layout.*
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
fun CalendarView(
    history: List<HabitHistory>,
    onDateSelected: (String) -> Unit
) {

    val formatter = remember {
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )
    }

    var selectedCalendar by remember {
        mutableStateOf(Calendar.getInstance())
    }

    val selectedDate =
        formatter.format(selectedCalendar.time)

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {

        // =========================
        // DATE NAVIGATION
        // =========================

        Card(
            modifier = Modifier
                .fillMaxWidth()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 8.dp,
                        vertical = 6.dp
                    ),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                // Previous Day
                IconButton(
                    onClick = {

                        val newCalendar =
                            selectedCalendar.clone()
                                    as Calendar

                        newCalendar.add(
                            Calendar.DAY_OF_MONTH,
                            -1
                        )

                        selectedCalendar =
                            newCalendar

                        onDateSelected(
                            formatter.format(
                                newCalendar.time
                            )
                        )
                    }
                ) {

                    Text(
                        text = "‹",
                        fontSize = 32.sp
                    )
                }

                // Selected Date
                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Selected Date",
                        style =
                            MaterialTheme.typography.labelMedium,
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant
                    )

                    Spacer(
                        modifier =
                            Modifier.height(2.dp)
                    )

                    Text(
                        text = selectedDate,
                        style =
                            MaterialTheme.typography.titleLarge
                    )
                }

                // Next Day
                IconButton(
                    onClick = {

                        val newCalendar =
                            selectedCalendar.clone()
                                    as Calendar

                        newCalendar.add(
                            Calendar.DAY_OF_MONTH,
                            1
                        )

                        selectedCalendar =
                            newCalendar

                        onDateSelected(
                            formatter.format(
                                newCalendar.time
                            )
                        )
                    }
                ) {

                    Text(
                        text = "›",
                        fontSize = 32.sp
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // =========================
        // SELECTED DATE HISTORY
        // =========================

        val selectedHistory =
            history.filter {
                it.date == selectedDate
            }

        if (selectedHistory.isEmpty()) {

            Text(
                text =
                    "No habit activity on this date.",
                style =
                    MaterialTheme.typography.bodyLarge,
                color =
                    MaterialTheme.colorScheme
                        .onSurfaceVariant,
                modifier =
                    Modifier.padding(
                        horizontal = 4.dp
                    )
            )

        } else {

            selectedHistory.forEach { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            vertical = 4.dp
                        )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text =
                                item.habitTitle,
                            style =
                                MaterialTheme.typography
                                    .titleMedium
                        )

                        Text(
                            text =
                                if (item.isCompleted)
                                    "✅"
                                else
                                    "❌",
                            fontSize = 22.sp
                        )
                    }
                }
            }
        }
    }
}