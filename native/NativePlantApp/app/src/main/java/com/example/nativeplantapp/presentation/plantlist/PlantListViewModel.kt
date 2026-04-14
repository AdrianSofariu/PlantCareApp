package com.example.nativeplantapp.presentation.plantlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.usecase.GetPlantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class SortOrder {
    NEWEST,
    OLDEST
}

data class PlantListState(
    val plants: List<Plant> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)


@HiltViewModel
class PlantListViewModel @Inject constructor(
    private val getPlants: GetPlantsUseCase,
): ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST)
    val sortOrder = _sortOrder.asStateFlow()

    // Internal State Flow that combines all logic
    private val _uiState = MutableStateFlow(PlantListState())
    val uiState: StateFlow<PlantListState> = _uiState.asStateFlow()

    // Flow that tracks potential retrieval errors
    private val errorFlow = MutableSharedFlow<String?>()

    init {

        val allPlants = getPlants()

        val plantDataFlow = allPlants
            .onStart { _uiState.update { it.copy(isLoading = true, errorMessage = null) } }
            .catch { e ->
                val msg = "Failed to load plant data: ${e.message}"
                android.util.Log.e("PlantListViewModel", "Database retrieval error: $msg", e)
                errorFlow.emit(msg)
                emit(emptyList())
            }

        val searchFilteredPlants = plantDataFlow.combine(_searchQuery) { plants, query ->
            if (query.isNotBlank()) {
                plants.filter {
                    it.name.contains(query, ignoreCase = true) || (it.type != null &&
                            it.type.contains(query, ignoreCase = true))
                }
            } else {
                plants
            }
        }

        val sortedAndFilteredPlants = searchFilteredPlants.combine(_sortOrder) { filteredPlants, order ->
            when (order) {
                SortOrder.NEWEST -> filteredPlants.sortedByDescending { it.lastWatered }
                SortOrder.OLDEST -> filteredPlants.sortedBy { it.lastWatered }
            }
        }

        sortedAndFilteredPlants
            // We combine the list with the error messages (onStart{emit(null)} ensures it runs once)
            .combine(errorFlow.onStart { emit(null) }) { plants, errorMessage ->
                PlantListState(
                    plants = plants,
                    isLoading = false,
                    errorMessage = errorMessage
                )
            }
            .onEach { state -> _uiState.value = state }
            .launchIn(viewModelScope)
    }



    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSortOrder() {
        _sortOrder.value =
            if (_sortOrder.value == SortOrder.NEWEST) SortOrder.OLDEST else SortOrder.NEWEST
    }

    fun errorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}