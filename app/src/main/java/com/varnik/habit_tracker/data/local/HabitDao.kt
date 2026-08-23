package com.varnik.habit_tracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE reminderEnabled = 1 AND reminderTime != ''")
    suspend fun getHabitsWithReminders(): List<Habit>

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Insert
    suspend fun insertHabits(habits: List<Habit>)

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)
}