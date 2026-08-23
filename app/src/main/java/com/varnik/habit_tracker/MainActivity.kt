package com.varnik.habit_tracker

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.varnik.habit_tracker.data.local.DatabaseProvider
import com.varnik.habit_tracker.data.repository.HabitRepository
import com.varnik.habit_tracker.navigation.AppNavigation
import com.varnik.habit_tracker.notification.NotificationHelper
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModelFactory
import com.varnik.habit_tracker.ui.theme.HabitTrackerTheme

class MainActivity : ComponentActivity() {

    private var darkMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        darkMode = getPreferences(MODE_PRIVATE)
            .getBoolean("dark_mode", false)

        NotificationHelper.createNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                registerForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {}.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager =
                getSystemService(AlarmManager::class.java)

            if (!alarmManager.canScheduleExactAlarms()) {
                startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        val database =
            DatabaseProvider.getDatabase(applicationContext)

        val repository = HabitRepository(
            database.habitDao(),
            database.habitHistoryDao()
        )

        val factory =
            HabitViewModelFactory(repository)

        val viewModel =
            ViewModelProvider(
                this,
                factory
            )[HabitViewModel::class.java]

        setContent {

            HabitTrackerTheme(
                darkTheme = darkMode
            ) {

                AppNavigation(
                    viewModel = viewModel,
                    darkMode = darkMode,
                    onDarkModeChange = { enabled ->

                        darkMode = enabled

                        getPreferences(MODE_PRIVATE)
                            .edit()
                            .putBoolean(
                                "dark_mode",
                                enabled
                            )
                            .apply()
                    }
                )
            }
        }
    }
}
