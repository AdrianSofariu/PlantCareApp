package com.example.nativeplantapp.presentation.plantDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nativeplantapp.data.repository.DataResult
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.usecase.DeletePlantUseCase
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

sealed class DetailsUiEvent {
    // For general persistence errors
    data class Error(val message: String) : DetailsUiEvent()
    // For successful deletion
    data object PlantDeleted : DetailsUiEvent()
    // For successful updates
    data class PlantUpdated(val message: String? = null) : DetailsUiEvent()
}

@HiltViewModel
class PlantDetailsViewModel @Inject constructor(
    private val getPlant: GetPlantUseCase,
    private val deletePlantUseCase: DeletePlantUseCase,
    private val updatePlantUseCase: UpdatePlantUseCase,
): ViewModel(){

    private val _plant = MutableStateFlow<Plant?>(null)
    val plant = _plant.asStateFlow()

    // SharedFlow for one-time events (errors, success messages, navigation)
    private val _uiEvent = MutableSharedFlow<DetailsUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun loadPlant(plantId: String){
        viewModelScope.launch {

            val localId = plantId.toLongOrNull()
            if (localId != null) {
                try {
                    val loadedPlant = getPlant(localId)
                    _plant.value = loadedPlant

                    if (loadedPlant == null) {
                        _uiEvent.emit(DetailsUiEvent.Error("Plant with ID $plantId not found."))
                    }

                } catch (e: IllegalArgumentException) {
                    _uiEvent.emit(DetailsUiEvent.Error("Invalid Plant ID format."))
                } catch (e: Exception) {
                    _plant.value = null
                    _uiEvent.emit(DetailsUiEvent.Error("Failed to load plant details: ${e.message ?: "Unknown error"}"))
                }
            } else {
                _uiEvent.emit(DetailsUiEvent.Error("Invalid Plant ID format."))
                _plant.value = null;
            }
        }
    }

    fun waterPlantNow() {
        val currentPlant = _plant.value
        if (currentPlant == null) {
            _uiEvent.tryEmit(DetailsUiEvent.Error("Cannot water a non-existent plant."))
            return
        }

        viewModelScope.launch {
            val wateredPlant = currentPlant.copy(
                lastWatered = LocalDateTime.now()
            )

            val result = updatePlantUseCase(wateredPlant)

            when (result) {
                is DataResult.Success -> {
                    _plant.value = wateredPlant
                    _uiEvent.emit(DetailsUiEvent.PlantUpdated("Watered successfully!"))
                }
                is DataResult.Error -> {
                    _uiEvent.emit(DetailsUiEvent.Error(result.message))
                }
            }
        }
    }

    fun deletePlant() {
        val plantToDelete = _plant.value

        if (plantToDelete == null) {
            _uiEvent.tryEmit(DetailsUiEvent.Error("Cannot delete: Plant data is missing."))
            return
        }

        viewModelScope.launch {
            try {
                val result = deletePlantUseCase(plantToDelete)

                when (result) {
                    is DataResult.Success -> {
                        _uiEvent.emit(DetailsUiEvent.PlantDeleted)
                    }
                    is DataResult.Error -> {
                        _uiEvent.emit(DetailsUiEvent.Error(result.message))
                    }
                }

            } catch (e: IllegalArgumentException) {
                _uiEvent.emit(DetailsUiEvent.Error("Invalid Plant ID format for deletion."))
            }
        }
    }
}