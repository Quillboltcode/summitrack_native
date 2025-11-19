package com.example.summittrack.presentation.hike_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.summittrack.R
import com.example.summittrack.domain.model.Hike
import com.example.summittrack.domain.model.Observation
import com.example.summittrack.presentation.components.StatCard
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikeDetailScreen(
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onAddObservationClick: (Int) -> Unit,
    viewModel: HikeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.hike, state.isLoading) {
        if (state.hike == null && !state.isLoading) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hike Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(HikeDetailEvent.OnDeleteClicked) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete hike")
                    }
                }
            )
        },
        floatingActionButton = {
            Row {
                FloatingActionButton(onClick = { onAddObservationClick(state.hike?.id!!) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add observation")
                }
                Spacer(modifier = Modifier.width(16.dp))
                state.hike?.let {
                    FloatingActionButton(onClick = { onEditClick(it.id!!) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit hike")
                    }
                }
            }
        }
    ) { paddingValues ->
        val currentState = state
        when {
            currentState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            currentState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentState.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            currentState.hike != null -> {
                LazyColumn(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        HikeDetailsContent(hike = currentState.hike!!)
                    }
                    item {
                        Text(
                            text = "Observations",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    items(currentState.observations) { observation ->
                        ObservationListItem(observation = observation)
                    }
                }
            }
        }
        if (state.showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { viewModel.onEvent(HikeDetailEvent.OnDismissDeleteDialog) },
                title = { Text("Delete Hike?") },
                text = { Text("Are you sure you want to delete this hike and all its observations? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = { viewModel.onEvent(HikeDetailEvent.OnDeleteConfirmed) } 
                    ) { 
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.onEvent(HikeDetailEvent.OnDismissDeleteDialog) }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun HikeDetailsContent(
    hike: Hike,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AsyncImage(
            model = hike.imageUrl?: R.drawable.hiking_small ,
            contentDescription = hike.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                hike.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                hike.location,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatCard(
                icon = Icons.Default.Straighten,
                label = "Length",
                value = "${hike.lengthInKm} km",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            StatCard(
                icon = Icons.Default.Timer,
                label = "Duration",
                value = hike.estimatedDuration ?: "N/A",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            StatCard(
                icon = Icons.Default.Terrain,
                label = "Difficulty",
                value = hike.difficulty,
                modifier = Modifier.weight(1f)
            )
        }
        hike.description?.let {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "About this hike",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ObservationListItem(observation: Observation) {
    Card(modifier = Modifier.padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            observation.imageUri?.let {
                AsyncImage(
                    model = it,
                    contentDescription = "Observation image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(text = observation.observation, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a")
            Text(text = observation.timestamp.format(formatter), style = MaterialTheme.typography.bodySmall)
            observation.comment?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(120.dp)
        )
        Text(text = value)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HikeDetailsContentPreview() {
    val mockHike = Hike(
        id = 1,
        name = "Summit Trail",
        location = "Rocky Mountains",
        date = System.currentTimeMillis(),
        parkingAvailable = true,
        lengthInKm = 12.5,
        difficulty = "Hard",
        description = "A beautiful but challenging hike to the highest peak.",
        estimatedDuration = "4 hours",
        trailType = "Loop",
        imageUrl = null
    )
    HikeDetailsContent(hike = mockHike)
}
