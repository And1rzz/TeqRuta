package com.example.teqruta.model

data class IndicadoresEconomicos(
    val ufValor: Double = 38500.0,
    val dolarValor: Double = 950.0,
    val utmValor: Double = 67294.0,
    val fechaConsulta: String = "Referencia local",
    val fuente: String = "mindicador.cl (Caché)",
    val esEnVivo: Boolean = false
)

data class ClimaRuta(
    val temperaturaC: Double = 16.0,
    val velocidadVientoKmh: Double = 12.0,
    val codigoClima: Int = 0,
    val descripcion: String = "Sin consultar",
    val ubicacion: String = "Concepción",
    val esEnVivo: Boolean = false
)

data class EstadoMicroservicios(
    val usuariosUp: Boolean = false,
    val catalogoUp: Boolean = false,
    val trasladosUp: Boolean = false,
    val hostActual: String = "10.0.2.2",
    val verificando: Boolean = false
) {
    val todosActivos: Boolean
        get() = usuariosUp && catalogoUp && trasladosUp

    val activosCount: Int
        get() = listOf(usuariosUp, catalogoUp, trasladosUp).count { it }
}

data class DestinoFormErrores(
    val nombre: String? = null,
    val ciudad: String? = null,
    val km: String? = null,
    val peaje: String? = null
)
