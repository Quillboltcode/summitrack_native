package com.example.summittrack.di

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.summittrack.data.local.AppDatabase
import com.example.summittrack.data.local.DatabaseInitializer
import com.example.summittrack.data.local.HikeDao
import com.example.summittrack.data.local.ObservationDao
import com.example.summittrack.data.repository.HikeRepositoryImpl
import com.example.summittrack.data.repository.ObservationRepositoryImpl
import com.example.summittrack.domain.repository.HikeRepository
import com.example.summittrack.domain.repository.ObservationRepository
import com.example.summittrack.domain.use_case.DeleteAllHikesUseCase
import com.example.summittrack.domain.use_case.SeedDatabaseUseCase
import com.example.summittrack.domain.use_case.ValidateHike
import com.example.summittrack.domain.use_case.ValidateObservation
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `observations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT, `hikeId` INTEGER NOT NULL, `observation` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `comment` TEXT, `imageUri` TEXT, FOREIGN KEY(`hikeId`) REFERENCES `hikes`(`id`) ON DELETE CASCADE)")
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE hikes ADD COLUMN imageUrl TEXT")
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(app: Application, hikeDaoProvider: Provider<HikeDao>, observationDaoProvider: Provider<ObservationDao>): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "hike_db"
        )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Use a coroutine to insert data on a background thread
                CoroutineScope(SupervisorJob()).launch {
                    val hikeDao = hikeDaoProvider.get()
                    val observationDao = observationDaoProvider.get()
                    hikeDao.upsertHike(DatabaseInitializer.HIKES[0])
                    hikeDao.upsertHike(DatabaseInitializer.HIKES[1])
                    hikeDao.upsertHike(DatabaseInitializer.HIKES[2])
                    observationDao.insertObservation(DatabaseInitializer.OBSERVATIONS[0])
                    observationDao.insertObservation(DatabaseInitializer.OBSERVATIONS[1])
                    observationDao.insertObservation(DatabaseInitializer.OBSERVATIONS[2])
                }
            }
        })
        .build()
    }

    @Provides
    @Singleton
    fun provideHikeDao(database: AppDatabase): HikeDao {
        return database.hikeDao()
    }

    @Provides
    @Singleton
    fun provideObservationDao(database: AppDatabase): ObservationDao {
        return database.observationDao()
    }

    @Provides
    @Singleton
    fun provideHikeRepository(dao: HikeDao): HikeRepository {
        return HikeRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideObservationRepository(dao: ObservationDao): ObservationRepository {
        return ObservationRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideValidateHike(): ValidateHike {
        return ValidateHike()
    }

    @Provides
    @Singleton
    fun provideValidateObservation(): ValidateObservation {
        return ValidateObservation()
    }

    @Provides
    @Singleton
    fun provideDeleteAllHikesUseCase(repository: HikeRepository): DeleteAllHikesUseCase {
        return DeleteAllHikesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSeedDatabaseUseCase(hikeDao: HikeDao, observationDao: ObservationDao): SeedDatabaseUseCase {
        return SeedDatabaseUseCase(hikeDao, observationDao)
    }
}
