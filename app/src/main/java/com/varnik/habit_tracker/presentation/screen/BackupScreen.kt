package com.varnik.habit_tracker.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel

@Composable
fun BackupScreen(
    viewModel: HabitViewModel
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }

    val exportLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument(
                "application/json"
            )
        ) { uri ->

            if (uri != null) {
                runCatching {

                    context.contentResolver
                        .openOutputStream(uri)
                        ?.use { output ->
                            output.write(
                                viewModel
                                    .exportJson()
                                    .toByteArray()
                            )
                        }

                    message =
                        "Backup exported successfully"

                }.onFailure {
                    message =
                        it.message ?: "Export failed"
                }
            }
        }

    val importLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {
                runCatching {

                    val json =
                        context.contentResolver
                            .openInputStream(uri)
                            ?.bufferedReader()
                            ?.use { it.readText() }
                            ?: error(
                                "Unable to read backup"
                            )

                    viewModel.importJson(json)
                    message = "Backup restored successfully"

                }.onFailure {
                    message =
                        it.message ?: "Import failed"
                }
            }
        }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Backup & Restore",
                style =
                    MaterialTheme.typography.headlineMedium,
                color =
                    MaterialTheme.colorScheme.onBackground
            )

            Text(
                text =
                    "Export your habits and history to a JSON file or restore a previous backup.",
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                onClick = {
                    exportLauncher.launch(
                        "habit_tracker_backup.json"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Export Backup")
            }

            OutlinedButton(
                onClick = {
                    importLauncher.launch(
                        arrayOf(
                            "application/json",
                            "text/plain"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore Backup")
            }

            message?.let { result ->

                Text(
                    text = result,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}