package com.example.summittrack.domain.repository

import com.example.summittrack.domain.model.Hike
import kotlinx.coroutines.flow.Flow

interface HikeRepository {
    suspend fun insertHike(hike: Hike)
    suspend fun deleteHike(hike: Hike)
    suspend fun deleteAllHikes()
    fun getAllHikes(): Flow<List<Hike>>
    suspend fun getHikeById(id: Int): Hike?
}
