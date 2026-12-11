package com.example.teqruta.navigation

// Rutas tipo-safe con sealed class (Guía 10 DSY1105 + flujos EFT)
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Registro : Screen("registro")
    data object RecuperarClave : Screen("recuperar_clave")
    data object Menu : Screen("menu")
    data object Perfil : Screen("perfil")
    data object Registrar : Screen("registrar_traslado")
    data object Historial : Screen("historial")
    data object ResumenCostos : Screen("resumen_costos")
    data object Tarifas : Screen("tarifas")

    data class DetalleTraslado(val trasladoId: Long) : Screen("detalle_traslado/{trasladoId}") {
        fun buildRoute(): String = route.replace("{trasladoId}", trasladoId.toString())

        companion object {
            const val ROUTE_PATTERN = "detalle_traslado/{trasladoId}"
            fun crearRuta(id: Long): String = DetalleTraslado(id).buildRoute()
        }
    }
}
