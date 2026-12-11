package com.example.teqruta.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teqruta.R
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.ui.screen.DetalleTrasladoScreen
import com.example.teqruta.ui.screen.HistorialTrasladosScreen
import com.example.teqruta.ui.screen.LoginScreen
import com.example.teqruta.ui.screen.MenuPrincipalScreen
import com.example.teqruta.ui.screen.PerfilScreen
import com.example.teqruta.ui.screen.RecuperarClaveScreen
import com.example.teqruta.ui.screen.RegistrarTrasladoScreen
import com.example.teqruta.ui.screen.RegistroScreen
import com.example.teqruta.ui.screen.ResumenCostosScreen
import com.example.teqruta.ui.screen.TarifasDestinosScreen
import com.example.teqruta.ui.utils.obtenerWindowSizeClass
import com.example.teqruta.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private data class NavDestItem(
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

    // Adaptabilidad oficial con Window Size Classes (Guía 9 DSY1105)
    val windowSizeClass = obtenerWindowSizeClass()
    val esPantallaCompacta = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val traslados by teqRutaViewModel.traslados.collectAsStateWithLifecycle()
    val loginState by teqRutaViewModel.loginState.collectAsStateWithLifecycle()
    val rolActual = RolTeqmed.desdeNombre(loginState.perfil)
    val alertasPendientes = traslados.count { !it.sincronizado || (it.tieneDesviacion && it.estadoValidacion == "Pendiente") }

    // Escuchar eventos globales de Snackbar
    LaunchedEffect(Unit) {
        teqRutaViewModel.eventosSnackbar.collect { mensaje ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = mensaje)
        }
    }

    // Escuchar eventos centralizados de navegación emitidos por el ViewModel (Guía 10 DSY1105)
    LaunchedEffect(Unit) {
        teqRutaViewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    val destino = when (val r = event.route) {
                        is Screen.DetalleTraslado -> r.buildRoute()
                        else -> r.route
                    }
                    navController.navigate(destino) {
                        event.popUpToRoute?.let { popRoute ->
                            popUpTo(popRoute.route) {
                                inclusive = event.inclusive
                                saveState = event.restoreState
                            }
                        }
                        launchSingleTop = event.singleTop
                        restoreState = event.restoreState
                    }
                }
                NavigationEvent.PopBackStack -> navController.popBackStack()
                NavigationEvent.NavigateUp -> navController.navigateUp()
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Navegación dinámica según privilegios polimórficos de los 4 roles (EFT DSY1105)
    val navItems = remember(rolActual) {
        buildList {
            add(NavDestItem(Screen.Menu, "Inicio", Icons.Rounded.Home))
            if (rolActual.puedeRegistrarTraslados()) {
                add(NavDestItem(Screen.Registrar, "Registrar", Icons.Rounded.AddRoad))
            }
            add(NavDestItem(Screen.Historial, "Historial", Icons.Rounded.History))
            if (rolActual.puedeVerCostos()) {
                add(NavDestItem(Screen.ResumenCostos, "Costos", Icons.Rounded.Analytics))
            }
            if (rolActual.puedeAdministrarCatalogo()) {
                add(NavDestItem(Screen.Tarifas, "Tarifas", Icons.Rounded.LocalGasStation))
            }
            if (!rolActual.puedeAdministrarCatalogo()) {
                add(NavDestItem(Screen.Perfil, "Perfil", Icons.Rounded.AccountCircle))
            }
        }
    }

    val rutasSinBarra = setOf(
        Screen.Login.route,
        Screen.Registro.route,
        Screen.RecuperarClave.route,
        Screen.DetalleTraslado.ROUTE_PATTERN
    )
    val mostrarNavegacionPrincipal = currentRoute != null && currentRoute !in rutasSinBarra

    // ModalNavigationDrawer lateral (Guía 10 DSY1105)
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = mostrarNavegacionPrincipal,
        drawerContent = {
            ModalDrawerSheet {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_teqmed),
                        contentDescription = "Logo TeqRuta",
                        modifier = Modifier.size(44.dp)
                    )
                    Column {
                        Text(
                            text = "TeqRuta · TEQMED",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${loginState.nombre.ifBlank { "Colaborador" }} (${rolActual.nombreOficial})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))
                navItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        selected = currentRoute == item.screen.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            teqRutaViewModel.navigateTo(
                                screen = item.screen,
                                popUpToRoute = Screen.Menu,
                                singleTop = true,
                                restoreState = true
                            )
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                if (navItems.none { it.screen == Screen.Perfil }) {
                    NavigationDrawerItem(
                        label = { Text("Mi Perfil") },
                        icon = { Icon(Icons.Rounded.AccountCircle, contentDescription = "Mi Perfil") },
                        selected = currentRoute == Screen.Perfil.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            teqRutaViewModel.navigateTo(Screen.Perfil)
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Cerrar Sesión") },
                    icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Cerrar Sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        teqRutaViewModel.cerrarSesion {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (mostrarNavegacionPrincipal && esPantallaCompacta) {
                    NavigationBar {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.screen.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        teqRutaViewModel.navigateTo(
                                            screen = item.screen,
                                            popUpToRoute = Screen.Menu,
                                            singleTop = true,
                                            restoreState = true
                                        )
                                    }
                                },
                                icon = {
                                    if (item.screen == Screen.Historial && alertasPendientes > 0) {
                                        BadgedBox(badge = { Badge { Text(alertasPendientes.toString()) } }) {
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
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (mostrarNavegacionPrincipal && !esPantallaCompacta) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.size(12.dp))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.screen.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        teqRutaViewModel.navigateTo(
                                            screen = item.screen,
                                            popUpToRoute = Screen.Menu,
                                            singleTop = true,
                                            restoreState = true
                                        )
                                    }
                                },
                                icon = {
                                    if (item.screen == Screen.Historial && alertasPendientes > 0) {
                                        BadgedBox(badge = { Badge { Text(alertasPendientes.toString()) } }) {
                                            Icon(item.icon, contentDescription = item.label)
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                }

                NavHost(
                    navController = navController,
                    startDestination = Screen.Login.route,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                            animationSpec = tween(220),
                            initialOffsetX = { it / 12 }
                        )
                    },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                            animationSpec = tween(180),
                            targetOffsetX = { it / 12 }
                        )
                    }
                ) {
                    composable(route = Screen.Login.route) {
                        LoginScreen(navController = navController, viewModel = teqRutaViewModel)
                    }
                    composable(route = Screen.Registro.route) {
                        RegistroScreen(navController = navController, viewModel = teqRutaViewModel)
                    }
                    composable(route = Screen.RecuperarClave.route) {
                        RecuperarClaveScreen(navController = navController, viewModel = teqRutaViewModel)
                    }
                    composable(route = Screen.Menu.route) {
                        MenuPrincipalScreen(
                            navController = navController,
                            viewModel = teqRutaViewModel,
                            widthSizeClass = windowSizeClass.widthSizeClass,
                            onAbrirMenuLateral = { scope.launch { drawerState.open() } }
                        )
                    }
                    composable(route = Screen.Perfil.route) {
                        PerfilScreen(navController = navController, viewModel = teqRutaViewModel)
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
                        route = Screen.DetalleTraslado.ROUTE_PATTERN,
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
    }
}
