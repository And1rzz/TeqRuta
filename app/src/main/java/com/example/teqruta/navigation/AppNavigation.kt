package com.example.teqruta.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.teqruta.ui.screen.HistorialTrasladosScreen
import com.example.teqruta.ui.screen.LoginScreen
import com.example.teqruta.ui.screen.MenuPrincipalScreen
import com.example.teqruta.ui.screen.RegistrarTrasladoScreen
import com.example.teqruta.ui.screen.ResumenCostosScreen
import com.example.teqruta.ui.screen.TarifasDestinosScreen
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 🔥 Aquí creamos el ViewModel una sola vez para compartir estado entre pantallas
    val teqRutaViewModel: TeqRutaViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable(route = "login") {
            LoginScreen(navController = navController, viewModel = teqRutaViewModel)
        }
        composable(route = "menu") {
            MenuPrincipalScreen(navController = navController, viewModel = teqRutaViewModel)
        }
        composable(route = "registrar_traslado") {
            RegistrarTrasladoScreen(navController = navController, viewModel = teqRutaViewModel)
        }
        composable(route = "historial") {
            HistorialTrasladosScreen(navController = navController, viewModel = teqRutaViewModel)
        }
        composable(route = "resumen_costos") {
            ResumenCostosScreen(navController = navController, viewModel = teqRutaViewModel)
        }
        composable(route = "tarifas") {
            TarifasDestinosScreen(navController = navController, viewModel = teqRutaViewModel)
        }
    }
}
