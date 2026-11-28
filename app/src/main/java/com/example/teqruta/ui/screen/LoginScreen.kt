package com.example.teqruta.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val estado by viewModel.loginState.collectAsState()
    val perfiles = listOf("Técnico", "Jefe Técnico", "Admin / Finanzas")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(all = 20.dp),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "TeqRuta · TEQMED SpA",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Control de Traslados en Terreno · Sede Concepción",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ingreso de Colaborador",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                // Campo nombre
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::onNombreLoginChange,
                    label = { Text(text = "Nombre completo") },
                    isError = estado.errores.nombre != null,
                    supportingText = {
                        estado.errores.nombre?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo correo
                OutlinedTextField(
                    value = estado.correo,
                    onValueChange = viewModel::onCorreoLoginChange,
                    label = { Text(text = "Correo institucional") },
                    isError = estado.errores.correo != null,
                    supportingText = {
                        estado.errores.correo?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo contraseña
                OutlinedTextField(
                    value = estado.clave,
                    onValueChange = viewModel::onClaveLoginChange,
                    label = { Text(text = "Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = estado.errores.clave != null,
                    supportingText = {
                        estado.errores.clave?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selección de Perfil de Usuario según el caso
                Text(
                    text = "Perfil de usuario:",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    perfiles.forEach { rol ->
                        FilterChip(
                            selected = estado.perfil == rol,
                            onClick = { viewModel.onPerfilChange(rol) },
                            label = { Text(text = rol, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                // Checkbox: consentimiento Ley de Protección de Datos Personales
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = estado.aceptaTerminos,
                        onCheckedChange = viewModel::onAceptarTerminosChange
                    )
                    Spacer(Modifier.width(width = 6.dp))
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
            }
        }

        // Botón principal: validar e ingresar
        Button(
            onClick = {
                if (viewModel.validarLogin()) {
                    navController.navigate(route = "menu")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = "Ingresar a TeqRuta")
        }

        // Botón auxiliar de autocompletado rápido para pruebas en clases
        OutlinedButton(
            onClick = {
                viewModel.onNombreLoginChange("Nicolás Ruiz")
                viewModel.onCorreoLoginChange("n.ruiz@teqmed.cl")
                viewModel.onClaveLoginChange("123456")
                viewModel.onAceptarTerminosChange(true)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Autocompletar datos de prueba")
        }
    }
}
