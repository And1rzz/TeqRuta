package com.example.teqruta.model

/**
 * Jerarquía POO de los 4 roles de usuario de TeqRuta (EFT DSY1105 — 4 roles con privilegios diferenciados).
 *
 * Aplica herencia y polimorfismo: cada rol hereda de [RolTeqmed] y sobreescribe
 * las capacidades habilitadas en la aplicación móvil y en la auditoría.
 */
sealed class RolTeqmed(
    val nombreOficial: String,
    val etiquetaCorta: String,
    val area: String
) {
    open fun puedeRegistrarTraslados(): Boolean = false
    open fun puedeValidarTraslados(): Boolean = false
    open fun puedeVerCostos(): Boolean = false
    open fun puedeAdministrarCatalogo(): Boolean = false
    open fun puedeGestionarUsuarios(): Boolean = false
    open fun puedeEliminarTraslados(): Boolean = false

    abstract fun resumenPrivilegios(): String

    data object Tecnico : RolTeqmed(
        nombreOficial = "Técnico",
        etiquetaCorta = "Técnico",
        area = "Servicio Técnico en Terreno"
    ) {
        override fun puedeRegistrarTraslados(): Boolean = true
        override fun resumenPrivilegios(): String =
            "Registra traslados en terreno (GPS, foto, clima), consulta historial y edita su perfil."
    }

    data object JefeTecnico : RolTeqmed(
        nombreOficial = "Jefe Técnico",
        etiquetaCorta = "Jefe",
        area = "Jefatura de Operaciones"
    ) {
        override fun puedeRegistrarTraslados(): Boolean = true
        override fun puedeValidarTraslados(): Boolean = true
        override fun puedeVerCostos(): Boolean = true
        override fun puedeEliminarTraslados(): Boolean = true
        override fun resumenPrivilegios(): String =
            "Registra traslados, audita/valida desviaciones (>20%) y revisa reportes financieros."
    }

    data object Finanzas : RolTeqmed(
        nombreOficial = "Finanzas",
        etiquetaCorta = "Finanzas",
        area = "Contabilidad y Control de Gestión"
    ) {
        override fun puedeVerCostos(): Boolean = true
        override fun resumenPrivilegios(): String =
            "Consulta reportes financieros CLP/UF/USD, indicadores mindicador.cl e historial contable."
    }

    data object Administrador : RolTeqmed(
        nombreOficial = "Administrador",
        etiquetaCorta = "Admin",
        area = "Administración General TEQMED"
    ) {
        override fun puedeRegistrarTraslados(): Boolean = true
        override fun puedeValidarTraslados(): Boolean = true
        override fun puedeVerCostos(): Boolean = true
        override fun puedeAdministrarCatalogo(): Boolean = true
        override fun puedeGestionarUsuarios(): Boolean = true
        override fun puedeEliminarTraslados(): Boolean = true
        override fun resumenPrivilegios(): String =
            "Control total: tarifas, catastro de clínicas, gestión de usuarios, costos y auditoría."
    }

    companion object {
        // Getter dinámico para evitar inicialización circular entre la sealed class y sus data objects
        val todos: List<RolTeqmed>
            get() = listOf(Tecnico, JefeTecnico, Finanzas, Administrador)

        fun desdeNombre(nombre: String): RolTeqmed {
            return when (nombre.trim().lowercase()) {
                "técnico", "tecnico" -> Tecnico
                "jefe técnico", "jefe tecnico", "jefe" -> JefeTecnico
                "finanzas", "contabilidad", "gerencia finanzas" -> Finanzas
                "administrador", "admin", "admin / finanzas" -> Administrador
                else -> Tecnico
            }
        }
    }
}
