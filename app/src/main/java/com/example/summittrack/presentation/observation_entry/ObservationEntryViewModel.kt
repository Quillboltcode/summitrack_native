package com.example.summittrack.presentation.observation_entry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.summittrack.domain.model.Observation
import com.example.summittrack.domain.repository.ObservationRepository
import com.example.summittrack.domain.use_case.ValidateObservation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ObservationEntryViewModel @Inject constructor(
    private val repository: ObservationRepository,
    private val validateObservation: ValidateObservation,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var state by mutableStateOf(ObservationEntryState())
        private set

    private val hikeId: Int = checkNotNull(savedStateHandle["hikeId"])

    fun onEvent(event: ObservationEntryEvent) {
        when (event) {
            is ObservationEntryEvent.ObservationChanged -> state = state.copy(observation = event.observation)
            is ObservationEntryEvent.CommentChanged -> state = state.copy(comment = event.comment)
            is ObservationEntryEvent.ImageUriChanged -> state = state.copy(imageUri = event.imageUri)
            is ObservationEntryEvent.SaveObservation -> saveObservation()
        }
    }

    private fun saveObservation() {
        val validationResult = validateObservation.execute(state.observation)
        if (!validationResult.successful) {
            state = state.copy(validationError = validationResult.errorMessage)
            return
        }
        viewModelScope.launch {
            val observation = Observation(
                hikeId = hikeId,
                observation = state.observation,
                timestamp = LocalDateTime.now(),
                comment = state.comment,
                imageUri = state.imageUri
            )
            repository.insertObservation(observation)
        }
    }
}
