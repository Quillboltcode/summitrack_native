package com.example.summittrack.domain.use_case

import com.example.summittrack.data.local.DatabaseInitializer
import com.example.summittrack.data.local.HikeDao
import com.example.summittrack.data.local.ObservationDao
import javax.inject.Inject

class SeedDatabaseUseCase @Inject constructor(
    private val hikeDao: HikeDao,
    private val observationDao: ObservationDao
) {
    suspend fun execute() {
        DatabaseInitializer.HIKES.forEach { hikeDao.upsertHike(it) }
        DatabaseInitializer.OBSERVATIONS.forEach { observationDao.insertObservation(it) }
    }
}
