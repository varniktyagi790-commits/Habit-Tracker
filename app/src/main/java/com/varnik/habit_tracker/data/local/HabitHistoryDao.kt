package com.varnik.habit_tracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitHistoryDao {

    @Insert
    suspend fun insertHistory(history: HabitHistory)

    @Insert
    suspend fun insertHistories(history: List<HabitHistory>)

    @Query("DELETE FROM habit_history")
    suspend fun deleteAllHistory()

    @Query("SELECT * FROM habit_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<HabitHistory>>

    @Query(
        "SELECT * FROM habit_history " +
                "WHERE habitId = :habitId " +
                "ORDER BY date DESC"
    )
    fun getHistoryForHabit(
        habitId: Int
    ): Flow<List<HabitHistory>>

    @Query(
        "SELECT * FROM habit_history " +
                "WHERE date = :date"
    )
    fun getHistoryForDate(
        date: String
    ): Flow<List<HabitHistory>>

    @Query(
        "SELECT * FROM habit_history " +
                "WHERE habitId = :habitId AND date = :date " +
                "LIMIT 1"
    )
    suspend fun getHistoryForHabitAndDate(
        habitId: Int,
        date: String
    ): HabitHistory?

    @Query(
        "DELETE FROM habit_history " +
                "WHERE habitId = :habitId AND date = :date"
    )
    suspend fun deleteHistoryForHabitAndDate(
        habitId: Int,
        date: String
    )

    @Query(
        "DELETE FROM habit_history " +
                "WHERE habitId = :habitId"
    )
    suspend fun deleteHistoryForHabit(
        habitId: Int
    )
}