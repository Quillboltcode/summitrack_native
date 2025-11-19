package com.example.summittrack.presentation.observation_entry

sealed class ObservationEntryEvent {
    data class ObservationChanged(val observation: String) : ObservationEntryEvent()
    data class CommentChanged(val comment: String) : ObservationEntryEvent()
    data class ImageUriChanged(val imageUri: String?) : ObservationEntryEvent()
    object SaveObservation : ObservationEntryEvent()
}
