package com.example.teqruta.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Validadores
import com.example.teqruta.model.aVehiculoFlota
import com.example.teqruta.navigation.Screen
import com.example.teqruta.ui.components.ImagenInteligente
import com.example.teqruta.ui.theme.NaranjaOffline
import com.example.teqruta.ui.theme.RojoAlerta
import com.example.teqruta.ui.theme.VerdeOk
import com.example.teqruta.util.PhotoStorage
import com.example.teqruta.viewmodel.TeqRutaViewModel
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarTrasladoScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val context = LocalContext.current
    val form by viewModel.trasladoForm.collectAsStateWithLifecycle()
    val destinos by viewModel.destinos.collectAsStateWithLifecycle()
    val vehiculos by viewModel.vehiculos.collectAsStateWithLifecycle()
    val tarifa by viewModel.tarifaCombustible.collectAsStateWithLifecycle()
    val modoOnline by viewModel.modoOnline.collectAsStateWithLifecycle()
    val clima by viewModel.climaRuta.collectAsStateWithLifecycle()

    if (destinos.isEmpty() || vehiculos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cargando catálogo de destinos y vehículos...")
        }
        return
    }

    val destinoActual = destinos.getOrElse(form.destinoIndex) { destinos.first() }
    val vehiculoActual = vehiculos.getOrElse(form.vehiculoIndex) { vehiculos.first() }

    var destinosExpanded by remember { mutableStateOf(false) }
    var vehiculosExpanded by remember { mutableStateOf(false) }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showCameraPermissionDialog by remember { mutableStateOf(false) }
    var showLocationPermissionDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val persistente = PhotoStorage.copiarUriAGaleriaInterna(context, uri)
            viewModel.onFotoCapturada(persistente)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            viewModel.onFotoCapturada(tempCameraUri.toString())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = PhotoStorage.crearUriFotoPersistente(context)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            showCameraPermissionDialog = true
        }
    }

    fun abrirCamara() {
        val check = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (check == PackageManager.PERMISSION_GRANTED) {
            val uri = PhotoStorage.crearUriFotoPersistente(context)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActual() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = String.format(Locale.US, "%.4f", location.latitude)
                val lon = String.format(Locale.US, "%.4f", location.longitude)
                viewModel.onUbicacionCapturada("Lat: $lat, Lon: $lon", location.latitude, location.longitude)
            } else {
                viewModel.onUbicacionCapturada(
                    "GPS ref. ${destinoActual.ciudad} (${destinoActual.latitud}, ${destinoActual.longitud})",
                    destinoActual.latitud,
                    destinoActual.longitud
                )
            }
        }.addOnFailureListener { e ->
            viewModel.onUbicacionCapturada("Error GPS: ${e.message}")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) obtenerUbicacionActual() else showLocationPermissionDialog = true
    }

    fun solicitarUbicacion() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionActual()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    val kmIngresados = form.kmDeclarados.toIntOrNull() ?: 0
    val peajeIngresado = form.peaje.toIntOrNull() ?: 0
    val vehiculoFlota = vehiculoActual.aVehiculoFlota()
    val costoCombustiblePrevio = vehiculoFlota.calcularCostoCombustible(
        kmDeclarados = kmIngresados,
        tarifaPorLitro = tarifa
    )
    val bonoDesgasteRef = vehiculoFlota.calcularBonificacionDesgaste(kmIngresados)
    val costoTotalPrevio = costoCombustiblePrevio + peajeIngresado
    val hayDesviacionPrevia = Traslado.detectarDesviacion(kmIngresados, destinoActual.distanciaOficialKm)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Registrar Traslado") },
            actions = {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = (if (modoOnline) VerdeOk else NaranjaOffline).copy(alpha = 0.14f),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text(
                        text = if (modoOnline) "En línea" else "Offline",
                        color = if (modoOnline) VerdeOk else NaranjaOffline,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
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
            // 1. Destino y Vehículo con Dropdowns Material 3
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("1. Destino y Flota Asignada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    ExposedDropdownMenuBox(
                        expanded = destinosExpanded,
                        onExpandedChange = { destinosExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "${destinoActual.nombre} (${destinoActual.ciudad}) · ${destinoActual.distanciaOficialKm} km",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Cliente / Centro Médico") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destinosExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = destinosExpanded,
                            onDismissRequest = { destinosExpanded = false }
                        ) {
                            destinos.forEachIndexed { index, destino ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${destino.nombre} (${destino.ciudad}) · Oficial ${destino.distanciaOficialKm} km")
                                    },
                                    onClick = {
                                        viewModel.onDestinoSeleccionado(index)
                                        destinosExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Clima real en el destino desde API Open-Meteo
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = if (clima.esEnVivo) {
                                    "Clima en ruta (${clima.ubicacion}): ${clima.temperaturaC}°C · ${clima.descripcion} · Viento ${clima.velocidadVientoKmh} km/h"
                                } else {
                                    "Clima Open-Meteo: ${clima.descripcion}"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = vehiculosExpanded,
                        onExpandedChange = { vehiculosExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "${vehiculoActual.nombre} · ${vehiculoActual.tipo} (${vehiculoActual.rendimientoKmLitro} km/L)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Vehículo utilizado") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehiculosExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = vehiculosExpanded,
                            onDismissRequest = { vehiculosExpanded = false }
                        ) {
                            vehiculos.forEachIndexed { index, vehiculo ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${vehiculo.nombre} · ${vehiculo.tipo} (${vehiculo.rendimientoKmLitro} km/L)")
                                    },
                                    onClick = {
                                        viewModel.onVehiculoSeleccionado(index)
                                        vehiculosExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2. Datos del recorrido validados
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
                        Text("2. Horarios, Kilometraje y Peajes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {
                            val horaActual = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                            viewModel.onHoraFinChange(horaActual)
                        }) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hora actual")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = form.horaInicio,
                            onValueChange = viewModel::onHoraInicioChange,
                            label = { Text("Inicio (HH:mm)") },
                            trailingIcon = {
                                if (form.errores.horaInicio != null) {
                                    Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            isError = form.errores.horaInicio != null,
                            supportingText = { form.errores.horaInicio?.let { Text(it) } },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = form.horaFin,
                            onValueChange = viewModel::onHoraFinChange,
                            label = { Text("Término (HH:mm)") },
                            trailingIcon = {
                                if (form.errores.horaFin != null) {
                                    Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            isError = form.errores.horaFin != null,
                            supportingText = { form.errores.horaFin?.let { Text(it) } },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = form.kmDeclarados,
                        onValueChange = viewModel::onKmDeclaradosChange,
                        label = { Text("Kilometraje recorrido declarado (km)") },
                        placeholder = { Text("Distancia oficial: ${destinoActual.distanciaOficialKm} km") },
                        trailingIcon = {
                            if (form.errores.kmDeclarados != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = form.errores.kmDeclarados != null,
                        supportingText = { form.errores.kmDeclarados?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = form.peaje,
                        onValueChange = viewModel::onPeajeChange,
                        label = { Text("Monto peajes pagados (\$CLP)") },
                        trailingIcon = {
                            if (form.errores.peaje != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = form.errores.peaje != null,
                        supportingText = { form.errores.peaje?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. Verificación en terreno (GPS y Foto persistente)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "3. Evidencia en Terreno (GPS y Comprobante)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "GPS: ${form.ubicacionGps}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { solicitarUbicacion() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Capturar GPS Actual + Clima")
                    }

                    // Componente reutilizable ImagenInteligente (Guía 13 DSY1105)
                    ImagenInteligente(
                        imagenUri = form.fotoUri,
                        contentDescription = "Comprobante de peaje o tablero",
                        size = 156.dp
                    )
                    Text(
                        text = if (form.fotoUri.isNotBlank()) "Comprobante guardado localmente" else "Sin comprobante adjunto",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Galería")
                        }

                        OutlinedButton(
                            onClick = { abrirCamara() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cámara")
                        }
                    }
                }
            }

            // 4. Cálculo centralizado auditable
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Cálculo Centralizado Auditable",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Tarifa vigente: ${Validadores.formatearClp(tarifa)} / L · Rendimiento: ${vehiculoFlota.rendimientoKmLitro} km/L",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = vehiculoFlota.descripcionPolitica(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Combustible: ${Validadores.formatearClp(costoCombustiblePrevio)} + Peaje: ${Validadores.formatearClp(peajeIngresado)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (bonoDesgasteRef > 0) {
                        Text(
                            text = "Bono desgaste particular ref.: ${Validadores.formatearClp(bonoDesgasteRef)} (Operativo est.: ${Validadores.formatearClp(vehiculoFlota.calcularCostoOperativoTotal(kmIngresados, tarifa, peajeIngresado))})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "Costo Total: ${Validadores.formatearClp(costoTotalPrevio)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    AnimatedVisibility(visible = hayDesviacionPrevia) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = RojoAlerta)
                            Text(
                                text = "Desviación >20% (${kmIngresados} km vs ${destinoActual.distanciaOficialKm} km oficiales). Quedará marcado para auditoría.",
                                color = RojoAlerta,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.validarYGuardarTraslado {
                        viewModel.navigateTo(
                            screen = Screen.Historial,
                            popUpToRoute = Screen.Menu,
                            inclusive = false
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar Registro de Traslado", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showCameraPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showCameraPermissionDialog = false },
            title = { Text("Permiso de Cámara Requerido") },
            text = { Text("Autoriza la cámara para fotografiar el comprobante de peaje o el tablero del vehículo.") },
            confirmButton = {
                Button(onClick = {
                    showCameraPermissionDialog = false
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }) { Text("Solicitar Permiso") }
            },
            dismissButton = {
                TextButton(onClick = { showCameraPermissionDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showLocationPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showLocationPermissionDialog = false },
            title = { Text("Permiso de Ubicación Requerido") },
            text = { Text("Autoriza el acceso al GPS para respaldar la visita técnica y consultar el clima de la ruta.") },
            confirmButton = {
                Button(onClick = {
                    showLocationPermissionDialog = false
                    locationPermissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                }) { Text("Solicitar Permiso") }
            },
            dismissButton = {
                TextButton(onClick = { showLocationPermissionDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
