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
    fun calculoCostoCombustible_retornaCeroConValoresInvalidos() {
        assertEquals(0, Traslado.calcularCostoCombustible(0, 14.5, 1320))
        assertEquals(0, Traslado.calcularCostoCombustible(-10, 14.5, 1320))
        assertEquals(0, Traslado.calcularCostoCombustible(100, 0.0, 1320))
        assertEquals(0, Traslado.calcularCostoCombustible(100, 14.5, 0))
    }

    @Test
    fun deteccionDesviacion_marcaSobreVeintePorCiento() {
        // Tramo oficial 100 km -> hasta 120 km es normal, 121+ km marca desviación
        assertFalse(Traslado.detectarDesviacion(kmDeclarados = 100, kmOficiales = 100))
        assertFalse(Traslado.detectarDesviacion(kmDeclarados = 120, kmOficiales = 100))
        assertTrue(Traslado.detectarDesviacion(kmDeclarados = 121, kmOficiales = 100))
        assertTrue(Traslado.detectarDesviacion(kmDeclarados = 260, kmOficiales = 204))
    }

    @Test
    fun porcentajeDesviacion_calculaExcesoCorrecto() {
        assertEquals(0, Traslado.porcentajeDesviacion(90, 100))
        assertEquals(25, Traslado.porcentajeDesviacion(125, 100))
    }

    @Test
    fun serializacionOffline_conservaTodosLosDatosDelTraslado() {
        val original = Traslado(
            id = 99L,
            remoteId = 42L,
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
            rendimientoKmLitro = 14.5,
            costoCombustible = 1457,
            costoTotal = 1457,
            tieneDesviacion = false,
            ubicacionGps = "Lat: -36.82, Lon: -73.04",
            fotoUri = "",
            sincronizado = false,
            estadoValidacion = "Pendiente",
            observacionJefatura = "Sin novedad",
            fechaRegistro = "2026-11-28 10:00"
        )
        val linea = original.aLineaTexto()
        val recuperado = Traslado.desdeLineaTexto(linea)
        assertNotNull(recuperado)
        assertEquals(original, recuperado)
    }
}
