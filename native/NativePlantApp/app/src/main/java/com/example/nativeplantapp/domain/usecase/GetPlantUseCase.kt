package com.example.nativeplantapp.domain.usecase

import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.repository.PlantRepository

class GetPlantUseCase(private val repository: PlantRepository) {
    suspend operator fun invoke(localId: Long): Plant? {
        return repository.getPlantById(localId)
    }
}
