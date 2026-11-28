package com.example.teqruta.model

data class LoginUiState(
    val nombre: String = "",                    // Nombre del colaborador TEQMED
    val correo: String = "",                    // Correo institucional (@teqmed.cl u otro)
    val clave: String = "",                     // Contraseña de acceso
    val perfil: String = "Técnico",             // Rol: Técnico, Jefe Técnico, Admin / Finanzas
    val aceptaTerminos: Boolean = false,        // Consentimiento protección de datos personales
    val errores: LoginErrores = LoginErrores()  // Objeto con errores por campo
)
