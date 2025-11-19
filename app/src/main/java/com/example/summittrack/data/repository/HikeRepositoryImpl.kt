package com.example.summittrack.data.repository

import com.example.summittrack.data.local.HikeDao
import com.example.summittrack.data.mappers.toHike
import com.example.summittrack.data.mappers.toHikeEntity
import com.example.summittrack.domain.model.Hike
import com.example.summittrack.domain.repository.HikeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HikeRepositoryImpl(
    private val dao: HikeDao
) : HikeRepository {

    override suspend fun insertHike(hike: Hike) {
        val hikeEntity = hike.toHikeEntity()
        dao.upsertHike(hikeEntity)
    }

    override suspend fun deleteHike(hike: Hike) {
        val hikeEntity = hike.toHikeEntity()
        dao.deleteHike(hikeEntity)
    }

    override suspend fun deleteAllHikes() {
        dao.deleteAllHikes()
    }

    override fun getAllHikes(): Flow<List<Hike>> {
        return dao.getAllHikes().map { entities ->
            entities.map { it.toHike() }
        }
    }

    override suspend fun getHikeById(id: Int): Hike? {
        return dao.getHikeById(id)?.toHike()
    }
}
