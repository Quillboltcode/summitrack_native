package com.example.summittrack.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.summittrack.domain.use_case.DeleteAllHikesUseCase
import com.example.summittrack.domain.use_case.SeedDatabaseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val deleteAllHikesUseCase: DeleteAllHikesUseCase,
    private val seedDatabaseUseCase: SeedDatabaseUseCase
) : ViewModel() {

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnDeleteAllHikes -> {
                viewModelScope.launch {
                    deleteAllHikesUseCase.execute()
                }
            }
            is SettingsEvent.OnSeedDatabase -> {
                viewModelScope.launch {
                    seedDatabaseUseCase.execute()
                }
            }
        }
    }
}
