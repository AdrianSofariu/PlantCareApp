package com.example.nativeplantapp.domain.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.LocalDateTime;

@Entity(tableName = "plants")
data class PlantEntity (

    @PrimaryKey(autoGenerate = true) val localId: Long = 0, // Android internal ID
    val remoteId: String? = null, // ID assigned by Server (null if created offline)
    val name: String,
    val type: String?,
    val location: String,
    val lastWatered: LocalDateTime,
    val careNotes: String?,

    val syncStatus: SyncStatus = SyncStatus.SYNCED
)



