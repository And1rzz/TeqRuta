package com.example.teqruta.ui.screen

import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Validadores
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.model.aVehiculoFlota
import com.example.teqruta.ui.theme.NaranjaOffline
import com.example.teqruta.ui.theme.RojoAlerta
import com.example.teqruta.ui.theme.VerdeOk
import com.example.teqruta.viewmodel.TeqRutaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleTrasladoScreen(
    trasladoId: Long,
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val traslados by viewModel.traslados.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()

    val viaje = traslados.find { it.id == trasladoId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (viaje == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Traslado no encontrado")
                TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
            }
        }
        return
    }

    var observacion by remember(viaje.id, viaje.observacionJefatura) {
        mutableStateOf(viaje.observacionJefatura)
    }
    val rolActual = RolTeqmed.desdeNombre(loginState.perfil)
    val puedeValidar = rolActual.puedeValidarTraslados()
    val puedeEliminar = rolActual.puedeEliminarTraslados()
    val excesoPct = Traslado.porcentajeDesviacion(viaje.kmDeclarados, viaje.kmOficiales)
    val vehiculoFlota = Vehiculo(0L, viaje.vehiculo, viaje.tipoVehiculo, viaje.rendimientoKmLitro).aVehiculoFlota()
    val bonoDesgasteRef = vehiculoFlota.calcularBonificacionDesgaste(viaje.kmDeclarados)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Detalle de Traslado") },
            navigationIcon = {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                if (puedeEliminar) {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar traslado", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${viaje.destino} (${viaje.ciudad})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Costo Total Auditable: ${Validadores.formatearClp(viaje.costoTotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Estado Jefatura: ${viaje.estadoValidacion} · " +
                            if (viaje.sincronizado) "Sincronizado (ID servidor: ${viaje.remoteId ?: "local"})"
                            else "Pendiente de sincronizar (Room Offline)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Datos Operativos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FilaDetalle("Técnico responsable", viaje.tecnico)
                    FilaDetalle("Vehículo", "${viaje.vehiculo} (${viaje.tipoVehiculo})")
                    FilaDetalle("Rendimiento", "${viaje.rendimientoKmLitro} km/L")
                    FilaDetalle("Horario", "${viaje.horaInicio} a ${viaje.horaFin}")
                    FilaDetalle("Respaldo GPS", viaje.ubicacionGps)
                    if (viaje.fechaRegistro.isNotBlank()) {
                        FilaDetalle("Registrado", viaje.fechaRegistro)
                    }
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Auditoría de Kilometraje y Costos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FilaDetalle("Distancia oficial", "${viaje.kmOficiales} km")
                    FilaDetalle("Distancia declarada", "${viaje.kmDeclarados} km")
                    Text(
                        text = if (viaje.tieneDesviacion) {
                            "⚠️ Desviación de +$excesoPct% sobre el tramo oficial (supera umbral 20%)"
                        } else {
                            "✓ Recorrido dentro del margen permitido (≤20%)"
                        },
                        color = if (viaje.tieneDesviacion) RojoAlerta else VerdeOk,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    FilaDetalle("Tarifa aplicada", "${Validadores.formatearClp(viaje.tarifaCombustible)} / L")
                    FilaDetalle("Combustible calculado", Validadores.formatearClp(viaje.costoCombustible))
                    FilaDetalle("Peajes declarados", Validadores.formatearClp(viaje.peaje))
                    if (bonoDesgasteRef > 0) {
                        FilaDetalle("Bono desgaste particular ref.", Validadores.formatearClp(bonoDesgasteRef))
                    }
                    FilaDetalle("Total final", Validadores.formatearClp(viaje.costoTotal), destacado = true)
                    Text(
                        text = vehiculoFlota.descripcionPolitica(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (viaje.fotoUri.isNotBlank()) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Comprobante Fotográfico Adjunto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        AsyncImage(
                            model = Uri.parse(viaje.fotoUri),
                            contentDescription = "Foto comprobante",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Revisión de Jefatura de Servicio Técnico", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (puedeValidar) {
                        OutlinedTextField(
                            value = observacion,
                            onValueChange = { observacion = it },
                            label = { Text("Observación / Justificación de auditoría") },
                            placeholder = { Text("Ej. Desvío justificado por mantención urgente...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Validado", observacion) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Validar") }
                            OutlinedButton(
                                onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Observado", observacion) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Observar") }
                        }
                    } else {
                        Text(
                            text = viaje.observacionJefatura.ifBlank { "Sin observaciones registradas." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tu rol actual (${rolActual.nombreOficial}) no tiene privilegios de validación. Cambia a Jefe Técnico o Administrador en Inicio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NaranjaOffline
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar traslado") },
            text = { Text("¿Seguro que deseas eliminar el traslado hacia ${viaje.destino}? Esta acción también lo eliminará del servidor si está sincronizado.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteDialog = false
                    viewModel.eliminarTraslado(viaje.id) {
                        viewModel.navigateBack()
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaDetalle(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Medium
        )
    }
}
