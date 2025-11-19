package com.example.summittrack.domain.model

data class Hike(
    val id: Int? = null,
    val name: String,
    val location: String,
    val date: Long,
    val parkingAvailable: Boolean,
    val lengthInKm: Double,
    val difficulty: String,
    val description: String?,
    val estimatedDuration: String?,
    val trailType: String?,
    val imageUrl: String? = null // New field
)
