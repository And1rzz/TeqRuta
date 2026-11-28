package com.example.teqruta.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.teqruta.model.Traslado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Persistencia local con DataStore para operar hasta 8+ horas sin conexión en terreno
val Context.dataStore by preferencesDataStore(name = "preferencias_teqruta")

class TeqRutaDataStore(private val context: Context) {

    private val MODO_ONLINE = booleanPreferencesKey(name = "modo_online")
    private val TARIFA_COMBUSTIBLE = intPreferencesKey(name = "tarifa_combustible")
    private val LISTA_TRASLADOS = stringPreferencesKey(name = "lista_traslados")

    // Guardar estado de conectividad (Online / Modo Sin Conexión en Terreno)
    suspend fun guardarModoOnline(conectado: Boolean) {
        context.dataStore.edit { preferencias ->
            preferencias[MODO_ONLINE] = conectado
        }
    }

    fun obtenerModoOnline(): Flow<Boolean?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[MODO_ONLINE]
        }
    }

    // Guardar tarifa centralizada de combustible ($ por litro)
    suspend fun guardarTarifaCombustible(precioLitro: Int) {
        context.dataStore.edit { preferencias ->
            preferencias[TARIFA_COMBUSTIBLE] = precioLitro
        }
    }

    fun obtenerTarifaCombustible(): Flow<Int?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[TARIFA_COMBUSTIBLE]
        }
    }

    // Guardar todos los traslados localmente en el teléfono (evita pérdida de datos sin señal)
    suspend fun guardarTraslados(traslados: List<Traslado>) {
        val textoSerializado = traslados.joinToString("\n") { it.aLineaTexto() }
        context.dataStore.edit { preferencias ->
            preferencias[LISTA_TRASLADOS] = textoSerializado
        }
    }

    fun obtenerTraslados(): Flow<List<Traslado>?> {
        return context.dataStore.data.map { preferencias ->
            val texto = preferencias[LISTA_TRASLADOS]
            if (texto == null) {
                null
            } else if (texto.isBlank()) {
                emptyList()
            } else {
                texto.lines().mapNotNull { Traslado.desdeLineaTexto(it) }
            }
        }
    }
}
