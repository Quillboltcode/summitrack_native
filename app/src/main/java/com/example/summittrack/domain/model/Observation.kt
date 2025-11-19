package com.example.summittrack.domain.model

import java.time.LocalDateTime

data class Observation(
    val id: Int? = null,
    val hikeId: Int,
    val observation: String,
    val timestamp: LocalDateTime,
    val comment: String? = null,
    val imageUri: String? = null
)
