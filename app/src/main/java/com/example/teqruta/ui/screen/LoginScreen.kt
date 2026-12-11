package com.example.teqruta.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.R
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.navigation.Screen
import com.example.teqruta.ui.theme.TeqRutaTheme
import com.example.teqruta.viewmodel.TeqRutaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val estado by viewModel.loginState.collectAsStateWithLifecycle()
    val autenticando by viewModel.autenticando.collectAsStateWithLifecycle()
    val errorGeneral by viewModel.errorLoginGeneral.collectAsStateWithLifecycle()
    val estadoMs by viewModel.estadoMicroservicios.collectAsStateWithLifecycle()

    var mostrarClave by rememberSaveable { mutableStateOf(false) }
    val rolSeleccionado = RolTeqmed.desdeNombre(estado.perfil)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabecera corporativa
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_teqmed),
                    contentDescription = "Logo TeqRuta TEQMED SpA",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp)
                )
                Column {
                    Text(
                        text = "TeqRuta · TEQMED SpA",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Control de Traslados en Terreno · Biobío y Araucanía",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Tarjeta de formulario validado con íconos visuales
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ingreso de Colaborador",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::onNombreLoginChange,
                    label = { Text("Nombre completo") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    trailingIcon = {
                        if (estado.errores.nombre != null) {
                            Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    isError = estado.errores.nombre != null,
                    supportingText = {
                        estado.errores.nombre?.let { Text(it) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = estado.correo,
                    onValueChange = viewModel::onCorreoLoginChange,
                    label = { Text("Correo institucional") },
                    placeholder = { Text("n.ruiz@teqmed.cl") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    trailingIcon = {
                        if (estado.errores.correo != null) {
                            Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    isError = estado.errores.correo != null,
                    supportingText = {
                        estado.errores.correo?.let { Text(it) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = estado.clave,
                    onValueChange = viewModel::onClaveLoginChange,
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { mostrarClave = !mostrarClave }) {
                            Icon(
                                imageVector = if (mostrarClave) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Mostrar u ocultar contraseña"
                            )
                        }
                    },
                    visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = estado.errores.clave != null,
                    supportingText = {
                        estado.errores.clave?.let { Text(it) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Perfil operativo (4 roles diferenciados):",
                    style = MaterialTheme.typography.labelLarge
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    RolTeqmed.todos.forEachIndexed { index, rol ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = RolTeqmed.todos.size),
                            selected = rolSeleccionado == rol,
                            onClick = { viewModel.onPerfilChange(rol.nombreOficial) },
                            label = { Text(rol.etiquetaCorta, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text(
                    text = "${rolSeleccionado.nombreOficial}: ${rolSeleccionado.resumenPrivilegios()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = estado.aceptaTerminos,
                        onCheckedChange = viewModel::onAceptarTerminosChange
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Acepto el uso laboral de GPS y resguardo de datos personales (Ley 19.628)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                estado.errores.terminos?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                AnimatedVisibility(visible = errorGeneral != null) {
                    errorGeneral?.let {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Botón principal: valida e inicia sesión (ms-usuarios o fallback offline)
        Button(
            onClick = {
                viewModel.iniciarSesion {
                    viewModel.navigateTo(
                        screen = Screen.Menu,
                        popUpToRoute = Screen.Login,
                        inclusive = true
                    )
                }
            },
            enabled = !autenticando,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (autenticando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Ingresar a TeqRuta", style = MaterialTheme.typography.titleMedium)
            }
        }

        // Autocompletado rápido para cualquiera de los 4 roles (defensa ante docente)
        OutlinedButton(
            onClick = { viewModel.autocompletarDemoPorRol(rolSeleccionado) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Autocompletar demo (${rolSeleccionado.etiquetaCorta})")
        }

        // Enlaces obligatorios EFT: Registro de usuario y Recuperación de contraseña
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { viewModel.navigateTo(Screen.Registro) }) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Crear cuenta")
            }
            TextButton(onClick = {
                viewModel.reiniciarFlujoRecuperacion()
                viewModel.navigateTo(Screen.RecuperarClave)
            }) {
                Icon(Icons.Rounded.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("¿Olvidaste tu clave?")
            }
        }

        Text(
            text = if (estadoMs.usuariosUp) {
                "Backend Spring Boot conectado (${estadoMs.hostActual}:8081)"
            } else {
                "Modo Offline-First listo (si inicias Spring Boot se autenticará remotamente)"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Preview(name = "Cabecera Compact", widthDp = 360, heightDp = 120, showBackground = true)
@Preview(name = "Cabecera Expanded", widthDp = 840, heightDp = 120, showBackground = true)
@Composable
private fun TeqRutaBrandPreview() {
    TeqRutaTheme {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_teqmed),
                    contentDescription = "Logo TeqRuta",
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text("TeqRuta · TEQMED SpA", style = MaterialTheme.typography.titleLarge)
                    Text("Control de Traslados en Terreno", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
