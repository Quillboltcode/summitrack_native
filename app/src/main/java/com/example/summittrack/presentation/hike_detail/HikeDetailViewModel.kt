package com.example.summittrack.presentation.hike_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.summittrack.domain.repository.HikeRepository
import com.example.summittrack.domain.repository.ObservationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HikeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val hikeRepository: HikeRepository,
    private val observationRepository: ObservationRepository
) : ViewModel() {

    private val hikeId: Int = checkNotNull(savedStateHandle["hikeId"])

    private val _state = MutableStateFlow(HikeDetailState())
    val state = _state.asStateFlow()

    init {
        loadHikeAndObservations()
    }

    private fun loadHikeAndObservations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            hikeRepository.getHikeById(hikeId)?.let { hike ->
                _state.update { it.copy(hike = hike) }
                observationRepository.getObservationsForHike(hikeId).collectLatest { observations ->
                    _state.update { it.copy(observations = observations, isLoading = false) }
                }
            } ?: _state.update { it.copy(isLoading = false, errorMessage = "Hike not found") }
        }
    }

    fun onEvent(event: HikeDetailEvent) {
        when (event) {
            is HikeDetailEvent.OnDeleteClicked -> {
                _state.update { it.copy(showDeleteConfirmation = true) }
            }
            is HikeDetailEvent.OnDeleteConfirmed -> {
                viewModelScope.launch {
                    state.value.hike?.let {
                        hikeRepository.deleteHike(it)
                    }
                    _state.update { it.copy(showDeleteConfirmation = false) }
                }
            }
            is HikeDetailEvent.OnDismissDeleteDialog -> {
                _state.update { it.copy(showDeleteConfirmation = false) }
            }
        }
    }
}
