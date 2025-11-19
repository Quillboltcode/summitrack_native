package com.example.summittrack.presentation.hike_entry

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.summittrack.ui.theme.SummitTrackTheme
import kotlinx.coroutines.flow.collectLatest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

// Helper function to safely parse date string to millis
fun parseDateStringToMillis(dateString: String, pattern: String = "d/M/yyyy"): Long? {
    return try {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        val localDate = LocalDate.parse(dateString, formatter)
        localDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    } catch (e: DateTimeParseException) {
        null // Return null if the string is not a valid date
    }
}

@Composable
fun HikeEntryScreen(
    onNavigateBack: () -> Unit, // Add this callback
    viewModel: HikeEntryViewModel = hiltViewModel()
) {
    val state = viewModel.state

    // Use LaunchedEffect to listen for the one-time event from the ViewModel
    LaunchedEffect(Unit) {
        viewModel.hikeSaved.collectLatest { 
            onNavigateBack()
        }
    }

    HikeEntryContent(
        state = state,
        onEvent = viewModel::onEvent,
        onDismissConfirmationDialog = { viewModel.onEvent(HikeEntryEvent.DismissConfirmationDialog) },
        onConfirmSubmission = { viewModel.onEvent(HikeEntryEvent.SaveHike) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikeEntryContent(
    state: HikeEntryState,
    onEvent: (HikeEntryEvent) -> Unit,
    onDismissConfirmationDialog: () -> Unit,
    onConfirmSubmission: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            onEvent(HikeEntryEvent.ImageUrlChanged(uri?.toString()))
        }
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add New Hike") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onEvent(HikeEntryEvent.NameChanged(it)) },
                label = { Text("Hike Name*") },
                isError = state.validationError != null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.location,
                onValueChange = { onEvent(HikeEntryEvent.LocationChanged(it)) },
                label = { Text("Location*") },
                isError = state.validationError != null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = { onEvent(HikeEntryEvent.DescriptionChanged(it)) },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Select Date",
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Column {
                        Text(
                            text = "Date of Hike*",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (state.date.isNotBlank()) state.date else "Select a date",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Parking Available", modifier = Modifier.weight(1f))
                Switch(
                    checked = state.parkingAvailable,
                    onCheckedChange = { onEvent(HikeEntryEvent.ParkingChanged(it)) }
                )
            }

            var expanded by remember { mutableStateOf(false) }
            val difficultyLevels = listOf("Easy", "Medium", "Hard", "Expert")
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = state.difficulty,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Difficulty Level") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    difficultyLevels.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level) },
                            onClick = {
                                onEvent(HikeEntryEvent.DifficultyChanged(level))
                                expanded = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = state.length,
                onValueChange = { onEvent(HikeEntryEvent.LengthChanged(it)) },
                label = { Text("Length (km)*") },
                isError = state.validationError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.estimatedDuration,
                onValueChange = { onEvent(HikeEntryEvent.DurationChanged(it)) },
                label = { Text("Estimated Duration") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.trailType,
                onValueChange = { onEvent(HikeEntryEvent.TrailTypeChanged(it)) },
                label = { Text("Trail Type") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Select Hike Image")
            }

            state.validationError?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { onEvent(HikeEntryEvent.Submit) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }


        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = parseDateStringToMillis(state.date)
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val selectedLocalDate =
                                    Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC"))
                                        .toLocalDate()
                                val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
                                onEvent(
                                    HikeEntryEvent.DateChanged(
                                        selectedLocalDate.format(
                                            formatter
                                        )
                                    )
                                )
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (state.showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = onDismissConfirmationDialog,
                title = { Text("Confirm Hike Details") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Please review the information before confirming.")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        ConfirmationRow("Name:", state.name)
                        ConfirmationRow("Location:", state.location)
                        ConfirmationRow("Date:", state.date)
                        ConfirmationRow("Parking:", if (state.parkingAvailable) "Yes" else "No")
                        ConfirmationRow("Difficulty:", state.difficulty)
                        ConfirmationRow("Length:", "${state.length} km")
                        if (state.description.isNotBlank()) ConfirmationRow(
                            "Description:",
                            state.description
                        )
                        if (state.estimatedDuration.isNotBlank()) ConfirmationRow(
                            "Duration:",
                            state.estimatedDuration
                        )
                        if (state.trailType.isNotBlank()) ConfirmationRow(
                            "Trail Type:",
                            state.trailType
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = onConfirmSubmission) { Text("Confirm") }
                },
                dismissButton = {
                    Button(onClick = onDismissConfirmationDialog) { Text("Edit") }
                }
            )
        }
    }
}

@Composable
private fun ConfirmationRow(label: String, value: String) {
    Row {
        Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
        Text(value)
    }
}

@Preview(showBackground = true)
@Composable
private fun HikeEntryScreenPreview() {
    val mockState = HikeEntryState(
        name = "Mountain Peak Trail",
        location = "Rocky Mountains",
        description = "A challenging but rewarding hike.",
        date = "15/10/2024",
        parkingAvailable = true,
        difficulty = "Hard",
        length = "12.5",
        estimatedDuration = "4 hours",
        trailType = "Loop"
    )
    SummitTrackTheme {
        HikeEntryContent(
            state = mockState,
            onEvent = {},
            onDismissConfirmationDialog = {},
            onConfirmSubmission = {}
        )
    }
}
