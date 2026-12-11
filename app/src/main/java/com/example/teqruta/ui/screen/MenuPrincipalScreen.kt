package com.example.teqruta.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Validadores
import com.example.teqruta.navigation.Screen
import com.example.teqruta.ui.theme.NaranjaOffline
import com.example.teqruta.ui.theme.RojoAlerta
import com.example.teqruta.ui.theme.TeqRutaTheme
import com.example.teqruta.ui.theme.VerdeOk
import com.example.teqruta.viewmodel.TeqRutaViewModel

private data class ModuloAccesoItem(
    val titulo: String,
    val tituloCorto: String,
    val subtitulo: String,
    val subtituloCorto: String,
    val icon: ImageVector,
    val destino: Screen
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPrincipalScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel,
    widthSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    onAbrirMenuLateral: () -> Unit = {}
) {
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val modoOnline by viewModel.modoOnline.collectAsStateWithLifecycle()
    val sincronizando by viewModel.sincronizando.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val tarifa by viewModel.tarifaCombustible.collectAsStateWithLifecycle()
    val traslados by viewModel.traslados.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()
    val clima by viewModel.climaRuta.collectAsStateWithLifecycle()
    val estadoMs by viewModel.estadoMicroservicios.collectAsStateWithLifecycle()
    val backendHost by viewModel.backendHost.collectAsStateWithLifecycle()

    var showHostDialog by remember { mutableStateOf(false) }
    var hostInput by remember(backendHost) { mutableStateOf(backendHost) }

    if (cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(10.dp))
                Text("Cargando TeqRuta (Room + Spring Boot)...")
            }
        }
        return
    }

    val rolActual = RolTeqmed.desdeNombre(loginState.perfil)

    val colorConexion by animateColorAsState(
        targetValue = if (modoOnline) VerdeOk else NaranjaOffline,
        animationSpec = tween(durationMillis = 400),
        label = "colorConexion"
    )

    val textoBotonConexion by remember(modoOnline) {
        derivedStateOf { if (modoOnline) "En Línea" else "Offline" }
    }
    val etiquetaDiseno by remember(widthSizeClass) {
        derivedStateOf {
            when (widthSizeClass) {
                WindowWidthSizeClass.Compact -> "Compact"
                WindowWidthSizeClass.Medium -> "Medium"
                WindowWidthSizeClass.Expanded -> "Expanded"
                else -> "Compact"
            }
        }
    }

    val pendientesOffline = traslados.count { !it.sincronizado }
    val conDesviacion = traslados.count { it.tieneDesviacion && it.estadoValidacion == "Pendiente" }
    val gastoTotal = traslados.sumOf { it.costoTotal }

    // Accesos filtrados polimórficamente según los privilegios del rol activo (4 roles)
    val modulosHabilitados = remember(rolActual, conDesviacion) {
        buildList {
            if (rolActual.puedeRegistrarTraslados()) {
                add(
                    ModuloAccesoItem(
                        titulo = "Registrar Traslado en Terreno",
                        tituloCorto = "Registrar",
                        subtitulo = "Formulario validado, GPS real, foto persistente y clima en ruta",
                        subtituloCorto = "GPS + Foto",
                        icon = Icons.Rounded.AddRoad,
                        destino = Screen.Registrar
                    )
                )
            }
            add(
                ModuloAccesoItem(
                    titulo = if (rolActual.puedeValidarTraslados()) "Historial y Auditoría de Jefatura" else "Historial de Traslados",
                    tituloCorto = "Historial",
                    subtitulo = if (conDesviacion > 0) "$conDesviacion traslado(s) con alerta de desviación >20%" else "Revisa, busca y filtra traslados registrados",
                    subtituloCorto = if (conDesviacion > 0) "$conDesviacion alertas" else "Consulta",
                    icon = if (conDesviacion > 0) Icons.Rounded.WarningAmber else Icons.Rounded.History,
                    destino = Screen.Historial
                )
            )
            if (rolActual.puedeVerCostos()) {
                add(
                    ModuloAccesoItem(
                        titulo = "Reporte Financiero de Costos",
                        tituloCorto = "Costos",
                        subtitulo = "Consolidado en CLP, UF y USD por cliente, técnico y vehículo",
                        subtituloCorto = "CLP / UF",
                        icon = Icons.Rounded.Analytics,
                        destino = Screen.ResumenCostos
                    )
                )
            }
            if (rolActual.puedeAdministrarCatalogo()) {
                add(
                    ModuloAccesoItem(
                        titulo = "Tarifas, APIs y Catastro de Clínicas",
                        tituloCorto = "Tarifas",
                        subtitulo = "Indicadores mindicador.cl, tarifa centralizada y destinos",
                        subtituloCorto = "Catastro",
                        icon = Icons.Rounded.LocalGasStation,
                        destino = Screen.Tarifas
                    )
                )
            }
            add(
                ModuloAccesoItem(
                    titulo = "Mi Perfil y Credenciales",
                    tituloCorto = "Perfil",
                    subtitulo = if (rolActual.puedeGestionarUsuarios()) "Edita tus datos, foto nativa y gestiona roles de usuarios" else "Edita nombre, teléfono, cargo, contraseña y foto nativa",
                    subtituloCorto = "Cuenta",
                    icon = Icons.Rounded.AccountCircle,
                    destino = Screen.Perfil
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onAbrirMenuLateral) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Abrir menú lateral")
                }
            },
            title = {
                Column {
                    Text("TeqRuta · TEQMED SpA", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${loginState.nombre.ifBlank { "Colaborador" }} · ${rolActual.nombreOficial}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                IconButton(onClick = { viewModel.navigateTo(Screen.Perfil) }) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = "Mi Perfil")
                }
                IconButton(onClick = { showHostDialog = true }) {
                    Icon(Icons.Rounded.Dns, contentDescription = "Configurar servidor Spring Boot")
                }
                IconButton(onClick = {
                    viewModel.cerrarSesion {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Cerrar sesión")
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selector rápido de los 4 roles diferenciados + resumen de privilegios
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tarifa vigente: ${Validadores.formatearClp(tarifa)} / L · Gasto acumulado: ${Validadores.formatearClp(gastoTotal)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        RolTeqmed.todos.forEachIndexed { index, rol ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index, RolTeqmed.todos.size),
                                selected = rolActual == rol,
                                onClick = { viewModel.onPerfilChange(rol.nombreOficial) },
                                label = { Text(rol.etiquetaCorta, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Text(
                        text = "Privilegios (${rolActual.nombreOficial}): ${rolActual.resumenPrivilegios()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Fila de 3 KPIs rápidos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMiniCard("Viajes", traslados.size.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                KpiMiniCard("Pend. Sync", pendientesOffline.toString(), if (pendientesOffline > 0) NaranjaOffline else VerdeOk, Modifier.weight(1f))
                KpiMiniCard("Desviaciones", conDesviacion.toString(), if (conDesviacion > 0) RojoAlerta else VerdeOk, Modifier.weight(1f))
            }

            // Tarjeta de Conectividad Offline-First & Estado Microservicios Spring Boot
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Microservicios Spring Boot (${estadoMs.activosCount}/3)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { viewModel.verificarMicroservicios() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Verificar microservicios")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ServiceStatusBadge("Usuarios :8081", estadoMs.usuariosUp, Modifier.weight(1f))
                        ServiceStatusBadge("Catálogo :8082", estadoMs.catalogoUp, Modifier.weight(1f))
                        ServiceStatusBadge("Traslados :8083", estadoMs.trasladosUp, Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.alternarModoConexion() },
                            colors = ButtonDefaults.buttonColors(containerColor = colorConexion),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (modoOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(textoBotonConexion, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { viewModel.sincronizarAhora() },
                            enabled = !sincronizando,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (sincronizando) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sincronizar", maxLines = 1)
                            }
                        }
                    }

                    AnimatedVisibility(visible = !modoOnline || pendientesOffline > 0) {
                        Text(
                            text = if (!modoOnline) {
                                "Modo Terreno activo: los registros se guardan en Room SQLite ($pendientesOffline pendiente(s))."
                            } else {
                                "Hay $pendientesOffline traslado(s) pendientes por enviar a Spring Boot."
                            },
                            color = NaranjaOffline,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Tarjeta de APIs Externas Reales (mindicador.cl + Open-Meteo)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "APIs Externas en Tiempo Real",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { viewModel.consultarIndicadoresExternos() }) {
                            Text("Actualizar")
                        }
                    }
                    Text(
                        text = "UF: ${Validadores.formatearClp(indicadores.ufValor.toInt())} · USD: ${Validadores.formatearClp(indicadores.dolarValor.toInt())} (${indicadores.fuente})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Thermostat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (clima.esEnVivo) {
                                "Clima ${clima.ubicacion}: ${clima.temperaturaC}°C · ${clima.descripcion} · Viento ${clima.velocidadVientoKmh} km/h (Open-Meteo)"
                            } else {
                                "Open-Meteo: ${clima.descripcion}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Accesos rápidos adaptativos según WindowSizeClass (Compact / Medium / Expanded)
            Text(
                text = "Módulos Habilitados (${rolActual.nombreOficial}) · Vista $etiquetaDiseno",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            when (widthSizeClass) {
                WindowWidthSizeClass.Compact -> {
                    modulosHabilitados.forEach { mod ->
                        ModuloCard(
                            titulo = mod.titulo,
                            subtitulo = mod.subtitulo,
                            icon = mod.icon,
                            onClick = { viewModel.navigateTo(mod.destino) }
                        )
                    }
                }

                WindowWidthSizeClass.Medium -> {
                    modulosHabilitados.chunked(2).forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            fila.forEach { mod ->
                                Box(Modifier.weight(1f)) {
                                    ModuloCard(
                                        titulo = mod.tituloCorto,
                                        subtitulo = mod.subtituloCorto,
                                        icon = mod.icon,
                                        onClick = { viewModel.navigateTo(mod.destino) }
                                    )
                                }
                            }
                            if (fila.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        modulosHabilitados.forEach { mod ->
                            Box(Modifier.weight(1f)) {
                                ModuloCard(
                                    titulo = mod.tituloCorto,
                                    subtitulo = mod.subtituloCorto,
                                    icon = mod.icon,
                                    onClick = { viewModel.navigateTo(mod.destino) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showHostDialog) {
        AlertDialog(
            onDismissRequest = { showHostDialog = false },
            title = { Text("Servidor Spring Boot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Usa 10.0.2.2 para el Emulador de Android Studio, o la IP Wi-Fi de tu Mac/PC si pruebas en un celular físico.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = hostInput,
                        onValueChange = { hostInput = it },
                        label = { Text("Host / IP (ej. 10.0.2.2)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.actualizarBackendHost(hostInput)
                    showHostDialog = false
                }) {
                    Text("Guardar y Probar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHostDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun KpiMiniCard(
    titulo: String,
    valor: String,
    colorValor: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                color = colorValor
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ServiceStatusBadge(
    label: String,
    up: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (up) VerdeOk.copy(alpha = 0.14f) else NaranjaOffline.copy(alpha = 0.14f)
    ) {
        Text(
            text = (if (up) "● " else "○ ") + label,
            color = if (up) VerdeOk else NaranjaOffline,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ModuloCard(
    titulo: String,
    subtitulo: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Compact", widthDp = 360, heightDp = 220, showBackground = true)
@Preview(name = "Medium", widthDp = 700, heightDp = 220, showBackground = true)
@Preview(name = "Expanded", widthDp = 1000, heightDp = 220, showBackground = true)
@Composable
private fun PreviewKpisYModuloAdaptativo() {
    TeqRutaTheme {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiMiniCard("Viajes", "2", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                KpiMiniCard("Pend. Sync", "0", VerdeOk, Modifier.weight(1f))
                KpiMiniCard("Desviaciones", "1", RojoAlerta, Modifier.weight(1f))
            }
            ModuloCard(
                titulo = "Registrar Traslado en Terreno",
                subtitulo = "Vista previa adaptativa Material 3",
                icon = Icons.Rounded.AddRoad,
                onClick = {}
            )
        }
    }
}
