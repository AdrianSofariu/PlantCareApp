package com.example.nativeplantapp.domain.usecase

import com.example.nativeplantapp.domain.repository.PlantRepository

class GetPlantsUseCase(private val repository: PlantRepository) {
    operator fun invoke() = repository.getPlants()
}