package com.varnik.habit_tracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val description: String,

    val priority: String = "Medium",

    val isCompleted: Boolean = false,

    val dueDate: String = "",

    val reminderTime: String = "",

    val reminderEnabled: Boolean = true
)