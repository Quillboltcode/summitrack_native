package com.example.summittrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hikes")
data class HikeEntity(
    @PrimaryKey(autoGenerate = true)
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
