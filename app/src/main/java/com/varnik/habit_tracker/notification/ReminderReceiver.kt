package com.varnik.habit_tracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val habitId =
            intent.getLongExtra(
                "habit_id",
                -1L
            )

        val habitTitle =
            intent.getStringExtra(
                "HABIT_TITLE"
            ) ?: "Your Habit"

        NotificationHelper.showNotification(
            context,
            "Habit Reminder 🔔",
            "Don't forget to complete \"$habitTitle\" today!"
        )

        // Schedule the next day's reminder.
        if (habitId != -1L) {

            val nextTrigger =
                Calendar.getInstance().apply {

                    timeInMillis =
                        System.currentTimeMillis()

                    add(
                        Calendar.DAY_OF_MONTH,
                        1
                    )
                }

            val originalTrigger =
                intent.getLongExtra(
                    AlarmHelper.EXTRA_TRIGGER_AT,
                    0L
                )

            if (originalTrigger > 0L) {

                nextTrigger.timeInMillis =
                    originalTrigger

                nextTrigger.add(
                    Calendar.DAY_OF_MONTH,
                    1
                )
            }

            AlarmHelper.scheduleNextDailyReminder(
                context = context,
                habitId = habitId,
                habitTitle = habitTitle,
                nextTriggerAt =
                    nextTrigger.timeInMillis
            )
        }
    }
}
