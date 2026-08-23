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
import com.varnik.habit_tracker.notification.AlarmHelper
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    navController: NavController,
    viewModel: HabitViewModel
) {

    val context = LocalContext.current

    var habitName by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var description by remember { mutableStateOf("") }

    var priorityExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    val now = Calendar.getInstance()

    val timePickerState = rememberTimePickerState(
        initialHour = now.get(Calendar.HOUR_OF_DAY),
        initialMinute = now.get(Calendar.MINUTE),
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

            Text(
                text = "Create Habit",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Build a routine you can stick to",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = habitName,
                onValueChange = { habitName = it },
                label = { Text("Habit Name") },
                placeholder = { Text("e.g. Morning Exercise") },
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
                    label = { Text("Start Date") },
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

                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = {
                            reminderEnabled = it
                        }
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

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {

                    if (habitName.isBlank()) {
                        return@Button
                    }

                    viewModel.addHabit(
                        title = habitName.trim(),
                        description = description.trim(),
                        priority = priority,
                        dueDate = dueDate,
                        reminderTime = reminderTime,
                        reminderEnabled = reminderEnabled
                    ) { habitId ->

                        if (
                            reminderEnabled &&
                            reminderTime.isNotBlank()
                        ) {

                            try {

                                val timeParts =
                                    reminderTime.split(":")

                                if (timeParts.size == 2) {

                                    val hour =
                                        timeParts[0].toInt()

                                    val minute =
                                        timeParts[1].toInt()

                                    val calendar =
                                        Calendar.getInstance()

                                    // Start from selected date when provided.
                                    if (dueDate.isNotBlank()) {

                                        val formatter =
                                            SimpleDateFormat(
                                                "dd/MM/yyyy",
                                                Locale.getDefault()
                                            )

                                        formatter.parse(dueDate)
                                            ?.let {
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

                                    // If today's selected time already passed,
                                    // start tomorrow.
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
                                        habitId = habitId,
                                        habitTitle = habitName.trim(),
                                        firstTriggerAt =
                                            calendar.timeInMillis
                                    )
                                }

                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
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

                Text("Create Habit")
            }
        }

        // ==============================
        // DATE PICKER
        // ==============================

        if (showDatePicker) {

            DatePickerDialog(
                onDismissRequest = {
                    showDatePicker = false
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            datePickerState
                                .selectedDateMillis
                                ?.let { millis ->

                                    val formatter =
                                        SimpleDateFormat(
                                            "dd/MM/yyyy",
                                            Locale.getDefault()
                                        )

                                    dueDate =
                                        formatter.format(
                                            Date(millis)
                                        )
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

                DatePicker(
                    state = datePickerState
                )
            }
        }

        // ==============================
        // TIME PICKER
        // ==============================

        if (showTimePicker) {

            AlertDialog(
                onDismissRequest = {
                    showTimePicker = false
                },

                title = {
                    Text("Select Reminder Time")
                },

                text = {
                    TimePicker(
                        state = timePickerState
                    )
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            val hour =
                                timePickerState.hour
                                    .toString()
                                    .padStart(2, '0')

                            val minute =
                                timePickerState.minute
                                    .toString()
                                    .padStart(2, '0')

                            reminderTime =
                                "$hour:$minute"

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
}
