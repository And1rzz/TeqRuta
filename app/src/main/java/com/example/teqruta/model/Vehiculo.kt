package com.example.teqruta.model

// Vehículo asignado al técnico (de la empresa o particular)
data class Vehiculo(
    val id: Long = 0L,
    val nombre: String,                 // Modelo y patente
    val tipo: String,                   // "Empresa" o "Particular"
    val rendimientoKmLitro: Double      // Rendimiento promedio en km por litro
)
