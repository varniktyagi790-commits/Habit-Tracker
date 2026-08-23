package com.varnik.habit_tracker.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.data.local.HabitHistory
import com.varnik.habit_tracker.data.repository.HabitRepository
import com.varnik.habit_tracker.notification.AlarmHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    // =========================
    // HABITS
    // =========================

    val habits = repository.getAllHabits()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // =========================
    // HISTORY
    // =========================

    val history = repository.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // =========================
    // ADD HABIT
    // =========================

    fun addHabit(
        title: String,
        description: String,
        priority: String,
        dueDate: String,
        reminderTime: String = "",
        reminderEnabled: Boolean = true,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {

            val habitId =
                repository.insertHabit(
                    Habit(
                        title = title,
                        description = description,
                        priority = priority,
                        dueDate = dueDate,
                        reminderTime = reminderTime,
                        reminderEnabled = reminderEnabled
                    )
                )

            onSaved(habitId)
        }
    }

    // =========================
    // DELETE HABIT
    // =========================

    fun deleteHabit(
        context: Context,
        habit: Habit
    ) {
        // Cancel the alarm before deleting the habit.
        AlarmHelper.cancelReminder(
            context = context.applicationContext,
            habitId = habit.id.toLong()
        )

        viewModelScope.launch {

            repository.deleteHabit(habit)

            repository.deleteHistoryForHabit(
                habit.id
            )
        }
    }

    // =========================
    // UPDATE HABIT
    // =========================

    fun updateHabit(
        habit: Habit
    ) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    // =========================
    // TOGGLE HABIT
    // =========================

    fun toggleHabit(
        habit: Habit
    ) {
        viewModelScope.launch {

            val newCompletedStatus =
                !habit.isCompleted

            repository.updateHabit(
                habit.copy(
                    isCompleted = newCompletedStatus
                )
            )

            val today =
                SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                ).format(Date())

            repository.saveHabitHistory(
                HabitHistory(
                    habitId = habit.id,
                    habitTitle = habit.title,
                    date = today,
                    isCompleted = newCompletedStatus
                )
            )
        }
    }

    // =====================================================
    // STREAK SYSTEM
    // =====================================================

    fun getCompletedDays(
        habitId: Int
    ): Int {
        return history.value
            .filter {
                it.habitId == habitId &&
                        it.isCompleted
            }
            .mapNotNull {
                parseDate(it.date)
            }
            .distinct()
            .size
    }

    // =========================
    // CURRENT STREAK
    // =========================

    fun getCurrentStreak(
        habitId: Int
    ): Int {

        val dates =
            history.value
                .filter {
                    it.habitId == habitId &&
                            it.isCompleted
                }
                .mapNotNull {
                    parseDate(it.date)
                }
                .distinct()
                .sortedDescending()

        if (dates.isEmpty()) {
            return 0
        }

        val today = Calendar.getInstance()

        val latest = Calendar.getInstance()
        latest.time = dates.first()

        val latestDifference =
            daysBetween(
                latest,
                today
            )

        if (latestDifference > 1) {
            return 0
        }

        var streak = 1

        for (index in 1 until dates.size) {

            val newer = Calendar.getInstance()
            newer.time = dates[index - 1]

            val older = Calendar.getInstance()
            older.time = dates[index]

            val difference =
                daysBetween(
                    older,
                    newer
                )

            if (difference == 1) {
                streak++
            } else {
                break
            }
        }

        return streak
    }

    // =========================
    // BEST STREAK
    // =========================

    fun getBestStreak(
        habitId: Int
    ): Int {

        val dates =
            history.value
                .filter {
                    it.habitId == habitId &&
                            it.isCompleted
                }
                .mapNotNull {
                    parseDate(it.date)
                }
                .distinct()
                .sorted()

        if (dates.isEmpty()) {
            return 0
        }

        var best = 1
        var current = 1

        for (index in 1 until dates.size) {

            val previous = Calendar.getInstance()
            previous.time = dates[index - 1]

            val currentDate = Calendar.getInstance()
            currentDate.time = dates[index]

            val difference =
                daysBetween(
                    previous,
                    currentDate
                )

            if (difference == 1) {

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

    // =========================
    // DATE PARSER
    // =========================

    private fun parseDate(
        date: String
    ): Date? {
        return try {

            val formatter =
                SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                )

            formatter.isLenient = false

            formatter.parse(date)

        } catch (_: Exception) {
            null
        }
    }

    // =========================
    // DAYS BETWEEN
    // =========================

    private fun daysBetween(
        first: Calendar,
        second: Calendar
    ): Int {

        val firstDay = Calendar.getInstance()
        firstDay.time = first.time

        firstDay.set(Calendar.HOUR_OF_DAY, 0)
        firstDay.set(Calendar.MINUTE, 0)
        firstDay.set(Calendar.SECOND, 0)
        firstDay.set(Calendar.MILLISECOND, 0)

        val secondDay = Calendar.getInstance()
        secondDay.time = second.time

        secondDay.set(Calendar.HOUR_OF_DAY, 0)
        secondDay.set(Calendar.MINUTE, 0)
        secondDay.set(Calendar.SECOND, 0)
        secondDay.set(Calendar.MILLISECOND, 0)

        val difference =
            kotlin.math.abs(
                firstDay.timeInMillis -
                        secondDay.timeInMillis
            )

        return (
                difference /
                        (24L * 60L * 60L * 1000L)
                ).toInt()
    }
    // =========================
    // BACKUP / RESTORE
    // =========================

    fun exportJson(): String {
        val root = org.json.JSONObject()
        val habitsJson = org.json.JSONArray()
        val historyJson = org.json.JSONArray()

        habits.value.forEach { habit ->
            habitsJson.put(
                org.json.JSONObject().apply {
                    put("id", habit.id)
                    put("title", habit.title)
                    put("description", habit.description)
                    put("priority", habit.priority)
                    put("isCompleted", habit.isCompleted)
                    put("dueDate", habit.dueDate)
                    put("reminderTime", habit.reminderTime)
                    put("reminderEnabled", habit.reminderEnabled)
                }
            )
        }

        history.value.forEach { item ->
            historyJson.put(
                org.json.JSONObject().apply {
                    put("id", item.id)
                    put("habitId", item.habitId)
                    put("habitTitle", item.habitTitle)
                    put("date", item.date)
                    put("isCompleted", item.isCompleted)
                }
            )
        }

        root.put("version", 1)
        root.put("habits", habitsJson)
        root.put("history", historyJson)
        return root.toString(2)
    }

    fun importJson(json: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val root = org.json.JSONObject(json)
                val habitsJson = root.getJSONArray("habits")
                val historyJson = root.getJSONArray("history")

                val importedHabits = buildList {
                    for (i in 0 until habitsJson.length()) {
                        val item = habitsJson.getJSONObject(i)
                        add(
                            Habit(
                                id = item.getInt("id"),
                                title = item.getString("title"),
                                description = item.optString("description"),
                                priority = item.optString("priority", "Medium"),
                                isCompleted = item.optBoolean("isCompleted", false),
                                dueDate = item.optString("dueDate"),
                                reminderTime = item.optString("reminderTime"),
                                reminderEnabled = item.optBoolean("reminderEnabled", true)
                            )
                        )
                    }
                }

                val importedHistory = buildList {
                    for (i in 0 until historyJson.length()) {
                        val item = historyJson.getJSONObject(i)
                        add(
                            HabitHistory(
                                id = item.optInt("id", 0),
                                habitId = item.getInt("habitId"),
                                habitTitle = item.getString("habitTitle"),
                                date = item.getString("date"),
                                isCompleted = item.getBoolean("isCompleted")
                            )
                        )
                    }
                }

                repository.replaceHabitsAndHistory(
                    importedHabits,
                    importedHistory
                )
                onResult(true, "Backup restored successfully")
            } catch (e: Exception) {
                onResult(false, e.message ?: "Invalid backup file")
            }
        }
    }

}
