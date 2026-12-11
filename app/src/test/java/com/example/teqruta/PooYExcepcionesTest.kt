package com.example.teqruta

import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.TeqRutaException
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.model.VehiculoEmpresa
import com.example.teqruta.model.VehiculoFlota
import com.example.teqruta.model.VehiculoParticular
import com.example.teqruta.model.aVehiculoFlota
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de POO (Clases, Herencia y Polimorfismo), 4 Roles y Excepciones específicas (IE 1.3.1 EFT).
 */
class PooYExcepcionesTest {

    @Test
    fun vehiculoFlota_polimorfismoDiferenciaEmpresaYParticular() {
        val flota: List<VehiculoFlota> = listOf(
            Vehiculo(1L, "Citroën Berlingo (ABCD-12)", "Empresa", 15.0).aVehiculoFlota(),
            Vehiculo(2L, "Chevrolet Sail (JKLM-56)", "Particular", 12.5).aVehiculoFlota()
        )

        assertTrue(flota[0] is VehiculoEmpresa)
        assertTrue(flota[1] is VehiculoParticular)

        // Polimorfismo en tiempo de ejecución sobre VehiculoFlota
        assertEquals(0, flota[0].calcularBonificacionDesgaste(100))
        assertEquals(4500, flota[1].calcularBonificacionDesgaste(100))

        // Combustible + desgaste + peaje
        assertEquals(13200, flota[0].calcularCostoOperativoTotal(150, 1320, 0))
        assertEquals(
            flota[1].calcularCostoCombustible(100, 1320) + 4500 + 2000,
            flota[1].calcularCostoOperativoTotal(100, 1320, 2000)
        )

        assertTrue(flota[0].descripcionPolitica().contains("empresa", ignoreCase = true))
        assertTrue(flota[1].descripcionPolitica().contains("particular", ignoreCase = true))

        // Casos borde
        assertEquals(0, flota[0].calcularCostoCombustible(0, 1320))
        assertEquals(0, flota[1].calcularBonificacionDesgaste(0))
    }

    @Test
    fun rolTeqmed_cuatroRolesConPrivilegiosDiferenciados() {
        assertEquals(4, RolTeqmed.todos.size)

        // 1. Técnico: registra traslados, no valida, no ve costos globales, no administra
        val tecnico = RolTeqmed.desdeNombre("Técnico")
        assertTrue(tecnico.puedeRegistrarTraslados())
        assertFalse(tecnico.puedeValidarTraslados())
        assertFalse(tecnico.puedeVerCostos())
        assertFalse(tecnico.puedeAdministrarCatalogo())
        assertFalse(tecnico.puedeGestionarUsuarios())
        assertFalse(tecnico.puedeEliminarTraslados())

        // 2. Jefe Técnico: registra, valida, elimina y ve costos, pero no administra tarifas/usuarios
        val jefe = RolTeqmed.desdeNombre("Jefe Técnico")
        assertTrue(jefe.puedeRegistrarTraslados())
        assertTrue(jefe.puedeValidarTraslados())
        assertTrue(jefe.puedeVerCostos())
        assertTrue(jefe.puedeEliminarTraslados())
        assertFalse(jefe.puedeAdministrarCatalogo())
        assertFalse(jefe.puedeGestionarUsuarios())

        // 3. Finanzas: ve costos, NO registra traslados, NO valida ni administra
        val finanzas = RolTeqmed.desdeNombre("Finanzas")
        assertFalse(finanzas.puedeRegistrarTraslados())
        assertFalse(finanzas.puedeValidarTraslados())
        assertTrue(finanzas.puedeVerCostos())
        assertFalse(finanzas.puedeAdministrarCatalogo())
        assertFalse(finanzas.puedeGestionarUsuarios())
        assertFalse(finanzas.puedeEliminarTraslados())

        // 4. Administrador: acceso total (compatibilidad con "Admin / Finanzas")
        val admin = RolTeqmed.desdeNombre("Administrador")
        assertEquals(RolTeqmed.Administrador, RolTeqmed.desdeNombre("Admin / Finanzas"))
        assertTrue(admin.puedeRegistrarTraslados())
        assertTrue(admin.puedeValidarTraslados())
        assertTrue(admin.puedeVerCostos())
        assertTrue(admin.puedeAdministrarCatalogo())
        assertTrue(admin.puedeGestionarUsuarios())
        assertTrue(admin.puedeEliminarTraslados())

        // Fallback por defecto ante texto desconocido
        assertEquals(RolTeqmed.Tecnico, RolTeqmed.desdeNombre("otro"))

        // Todos tienen resumen descriptivo no vacío
        RolTeqmed.todos.forEach { assertTrue(it.resumenPrivilegios().isNotBlank()) }
    }

    @Test
    fun excepcionesEspecificas_conservanMensajesYCausas() {
        val e1 = TeqRutaException.CredencialesInvalidasException()
        val e2 = TeqRutaException.UsuarioDuplicadoException("Duplicado")
        val e3 = TeqRutaException.UsuarioNoEncontradoException()
        val e4 = TeqRutaException.ReglaNegocioException("Regla violada")
        val causa = RuntimeException("Timeout")
        val e5 = TeqRutaException.ServicioNoDisponibleException("Sin red", causa)

        assertTrue(e1.message.contains("incorrectos", ignoreCase = true))
        assertEquals("Duplicado", e2.message)
        assertTrue(e3.message.contains("No existe", ignoreCase = true))
        assertEquals("Regla violada", e4.message)
        assertEquals(causa, e5.cause)
    }
}
