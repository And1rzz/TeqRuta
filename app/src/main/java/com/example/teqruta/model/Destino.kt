package com.example.teqruta.model

// Catastro de clínicas, hospitales y centros de diálisis atendidos por TEQMED SpA
data class Destino(
    val id: Long = 0L,
    val nombre: String,             // Nombre del cliente o centro médico
    val ciudad: String,             // Ciudad (Concepción, Chillán, Los Ángeles, Temuco)
    val distanciaOficialKm: Int,    // Distancia oficial de referencia ida y vuelta (km)
    val peajeReferencial: Int,      // Costo referencial de peajes del tramo ($)
    val latitud: Double = -36.8270, // Coordenada para consulta de clima en ruta (Open-Meteo)
    val longitud: Double = -73.0503
)
