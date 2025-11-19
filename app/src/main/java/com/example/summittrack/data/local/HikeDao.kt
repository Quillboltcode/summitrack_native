package com.example.summittrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao // This annotation tells Room that this is a Data Access Object
interface HikeDao {

    @Upsert
    suspend fun upsertHike(hike: HikeEntity)

    @Delete
    suspend fun deleteHike(hike: HikeEntity)

    @Query("DELETE FROM hikes")
    suspend fun deleteAllHikes()

    @Query("SELECT * FROM hikes WHERE id = :id")
    suspend fun getHikeById(id: Int): HikeEntity?

    @Query("SELECT * FROM hikes ORDER BY date DESC")
    fun getAllHikes(): Flow<List<HikeEntity>>
}
