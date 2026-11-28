package com.example.teqruta.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MindicadorApiService {
    @GET("api")
    suspend fun obtenerIndicadores(): MindicadorResponseDto
}

interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,wind_speed_10m,weather_code",
        @Query("timezone") timezone: String = "America/Santiago"
    ): OpenMeteoResponseDto
}
