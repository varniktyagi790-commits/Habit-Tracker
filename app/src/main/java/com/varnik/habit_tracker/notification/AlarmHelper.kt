package com.varnik.habit_tracker.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmHelper {

    private const val EXTRA_HABIT_ID = "habit_id"
    private const val EXTRA_HABIT_TITLE = "HABIT_TITLE"

    const val EXTRA_TRIGGER_AT = "REMINDER_TRIGGER_AT"

    private fun getPendingIntent(
        context: Context,
        habitId: Long,
        habitTitle: String = ""
    ): PendingIntent {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {

            putExtra(
                EXTRA_HABIT_ID,
                habitId
            )

            if (habitTitle.isNotBlank()) {
                putExtra(
                    EXTRA_HABIT_TITLE,
                    habitTitle
                )
            }
        }

        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun canScheduleExactAlarms(
        context: Context
    ): Boolean {

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        return if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.S
        ) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        habitId: Long,
        habitTitle: String,
        firstTriggerAt: Long
    ) {

        if (firstTriggerAt <= System.currentTimeMillis()) {
            return
        }

        if (!canScheduleExactAlarms(context)) {
            return
        }

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {

            putExtra(
                EXTRA_HABIT_ID,
                habitId
            )

            putExtra(
                EXTRA_HABIT_TITLE,
                habitTitle
            )

            putExtra(
                EXTRA_TRIGGER_AT,
                firstTriggerAt
            )
        }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                habitId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            firstTriggerAt,
            pendingIntent
        )
    }

    fun scheduleNextDailyReminder(
        context: Context,
        habitId: Long,
        habitTitle: String,
        nextTriggerAt: Long
    ) {
        scheduleDailyReminder(
            context = context,
            habitId = habitId,
            habitTitle = habitTitle,
            firstTriggerAt = nextTriggerAt
        )
    }

    fun updateReminder(
        context: Context,
        habitId: Long,
        habitTitle: String,
        enabled: Boolean,
        triggerAt: Long
    ) {

        // Always remove the old alarm first.
        cancelReminder(
            context = context,
            habitId = habitId
        )

        if (!enabled) {
            return
        }

        scheduleDailyReminder(
            context = context,
            habitId = habitId,
            habitTitle = habitTitle,
            firstTriggerAt = triggerAt
        )
    }

    fun cancelReminder(
        context: Context,
        habitId: Long
    ) {

        val pendingIntent =
            getPendingIntent(
                context = context,
                habitId = habitId
            )

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        alarmManager.cancel(
            pendingIntent
        )

        pendingIntent.cancel()
    }
}
