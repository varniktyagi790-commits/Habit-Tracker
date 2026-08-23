package com.varnik.habit_tracker.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.varnik.habit_tracker.data.local.Habit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitDialog(
    habit: Habit,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit
) {

    // ---------------- HABIT DATA ----------------

    var title by remember {
        mutableStateOf(habit.title)
    }

    var description by remember {
        mutableStateOf(habit.description)
    }

    var priority by remember {
        mutableStateOf(habit.priority)
    }

    var dueDate by remember {
        mutableStateOf(habit.dueDate)
    }

    var reminderTime by remember {
        mutableStateOf(habit.reminderTime)
    }

    var reminderEnabled by remember {
        mutableStateOf(habit.reminderEnabled)
    }

    // ---------------- UI STATES ----------------

    var expanded by remember {
        mutableStateOf(false)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showTimePicker by remember {
        mutableStateOf(false)
    }

    // ---------------- DATE PICKER ----------------

    val initialDateMillis = remember(habit.dueDate) {

        try {

            if (habit.dueDate.isNotBlank()) {

                val formatter =
                    SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                    )

                formatter.parse(
                    habit.dueDate
                )?.time

            } else {

                System.currentTimeMillis()
            }

        } catch (e: Exception) {

            System.currentTimeMillis()
        }
    }

    val datePickerState =
        rememberDatePickerState(
            initialSelectedDateMillis =
                initialDateMillis
        )

    // ---------------- TIME PICKER ----------------

    val initialHour =
        remember(habit.reminderTime) {

            try {

                if (habit.reminderTime.isNotBlank()) {

                    habit.reminderTime
                        .split(":")[0]
                        .toInt()

                } else {

                    Calendar.getInstance()
                        .get(Calendar.HOUR_OF_DAY)
                }

            } catch (e: Exception) {

                Calendar.getInstance()
                    .get(Calendar.HOUR_OF_DAY)
            }
        }

    val initialMinute =
        remember(habit.reminderTime) {

            try {

                if (habit.reminderTime.isNotBlank()) {

                    habit.reminderTime
                        .split(":")[1]
                        .toInt()

                } else {

                    Calendar.getInstance()
                        .get(Calendar.MINUTE)
                }

            } catch (e: Exception) {

                Calendar.getInstance()
                    .get(Calendar.MINUTE)
            }
        }

    val timePickerState =
        rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute
        )

    // ==============================
    // EDIT HABIT DIALOG
    // ==============================

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("Edit Habit")
        },

        text = {

            Column {

                // ---------------- HABIT NAME ----------------

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Habit Name")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // ---------------- DESCRIPTION ----------------

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Description")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // ---------------- PRIORITY ----------------

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = {
                        expanded = !expanded
                    }
                ) {

                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Priority")
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {

                        listOf(
                            "High",
                            "Medium",
                            "Low"
                        ).forEach { item ->

                            DropdownMenuItem(

                                text = {
                                    Text(item)
                                },

                                onClick = {

                                    priority = item
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // ---------------- DUE DATE ----------------

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Due Date")
                        },
                        placeholder = {
                            Text("Select date")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                showDatePicker = true
                            }
                    )
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // ---------------- REMINDER TIME ----------------

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(
                        value = reminderTime,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Reminder Time")
                        },
                        placeholder = {
                            Text("Select time")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                showTimePicker = true
                            }
                    )
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // ---------------- REMINDER SWITCH ----------------

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "🔔 Reminder",
                        style =
                            MaterialTheme.typography.bodyLarge
                    )

                    Switch(
                        checked = reminderEnabled,

                        onCheckedChange = {
                            reminderEnabled = it
                        }
                    )
                }
            }
        },

        // ==============================
        // SAVE BUTTON
        // ==============================

        confirmButton = {

            Button(

                onClick = {

                    if (title.isNotBlank()) {

                        onSave(

                            habit.copy(

                                title = title,

                                description =
                                    description,

                                priority =
                                    priority,

                                dueDate =
                                    dueDate,

                                reminderTime =
                                    reminderTime,

                                reminderEnabled =
                                    reminderEnabled
                            )
                        )
                    }
                }
            ) {

                Text("Save")
            }
        },

        // ==============================
        // CANCEL BUTTON
        // ==============================

        dismissButton = {

            OutlinedButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )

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