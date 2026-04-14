package com.example.nativeplantapp.domain.repository

import com.example.nativeplantapp.data.repository.DataResult
import com.example.nativeplantapp.domain.model.Plant
import kotlinx.coroutines.flow.Flow

interface PlantRepository {

    /**
     * Retrieves all plants from the local SSOT (Room) and triggers background sync.
     */
    fun getPlants(): Flow<List<Plant>>

    /**
     * Saves a new plant locally (DIRTY_CREATE) and attempts background sync (POST).
     */
    suspend fun addPlant(plant: Plant): DataResult<Unit>

    /**
     * Updates an existing plant locally (DIRTY_UPDATE) and attempts background sync (PUT).
     */
    suspend fun updatePlant(plant: Plant): DataResult<Unit>

    /**
     * Deletes a plant. Requires the full Plant object to access both localId (for Room)
     * and remoteId (for server DELETE).
     */
    suspend fun deletePlant(plant: Plant): DataResult<Unit>

    /**
     * Retrieves a single plant by its local primary key (localId).
     */
    suspend fun getPlantById(localId: Long): Plant?

    /**
     * A flow emitting sync error messages encountered during background synchronization.
     */
    val syncErrorFlow: Flow<String>
}