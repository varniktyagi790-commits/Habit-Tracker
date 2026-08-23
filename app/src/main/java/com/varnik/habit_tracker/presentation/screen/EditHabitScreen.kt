package com.varnik.habit_tracker.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.notification.AlarmHelper
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitScreen(
    navController: NavController,
    viewModel: HabitViewModel,
    habit: Habit
) {
    val context = LocalContext.current
    var habitName by remember(habit.id) { mutableStateOf(habit.title) }
    var priority by remember(habit.id) { mutableStateOf(habit.priority) }
    var dueDate by remember(habit.id) { mutableStateOf(habit.dueDate) }
    var reminderTime by remember(habit.id) { mutableStateOf(habit.reminderTime) }
    var reminderEnabled by remember(habit.id) { mutableStateOf(habit.reminderEnabled) }
    var description by remember(habit.id) { mutableStateOf(habit.description) }

    var priorityExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val now = Calendar.getInstance()

    val datePickerState = rememberDatePickerState()

    val timePickerState = rememberTimePickerState(
        initialHour = if (reminderTime.contains(":")) {
            reminderTime.substringBefore(":").toIntOrNull()
                ?: now.get(Calendar.HOUR_OF_DAY)
        } else {
            now.get(Calendar.HOUR_OF_DAY)
        },
        initialMinute = if (reminderTime.contains(":")) {
            reminderTime.substringAfter(":").toIntOrNull()
                ?: now.get(Calendar.MINUTE)
        } else {
            now.get(Calendar.MINUTE)
        },
        is24Hour = false
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Text(
                        text = "‹",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Edit Habit",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "Update your habit details",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = habitName,
                onValueChange = { habitName = it },
                label = { Text("Habit Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = priorityExpanded,
                onExpandedChange = {
                    priorityExpanded = !priorityExpanded
                }
            ) {
                OutlinedTextField(
                    value = priority,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Priority") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = priorityExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                ExposedDropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = {
                        priorityExpanded = false
                    }
                ) {
                    listOf("High", "Medium", "Low").forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                priority = item
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Due Date") },
                    placeholder = { Text("Select date") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            showDatePicker = true
                        }
                )
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Daily Reminder",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text =
                                if (reminderEnabled && reminderTime.isNotBlank())
                                    "Every day at $reminderTime"
                                else
                                    "Reminder is turned off",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it }
                    )
                }

                if (reminderEnabled) {
                    HorizontalDivider()

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = reminderTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Reminder Time") },
                            placeholder = { Text("Select time") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable {
                                    showTimePicker = true
                                }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Optional details") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (habitName.isBlank()) return@Button

                    val updatedHabit = habit.copy(
                        title = habitName.trim(),
                        description = description.trim(),
                        priority = priority,
                        dueDate = dueDate,
                        reminderTime = reminderTime,
                        reminderEnabled = reminderEnabled
                    )

                    viewModel.updateHabit(updatedHabit)

                    // Always remove the previous reminder first.
                    AlarmHelper.cancelReminder(
                        context = context,
                        habitId = habit.id.toLong()
                    )

                    // Schedule the updated reminder only when enabled.
                    if (
                        reminderEnabled &&
                        reminderTime.isNotBlank()
                    ) {
                        try {
                            val timeParts = reminderTime.split(":")

                            if (timeParts.size == 2) {
                                val hour = timeParts[0].toInt()
                                val minute = timeParts[1].toInt()

                                val calendar = Calendar.getInstance()

                                if (dueDate.isNotBlank()) {
                                    val formatter = SimpleDateFormat(
                                        "dd/MM/yyyy",
                                        Locale.getDefault()
                                    )

                                    formatter.parse(dueDate)?.let {
                                        calendar.time = it
                                    }
                                }

                                calendar.set(
                                    Calendar.HOUR_OF_DAY,
                                    hour
                                )
                                calendar.set(
                                    Calendar.MINUTE,
                                    minute
                                )
                                calendar.set(
                                    Calendar.SECOND,
                                    0
                                )
                                calendar.set(
                                    Calendar.MILLISECOND,
                                    0
                                )

                                // If today's time has passed, schedule from tomorrow.
                                if (
                                    calendar.timeInMillis <=
                                    System.currentTimeMillis()
                                ) {
                                    calendar.add(
                                        Calendar.DAY_OF_MONTH,
                                        1
                                    )
                                }

                                AlarmHelper.scheduleDailyReminder(
                                    context = context,
                                    habitId = habit.id.toLong(),
                                    habitTitle = habitName.trim(),
                                    firstTriggerAt =
                                        calendar.timeInMillis
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    navController.popBackStack()
                },
                enabled = habitName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Changes")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            )
                            dueDate = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = {
                showTimePicker = false
            },
            title = {
                Text("Select Reminder Time")
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = timePickerState.hour
                            .toString()
                            .padStart(2, '0')

                        val minute = timePickerState.minute
                            .toString()
                            .padStart(2, '0')

                        reminderTime = "$hour:$minute"
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
