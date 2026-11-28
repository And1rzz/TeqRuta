package com.example.teqruta.ui.screen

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun TarifasDestinosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val tarifaVigente by viewModel.tarifaCombustible.collectAsState()
    val consultandoFuente by viewModel.consultandoFuente.collectAsState()
    val destinos by viewModel.destinos.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val textoMensaje by viewModel.textoMensaje.collectAsState()

    var nuevaTarifaTexto by remember(tarifaVigente) { mutableStateOf(tarifaVigente.toString()) }
    var errorTarifa by remember { mutableStateOf<String?>(null) }

    var nuevoNombreDestino by remember { mutableStateOf("") }
    var nuevaCiudadDestino by remember { mutableStateOf("") }
    var nuevoKmDestino by remember { mutableStateOf("") }
    var nuevoPeajeDestino by remember { mutableStateOf("0") }
    var errorDestino by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tarifas y Catastro",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { navController.popBackStack() }) {
                Text("← Menú")
            }
        }

        AnimatedVisibility(visible = mostrarMensaje) {
            Text(
                text = textoMensaje,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.SemiBold
            )
        }

        // 1. Fuente Pública de Precios de Combustible y Tarifa Centralizada
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tarifa Centralizada de Combustible",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Valor actual aplicado a los cálculos: $$tarifaVigente por litro")

                Button(
                    onClick = { viewModel.consultarTarifaFuentePublica() },
                    enabled = !consultandoFuente,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (consultandoFuente) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Actualizar desde Fuente Pública (CNE / ENAP Biobío)")
                    }
                }

                OutlinedTextField(
                    value = nuevaTarifaTexto,
                    onValueChange = {
                        nuevaTarifaTexto = it.filter { ch -> ch.isDigit() }
                        errorTarifa = null
                    },
                    label = { Text("Ajuste manual Administrador ($/Litro)") },
                    isError = errorTarifa != null,
                    supportingText = {
                        errorTarifa?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        val ok = viewModel.guardarTarifaManual(nuevaTarifaTexto)
                        if (!ok) {
                            errorTarifa = "Ingrese una tarifa válida entre $500 y $3000"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar Tarifa Manual")
                }
            }
        }

        // 2. Agregar Nuevo Cliente / Clínica al Catastro
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Agregar Cliente / Clínica al Catastro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nuevoNombreDestino,
                    onValueChange = { nuevoNombreDestino = it; errorDestino = null },
                    label = { Text("Nombre Clínica u Hospital") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nuevaCiudadDestino,
                    onValueChange = { nuevaCiudadDestino = it; errorDestino = null },
                    label = { Text("Ciudad (ej. Concepción, Talcahuano, Chillán)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nuevoKmDestino,
                        onValueChange = { nuevoKmDestino = it.filter { c -> c.isDigit() }; errorDestino = null },
                        label = { Text("Km Oficial") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nuevoPeajeDestino,
                        onValueChange = { nuevoPeajeDestino = it.filter { c -> c.isDigit() }; errorDestino = null },
                        label = { Text("Peaje ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                errorDestino?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        val agregado = viewModel.agregarDestino(
                            nombre = nuevoNombreDestino,
                            ciudad = nuevaCiudadDestino,
                            kmTexto = nuevoKmDestino,
                            peajeTexto = nuevoPeajeDestino
                        )
                        if (agregado) {
                            nuevoNombreDestino = ""
                            nuevaCiudadDestino = ""
                            nuevoKmDestino = ""
                            nuevoPeajeDestino = "0"
                        } else {
                            errorDestino = "Complete todos los campos con valores válidos"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar Destino")
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Destinos vigentes (${destinos.size}):", fontWeight = FontWeight.SemiBold)
                destinos.forEachIndexed { index, d ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "• ${d.nombre} (${d.ciudad}) - ${d.distanciaOficialKm} km - Peaje: $${d.peajeReferencial}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (destinos.size > 1) {
                            TextButton(onClick = { viewModel.eliminarDestino(index) }) {
                                Text(
                                    text = "Eliminar",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
