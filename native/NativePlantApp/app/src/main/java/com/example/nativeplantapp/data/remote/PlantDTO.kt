package com.example.nativeplantapp.data.remote

import com.google.gson.annotations.SerializedName

data class PlantDto(
    @SerializedName("id")
    val id: String?,

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String?,

    @SerializedName("location")
    val location: String,

    @SerializedName("lastwatered")
    val lastWatered: String,

    @SerializedName("carenotes")
    val careNotes: String?,
)