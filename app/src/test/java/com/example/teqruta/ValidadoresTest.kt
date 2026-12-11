package com.example.teqruta

import com.example.teqruta.model.LoginUiState
import com.example.teqruta.model.PerfilUiState
import com.example.teqruta.model.RecuperarClaveUiState
import com.example.teqruta.model.RegistroUiState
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
    fun emailYTelefonoValido_rechazaFormatosIncorrectos() {
        assertTrue(Validadores.esEmailValido("n.ruiz@teqmed.cl"))
        assertTrue(Validadores.esEmailValido("tecnico.biobio+1@duocuc.cl"))
        assertFalse(Validadores.esEmailValido("@"))
        assertFalse(Validadores.esEmailValido("sin_dominio@"))
        assertFalse(Validadores.esEmailValido("correo.invalido"))

        assertTrue(Validadores.esTelefonoValido(""))
        assertTrue(Validadores.esTelefonoValido("+56 9 8412 3301"))
        assertFalse(Validadores.esTelefonoValido("123"))
        assertFalse(Validadores.esTelefonoValido("abc99999"))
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
        assertFalse(Validadores.horaFinPosteriorAInicio("invalido", "10:00"))
    }

    @Test
    fun validarLogin_detectaErroresYApruebaFormularioCorrecto() {
        val vacio = Validadores.validarLogin(LoginUiState())
        assertTrue(Validadores.tieneErrores(vacio))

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
    fun validarRegistro_detectaTodosLosCamposYApruebaValido() {
        val vacio = Validadores.validarRegistro(RegistroUiState())
        assertTrue(Validadores.tieneErrores(vacio))
        assertNotNull(vacio.nombre)
        assertNotNull(vacio.correo)
        assertNotNull(vacio.clave)
        assertNotNull(vacio.confirmarClave)
        assertNotNull(vacio.terminos)

        val desajustado = Validadores.validarRegistro(
            RegistroUiState(
                nombre = "Ab",
                correo = "mal",
                telefono = "12",
                clave = "123",
                confirmarClave = "456",
                aceptaTerminos = false
            )
        )
        assertNotNull(desajustado.telefono)
        assertNotNull(desajustado.confirmarClave)

        val ok = Validadores.validarRegistro(
            RegistroUiState(
                nombre = "Nicolás Ruiz",
                correo = "nuevo@teqmed.cl",
                telefono = "+56 9 8412 3301",
                clave = "clave123",
                confirmarClave = "clave123",
                aceptaTerminos = true
            )
        )
        assertFalse(Validadores.tieneErrores(ok))
    }

    @Test
    fun validarRecuperacion_validaSolicitudYRestablecimiento() {
        assertNotNull(Validadores.validarSolicitudRecuperacion("").correo)
        assertNotNull(Validadores.validarSolicitudRecuperacion("invalido").correo)
        assertNull(Validadores.validarSolicitudRecuperacion("n.ruiz@teqmed.cl").correo)

        val err = Validadores.validarRestablecerClave(
            RecuperarClaveUiState(correo = "mal", codigo = "12", nuevaClave = "123", confirmarClave = "999")
        )
        assertTrue(Validadores.tieneErrores(err))
        assertNotNull(err.codigo)
        assertNotNull(err.nuevaClave)
        assertNotNull(err.confirmarClave)

        val vacio = Validadores.validarRestablecerClave(RecuperarClaveUiState())
        assertTrue(Validadores.tieneErrores(vacio))

        val ok = Validadores.validarRestablecerClave(
            RecuperarClaveUiState(
                correo = "n.ruiz@teqmed.cl",
                codigo = "654321",
                nuevaClave = "nuevaClave1",
                confirmarClave = "nuevaClave1"
            )
        )
        assertFalse(Validadores.tieneErrores(ok))
    }

    @Test
    fun validarPerfil_permiteGuardarSinCambiarClaveYValidaSiLaIngresa() {
        val err = Validadores.validarPerfil(
            PerfilUiState(nombre = "A", telefono = "12", cargo = "X", nuevaClave = "123", confirmarNuevaClave = "456")
        )
        assertTrue(Validadores.tieneErrores(err))
        assertNotNull(err.nombre)
        assertNotNull(err.telefono)
        assertNotNull(err.cargo)
        assertNotNull(err.nuevaClave)
        assertNotNull(err.confirmarNuevaClave)

        val sinClave = Validadores.validarPerfil(
            PerfilUiState(nombre = "Nicolás Ruiz", telefono = "+56 9 8412 3301", cargo = "Técnico Senior")
        )
        assertFalse(Validadores.tieneErrores(sinClave))

        val conClaveOk = Validadores.validarPerfil(
            PerfilUiState(
                nombre = "Nicolás Ruiz",
                telefono = "",
                cargo = "",
                nuevaClave = "claveSegura",
                confirmarNuevaClave = "claveSegura"
            )
        )
        assertFalse(Validadores.tieneErrores(conClaveOk))
    }

    @Test
    fun validarTraslado_rechazaHorasInvertidasYKmFueraDeRango() {
        val vacio = Validadores.validarTraslado(TrasladoUiState(horaInicio = "", horaFin = "", kmDeclarados = "", peaje = ""))
        assertTrue(Validadores.tieneErrores(vacio))

        val invalido = Validadores.validarTraslado(
            TrasladoUiState(horaInicio = "14:00", horaFin = "10:00", kmDeclarados = "5000", peaje = "999999")
        )
        assertTrue(Validadores.tieneErrores(invalido))
        assertNotNull(invalido.horaFin)
        assertNotNull(invalido.kmDeclarados)
        assertNotNull(invalido.peaje)

        val formatoMalo = Validadores.validarTraslado(
            TrasladoUiState(horaInicio = "xx", horaFin = "yy", kmDeclarados = "0", peaje = "-5")
        )
        assertNotNull(formatoMalo.horaInicio)
        assertNotNull(formatoMalo.horaFin)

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
    fun describirCodigoClimaYFormatearClp_cubrenTodosLosCasos() {
        assertEquals("Despejado", Validadores.describirCodigoClima(0))
        assertEquals("Parcialmente nublado", Validadores.describirCodigoClima(1))
        assertEquals("Nublado", Validadores.describirCodigoClima(3))
        assertEquals("Neblina en ruta", Validadores.describirCodigoClima(45))
        assertEquals("Llovizna", Validadores.describirCodigoClima(51))
        assertEquals("Lluvia en terreno", Validadores.describirCodigoClima(63))
        assertEquals("Nieve / Escarcha", Validadores.describirCodigoClima(71))
        assertEquals("Chubascos", Validadores.describirCodigoClima(80))
        assertEquals("Tormenta eléctrica", Validadores.describirCodigoClima(95))
        assertEquals("Condición variable", Validadores.describirCodigoClima(999))
        assertTrue(Validadores.formatearClp(13200).contains("13"))
    }
}
