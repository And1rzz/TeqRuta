package com.example.teqruta.ui.screen

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun HistorialTrasladosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val traslados by viewModel.traslados.collectAsState()
    val loginState by viewModel.loginState.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val textoMensaje by viewModel.textoMensaje.collectAsState()

    val puedeValidar = loginState.perfil == "Jefe Técnico" || loginState.perfil == "Admin / Finanzas"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Traslados y Revisión",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { navController.popBackStack() }) {
                Text("← Menú")
            }
        }

        Text(
            text = if (puedeValidar) "Modo ${loginState.perfil}: Puede validar u observar traslados del equipo."
            else "Modo Técnico: Visualización de traslados registrados (cambie a Jefe Técnico en el menú para validar).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AnimatedVisibility(visible = mostrarMensaje) {
            Text(
                text = textoMensaje,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.SemiBold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(traslados, key = { it.id }) { viaje ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${viaje.destino} (${viaje.ciudad})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (viaje.sincronizado) "Sincronizado" else "Offline",
                                color = if (viaje.sincronizado) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text("Técnico: ${viaje.tecnico} · Horario: ${viaje.horaInicio} - ${viaje.horaFin}")
                        Text("Vehículo: ${viaje.vehiculo} (${viaje.tipoVehiculo})")
                        Text("Distancia: Declarada ${viaje.kmDeclarados} km vs Oficial ${viaje.kmOficiales} km")

                        if (viaje.tieneDesviacion) {
                            val diferencia = viaje.kmDeclarados - viaje.kmOficiales
                            Text(
                                text = "⚠️ Desviación detectada: +$diferencia km sobre el tramo oficial",
                                color = Color(0xFFB71C1C),
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "✓ Trayecto dentro del rango oficial",
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Text(
                            text = "Combustible: $${viaje.costoCombustible} (Tarifa $${viaje.tarifaCombustible}/L) + Peaje: $${viaje.peaje}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Costo Total Auditable: $${viaje.costoTotal}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "GPS: ${viaje.ubicacionGps}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (viaje.fotoUri.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            AsyncImage(
                                model = Uri.parse(viaje.fotoUri),
                                contentDescription = "Comprobante adjunto",
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Text(
                            text = "Estado Jefatura: ${viaje.estadoValidacion}",
                            fontWeight = FontWeight.SemiBold
                        )

                        if (puedeValidar) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Validado") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Validar")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.actualizarValidacionTraslado(viaje.id, "Observado") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Observar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
