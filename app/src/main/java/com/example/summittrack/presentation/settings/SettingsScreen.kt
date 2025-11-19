package com.example.summittrack.presentation.settings

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val showDeleteConfirmation = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = { showDeleteConfirmation.value = true }) {
                Text("Delete All Hikes")
            }

            if (isDebuggable) {
                Button(onClick = { viewModel.onEvent(SettingsEvent.OnSeedDatabase) }) {
                    Text("Seed Database")
                }
            }
        }

        if (showDeleteConfirmation.value) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showDeleteConfirmation.value = false },
                title = { Text("Delete All Hikes?") },
                text = { Text("Are you sure you want to delete all hikes and their observations? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = { 
                            viewModel.onEvent(SettingsEvent.OnDeleteAllHikes)
                            showDeleteConfirmation.value = false
                        } 
                    ) { 
                        Text("Delete")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showDeleteConfirmation.value = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
