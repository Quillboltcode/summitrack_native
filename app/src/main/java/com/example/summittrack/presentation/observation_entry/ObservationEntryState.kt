package com.example.summittrack.presentation.observation_entry

data class ObservationEntryState(
    val observation: String = "",
    val comment: String? = null,
    val imageUri: String? = null,
    val validationError: String? = null
)
