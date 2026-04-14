package com.example.nativeplantapp.data.remote

data class PlantSyncEvent(
    val event: String,
    val data: PlantDto
)