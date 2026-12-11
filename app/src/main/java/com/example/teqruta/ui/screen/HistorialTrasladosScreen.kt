package com.example.teqruta.ui.screen

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Validadores
import com.example.teqruta.navigation.Screen
import com.example.teqruta.ui.theme.NaranjaOffline
import com.example.teqruta.ui.theme.RojoAlerta
import com.example.teqruta.ui.theme.VerdeOk
import com.example.teqruta.viewmodel.TeqRutaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialTrasladosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val traslados by viewModel.traslados.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val sincronizando by viewModel.sincronizando.collectAsStateWithLifecycle()

    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtroActivo by rememberSaveable { mutableStateOf("Todos") }

    val rolActual = RolTeqmed.desdeNombre(loginState.perfil)
    val puedeValidar = rolActual.puedeValidarTraslados()
    val filtros = listOf("Todos", "Pendiente", "Validado", "Observado", "Desviación", "Offline")

    val filtrados = remember(traslados, busqueda, filtroActivo) {
        traslados.filter { viaje ->
            val coincideTexto = busqueda.isBlank() ||
                viaje.destino.contains(busqueda, ignoreCase = true) ||
                viaje.ciudad.contains(busqueda, ignoreCase = true) ||
                viaje.tecnico.contains(busqueda, ignoreCase = true)

            val coincideFiltro = when (filtroActivo) {
                "Pendiente" -> viaje.estadoValidacion == "Pendiente"
                "Validado" -> viaje.estadoValidacion == "Validado"
                "Observado" -> viaje.estadoValidacion == "Observado"
                "Desviación" -> viaje.tieneDesviacion
                "Offline" -> !viaje.sincronizado
                else -> true
            }
            coincideTexto && coincideFiltro
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Traslados y Revisión")
                    Text(
                        text = if (puedeValidar) "Rol ${rolActual.nombreOficial}: auditoría habilitada"
                        else "Rol ${rolActual.nombreOficial}: modo consulta (toca un viaje para ver detalle)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                IconButton(onClick = { viewModel.sincronizarAhora() }, enabled = !sincronizando) {
                    if (sincronizando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.CloudSync, contentDescription = "Sincronizar con Spring Boot")
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por clínica, ciudad o técnico...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filtros.forEach { filtro ->
                    FilterChip(
                        selected = filtroActivo == filtro,
                        onClick = { filtroActivo = filtro },
                        label = { Text(filtro) }
                    )
                }
            }

            if (filtrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay traslados que coincidan con el filtro seleccionado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtrados, key = { it.id }) { viaje ->
                        ElevatedCard(
                            onClick = {
                                viewModel.navigateTo(Screen.DetalleTraslado(viaje.id))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${viaje.destino} (${viaje.ciudad})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Ver detalle",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Badge Sincronización
                                    val syncColor = if (viaje.sincronizado) VerdeOk else NaranjaOffline
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = syncColor.copy(alpha = 0.14f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (viaje.sincronizado) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                                contentDescription = null,
                                                tint = syncColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (viaje.sincronizado) "Sincronizado" else "Pendiente Offline",
                                                color = syncColor,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    // Badge Estado Jefatura
                                    val estColor = when (viaje.estadoValidacion) {
                                        "Validado" -> VerdeOk
                                        "Observado" -> RojoAlerta
                                        else -> NaranjaOffline
                                    }
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = estColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = viaje.estadoValidacion,
                                            color = estColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${viaje.tecnico} · ${viaje.horaInicio}–${viaje.horaFin} · ${viaje.vehiculo}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (viaje.tieneDesviacion) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (viaje.tieneDesviacion) RojoAlerta else VerdeOk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${viaje.kmDeclarados} km (Oficial ${viaje.kmOficiales} km)",
                                            color = if (viaje.tieneDesviacion) RojoAlerta else VerdeOk,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Text(
                                        text = Validadores.formatearClp(viaje.costoTotal),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (puedeValidar) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Validado", viaje.observacionJefatura) },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Validar") }
                                        OutlinedButton(
                                            onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Observado", viaje.observacionJefatura) },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Observar") }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}
