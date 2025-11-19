package com.example.summittrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {
    @Insert
    suspend fun insertObservation(observation: ObservationEntity)

    @Delete
    suspend fun deleteObservation(observation: ObservationEntity)

    @Query("SELECT * FROM observations WHERE hikeId = :hikeId ORDER BY timestamp DESC")
    fun getObservationsForHike(hikeId: Int): Flow<List<ObservationEntity>>
}
