package com.varnik.habit_tracker.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        NotificationHelper.showNotification(
            applicationContext,
            "Habit Reminder",
            "Don't forget your habit today!"
        )

        return Result.success()
    }
}