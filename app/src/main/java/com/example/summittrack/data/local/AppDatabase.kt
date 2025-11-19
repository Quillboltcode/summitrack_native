package com.example.summittrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [HikeEntity::class, ObservationEntity::class],
    version = 3 // Bump the version to 3
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hikeDao(): HikeDao
    abstract fun observationDao(): ObservationDao
}
