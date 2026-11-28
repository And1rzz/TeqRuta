package com.example.teqruta.data.remote

import com.google.gson.annotations.SerializedName

data class MindicadorItemDto(
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("valor") val valor: Double? = null
)

data class MindicadorResponseDto(
    @SerializedName("fecha") val fecha: String? = null,
    @SerializedName("uf") val uf: MindicadorItemDto? = null,
    @SerializedName("dolar") val dolar: MindicadorItemDto? = null,
    @SerializedName("utm") val utm: MindicadorItemDto? = null
)

data class OpenMeteoCurrentDto(
    @SerializedName("time") val time: String? = null,
    @SerializedName("temperature_2m") val temperature2m: Double? = null,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double? = null,
    @SerializedName("weather_code") val weatherCode: Int? = null
)

data class OpenMeteoResponseDto(
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("current") val current: OpenMeteoCurrentDto? = null
)
