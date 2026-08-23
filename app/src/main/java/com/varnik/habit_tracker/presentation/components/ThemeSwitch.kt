package com.varnik.habit_tracker.presentation.components

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable

@Composable
fun ThemeSwitch(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {

    Switch(
        checked = darkTheme,
        onCheckedChange = onThemeChange
    )

}