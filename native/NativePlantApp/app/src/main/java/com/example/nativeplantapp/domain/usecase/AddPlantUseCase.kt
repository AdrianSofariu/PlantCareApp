package com.example.nativeplantapp.domain.usecase

import com.example.nativeplantapp.data.repository.DataResult
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.repository.PlantRepository
import java.time.LocalDateTime

class AddPlantUseCase(private val repository: PlantRepository) {
    suspend operator fun invoke(
        name: String,
        type: String?,
        location: String,
        lastWatered: LocalDateTime,
        careNotes: String?
    ): DataResult<Unit> {

        val newPlant = Plant(
            localId = 0,
            name = name,
            type = type,
            location = location,
            lastWatered = lastWatered,
            careNotes = careNotes
        )

        return repository.addPlant(newPlant)
    }
}