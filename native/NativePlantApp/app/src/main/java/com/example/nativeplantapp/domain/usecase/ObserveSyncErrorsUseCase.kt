package com.example.nativeplantapp.domain.usecase

import com.example.nativeplantapp.domain.repository.PlantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case dedicated to observing asynchronous background synchronization errors.
 */
class ObserveSyncErrorsUseCase @Inject constructor(
    private val repository: PlantRepository
) {
    operator fun invoke(): Flow<String> {
        // Exposes the flow that the Repository uses to emit network push warnings.
        return repository.syncErrorFlow
    }
}