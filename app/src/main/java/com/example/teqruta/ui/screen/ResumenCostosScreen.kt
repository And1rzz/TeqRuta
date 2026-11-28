package com.example.teqruta.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teqruta.model.Validadores
import com.example.teqruta.viewmodel.TeqRutaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumenCostosScreen(
    navController: NavController,
    viewModel: TeqRutaViewModel
) {
    val traslados by viewModel.traslados.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()

    val gastoTotal = traslados.sumOf { it.costoTotal }
    val kmTotales = traslados.sumOf { it.kmDeclarados }
    val totalDesviaciones = traslados.count { it.tieneDesviacion }
    val validados = traslados.count { it.estadoValidacion == "Validado" }

    val gastoEnUf = if (indicadores.ufValor > 0) gastoTotal / indicadores.ufValor else 0.0
    val gastoEnUsd = if (indicadores.dolarValor > 0) gastoTotal / indicadores.dolarValor else 0.0

    val porCliente = traslados.groupBy { "${it.destino} (${it.ciudad})" }
        .map { (k, v) -> Triple(k, v.size, v.sumOf { it.costoTotal } to v.sumOf { it.kmDeclarados }) }
        .sortedByDescending { it.third.first }

    val porTecnico = traslados.groupBy { it.tecnico }
        .map { (k, v) -> Triple(k, v.size, v.sumOf { it.costoTotal } to v.sumOf { it.kmDeclarados }) }
        .sortedByDescending { it.third.first }

    val porVehiculo = traslados.groupBy { "${it.vehiculo} · ${it.tipoVehiculo}" }
        .map { (k, v) -> Triple(k, v.size, v.sumOf { it.costoTotal } to v.sumOf { it.kmDeclarados }) }
        .sortedByDescending { it.third.first }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Reporte Financiero de Costos")
                    Text(
                        text = "Gerencia y Finanzas · Rentabilidad de contratos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Consolidado Operativo TEQMED SpA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = Validadores.formatearClp(gastoTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "Equivalente: %.2f UF · US$ %.2f (%s)",
                            gastoEnUf,
                            gastoEnUsd,
                            indicadores.fuente
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Viajes: ${traslados.size} ($validados validados) · $kmTotales km totales · $totalDesviaciones con desviación",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            SeccionDesgloseCard(
                titulo = "Costo Real por Cliente / Centro Médico",
                items = porCliente,
                gastoTotal = gastoTotal
            )

            SeccionDesgloseCard(
                titulo = "Gasto de Movilización por Técnico",
                items = porTecnico,
                gastoTotal = gastoTotal
            )

            SeccionDesgloseCard(
                titulo = "Gasto por Vehículo (Empresa vs Particular)",
                items = porVehiculo,
                gastoTotal = gastoTotal
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SeccionDesgloseCard(
    titulo: String,
    items: List<Triple<String, Int, Pair<Int, Int>>>,
    gastoTotal: Int
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            if (items.isEmpty()) {
                Text(
                    text = "Sin traslados registrados aún.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                items.forEach { (nombre, cantidad, stats) ->
                    val (subtotal, kms) = stats
                    val proporcion = if (gastoTotal > 0) (subtotal.toFloat() / gastoTotal.toFloat()).coerceIn(0f, 1f) else 0f
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = nombre,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = Validadores.formatearClp(subtotal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { proporcion },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "$cantidad viaje(s) · $kms km · ${(proporcion * 100).toInt()}% del gasto total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
