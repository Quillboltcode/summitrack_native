package com.example.summittrack.presentation.hike_entry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.summittrack.domain.model.Hike
import com.example.summittrack.domain.repository.HikeRepository
import com.example.summittrack.domain.use_case.ValidateHike
import com.example.summittrack.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HikeEntryViewModel @Inject constructor(
    private val repository: HikeRepository,
    private val validateHike: ValidateHike,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var state by mutableStateOf(HikeEntryState())
        private set

    private var existingHikeId: Int? = null

    private val _hikeSaved = Channel<Unit>()
    val hikeSaved = _hikeSaved.receiveAsFlow()

    init {
        savedStateHandle.get<Int>(Screen.HikeEntry.hikeIdArg)?.let { hikeId ->
            if (hikeId != -1) {
                existingHikeId = hikeId
                viewModelScope.launch {
                    repository.getHikeById(hikeId)?.let { hike ->
                        state = state.copy(
                            name = hike.name,
                            location = hike.location,
                            date = SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(Date(hike.date)),
                            parkingAvailable = hike.parkingAvailable,
                            length = hike.lengthInKm.toString(),
                            difficulty = hike.difficulty,
                            description = hike.description ?: "",
                            estimatedDuration = hike.estimatedDuration ?: "",
                            trailType = hike.trailType ?: "",
                            imageUrl = hike.imageUrl
                        )
                    }
                }
            } else {
                val today = LocalDate.now()
                val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
                state = state.copy(date = today.format(formatter))
            }
        }
    }

    fun onEvent(event: HikeEntryEvent) {
        when (event) {
            is HikeEntryEvent.NameChanged -> state = state.copy(name = event.name)
            is HikeEntryEvent.LocationChanged -> state = state.copy(location = event.location)
            is HikeEntryEvent.DateChanged -> state = state.copy(date = event.date)
            is HikeEntryEvent.DescriptionChanged -> state = state.copy(description = event.description)
            is HikeEntryEvent.DifficultyChanged -> state = state.copy(difficulty = event.difficulty)
            is HikeEntryEvent.DurationChanged -> state = state.copy(estimatedDuration =  event.duration)
            is HikeEntryEvent.LengthChanged -> state = state.copy(length = event.length)
            is HikeEntryEvent.ParkingChanged -> state = state.copy(parkingAvailable = event.parkingAvailable)
            is HikeEntryEvent.TrailTypeChanged -> state = state.copy(trailType = event.trailType)
            is HikeEntryEvent.ImageUrlChanged -> state = state.copy(imageUrl = event.imageUrl)
            is HikeEntryEvent.Submit -> submitData()
            is HikeEntryEvent.SaveHike -> saveHike()
            is HikeEntryEvent.DismissConfirmationDialog -> state = state.copy(showConfirmationDialog = false)
        }
    }

    private fun submitData() {
        val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        val date = try { dateFormat.parse(state.date) } catch (e: Exception) { null }

        val validationResult = validateHike.execute(
            name = state.name,
            location = state.location,
            date = date,
            length = state.length
        )

        if (!validationResult.successful) {
            state = state.copy(validationError = validationResult.errorMessage)
            return
        }

        state = state.copy(validationError = null, showConfirmationDialog = true)
    }

    private fun saveHike() {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            val date = try { dateFormat.parse(state.date) } catch (e: Exception) { null }
            val hike = Hike(
                id = existingHikeId,
                name = state.name,
                location = state.location,
                date = date!!.time,
                parkingAvailable = state.parkingAvailable,
                lengthInKm = state.length.toDouble(),
                difficulty = state.difficulty,
                description = state.description,
                estimatedDuration = state.estimatedDuration,
                trailType = state.trailType,
                imageUrl = state.imageUrl
            )
            repository.insertHike(hike)
            state = state.copy(showConfirmationDialog = false)
            _hikeSaved.send(Unit)
        }
    }
}
