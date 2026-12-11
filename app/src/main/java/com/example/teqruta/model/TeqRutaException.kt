package com.example.teqruta.model

/**
 * Excepciones específicas de dominio de TeqRuta (IE 1.3.1 — Manejo controlado de excepciones).
 * Permiten capturar fallos de autenticación, reglas de negocio y conectividad por separado
 * para presentar retroalimentación clara en la interfaz.
 */
sealed class TeqRutaException(
    override val message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    class CredencialesInvalidasException(
        mensaje: String = "Correo o contraseña incorrectos."
    ) : TeqRutaException(mensaje)

    class UsuarioDuplicadoException(
        mensaje: String = "Ya existe una cuenta registrada con ese correo."
    ) : TeqRutaException(mensaje)

    class UsuarioNoEncontradoException(
        mensaje: String = "No existe una cuenta asociada a ese correo."
    ) : TeqRutaException(mensaje)

    class ReglaNegocioException(
        mensaje: String
    ) : TeqRutaException(mensaje)

    class ServicioNoDisponibleException(
        mensaje: String = "Servicio temporalmente no disponible. Operando en modo local.",
        cause: Throwable? = null
    ) : TeqRutaException(mensaje, cause)
}
