package com.example.summittrack.data.mappers

import com.example.summittrack.data.local.HikeEntity
import com.example.summittrack.domain.model.Hike

fun HikeEntity.toHike(): Hike {
    return Hike(
        id = id,
        name = name,
        location = location,
        date = date,
        parkingAvailable = parkingAvailable,
        lengthInKm = lengthInKm,
        difficulty = difficulty,
        description = description,
        estimatedDuration = estimatedDuration,
        trailType = trailType,
        imageUrl = imageUrl // New field
    )
}

fun Hike.toHikeEntity(): HikeEntity {
    return HikeEntity(
        id = id,
        name = name,
        location = location,
        date = date,
        parkingAvailable = parkingAvailable,
        lengthInKm = lengthInKm,
        difficulty = difficulty,
        description = description,
        estimatedDuration = estimatedDuration,
        trailType = trailType,
        imageUrl = imageUrl // New field
    )
}
