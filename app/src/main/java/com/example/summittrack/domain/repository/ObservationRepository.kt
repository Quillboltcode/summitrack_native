package com.example.summittrack.domain.repository

import com.example.summittrack.domain.model.Observation
import kotlinx.coroutines.flow.Flow

interface ObservationRepository {
    suspend fun insertObservation(observation: Observation)
    suspend fun deleteObservation(observation: Observation)
    fun getObservationsForHike(hikeId: Int): Flow<List<Observation>>
}
