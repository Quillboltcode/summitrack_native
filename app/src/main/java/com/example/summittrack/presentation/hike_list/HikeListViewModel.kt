package com.example.summittrack.presentation.hike_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.summittrack.domain.repository.HikeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HikeListViewModel @Inject constructor(
    repository: HikeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _hikes = repository.getAllHikes()

    val state = combine(_searchQuery.debounce(300), _hikes) { query, hikes ->
        val suggestions = if (query.isBlank()) {
            emptyList()
        } else {
            hikes.map { it.name }.filter { it.contains(query, ignoreCase = true) }
        }
        val filteredHikes = hikes.filter { it.name.contains(query, ignoreCase = true) }

        HikeListState(
            hikes = filteredHikes,
            searchQuery = query,
            suggestions = suggestions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HikeListState()
    )

    fun onEvent(event: HikeListEvent) {
        when (event) {
            is HikeListEvent.OnSearchQueryChanged -> {
                _searchQuery.value = event.query
            }
        }
    }
}
