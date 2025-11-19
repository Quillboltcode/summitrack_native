package com.example.summittrack

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.summittrack.data.local.AppDatabase
import com.example.summittrack.data.local.HikeDao
import com.example.summittrack.data.local.HikeEntity
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class HikeDaoTest {

    private lateinit var hikeDao: HikeDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        hikeDao = db.hikeDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    // By adding ": Unit =" we explicitly tell the compiler the function returns Unit.
    fun upsertAndGetHikeById(): Unit = runBlocking {
        // 1. Arrange: Create a hike entity
        val hike = HikeEntity(
            id = 1,
            name = "Mountain Ascent",
            location = "Alps",
            date = System.currentTimeMillis(),
            parkingAvailable = true,
            lengthInKm = 10.5,
            difficulty = "Hard",
            description = "A challenging but rewarding hike.",
            estimatedDuration = "5 hours",
            trailType = "Out and back"
        )

        // 2. Act: Insert the hike into the database
        hikeDao.upsertHike(hike)

        // 3. Assert: Retrieve the hike by its ID and verify it's the same
        val retrievedHike = hikeDao.getHikeById(1)
        assertThat(retrievedHike).isNotNull()
        assertThat(retrievedHike?.name).isEqualTo(hike.name)
        assertThat(retrievedHike?.location).isEqualTo(hike.location)
    }

    @Test
    fun getAllHikesReturnsCorrectList(): Unit = runBlocking {
        // 1. Arrange: Create and insert multiple hikes
        val timeNow = System.currentTimeMillis()
        val hike1 = HikeEntity(
            id = 1,
            name = "Hike 1",
            date = timeNow - 10000,
            location = "A",
            parkingAvailable = true,
            lengthInKm = 5.0,
            difficulty = "Easy",
            description = null,
            estimatedDuration = null,
            trailType = null
        )
        val hike2 = HikeEntity(
            id = 2,
            name = "Hike 2",
            date = timeNow,
            location = "B",
            parkingAvailable = false,
            lengthInKm = 10.0,
            difficulty = "Hard",
            description = null,
            estimatedDuration = null,
            trailType = null
        )
        hikeDao.upsertHike(hike1)
        hikeDao.upsertHike(hike2)

        // 2. Act: Get all hikes from the database
        val allHikes = hikeDao.getAllHikes().first()

        // 3. Assert: Check if the list contains the inserted hikes and is ordered correctly (DESC by date)
        assertThat(allHikes.size).isEqualTo(2)
        // Hike 2 has a more recent date, so it should be first in the list
        assertThat(allHikes[0].name).isEqualTo("Hike 2")
        assertThat(allHikes[1].name).isEqualTo("Hike 1")
    }

    @Test
    fun deleteHikeRemovesItFromDatabase(): Unit = runBlocking {
        // 1. Arrange: Create and insert a hike
        val hike = HikeEntity(
            id = 1,
            name = "To be deleted",
            date = System.currentTimeMillis(),
            location = "C",
            parkingAvailable = true,
            lengthInKm = 1.0,
            difficulty = "Easy",
            description = null,
            estimatedDuration = null,
            trailType = null
        )
        hikeDao.upsertHike(hike)

        // Verify it was inserted
        var retrievedHike = hikeDao.getHikeById(1)
        assertThat(retrievedHike).isNotNull()

        // 2. Act: Delete the hike
        hikeDao.deleteHike(hike)

        // 3. Assert: Try to retrieve the hike again and confirm it's null
        retrievedHike = hikeDao.getHikeById(1)
        assertThat(retrievedHike).isNull()
    }

    @Test
    fun upsertUpdatesExistingHike(): Unit = runBlocking {
        // 1. Arrange: Insert an initial hike
        val originalHike = HikeEntity(
            id = 1,
            name = "Original Name",
            date = System.currentTimeMillis(),
            location = "D",
            parkingAvailable = true,
            lengthInKm = 15.0,
            difficulty = "Medium",
            description = "Original Desc",
            estimatedDuration = null,
            trailType = null
        )
        hikeDao.upsertHike(originalHike)

        // 2. Act: Create a new entity with the same ID but updated information and upsert it
        val updatedHike = HikeEntity(
            id = 1,
            name = "Updated Name",
            date = System.currentTimeMillis(),
            location = "D",
            parkingAvailable = true,
            lengthInKm = 15.0,
            difficulty = "Medium",
            description = "New Desc",
            estimatedDuration = null,
            trailType = null
        )
        hikeDao.upsertHike(updatedHike)

        // 3. Assert: Retrieve the hike and check that its properties are updated
        val retrievedHike = hikeDao.getHikeById(1)
        val allHikes = hikeDao.getAllHikes().first()

        assertThat(allHikes.size).isEqualTo(1) // Ensure no new item was created
        assertThat(retrievedHike?.name).isEqualTo("Updated Name")
        assertThat(retrievedHike?.description).isEqualTo("New Desc")
    }
}