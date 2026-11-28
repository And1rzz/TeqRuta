package com.example.teqruta.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.teqruta.viewmodel.TeqRutaViewModel

@Composable
fun ResumenCostosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val traslados by viewModel.traslados.collectAsState()

    val gastoTotal = traslados.sumOf { it.costoTotal }
    val kmTotales = traslados.sumOf { it.kmDeclarados }
    val totalDesviaciones = traslados.count { it.tieneDesviacion }

    val porCliente = traslados.groupBy { "${it.destino} (${it.ciudad})" }
    val porTecnico = traslados.groupBy { it.tecnico }
    val porVehiculo = traslados.groupBy { "${it.vehiculo} · ${it.tipoVehiculo}" }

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
                text = "Reporte de Costos",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { navController.popBackStack() }) {
                Text("← Menú")
            }
        }

        Text(
            text = "Información verificable para Gerencia y Finanzas (rentabilidad de contratos).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Resumen General
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Consolidado Operativo TEQMED SpA", fontWeight = FontWeight.Bold)
                Text("Total traslados registrados: ${traslados.size}")
                Text("Kilometraje total declarado: $kmTotales km")
                Text("Viajes con desviación detectada: $totalDesviaciones")
                Text(
                    text = "Gasto Total Movilización: $$gastoTotal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 1. Gasto por Cliente / Clínica
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Costo Real por Cliente / Centro Médico",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                porCliente.forEach { (cliente, lista) ->
                    val subtotal = lista.sumOf { it.costoTotal }
                    val kms = lista.sumOf { it.kmDeclarados }
                    Text("• $cliente: $$subtotal (${lista.size} visita(s), $kms km)")
                }
            }
        }

        // 2. Gasto por Técnico
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Gasto de Movilización por Técnico",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                porTecnico.forEach { (tecnico, lista) ->
                    val subtotal = lista.sumOf { it.costoTotal }
                    val kms = lista.sumOf { it.kmDeclarados }
                    Text("• $tecnico: $$subtotal (${lista.size} viaje(s), $kms km)")
                }
            }
        }

        // 3. Gasto por Vehículo
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Gasto por Vehículo (Empresa vs Particular)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                porVehiculo.forEach { (vehiculo, lista) ->
                    val subtotal = lista.sumOf { it.costoTotal }
                    val kms = lista.sumOf { it.kmDeclarados }
                    Text("• $vehiculo: $$subtotal ($kms km)")
                }
            }
        }
    }
}
