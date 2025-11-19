package com.example.summittrack.presentation.hike_entry

data class HikeEntryState(
    val name: String = "",
    val location: String = "",
    val date: String = "",
    val parkingAvailable: Boolean = false,
    val length: String = "",
    val difficulty: String = "Medium",
    val description: String = "",
    val estimatedDuration: String = "",
    val trailType: String = "",
    val validationError: String? = null,
    val showConfirmationDialog: Boolean = false,
    val imageUrl: String? = null // New field
)
