package com.example.summittrack.presentation.observation_entry

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationEntryScreen(
    onNavigateBack: () -> Unit,
    viewModel: ObservationEntryViewModel = hiltViewModel()
) {
    val state = viewModel.state
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            viewModel.onEvent(ObservationEntryEvent.ImageUriChanged(uri?.toString()))
        }
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add Observation") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.observation,
                onValueChange = { viewModel.onEvent(ObservationEntryEvent.ObservationChanged(it)) },
                label = { Text("Observation") },
                isError = state.validationError != null,
                modifier = Modifier.fillMaxWidth()
            )
            state.validationError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(
                value = state.comment ?: "",
                onValueChange = { viewModel.onEvent(ObservationEntryEvent.CommentChanged(it)) },
                label = { Text("Comment") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Select Image")
            }
            Button(
                onClick = {
                    viewModel.onEvent(ObservationEntryEvent.SaveObservation)
                    if (state.validationError == null) {
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}
