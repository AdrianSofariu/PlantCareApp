package com.example.nativeplantapp.data.remote

import retrofit2.Response
import retrofit2.http.*

interface PlantApi {

    @GET("plants")
    suspend fun getAllPlants(): List<PlantDto>

    // Server-managed ID: We send the payload without ID, server returns the ID.
    @POST("plant")
    suspend fun createPlant(@Body plant: PlantDto): PlantDto

    // Update uses the Server ID in the path.
    @PUT("plant/{id}")
    suspend fun updatePlant(@Path("id") id: String, @Body plant: PlantDto): PlantDto

    // Delete uses the Server ID in the path.
    @DELETE("plant/{id}")
    suspend fun deletePlant(@Path("id") id: String): Response<Unit>
}