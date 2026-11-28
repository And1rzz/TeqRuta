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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun MenuPrincipalScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val cargando by viewModel.cargando.collectAsState()
    val modoOnline by viewModel.modoOnline.collectAsState()
    val loginState by viewModel.loginState.collectAsState()
    val tarifa by viewModel.tarifaCombustible.collectAsState()
    val traslados by viewModel.traslados.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val textoMensaje by viewModel.textoMensaje.collectAsState()

    // Loader inicial mientras carga DataStore (igual al ejemplo AnimacionesEstados)
    if (cargando) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Color animado para el estado de conexión en terreno (Online vs Offline hasta 8 hrs)
    val colorConexion by animateColorAsState(
        targetValue = if (modoOnline) Color(0xFF2E7D32) else Color(0xFFEF6C00),
        animationSpec = tween(durationMillis = 500),
        label = "colorConexion"
    )

    val textoBotonConexion by remember(key1 = modoOnline) {
        derivedStateOf {
            if (modoOnline) "En Línea · Cambiar a Modo Terreno (Sin Señal)"
            else "Sin Conexión (Terreno) · Reconectar y Sincronizar"
        }
    }

    val pendientesOffline = traslados.count { !it.sincronizado }
    val conDesviacion = traslados.count { it.tieneDesviacion && it.estadoValidacion == "Pendiente" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado del usuario y tarifa actual
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Hola, ${loginState.nombre.ifBlank { "Colaborador" }}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Perfil activo: ${loginState.perfil} · Tarifa vigente: $$tarifa / L",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Cambiar vista de perfil rápido:",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Técnico", "Jefe Técnico", "Admin / Finanzas").forEach { rol ->
                        FilterChip(
                            selected = loginState.perfil == rol,
                            onClick = { viewModel.onPerfilChange(rol) },
                            label = { Text(rol, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Botón animado de Conectividad Offline / Online + sincronización automática
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Conectividad en Terreno (Soporte Offline 8+ hrs)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Viajes guardados pendientes de sincronizar: $pendientesOffline",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { viewModel.alternarModoConexion() },
                    colors = ButtonDefaults.buttonColors(containerColor = colorConexion),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = textoBotonConexion)
                }

                AnimatedVisibility(visible = mostrarMensaje) {
                    Text(
                        text = textoMensaje,
                        color = Color(0xFF2E7D32),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Menú de Módulos según funciones del caso TeqRuta
        Text(
            text = "Módulos del Sistema",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // 1. Módulo Técnico en Terreno
        Button(
            onClick = { navController.navigate("registrar_traslado") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "1. Registrar Traslado en Terreno (GPS y Foto)")
        }

        // 2. Módulo Jefe de Servicio Técnico / Historial
        Button(
            onClick = { navController.navigate("historial") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val alerta = if (conDesviacion > 0) " ($conDesviacion con desviación)" else ""
            Text(text = "2. Historial y Validación de Traslados$alerta")
        }

        // 3. Módulo Gerencia y Finanzas
        Button(
            onClick = { navController.navigate("resumen_costos") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "3. Costos por Cliente, Técnico y Vehículo")
        }

        // 4. Módulo Administrador y Fuente Pública de Combustible
        Button(
            onClick = { navController.navigate("tarifas") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "4. Tarifas Combustible (ENAP) y Destinos")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                navController.navigate("login") {
                    popUpTo("login") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Cerrar Sesión")
        }
    }
}
