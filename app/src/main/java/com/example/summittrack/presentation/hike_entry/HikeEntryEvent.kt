package com.example.summittrack.presentation.hike_entry

sealed class HikeEntryEvent {
    data class NameChanged(val name: String) : HikeEntryEvent()
    data class LocationChanged(val location: String) : HikeEntryEvent()
    data class DateChanged(val date: String) : HikeEntryEvent()
    data class ParkingChanged(val parkingAvailable: Boolean) : HikeEntryEvent()
    data class DifficultyChanged(val difficulty: String) : HikeEntryEvent()
    data class LengthChanged(val length: String) : HikeEntryEvent()
    data class DescriptionChanged(val description: String) : HikeEntryEvent()
    data class DurationChanged(val duration: String) : HikeEntryEvent()
    data class TrailTypeChanged(val trailType: String) : HikeEntryEvent()
    data class ImageUrlChanged(val imageUrl: String?) : HikeEntryEvent()
    object Submit : HikeEntryEvent()
    object SaveHike : HikeEntryEvent()
    object DismissConfirmationDialog : HikeEntryEvent()
}
