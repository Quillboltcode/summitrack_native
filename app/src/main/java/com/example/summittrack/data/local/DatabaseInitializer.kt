package com.example.summittrack.data.local

import java.util.concurrent.TimeUnit

object DatabaseInitializer {

    val HIKES = listOf(
        HikeEntity(
            id = 1,
            name = "Eagle Peak Ascent",
            location = "Yosemite National Park",
            date = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5),
            parkingAvailable = true,
            lengthInKm = 12.5,
            difficulty = "Hard",
            description = "A strenuous but rewarding climb to a stunning viewpoint overlooking Yosemite Valley.",
            estimatedDuration = "6-8 hours",
            trailType = "Out & Back",
            imageUrl = "https://images.unsplash.com/photo-1551632811-561732d1e306"
        ),
        HikeEntity(
            id = 2,
            name = "Lakeside Loop Trail",
            location = "Grand Teton National Park",
            date = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(12),
            parkingAvailable = true,
            lengthInKm = 8.0,
            difficulty = "Easy",
            description = "A mostly flat and scenic trail around Jenny Lake with breathtaking views of the Teton Range.",
            estimatedDuration = "2-3 hours",
            trailType = "Loop",
            imageUrl = "https://images.unsplash.com/photo-1501554728187-ce583db33af7"

        ),
        HikeEntity(
            id = 3,
            name = "Canyon Rim Overlook",
            location = "Zion National Park",
            date = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(20),
            parkingAvailable = false,
            lengthInKm = 5.2,
            difficulty = "Medium",
            description = "A popular trail leading to a dramatic overlook of Zion Canyon. Some steep sections.",
            estimatedDuration = "2 hours",
            trailType = "Out & Back",
            imageUrl = "https://images.unsplash.com/photo-1511225070737-5af5ac9a690d"
        )
    )

    val OBSERVATIONS = listOf(
        ObservationEntity(
            id = 1,
            hikeId = 1,
            observation = "Saw a bald eagle",
            timestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5),
            comment = "It was soaring high above the valley. Incredible!"
        ),
        ObservationEntity(
            id = 2,
            hikeId = 1,
            observation = "Spotted a deer",
            timestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5),
            comment = "A doe and its fawn near the trailhead."
        ),
        ObservationEntity(
            id = 3,
            hikeId = 2,
            observation = "Wildflowers in bloom",
            timestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(12),
            comment = "Fields of colorful wildflowers along the lake.",
            imageUri = "https://images.unsplash.com/photo-1682686581797-21ec383ead02"
        )
    )
}
