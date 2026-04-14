package com.example.nativeplantapp.domain.usecase

import com.example.nativeplantapp.data.repository.DataResult
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.repository.PlantRepository

class DeletePlantUseCase(private val repository: PlantRepository) {
    suspend operator fun invoke(plant: Plant): DataResult<Unit> {
        return repository.deletePlant(plant)
    }
}