package com.example.nativeplantapp.data.repository

import android.util.Log
import com.example.nativeplantapp.data.local.dao.PlantDao
import com.example.nativeplantapp.data.mappers.toDomain
import com.example.nativeplantapp.data.mappers.toDto
import com.example.nativeplantapp.data.mappers.toEntity
import com.example.nativeplantapp.data.remote.PlantApi
import com.example.nativeplantapp.data.remote.PlantWsClient
import com.example.nativeplantapp.domain.model.Plant
import com.example.nativeplantapp.domain.model.PlantEntity
import com.example.nativeplantapp.domain.model.SyncStatus
import com.example.nativeplantapp.domain.repository.PlantRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import javax.inject.Inject

sealed class DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>()
    data class Error(val exception: Throwable, val message: String) : DataResult<Nothing>()
}

class OfflineFirstPlantRepository @Inject constructor(
    private val dao: PlantDao,
    private val api: PlantApi,
    private val wsClient: PlantWsClient,
    private val scope: CoroutineScope
) : PlantRepository {

    private val TAG = "PlantRepository"
    private val syncMutex = Mutex()

    private val _syncErrorFlow = MutableSharedFlow<String>()
    override val syncErrorFlow = _syncErrorFlow.asSharedFlow()

    init {
        startWebSocket()
    }

    // -------------------------
    // WebSocket → trigger sync
    // -------------------------
    private fun startWebSocket() {
        wsClient.startListening {
            scope.launch(Dispatchers.IO) {
                try {
                    sync()
                } catch (e: Exception) {
                    Log.w(TAG, "WS-triggered sync failed", e)
                }
            }
        }
    }

    // -------------------------
    // Public API
    // -------------------------

    override fun getPlants(): Flow<List<Plant>> =
        dao.getPlantsFlow()
            .map { list ->
                list.filter { it.syncStatus != SyncStatus.DIRTY_DELETE }
                    .map { it.toDomain() }
            }

    override suspend fun getPlantById(localId: Long): Plant? =
        dao.getPlantByLocalId(localId)?.toDomain()

    override suspend fun addPlant(plant: Plant): DataResult<Unit> {
        return try {
            val localId =dao.insert(
                plant.toEntity().copy(
                    remoteId = null,
                    syncStatus = SyncStatus.DIRTY_CREATE
                )
            )
            Log.d(
                TAG,
                "LOCAL CREATE saved: localId=$localId status=DIRTY_CREATE"
            )
            triggerSync()
            DataResult.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "LOCAL CREATE failed", e)
            emitUserError("Failed to save plant locally.")
            DataResult.Error(e, "Failed to save plant locally")
        }
    }

    override suspend fun updatePlant(plant: Plant): DataResult<Unit> {
        return try {
            val existing = dao.getPlantByLocalId(plant.localId)
                ?: run {
                    Log.e(TAG, "LOCAL UPDATE failed: plant not found localId=${plant.localId}")
                    emitUserError("Plant no longer exists.")
                    return DataResult.Error(
                        IllegalStateException("Plant not found"),
                        "Plant does not exist locally"
                    )
                }

            val updated = existing.copy(
                name = plant.name,
                type = plant.type,
                location = plant.location,
                careNotes = plant.careNotes,
                lastWatered = plant.lastWatered,
                syncStatus = SyncStatus.DIRTY_UPDATE
            )

            dao.update(updated)

            Log.d(
                TAG,
                "LOCAL UPDATE saved: localId=${updated.localId} status=DIRTY_UPDATE"
            )

            triggerSync()
            DataResult.Success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "LOCAL UPDATE failed localId=${plant.localId}", e)
            emitUserError("Failed to update plant locally.")
            DataResult.Error(e, "Failed to update plant locally.")
        }
    }



    override suspend fun deletePlant(plant: Plant): DataResult<Unit> {

        return try {
            val existing = dao.getPlantByLocalId(plant.localId)
                ?: run {
                    Log.e(TAG, "LOCAL DELETE failed: plant not found localId=${plant.localId}")
                    emitUserError("Plant no longer exists.")
                    return DataResult.Error(
                        IllegalStateException("Plant not found"),
                        "Plant does not exist locally"
                    )
                }

            if (existing.remoteId == null) {
                dao.delete(existing)
                Log.d(TAG, "LOCAL DELETE completed: local-only localId=${existing.localId}")
            } else {
                dao.update(existing.copy(syncStatus = SyncStatus.DIRTY_DELETE))
                Log.d(
                    TAG,
                    "LOCAL DELETE marked: localId=${existing.localId} status=DIRTY_DELETE"
                )
            }

            triggerSync()
            DataResult.Success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "LOCAL DELETE failed localId=${plant.localId}", e)
            emitUserError("Failed to delete plant locally.")
            DataResult.Error(e, "Failed to delete plant locally.")
        }
    }


    private fun triggerSync() {
        scope.launch(Dispatchers.IO) {
            try {
                sync()
            } catch (e: IOException) {
                Log.w(TAG, "SYNC failed: network issue", e)
                emitUserError("Offline: changes saved locally.")
            } catch (e: Exception) {
                Log.e(TAG, "SYNC failed: unexpected error", e)
                emitUserError("Synchronization failed. Changes will retry later.")
            }
        }
    }

    // -------------------------
    // SINGLE SYNC PIPELINE
    // -------------------------
    suspend fun sync() = syncMutex.withLock {
        Log.d(TAG, "---- SYNC START ----")

        try {
            Log.d(TAG, "SYNC PUSH start")
            pushDirty()

            Log.d(TAG, "SYNC PULL start")
            pullRemote()

            Log.d(TAG, "SYNC SUCCESS")
        } catch (e: IOException) {
            Log.w(TAG, "SYNC aborted: network error", e)
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "SYNC aborted: unexpected error", e)
            throw e
        } finally {
            Log.d(TAG, "---- SYNC END ----")
        }
    }


    // -------------------------
    // PUSH
    // -------------------------
    private suspend fun pushDirty() {
        val dirtyItems = dao.getAllDirtyItems()
        Log.d(TAG, "PUSH found ${dirtyItems.size} dirty items")

        dirtyItems.forEach { entity ->
            Log.d(
                TAG,
                "PUSH item: localId=${entity.localId} status=${entity.syncStatus}"
            )

            try {
                when (entity.syncStatus) {
                    SyncStatus.DIRTY_CREATE -> pushCreate(entity)
                    SyncStatus.DIRTY_UPDATE -> pushUpdate(entity)
                    SyncStatus.DIRTY_DELETE -> pushDelete(entity)
                    else -> Unit
                }
            } catch (e: IOException) {
                Log.w(
                    TAG,
                    "PUSH failed (network) localId=${entity.localId}",
                    e
                )
                throw e
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "PUSH failed (unexpected) localId=${entity.localId}",
                    e
                )
            }
        }
    }


    private suspend fun pushCreate(entity: PlantEntity) {
        try {
            val response = api.createPlant(entity.toDto())

            dao.update(
                entity.copy(
                    remoteId = response.id,
                    syncStatus = SyncStatus.SYNCED
                )
            )

            Log.d(
                TAG,
                "PUSH CREATE success localId=${entity.localId} remoteId=${response.id}"
            )

        } catch (e: IOException) {
            Log.w(TAG, "PUSH CREATE failed (network) localId=${entity.localId}")
            throw e
        }
    }


    private suspend fun pushUpdate(entity: PlantEntity) {
        val remoteId = entity.remoteId ?: return

        try {
            api.updatePlant(remoteId, entity.toDto())
            dao.update(entity.copy(syncStatus = SyncStatus.SYNCED))
            Log.d(TAG, "PUSH UPDATE success localId=${entity.localId}")
        } catch (e: IOException) {
            Log.w(TAG, "PUSH UPDATE failed (network) localId=${entity.localId} remoteId=${entity.remoteId}")
            throw e
        }
    }

    private suspend fun pushDelete(entity: PlantEntity) {
        val remoteId = entity.remoteId ?: run {
            dao.delete(entity)
            return
        }

        try {
            api.deletePlant(remoteId)
            dao.delete(entity)
            Log.d(TAG, "PUSH DELETE success localId=${entity.localId}")
        } catch (e: IOException) {
            Log.w(TAG, "PUSH DELETE failed (network) localId=${entity.localId}")
            throw e
        }
    }

    // -------------------------
    // PULL
    // -------------------------
    private suspend fun pullRemote() {
        val remote = api.getAllPlants()

        remote.forEach { dto ->
            val local = dao.getPlantByRemoteId(dto.id!!)

            when {
                local == null -> {
                    dao.insert(dto.toEntity())
                }

                local.syncStatus == SyncStatus.SYNCED -> {
                    dao.update(dto.toEntity().copy(localId = local.localId))
                }
            }
        }
    }

    // -------------------------
    // Error handling
    // -------------------------
    private suspend fun emitUserError(message: String) {
        Log.w(TAG, "USER MESSAGE: $message")
        _syncErrorFlow.emit(message)
    }

}
