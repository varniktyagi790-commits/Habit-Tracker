package com.varnik.habit_tracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_history")
data class HabitHistory(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val habitId: Int,

    val habitTitle: String,

    val date: String,

    val isCompleted: Boolean
)