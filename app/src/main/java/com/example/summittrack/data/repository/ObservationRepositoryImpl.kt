package com.example.summittrack.data.repository

import com.example.summittrack.data.local.ObservationDao
import com.example.summittrack.data.mappers.toObservation
import com.example.summittrack.data.mappers.toObservationEntity
import com.example.summittrack.domain.model.Observation
import com.example.summittrack.domain.repository.ObservationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObservationRepositoryImpl(
    private val dao: ObservationDao
) : ObservationRepository {
    override suspend fun insertObservation(observation: Observation) {
        dao.insertObservation(observation.toObservationEntity())
    }

    override suspend fun deleteObservation(observation: Observation) {
        dao.deleteObservation(observation.toObservationEntity())
    }

    override fun getObservationsForHike(hikeId: Int): Flow<List<Observation>> {
        return dao.getObservationsForHike(hikeId).map {
            it.map { entity -> entity.toObservation() }
        }
    }
}
