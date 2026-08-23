package com.varnik.habit_tracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.varnik.habit_tracker.presentation.screen.AddHabitScreen
import com.varnik.habit_tracker.presentation.screen.AnalyticsScreen
import com.varnik.habit_tracker.presentation.screen.DashboardScreen
import com.varnik.habit_tracker.presentation.screen.JournalScreen
import com.varnik.habit_tracker.presentation.screen.BackupScreen
import com.varnik.habit_tracker.presentation.screen.EditHabitScreen
import com.varnik.habit_tracker.presentation.screen.HabitDetailScreen
import com.varnik.habit_tracker.presentation.screen.HistoryScreen
import com.varnik.habit_tracker.presentation.screen.SettingsScreen
import com.varnik.habit_tracker.presentation.screen.StatisticsScreen
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel

@Composable
fun AppNavigation(
    viewModel: HabitViewModel,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {

        // =========================
        // DASHBOARD
        // =========================
        composable("dashboard") {
            DashboardScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        // =========================
        // ADD HABIT
        // =========================
        composable("addHabit") {
            AddHabitScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        // =========================
        // STATISTICS
        // =========================
        composable("statistics") {
            StatisticsScreen(
                habits = viewModel.habits.collectAsState().value
            )
        }

        // =========================
        // ANALYTICS
        // =========================
        composable("analytics") {
            AnalyticsScreen(
                habits = viewModel.habits.collectAsState().value,
                history = viewModel.history.collectAsState().value
            )
        }

        // =========================
        // HISTORY
        // =========================
        composable("history") {
            HistoryScreen(
                viewModel = viewModel
            )
        }

        // =========================
        // JOURNAL
        // =========================
        composable("journal") {
            JournalScreen()
        }

        // =========================
        // BACKUP / RESTORE
        // =========================
        composable("backup") {
            BackupScreen(viewModel = viewModel)
        }

        // =========================
        // SETTINGS
        // =========================
        composable("settings") {
            SettingsScreen(
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
                navController = navController
            )
        }

        // =========================
        // HABIT DETAIL
        // =========================
        composable("habitDetail/{habitId}") { backStackEntry ->

            val habitId = backStackEntry.arguments
                ?.getString("habitId")
                ?.toIntOrNull()

            val habits = viewModel.habits
                .collectAsState()
                .value

            val history = viewModel.history
                .collectAsState()
                .value

            val habit = habits.find {
                it.id == habitId
            }

            if (habit != null) {
                HabitDetailScreen(
                    navController = navController,
                    habit = habit,
                    history = history
                )
            }
        }

        // =========================
        // EDIT HABIT
        // =========================
        composable("editHabit/{habitId}") { backStackEntry ->

            val habitId = backStackEntry.arguments
                ?.getString("habitId")
                ?.toIntOrNull()

            val habit = viewModel.habits
                .collectAsState()
                .value
                .find {
                    it.id == habitId
                }

            if (habit != null) {
                EditHabitScreen(
                    navController = navController,
                    viewModel = viewModel,
                    habit = habit
                )
            }
        }
    }
}
