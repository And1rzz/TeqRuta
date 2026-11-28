package com.example.teqruta.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teqruta.ui.screen.DetalleTrasladoScreen
import com.example.teqruta.ui.screen.HistorialTrasladosScreen
import com.example.teqruta.ui.screen.LoginScreen
import com.example.teqruta.ui.screen.MenuPrincipalScreen
import com.example.teqruta.ui.screen.RegistrarTrasladoScreen
import com.example.teqruta.ui.screen.ResumenCostosScreen
import com.example.teqruta.ui.screen.TarifasDestinosScreen
import com.example.teqruta.viewmodel.TeqRutaViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Menu : Screen("menu")
    data object Registrar : Screen("registrar_traslado")
    data object Historial : Screen("historial")
    data object ResumenCostos : Screen("resumen_costos")
    data object Tarifas : Screen("tarifas")
    data object DetalleTraslado : Screen("detalle_traslado/{trasladoId}") {
        fun crearRuta(id: Long): String = "detalle_traslado/$id"
    }
}

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val teqRutaViewModel: TeqRutaViewModel = viewModel(
        factory = TeqRutaViewModel.factory(context)
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val traslados by teqRutaViewModel.traslados.collectAsStateWithLifecycle()
    val alertasPendientes = traslados.count { !it.sincronizado || (it.tieneDesviacion && it.estadoValidacion == "Pendiente") }

    LaunchedEffect(Unit) {
        teqRutaViewModel.eventosSnackbar.collect { mensaje ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = mensaje)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomItems = listOf(
        BottomNavItem(Screen.Menu, "Inicio", Icons.Rounded.Home),
        BottomNavItem(Screen.Registrar, "Registrar", Icons.Rounded.AddRoad),
        BottomNavItem(Screen.Historial, "Historial", Icons.Rounded.History),
        BottomNavItem(Screen.ResumenCostos, "Costos", Icons.Rounded.Analytics),
        BottomNavItem(Screen.Tarifas, "Tarifas", Icons.Rounded.LocalGasStation)
    )

    val mostrarBottomBar = currentRoute in bottomItems.map { it.screen.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (mostrarBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(Screen.Menu.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (item.screen == Screen.Historial && alertasPendientes > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text(alertasPendientes.toString()) } }
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                } else {
                                    Icon(item.icon, contentDescription = item.label)
                                }
                            },
                            label = { Text(item.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(route = Screen.Login.route) {
                LoginScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(route = Screen.Menu.route) {
                MenuPrincipalScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(route = Screen.Registrar.route) {
                RegistrarTrasladoScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(route = Screen.Historial.route) {
                HistorialTrasladosScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(route = Screen.ResumenCostos.route) {
                ResumenCostosScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(route = Screen.Tarifas.route) {
                TarifasDestinosScreen(navController = navController, viewModel = teqRutaViewModel)
            }
            composable(
                route = Screen.DetalleTraslado.route,
                arguments = listOf(navArgument("trasladoId") { type = NavType.LongType })
            ) { backStackEntry ->
                val trasladoId = backStackEntry.arguments?.getLong("trasladoId") ?: -1L
                DetalleTrasladoScreen(
                    trasladoId = trasladoId,
                    navController = navController,
                    viewModel = teqRutaViewModel
                )
            }
        }
    }
}
