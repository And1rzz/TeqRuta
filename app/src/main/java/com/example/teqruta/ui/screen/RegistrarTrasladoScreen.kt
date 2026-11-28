package com.example.teqruta.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.teqruta.model.Traslado
import com.example.teqruta.viewmodel.TeqRutaViewModel
import com.google.android.gms.location.LocationServices
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RegistrarTrasladoScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val context = LocalContext.current
    val form by viewModel.trasladoForm.collectAsState()
    val destinos by viewModel.destinos.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()
    val tarifa by viewModel.tarifaCombustible.collectAsState()
    val modoOnline by viewModel.modoOnline.collectAsState()

    val destinoActual = destinos.getOrElse(form.destinoIndex) { destinos.first() }
    val vehiculoActual = vehiculos.getOrElse(form.vehiculoIndex) { vehiculos.first() }

    // Estados locales para Cámara y Geolocalización (basado en camara_geolocalizacion del profesor)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showCameraPermissionDialog by remember { mutableStateOf(false) }
    var showLocationPermissionDialog by remember { mutableStateOf(false) }

    // 1. Launcher para Galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onFotoCapturada(uri.toString())
        }
    }

    // 2. Launcher para Cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            viewModel.onFotoCapturada(tempCameraUri.toString())
        }
    }

    // 3. Permiso de Cámara
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = crearUriTemporalFoto(context)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            showCameraPermissionDialog = true
        }
    }

    fun abrirCamara() {
        val check = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (check == PackageManager.PERMISSION_GRANTED) {
            val uri = crearUriTemporalFoto(context)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 4. Obtención y Permiso de Geolocalización GPS
    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActual() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = String.format(Locale.US, "%.4f", location.latitude)
                val lon = String.format(Locale.US, "%.4f", location.longitude)
                viewModel.onUbicacionCapturada("Lat: $lat, Lon: $lon")
            } else {
                viewModel.onUbicacionCapturada("GPS activo sin última posición (Sede Concepción ref.)")
            }
        }.addOnFailureListener { e ->
            viewModel.onUbicacionCapturada("Error GPS: ${e.message}")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fine || coarse) {
            obtenerUbicacionActual()
        } else {
            showLocationPermissionDialog = true
        }
    }

    fun solicitarUbicacion() {
        val fineCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fineCheck == PackageManager.PERMISSION_GRANTED || coarseCheck == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionActual()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Cálculo en vivo para vista previa auditable
    val kmIngresados = form.kmDeclarados.toIntOrNull() ?: 0
    val peajeIngresado = form.peaje.toIntOrNull() ?: 0
    val costoCombustiblePrevio = Traslado.calcularCostoCombustible(
        kmDeclarados = kmIngresados,
        rendimientoKmLitro = vehiculoActual.rendimientoKmLitro,
        tarifaPorLitro = tarifa
    )
    val costoTotalPrevio = costoCombustiblePrevio + peajeIngresado
    val hayDesviacionPrevia = Traslado.detectarDesviacion(
        kmDeclarados = kmIngresados,
        kmOficiales = destinoActual.distanciaOficialKm
    )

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
                text = "Registrar Traslado",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { navController.popBackStack() }) {
                Text("← Volver")
            }
        }

        Text(
            text = if (modoOnline) "Estado: En línea (se sincronizará al guardar)"
            else "Estado: Sin señal (se guardará localmente en el celular)",
            color = if (modoOnline) Color(0xFF2E7D32) else Color(0xFFEF6C00),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )

        // Selección rápida de Cliente / Destino
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("1. Cliente / Centro Médico Visitado:", fontWeight = FontWeight.SemiBold)
                destinos.forEachIndexed { index, destino ->
                    FilterChip(
                        selected = form.destinoIndex == index,
                        onClick = { viewModel.onDestinoSeleccionado(index) },
                        label = {
                            Text("${destino.nombre} (${destino.ciudad}) · Oficial: ${destino.distanciaOficialKm} km")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Selección rápida de Vehículo
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("2. Vehículo Asignado:", fontWeight = FontWeight.SemiBold)
                vehiculos.forEachIndexed { index, vehiculo ->
                    FilterChip(
                        selected = form.vehiculoIndex == index,
                        onClick = { viewModel.onVehiculoSeleccionado(index) },
                        label = {
                            Text("${vehiculo.nombre} · ${vehiculo.tipo} (${vehiculo.rendimientoKmLitro} km/L)")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Horarios, Kilometraje y Peajes
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3. Datos del Recorrido:", fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = {
                        val horaActual = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        viewModel.onHoraFinChange(horaActual)
                    }) {
                        Text("Usar hora actual")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = form.horaInicio,
                        onValueChange = viewModel::onHoraInicioChange,
                        label = { Text("Hora Inicio") },
                        isError = form.errores.horaInicio != null,
                        supportingText = {
                            form.errores.horaInicio?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = form.horaFin,
                        onValueChange = viewModel::onHoraFinChange,
                        label = { Text("Hora Término") },
                        isError = form.errores.horaFin != null,
                        supportingText = {
                            form.errores.horaFin?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = form.kmDeclarados,
                    onValueChange = viewModel::onKmDeclaradosChange,
                    label = { Text("Kilometraje recorrido declarado (km)") },
                    isError = form.errores.kmDeclarados != null,
                    supportingText = {
                        form.errores.kmDeclarados?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = form.peaje,
                    onValueChange = viewModel::onPeajeChange,
                    label = { Text("Monto peajes pagados ($)") },
                    isError = form.errores.peaje != null,
                    supportingText = {
                        form.errores.peaje?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Respaldo GPS y Fotografía (Odómetro / Peaje)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "4. Verificación en Terreno (GPS y Comprobante)",
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Ubicación: ${form.ubicacionGps}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { solicitarUbicacion() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Obtener Ubicación GPS Actual")
                }

                // Marco de vista previa de la foto (estilo camara_geolocalizacion)
                Card(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (form.fotoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(form.fotoUri),
                                contentDescription = "Foto comprobante u odómetro",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = "Sin foto de peaje / tablero",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Text("Galería")
                    }

                    OutlinedButton(onClick = { abrirCamara() }) {
                        Text("Tomar Foto")
                    }
                }
            }
        }

        // Vista previa del cálculo centralizado y auditable
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Cálculo Centralizado de Costo:", fontWeight = FontWeight.Bold)
                Text("Tarifa vigente combustible: $$tarifa / L")
                Text("Combustible estimado: $$costoCombustiblePrevio + Peajes: $$peajeIngresado")
                Text(
                    text = "Costo Total del Traslado: $$costoTotalPrevio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                AnimatedVisibility(visible = hayDesviacionPrevia) {
                    Text(
                        text = "⚠️ Atención: Distancia declarada ($kmIngresados km) supera en más de 20% la distancia oficial (${destinoActual.distanciaOficialKm} km). Quedará marcada para revisión de Jefatura.",
                        color = Color(0xFFB71C1C),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Botón Guardar
        Button(
            onClick = {
                if (viewModel.validarYGuardarTraslado()) {
                    navController.navigate("historial") {
                        popUpTo("menu")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Guardar Registro de Traslado")
        }
    }

    // Diálogo permiso de Cámara denegado
    if (showCameraPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showCameraPermissionDialog = false },
            title = { Text("Permiso de Cámara Requerido") },
            text = { Text("Para fotografiar el comprobante de peaje o el tablero es necesario otorgar permiso de cámara.") },
            confirmButton = {
                Button(onClick = {
                    showCameraPermissionDialog = false
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("Solicitar Permiso")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCameraPermissionDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo permiso de Ubicación denegado
    if (showLocationPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showLocationPermissionDialog = false },
            title = { Text("Permiso de Ubicación Requerido") },
            text = { Text("Para respaldar la visita técnica con coordenadas GPS es necesario autorizar la ubicación.") },
            confirmButton = {
                Button(onClick = {
                    showLocationPermissionDialog = false
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }) {
                    Text("Solicitar Permiso")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationPermissionDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun crearUriTemporalFoto(context: Context): Uri {
    val archivoTemp = File.createTempFile("comprobante_teqruta_", ".jpg", context.cacheDir).apply {
        createNewFile()
        deleteOnExit()
    }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivoTemp
    )
}
