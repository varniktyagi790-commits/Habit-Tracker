package com.varnik.habit_tracker.presentation.screen

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("journal", Context.MODE_PRIVATE)
    }
    var text by remember { mutableStateOf(prefs.getString("entry", "") ?: "") }
    var saved by remember { mutableStateOf(false) }
    val date = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date())
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp, 45.dp, 20.dp, 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Journal", fontSize = 30.sp, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Write a quick reflection about your habits.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(date, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it; saved = false },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
                            placeholder = { Text("How did today go?") },
                            minLines = 8
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                prefs.edit().putString("entry", text).apply()
                                saved = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (saved) "Saved ✓" else "Save Journal")
                        }
                    }
                }
            }
        }
    }
}
