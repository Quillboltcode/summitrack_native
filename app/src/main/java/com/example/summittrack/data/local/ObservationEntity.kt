package com.example.summittrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "observations",
    foreignKeys = [
        ForeignKey(
            entity = HikeEntity::class,
            parentColumns = ["id"],
            childColumns = ["hikeId"],
            onDelete = ForeignKey.CASCADE // If a hike is deleted, its observations are also deleted.
        )
    ]
)
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val hikeId: Int,
    val observation: String,
    val timestamp: Long,
    val comment: String? = null,
    val imageUri: String? = null
)
