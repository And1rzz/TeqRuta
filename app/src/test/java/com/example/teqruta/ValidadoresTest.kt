package com.example.teqruta

import com.example.teqruta.model.LoginUiState
import com.example.teqruta.model.TrasladoUiState
import com.example.teqruta.model.Validadores
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ValidadoresTest {

    @Test
    fun emailValido_rechazaFormatosIncorrectos() {
        assertTrue(Validadores.esEmailValido("n.ruiz@teqmed.cl"))
        assertTrue(Validadores.esEmailValido("tecnico.biobio+1@duocuc.cl"))
        assertFalse(Validadores.esEmailValido("@"))
        assertFalse(Validadores.esEmailValido("sin_dominio@"))
        assertFalse(Validadores.esEmailValido("correo.invalido"))
    }

    @Test
    fun horasValidas_validaFormatoYOrdenCronologico() {
        assertTrue(Validadores.esHoraValida("08:30"))
        assertTrue(Validadores.esHoraValida("23:59"))
        assertFalse(Validadores.esHoraValida("25:00"))
        assertFalse(Validadores.esHoraValida("abc"))
        assertTrue(Validadores.horaFinPosteriorAInicio("08:30", "11:15"))
        assertFalse(Validadores.horaFinPosteriorAInicio("14:00", "11:00"))
        assertFalse(Validadores.horaFinPosteriorAInicio("09:00", "09:00"))
    }

    @Test
    fun validarLogin_detectaErroresYApruebaFormularioCorrecto() {
        val invalido = Validadores.validarLogin(
            LoginUiState(nombre = "A", correo = "mal@", clave = "123", aceptaTerminos = false)
        )
        assertTrue(Validadores.tieneErrores(invalido))
        assertNotNull(invalido.nombre)
        assertNotNull(invalido.correo)
        assertNotNull(invalido.clave)
        assertNotNull(invalido.terminos)

        val valido = Validadores.validarLogin(
            LoginUiState(
                nombre = "Nicolás Ruiz",
                correo = "n.ruiz@teqmed.cl",
                clave = "123456",
                aceptaTerminos = true
            )
        )
        assertFalse(Validadores.tieneErrores(valido))
    }

    @Test
    fun validarTraslado_rechazaHorasInvertidasYKmCero() {
        val invalido = Validadores.validarTraslado(
            TrasladoUiState(horaInicio = "14:00", horaFin = "10:00", kmDeclarados = "0", peaje = "-5")
        )
        assertTrue(Validadores.tieneErrores(invalido))
        assertNotNull(invalido.horaFin)
        assertNotNull(invalido.kmDeclarados)
        assertNotNull(invalido.peaje)

        val valido = Validadores.validarTraslado(
            TrasladoUiState(horaInicio = "08:30", horaFin = "11:45", kmDeclarados = "204", peaje = "5600")
        )
        assertFalse(Validadores.tieneErrores(valido))
    }

    @Test
    fun validarTarifaYDestino_respetanRangosPermitidos() {
        assertNotNull(Validadores.validarTarifa("499"))
        assertNotNull(Validadores.validarTarifa("3500"))
        assertNull(Validadores.validarTarifa("1320"))

        val errDest = Validadores.validarDestino("A", "", "0", "-10")
        assertTrue(Validadores.tieneErrores(errDest))

        val okDest = Validadores.validarDestino("Hospital Higueras", "Talcahuano", "28", "0")
        assertFalse(Validadores.tieneErrores(okDest))
    }

    @Test
    fun describirCodigoClima_traduceCodigosWmo() {
        assertEquals("Despejado", Validadores.describirCodigoClima(0))
        assertEquals("Lluvia en terreno", Validadores.describirCodigoClima(63))
        assertEquals("Neblina en ruta", Validadores.describirCodigoClima(45))
    }
}
