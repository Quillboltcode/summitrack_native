package com.example.summittrack.data.mappers

import com.example.summittrack.data.local.ObservationEntity
import com.example.summittrack.domain.model.Observation
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun ObservationEntity.toObservation(): Observation {
    return Observation(
        id = id,
        hikeId = hikeId,
        observation = observation,
        timestamp = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()),
        comment = comment,
        imageUri = imageUri
    )
}

fun Observation.toObservationEntity(): ObservationEntity {
    return ObservationEntity(
        id = id,
        hikeId = hikeId,
        observation = observation,
        timestamp = timestamp.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        comment = comment,
        imageUri = imageUri
    )
}
