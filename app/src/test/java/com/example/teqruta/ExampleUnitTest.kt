package com.example.teqruta

import com.example.teqruta.model.Traslado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun calculoCostoCombustible_esCorrectoYAuditable() {
        // 150 km con rendimiento de 15.0 km/L = 10 litros * $1320 = $13200
        val costo = Traslado.calcularCostoCombustible(
            kmDeclarados = 150,
            rendimientoKmLitro = 15.0,
            tarifaPorLitro = 1320
        )
        assertEquals(13200, costo)
    }

    @Test
    fun deteccionDesviacion_marcaSobreVeintePorCiento() {
        // Tramo oficial 100 km -> hasta 120 km es normal, 125 km marca desviación
        assertFalse(Traslado.detectarDesviacion(kmDeclarados = 115, kmOficiales = 100))
        assertTrue(Traslado.detectarDesviacion(kmDeclarados = 125, kmOficiales = 100))
    }

    @Test
    fun serializacionOffline_conservaDatosDelTraslado() {
        val original = Traslado(
            id = 99L,
            tecnico = "Nicolás Ruiz",
            vehiculo = "Citroën Berlingo",
            tipoVehiculo = "Empresa",
            destino = "Clínica Biobío",
            ciudad = "Concepción",
            horaInicio = "09:00",
            horaFin = "10:00",
            kmOficiales = 16,
            kmDeclarados = 16,
            peaje = 0,
            tarifaCombustible = 1320,
            costoCombustible = 1457,
            costoTotal = 1457,
            tieneDesviacion = false,
            ubicacionGps = "Lat: -36.82, Lon: -73.04",
            fotoUri = "",
            sincronizado = false,
            estadoValidacion = "Pendiente"
        )
        val linea = original.aLineaTexto()
        val recuperado = Traslado.desdeLineaTexto(linea)
        assertNotNull(recuperado)
        assertEquals(original, recuperado)
    }
}
