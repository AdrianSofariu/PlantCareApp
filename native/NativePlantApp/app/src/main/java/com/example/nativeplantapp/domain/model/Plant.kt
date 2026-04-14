package com.example.nativeplantapp.domain.model

import java.time.LocalDateTime

data class  Plant (
    val localId: Long = 0,
    val remoteId: String? = null,

    val name: String,
    val type: String?,
    val location: String,
    val lastWatered: LocalDateTime,
    val careNotes: String?,

    val syncStatus: SyncStatus = SyncStatus.SYNCED
)
