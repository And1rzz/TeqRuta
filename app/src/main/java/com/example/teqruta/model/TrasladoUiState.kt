package com.example.teqruta.model

data class TrasladoUiState(
    val destinoIndex: Int = 0,                              // Índice del cliente/clínica seleccionado
    val vehiculoIndex: Int = 0,                             // Índice del vehículo seleccionado
    val horaInicio: String = "08:30",                       // Horario de salida
    val horaFin: String = "11:00",                          // Horario de término
    val kmDeclarados: String = "",                          // Kilometraje declarado por el técnico
    val peaje: String = "0",                                // Peajes pagados en pesos ($)
    val ubicacionGps: String = "Sin ubicación capturada",   // Coordenadas GPS en terreno
    val fotoUri: String = "",                               // URI de foto de respaldo (peaje/odómetro)
    val errores: TrasladoErrores = TrasladoErrores()        // Errores de validación del formulario
)
