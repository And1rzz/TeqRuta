package com.example.teqruta.ui.screen

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Validadores
import com.example.teqruta.ui.theme.NaranjaOffline
import com.example.teqruta.ui.theme.VerdeOk
import com.example.teqruta.viewmodel.TeqRutaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarifasDestinosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val tarifaVigente by viewModel.tarifaCombustible.collectAsStateWithLifecycle()
    val fuenteTarifa by viewModel.fuenteTarifa.collectAsStateWithLifecycle()
    val consultandoApis by viewModel.consultandoApis.collectAsStateWithLifecycle()
    val destinos by viewModel.destinos.collectAsStateWithLifecycle()
    val destinoErrores by viewModel.destinoErrores.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()
    val backendHost by viewModel.backendHost.collectAsStateWithLifecycle()
    val estadoMs by viewModel.estadoMicroservicios.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val esAdmin = RolTeqmed.desdeNombre(loginState.perfil).puedeAdministrarCatalogo()

    var nuevaTarifaTexto by remember(tarifaVigente) { mutableStateOf(tarifaVigente.toString()) }
    var errorTarifa by remember { mutableStateOf<String?>(null) }

    var hostTexto by remember(backendHost) { mutableStateOf(backendHost) }

    var nuevoNombreDestino by remember { mutableStateOf("") }
    var nuevaCiudadDestino by remember { mutableStateOf("") }
    var nuevoKmDestino by remember { mutableStateOf("") }
    var nuevoPeajeDestino by remember { mutableStateOf("0") }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Tarifas, APIs y Catastro") }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Tarifa Centralizada + API Externa mindicador.cl
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tarifa Centralizada y API Externa (mindicador.cl)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tarifa vigente: ${Validadores.formatearClp(tarifaVigente)} / L",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fuente: $fuenteTarifa",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "UF: ${Validadores.formatearClp(indicadores.ufValor.toInt())} · USD: ${Validadores.formatearClp(indicadores.dolarValor.toInt())} · UTM: ${Validadores.formatearClp(indicadores.utmValor.toInt())} (${indicadores.fechaConsulta})",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = { viewModel.consultarIndicadoresExternos(ajustarTarifaSugerida = true) },
                        enabled = !consultandoApis,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (consultandoApis) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Consultar mindicador.cl e Indexar Tarifa")
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    OutlinedTextField(
                        value = nuevaTarifaTexto,
                        onValueChange = {
                            nuevaTarifaTexto = it.filter { ch -> ch.isDigit() }
                            errorTarifa = null
                        },
                        enabled = esAdmin,
                        label = { Text("Ajuste manual Administrador (\$CLP/Litro)") },
                        trailingIcon = {
                            if (errorTarifa != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = errorTarifa != null,
                        supportingText = { errorTarifa?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            errorTarifa = viewModel.guardarTarifaManual(nuevaTarifaTexto)
                        },
                        enabled = esAdmin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar Tarifa Manual (Local + ms-catalogo)")
                    }
                }
            }

            // 2. Conexión con Microservicios Spring Boot
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Servidor de Microservicios Spring Boot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Estado actual: ${estadoMs.activosCount}/3 activos en ${estadoMs.hostActual} (puertos 8081, 8082, 8083)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (estadoMs.todosActivos) VerdeOk else NaranjaOffline,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = hostTexto,
                        onValueChange = { hostTexto = it },
                        label = { Text("IP/Host (10.0.2.2 en emulador o IP LAN)") },
                        leadingIcon = { Icon(Icons.Rounded.Dns, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { viewModel.actualizarBackendHost(hostTexto) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar IP y Probar Conexión")
                    }
                }
            }

            // 3. Catastro de Clínicas y Hospitales (Room + ms-catalogo)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Catastro de Clientes / Centros Médicos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = nuevoNombreDestino,
                        onValueChange = { nuevoNombreDestino = it; viewModel.limpiarErrorDestino() },
                        enabled = esAdmin,
                        label = { Text("Nombre Clínica u Hospital") },
                        trailingIcon = {
                            if (destinoErrores.nombre != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = destinoErrores.nombre != null,
                        supportingText = { destinoErrores.nombre?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nuevaCiudadDestino,
                        onValueChange = { nuevaCiudadDestino = it; viewModel.limpiarErrorDestino() },
                        enabled = esAdmin,
                        label = { Text("Ciudad (ej. Concepción, Talcahuano, Chillán)") },
                        trailingIcon = {
                            if (destinoErrores.ciudad != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = destinoErrores.ciudad != null,
                        supportingText = { destinoErrores.ciudad?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nuevoKmDestino,
                            onValueChange = { nuevoKmDestino = it.filter { c -> c.isDigit() }; viewModel.limpiarErrorDestino() },
                            enabled = esAdmin,
                            label = { Text("Km Oficial") },
                            trailingIcon = {
                                if (destinoErrores.km != null) {
                                    Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            isError = destinoErrores.km != null,
                            supportingText = { destinoErrores.km?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nuevoPeajeDestino,
                            onValueChange = { nuevoPeajeDestino = it.filter { c -> c.isDigit() }; viewModel.limpiarErrorDestino() },
                            enabled = esAdmin,
                            label = { Text("Peaje (\$CLP)") },
                            trailingIcon = {
                                if (destinoErrores.peaje != null) {
                                    Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            isError = destinoErrores.peaje != null,
                            supportingText = { destinoErrores.peaje?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val ok = viewModel.agregarDestino(
                                nombre = nuevoNombreDestino,
                                ciudad = nuevaCiudadDestino,
                                kmTexto = nuevoKmDestino,
                                peajeTexto = nuevoPeajeDestino
                            )
                            if (ok) {
                                nuevoNombreDestino = ""
                                nuevaCiudadDestino = ""
                                nuevoKmDestino = ""
                                nuevoPeajeDestino = "0"
                            }
                        },
                        enabled = esAdmin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Agregar Destino al Catastro")
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Destinos vigentes (${destinos.size}):", fontWeight = FontWeight.SemiBold)

                    destinos.forEach { d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${d.ciudad} · Oficial: ${d.distanciaOficialKm} km · Peaje: ${Validadores.formatearClp(d.peajeReferencial)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (esAdmin && destinos.size > 1) {
                                IconButton(onClick = { viewModel.eliminarDestino(d) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Eliminar destino",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
