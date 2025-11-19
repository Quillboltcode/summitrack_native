package com.example.summittrack.presentation.settings

sealed class SettingsEvent {
    object OnDeleteAllHikes : SettingsEvent()
    object OnSeedDatabase : SettingsEvent()
}
