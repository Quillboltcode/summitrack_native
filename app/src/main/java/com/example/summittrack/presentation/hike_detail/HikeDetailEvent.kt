package com.example.summittrack.presentation.hike_detail

sealed class HikeDetailEvent {
    object OnDeleteClicked : HikeDetailEvent()
    object OnDeleteConfirmed : HikeDetailEvent()
    object OnDismissDeleteDialog : HikeDetailEvent()
}
