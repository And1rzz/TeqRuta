package com.example.teqruta.model

// Catastro de clínicas, hospitales y centros de diálisis atendidos por TEQMED SpA
data class Destino(
    val nombre: String,             // Nombre del cliente o centro médico
    val ciudad: String,             // Ciudad (Concepción, Chillán, Los Ángeles, Temuco)
    val distanciaOficialKm: Int,    // Distancia oficial de referencia ida y vuelta (km)
    val peajeReferencial: Int       // Costo referencial de peajes del tramo ($)
)
