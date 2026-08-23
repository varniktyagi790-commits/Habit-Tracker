package com.varnik.habit_tracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Habit::class,
        HabitHistory::class
    ],
    version = 5,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    abstract fun habitHistoryDao(): HabitHistoryDao
}