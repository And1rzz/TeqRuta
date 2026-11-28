package com.example.teqruta.model

import kotlin.math.roundToInt

// Registro auditable de cada traslado realizado en terreno
data class Traslado(
    val id: Long,
    val tecnico: String,
    val vehiculo: String,
    val tipoVehiculo: String,           // "Empresa" o "Particular"
    val destino: String,                // Clínica u Hospital atendido
    val ciudad: String,
    val horaInicio: String,
    val horaFin: String,
    val kmOficiales: Int,               // Distancia oficial según catastro
    val kmDeclarados: Int,              // Distancia declarada por el técnico
    val peaje: Int,                     // Peaje declarado ($)
    val tarifaCombustible: Int,         // Tarifa vigente aplicada ($/L)
    val costoCombustible: Int,          // Costo calculado de combustible ($)
    val costoTotal: Int,                // Costo total centralizado ($)
    val tieneDesviacion: Boolean,       // Alerta si supera >20% la distancia oficial
    val ubicacionGps: String,           // Respaldo GPS
    val fotoUri: String,                // Respaldo fotográfico opcional
    val sincronizado: Boolean,          // true = en servidor, false = guardado offline en terreno
    val estadoValidacion: String        // "Pendiente", "Validado" u "Observado"
) {
    // Convierte el objeto a una línea de texto simple para guardar en DataStore sin conexión
    fun aLineaTexto(): String {
        fun limpiar(texto: String) = texto.replace("|", "/").replace("\n", " ")
        return listOf(
            id.toString(),
            limpiar(tecnico),
            limpiar(vehiculo),
            limpiar(tipoVehiculo),
            limpiar(destino),
            limpiar(ciudad),
            limpiar(horaInicio),
            limpiar(horaFin),
            kmOficiales.toString(),
            kmDeclarados.toString(),
            peaje.toString(),
            tarifaCombustible.toString(),
            costoCombustible.toString(),
            costoTotal.toString(),
            tieneDesviacion.toString(),
            limpiar(ubicacionGps),
            limpiar(fotoUri),
            sincronizado.toString(),
            limpiar(estadoValidacion)
        ).joinToString("|")
    }

    companion object {
        // Cálculo centralizado de combustible según rendimiento y tarifa vigente por litro
        fun calcularCostoCombustible(
            kmDeclarados: Int,
            rendimientoKmLitro: Double,
            tarifaPorLitro: Int
        ): Int {
            if (kmDeclarados <= 0 || rendimientoKmLitro <= 0.0) return 0
            return ((kmDeclarados.toDouble() / rendimientoKmLitro) * tarifaPorLitro).roundToInt()
        }

        // Detecta desviación cuando el kilometraje declarado supera en más de 20% la distancia oficial
        fun detectarDesviacion(kmDeclarados: Int, kmOficiales: Int): Boolean {
            if (kmOficiales <= 0) return false
            val maximoPermitido = (kmOficiales * 1.20).roundToInt()
            return kmDeclarados > maximoPermitido
        }

        // Reconstruye un Traslado desde una línea guardada en DataStore
        fun desdeLineaTexto(linea: String): Traslado? {
            val partes = linea.split("|")
            if (partes.size < 19) return null
            return try {
                Traslado(
                    id = partes[0].toLong(),
                    tecnico = partes[1],
                    vehiculo = partes[2],
                    tipoVehiculo = partes[3],
                    destino = partes[4],
                    ciudad = partes[5],
                    horaInicio = partes[6],
                    horaFin = partes[7],
                    kmOficiales = partes[8].toInt(),
                    kmDeclarados = partes[9].toInt(),
                    peaje = partes[10].toInt(),
                    tarifaCombustible = partes[11].toInt(),
                    costoCombustible = partes[12].toInt(),
                    costoTotal = partes[13].toInt(),
                    tieneDesviacion = partes[14].toBoolean(),
                    ubicacionGps = partes[15],
                    fotoUri = partes[16],
                    sincronizado = partes[17].toBoolean(),
                    estadoValidacion = partes[18]
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
