package com.varnik.habit_tracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.varnik.habit_tracker.data.local.DatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        ).launch {
            try {
                val database =
                    DatabaseProvider.getDatabase(appContext)

                val habits =
                    database.habitDao()
                        .getHabitsWithReminders()

                val now = Calendar.getInstance()

                habits.forEach { habit ->

                    val parts =
                        habit.reminderTime.split(":")

                    if (parts.size != 2) {
                        return@forEach
                    }

                    val hour =
                        parts[0].toIntOrNull()
                            ?: return@forEach

                    val minute =
                        parts[1].toIntOrNull()
                            ?: return@forEach

                    if (hour !in 0..23 || minute !in 0..59) {
                        return@forEach
                    }

                    val nextTrigger =
                        Calendar.getInstance().apply {

                            set(
                                Calendar.HOUR_OF_DAY,
                                hour
                            )

                            set(
                                Calendar.MINUTE,
                                minute
                            )

                            set(
                                Calendar.SECOND,
                                0
                            )

                            set(
                                Calendar.MILLISECOND,
                                0
                            )

                            if (
                                timeInMillis <=
                                now.timeInMillis
                            ) {
                                add(
                                    Calendar.DAY_OF_MONTH,
                                    1
                                )
                            }
                        }

                    AlarmHelper.scheduleDailyReminder(
                        context = appContext,
                        habitId = habit.id.toLong(),
                        habitTitle = habit.title,
                        firstTriggerAt =
                            nextTrigger.timeInMillis
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}