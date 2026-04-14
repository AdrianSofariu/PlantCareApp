package com.example.nativeplantapp.data.local.dao

import androidx.room.*
import com.example.nativeplantapp.domain.model.PlantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {

    @Query("SELECT * FROM plants ORDER BY lastWatered DESC")
    fun getPlantsFlow(): Flow<List<PlantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: PlantEntity): Long // Returns localId on insert

    @Update
    suspend fun update(plant: PlantEntity)

    @Delete
    suspend fun delete(plant: PlantEntity)

    // For Sync Engine: Get all items pending upload
    @Query("SELECT * FROM plants WHERE syncStatus != 'SYNCED'")
    suspend fun getAllDirtyItems(): List<PlantEntity>

    // For Sync Engine: Find local item by server ID
    @Query("SELECT * FROM plants WHERE remoteId = :remoteId")
    suspend fun getPlantByRemoteId(remoteId: String): PlantEntity?

    // To find an item we just saved locally
    @Query("SELECT * FROM plants WHERE localId = :localId")
    suspend fun getPlantByLocalId(localId: Long): PlantEntity?
}