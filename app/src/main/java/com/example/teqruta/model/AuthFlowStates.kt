package com.example.teqruta.model

/**
 * Estados y errores desacoplados para los flujos obligatorios de usuario EFT:
 * Registro de usuarios, Recuperación de contraseña y Modificación de perfil.
 */
data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val cargo: String = "Técnico en Equipamiento Médico",
    val perfil: String = RolTeqmed.Tecnico.nombreOficial,
    val clave: String = "",
    val confirmarClave: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: RegistroErrores = RegistroErrores()
)

data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val telefono: String? = null,
    val clave: String? = null,
    val confirmarClave: String? = null,
    val terminos: String? = null
)

data class RecuperarClaveUiState(
    val correo: String = "",
    val codigo: String = "",
    val codigoSolicitado: Boolean = false,
    val codigoDemoRecibido: String? = null,
    val nuevaClave: String = "",
    val confirmarClave: String = "",
    val errores: RecuperarClaveErrores = RecuperarClaveErrores()
)

data class RecuperarClaveErrores(
    val correo: String? = null,
    val codigo: String? = null,
    val nuevaClave: String? = null,
    val confirmarClave: String? = null
)

data class PerfilUiState(
    val usuarioId: Long? = null,
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val cargo: String = "",
    val perfil: String = RolTeqmed.Tecnico.nombreOficial,
    val fotoPerfilUri: String = "",
    val nuevaClave: String = "",
    val confirmarNuevaClave: String = "",
    val errores: PerfilErrores = PerfilErrores()
)

data class PerfilErrores(
    val nombre: String? = null,
    val telefono: String? = null,
    val cargo: String? = null,
    val nuevaClave: String? = null,
    val confirmarNuevaClave: String? = null
)

data class ColaboradorResumen(
    val id: Long,
    val nombre: String,
    val correo: String,
    val perfil: String,
    val telefono: String = "",
    val cargo: String = "",
    val activo: Boolean = true
)
