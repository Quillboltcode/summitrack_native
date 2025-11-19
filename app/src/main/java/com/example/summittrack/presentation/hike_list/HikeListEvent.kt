package com.example.summittrack.presentation.hike_list

sealed class HikeListEvent {
    data class OnSearchQueryChanged(val query: String) : HikeListEvent()
}
