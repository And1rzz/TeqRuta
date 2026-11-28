package com.example.teqruta.model

import java.text.NumberFormat
import java.util.Locale

object Validadores {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val HORA_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun esEmailValido(correo: String): Boolean {
        return EMAIL_REGEX.matches(correo.trim())
    }

    fun esHoraValida(hora: String): Boolean {
        return HORA_REGEX.matches(hora.trim())
    }

    fun aMinutos(hora: String): Int? {
        val match = HORA_REGEX.matchEntire(hora.trim()) ?: return null
        val h = match.groupValues[1].toInt()
        val m = match.groupValues[2].toInt()
        return h * 60 + m
    }

    fun horaFinPosteriorAInicio(horaInicio: String, horaFin: String): Boolean {
        val minInicio = aMinutos(horaInicio) ?: return false
        val minFin = aMinutos(horaFin) ?: return false
        return minFin > minInicio
    }

    fun validarLogin(state: LoginUiState): LoginErrores {
        return LoginErrores(
            nombre = when {
                state.nombre.isBlank() -> "Ingrese su nombre completo"
                state.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
                else -> null
            },
            correo = when {
                state.correo.isBlank() -> "Ingrese su correo institucional"
                !esEmailValido(state.correo) -> "Formato de correo inválido (ej. nombre@teqmed.cl)"
                else -> null
            },
            clave = when {
                state.clave.isBlank() -> "Ingrese su contraseña"
                state.clave.length < 6 -> "La clave debe tener al menos 6 caracteres"
                else -> null
            },
            terminos = if (!state.aceptaTerminos) {
                "Debe aceptar la política de uso de GPS y protección de datos"
            } else null
        )
    }

    fun tieneErrores(errores: LoginErrores): Boolean {
        return listOfNotNull(errores.nombre, errores.correo, errores.clave, errores.terminos).isNotEmpty()
    }

    fun validarTraslado(form: TrasladoUiState): TrasladoErrores {
        val kmNum = form.kmDeclarados.toIntOrNull()
        val peajeNum = form.peaje.toIntOrNull()

        val errorInicio = when {
            form.horaInicio.isBlank() -> "Ingrese hora de inicio"
            !esHoraValida(form.horaInicio) -> "Use formato HH:mm (ej. 08:30)"
            else -> null
        }

        val errorFin = when {
            form.horaFin.isBlank() -> "Ingrese hora de término"
            !esHoraValida(form.horaFin) -> "Use formato HH:mm (ej. 11:15)"
            errorInicio == null && !horaFinPosteriorAInicio(form.horaInicio, form.horaFin) ->
                "Debe ser posterior a la hora de inicio"
            else -> null
        }

        val errorKm = when {
            kmNum == null || kmNum <= 0 -> "Ingrese un kilometraje mayor a 0"
            kmNum > 3000 -> "Kilometraje fuera de rango razonable (máx. 3.000 km)"
            else -> null
        }

        val errorPeaje = when {
            peajeNum == null || peajeNum < 0 -> "Ingrese monto de peaje válido (0 o más)"
            peajeNum > 200000 -> "Monto de peaje fuera de rango"
            else -> null
        }

        return TrasladoErrores(
            horaInicio = errorInicio,
            horaFin = errorFin,
            kmDeclarados = errorKm,
            peaje = errorPeaje
        )
    }

    fun tieneErrores(errores: TrasladoErrores): Boolean {
        return listOfNotNull(
            errores.horaInicio,
            errores.horaFin,
            errores.kmDeclarados,
            errores.peaje
        ).isNotEmpty()
    }

    fun validarDestino(
        nombre: String,
        ciudad: String,
        kmTexto: String,
        peajeTexto: String
    ): DestinoFormErrores {
        val km = kmTexto.toIntOrNull()
        val peaje = peajeTexto.toIntOrNull()
        return DestinoFormErrores(
            nombre = if (nombre.trim().length < 3) "Ingrese nombre de clínica u hospital (mín. 3 letras)" else null,
            ciudad = if (ciudad.trim().length < 3) "Ingrese la ciudad" else null,
            km = if (km == null || km <= 0 || km > 3000) "Km entre 1 y 3.000" else null,
            peaje = if (peaje == null || peaje < 0 || peaje > 200000) "Peaje válido (>= 0)" else null
        )
    }

    fun tieneErrores(errores: DestinoFormErrores): Boolean {
        return listOfNotNull(errores.nombre, errores.ciudad, errores.km, errores.peaje).isNotEmpty()
    }

    fun validarTarifa(precioTexto: String): String? {
        val precio = precioTexto.toIntOrNull()
        return if (precio == null || precio < 500 || precio > 3000) {
            "Ingrese una tarifa válida entre \$500 y \$3.000 por litro"
        } else null
    }

    fun formatearClp(monto: Int): String {
        val nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))
        return "$${nf.format(monto)}"
    }

    fun describirCodigoClima(code: Int): String = when (code) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina en ruta"
        51, 53, 55 -> "Llovizna"
        61, 63, 65 -> "Lluvia en terreno"
        71, 73, 75 -> "Nieve / Escarcha"
        80, 81, 82 -> "Chubascos"
        95, 96, 99 -> "Tormenta eléctrica"
        else -> "Condición variable"
    }
}
