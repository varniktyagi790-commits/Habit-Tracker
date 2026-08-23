package com.varnik.habit_tracker.data.repository

import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.data.local.HabitDao
import com.varnik.habit_tracker.data.local.HabitHistory
import com.varnik.habit_tracker.data.local.HabitHistoryDao
import kotlinx.coroutines.flow.Flow

class HabitRepository(
    private val habitDao: HabitDao,
    private val habitHistoryDao: HabitHistoryDao
) {

    // ---------------- HABITS ----------------

    fun getAllHabits(): Flow<List<Habit>> {
        return habitDao.getAllHabits()
    }

    suspend fun insertHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit)
    }

    suspend fun replaceHabitsAndHistory(
        habits: List<Habit>,
        history: List<HabitHistory>
    ) {
        habitHistoryDao.deleteAllHistory()
        habitDao.deleteAllHabits()
        if (habits.isNotEmpty()) habitDao.insertHabits(habits)
        if (history.isNotEmpty()) habitHistoryDao.insertHistories(history)
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }

    // ---------------- HISTORY ----------------

    suspend fun insertHistory(
        history: HabitHistory
    ) {
        habitHistoryDao.insertHistory(history)
    }

    suspend fun saveHabitHistory(
        history: HabitHistory
    ) {

        habitHistoryDao.deleteHistoryForHabitAndDate(
            history.habitId,
            history.date
        )

        habitHistoryDao.insertHistory(history)
    }

    fun getAllHistory(): Flow<List<HabitHistory>> {
        return habitHistoryDao.getAllHistory()
    }

    fun getHistoryForHabit(
        habitId: Int
    ): Flow<List<HabitHistory>> {
        return habitHistoryDao.getHistoryForHabit(habitId)
    }

    fun getHistoryForDate(
        date: String
    ): Flow<List<HabitHistory>> {
        return habitHistoryDao.getHistoryForDate(date)
    }

    suspend fun deleteHistoryForHabit(
        habitId: Int
    ) {
        habitHistoryDao.deleteHistoryForHabit(habitId)
    }
}