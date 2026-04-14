package com.example.nativeplantapp.presentation.upsert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nativeplantapp.data.repository.DataResult
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.usecase.AddPlantUseCase
import com.example.nativeplantapp.domain.usecase.GetPlantUseCase
import com.example.nativeplantapp.domain.usecase.UpdatePlantUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class PlantFormState(
    val localId: Long? = null,
    val name: String = "",
    val type: String = "",
    val location: String = "",
    val lastWatered: LocalDateTime = LocalDateTime.now(),
    val careNotes: String = "",
    val isLoading: Boolean = false
)

sealed class UpsertUiEvent {
    data class Success(val message: String) : UpsertUiEvent()
    data class Error(val message: String) : UpsertUiEvent()
}

@HiltViewModel
class UpsertPlantViewModel @Inject constructor(
    private val getPlant: GetPlantUseCase,
    private val updatePlantUseCase: UpdatePlantUseCase,
    private val addPlantUseCase: AddPlantUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PlantFormState(isLoading = true))
    val state = _state.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UpsertUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun loadPlant(plantId: String?){
        if(plantId == null){
            _state.value = PlantFormState(isLoading = false)
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val localId = plantId.toLongOrNull()

            if (localId != null) {
                try{
                    val loadedPlant = getPlant(localId)

                    if (loadedPlant != null) {
                        _state.value = PlantFormState(
                            localId = loadedPlant.localId,
                            name = loadedPlant.name,
                            type = loadedPlant.type ?: "",
                            location = loadedPlant.location,
                            lastWatered = loadedPlant.lastWatered,
                            careNotes = loadedPlant.careNotes ?: "",
                            isLoading = false
                        )
                    } else {
                        // Plant not found case
                        _state.value = PlantFormState(isLoading = false)
                        _uiEvent.emit(UpsertUiEvent.Error("Error: Plant not found for ID $plantId."))
                    }
                } catch (e: Exception){
                    // Error during loading (e.g., database connection issue)
                    _state.value = PlantFormState(isLoading = false)
                    _uiEvent.emit(UpsertUiEvent.Error("Failed to load plant data: ${e.message ?: "Unknown error"}"))
                }
            } else {
                _state.value = PlantFormState(isLoading = false)
                _uiEvent.emit(UpsertUiEvent.Error("Invalid Plant ID format provided."))
            }
        }
    }

    fun updateName(name: String) {
        _state.value = _state.value.copy(name = name)
    }

    fun updateType(type: String) {
        _state.value = _state.value.copy(type = type)
    }

    fun updateLocation(location: String) {
        _state.value = _state.value.copy(location = location)
    }

    fun updateLastWatered(dateTime: LocalDateTime) {
        _state.value = _state.value.copy(lastWatered = dateTime)
    }

    fun updateCareNotes(notes: String) {
        _state.value = _state.value.copy(careNotes = notes)
    }

    fun savePlant() {
        val currentState = _state.value
        if (currentState.name.isBlank() || currentState.location.isBlank()) {
            _uiEvent.tryEmit(UpsertUiEvent.Error("Name and Location cannot be empty."))
            return
        }

        viewModelScope.launch {

            _state.value = currentState.copy(isLoading = true) // Show saving indicator

            val result: DataResult<Unit>

            val plantTypeForDb = currentState.type.ifBlank { null }
            val careNotesForDb = currentState.careNotes.ifBlank { null }

            if (currentState.localId == null) {
                result = addPlantUseCase(
                    name = currentState.name,
                    type = plantTypeForDb,
                    location = currentState.location,
                    lastWatered = currentState.lastWatered,
                    careNotes = careNotesForDb
                )
            } else {
                val plantToUpdate = Plant(
                    localId = currentState.localId,
                    remoteId = null, // Set to null here; Repository will look up the existing value
                    name = currentState.name,
                    type = plantTypeForDb,
                    location = currentState.location,
                    lastWatered = currentState.lastWatered,
                    careNotes = careNotesForDb,
                )
                result = updatePlantUseCase(plantToUpdate)
            }

            // Handle Persistence Result (DataResult)
            when (result) {
                is DataResult.Success -> {
                    val message = if (currentState.localId == null) "Plant added successfully!" else "Plant updated successfully!"
                    _uiEvent.emit(UpsertUiEvent.Success(message))
                }
                is DataResult.Error -> {
                    _uiEvent.emit(UpsertUiEvent.Error(result.message))
                }
            }

            _state.value = currentState.copy(isLoading = false)
        }
    }

}