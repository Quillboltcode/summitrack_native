package com.example.summittrack.presentation.hike_list

import com.example.summittrack.domain.model.Hike

data class HikeListState(
    val hikes: List<Hike> = emptyList(),
    val searchQuery: String = "",
    val suggestions: List<String> = emptyList()
)
