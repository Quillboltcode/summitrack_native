package com.example.summittrack.presentation.hike_detail

import com.example.summittrack.domain.model.Hike
import com.example.summittrack.domain.model.Observation

data class HikeDetailState(
    val hike: Hike? = null,
    val observations: List<Observation> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showDeleteConfirmation: Boolean = false
)
