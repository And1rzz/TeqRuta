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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.navigation.Screen
import com.example.teqruta.viewmodel.TeqRutaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val estado by viewModel.registroState.collectAsStateWithLifecycle()
    val procesando by viewModel.procesandoAuthSecundaria.collectAsStateWithLifecycle()
    val errorGeneral by viewModel.errorRegistroGeneral.collectAsStateWithLifecycle()

    var mostrarClave by rememberSaveable { mutableStateOf(false) }
    val rolSeleccionado = RolTeqmed.desdeNombre(estado.perfil)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Registro de Colaborador") },
            navigationIcon = {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver a Login")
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
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nueva Cuenta TEQMED SpA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = estado.nombre,
                        onValueChange = viewModel::onNombreRegistroChange,
                        label = { Text("Nombre completo") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        trailingIcon = {
                            if (estado.errores.nombre != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = estado.errores.nombre != null,
                        supportingText = { estado.errores.nombre?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estado.correo,
                        onValueChange = viewModel::onCorreoRegistroChange,
                        label = { Text("Correo institucional") },
                        placeholder = { Text("colaborador@teqmed.cl") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        trailingIcon = {
                            if (estado.errores.correo != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = estado.errores.correo != null,
                        supportingText = { estado.errores.correo?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estado.telefono,
                        onValueChange = viewModel::onTelefonoRegistroChange,
                        label = { Text("Teléfono de contacto (opcional)") },
                        placeholder = { Text("+56 9 8123 4567") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        trailingIcon = {
                            if (estado.errores.telefono != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        isError = estado.errores.telefono != null,
                        supportingText = { estado.errores.telefono?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estado.cargo,
                        onValueChange = viewModel::onCargoRegistroChange,
                        label = { Text("Cargo / Área") },
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Rol operativo (4 roles con privilegios diferenciados):",
                        style = MaterialTheme.typography.labelLarge
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        RolTeqmed.todos.forEachIndexed { index, rol ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index, RolTeqmed.todos.size),
                                selected = rolSeleccionado == rol,
                                onClick = { viewModel.onPerfilRegistroChange(rol) },
                                label = { Text(rol.etiquetaCorta, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${rolSeleccionado.nombreOficial}: ${rolSeleccionado.resumenPrivilegios()}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    OutlinedTextField(
                        value = estado.clave,
                        onValueChange = viewModel::onClaveRegistroChange,
                        label = { Text("Contraseña (mín. 6 caracteres)") },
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
                        supportingText = { estado.errores.clave?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estado.confirmarClave,
                        onValueChange = viewModel::onConfirmarClaveRegistroChange,
                        label = { Text("Confirmar contraseña") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            if (estado.errores.confirmarClave != null) {
                                Icon(Icons.Rounded.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = estado.errores.confirmarClave != null,
                        supportingText = { estado.errores.confirmarClave?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = estado.aceptaTerminos,
                            onCheckedChange = viewModel::onTerminosRegistroChange
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Acepto el tratamiento corporativo de datos y geolocalización (Ley 19.628)",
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

            Button(
                onClick = {
                    viewModel.registrarNuevoUsuario {
                        viewModel.navigateTo(
                            screen = Screen.Menu,
                            popUpToRoute = Screen.Login,
                            inclusive = true
                        )
                    }
                },
                enabled = !procesando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (procesando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Crear Cuenta en TeqRuta", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
