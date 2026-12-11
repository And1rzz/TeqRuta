package com.example.teqruta.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.teqruta.model.IndicadoresEconomicos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore de preferencias de sesión, perfil local, conectividad, tarifas e indicadores en caché
val Context.dataStore by preferencesDataStore(name = "preferencias_teqruta_v2")

data class SesionGuardada(
    val activa: Boolean = false,
    val usuarioId: Long? = null,
    val nombre: String = "",
    val correo: String = "",
    val perfil: String = "Técnico",
    val telefono: String = "",
    val cargo: String = "",
    val fotoPerfilUri: String = "",
    val token: String = ""
)

class TeqRutaDataStore(private val context: Context) {

    private val MODO_ONLINE = booleanPreferencesKey("modo_online")
    private val TARIFA_COMBUSTIBLE = intPreferencesKey("tarifa_combustible")
    private val FUENTE_TARIFA = stringPreferencesKey("fuente_tarifa")
    private val BACKEND_HOST = stringPreferencesKey("backend_host")

    // Sesión y perfil persistente
    private val SESION_ACTIVA = booleanPreferencesKey("sesion_activa")
    private val USUARIO_ID = longPreferencesKey("usuario_id")
    private val USUARIO_NOMBRE = stringPreferencesKey("usuario_nombre")
    private val USUARIO_CORREO = stringPreferencesKey("usuario_correo")
    private val USUARIO_PERFIL = stringPreferencesKey("usuario_perfil")
    private val USUARIO_TELEFONO = stringPreferencesKey("usuario_telefono")
    private val USUARIO_CARGO = stringPreferencesKey("usuario_cargo")
    private val USUARIO_FOTO_PERFIL = stringPreferencesKey("usuario_foto_perfil")
    private val USUARIO_TOKEN = stringPreferencesKey("usuario_token")

    // Caché offline de indicadores económicos (mindicador.cl)
    private val UF_VALOR = doublePreferencesKey("uf_valor")
    private val DOLAR_VALOR = doublePreferencesKey("dolar_valor")
    private val UTM_VALOR = doublePreferencesKey("utm_valor")
    private val INDICADORES_FECHA = stringPreferencesKey("indicadores_fecha")

    suspend fun guardarModoOnline(conectado: Boolean) {
        context.dataStore.edit { it[MODO_ONLINE] = conectado }
    }

    fun obtenerModoOnline(): Flow<Boolean> {
        return context.dataStore.data.map { it[MODO_ONLINE] ?: true }
    }

    suspend fun guardarTarifaCombustible(precioLitro: Int, fuente: String) {
        context.dataStore.edit {
            it[TARIFA_COMBUSTIBLE] = precioLitro
            it[FUENTE_TARIFA] = fuente
        }
    }

    fun obtenerTarifaCombustible(): Flow<Int> {
        return context.dataStore.data.map { it[TARIFA_COMBUSTIBLE] ?: 1320 }
    }

    fun obtenerFuenteTarifa(): Flow<String> {
        return context.dataStore.data.map { it[FUENTE_TARIFA] ?: "Tarifa Base TEQMED Biobío" }
    }

    suspend fun guardarBackendHost(host: String) {
        context.dataStore.edit { it[BACKEND_HOST] = host.trim() }
    }

    fun obtenerBackendHost(): Flow<String> {
        return context.dataStore.data.map { it[BACKEND_HOST] ?: "10.0.2.2" }
    }

    suspend fun guardarSesion(sesion: SesionGuardada) {
        context.dataStore.edit {
            it[SESION_ACTIVA] = sesion.activa
            if (sesion.usuarioId != null) {
                it[USUARIO_ID] = sesion.usuarioId
            } else {
                it.remove(USUARIO_ID)
            }
            it[USUARIO_NOMBRE] = sesion.nombre
            it[USUARIO_CORREO] = sesion.correo
            it[USUARIO_PERFIL] = sesion.perfil
            it[USUARIO_TELEFONO] = sesion.telefono
            it[USUARIO_CARGO] = sesion.cargo
            it[USUARIO_FOTO_PERFIL] = sesion.fotoPerfilUri
            it[USUARIO_TOKEN] = sesion.token
        }
    }

    suspend fun limpiarSesion() {
        context.dataStore.edit {
            it[SESION_ACTIVA] = false
            it[USUARIO_TOKEN] = ""
        }
    }

    fun obtenerSesion(): Flow<SesionGuardada> {
        return context.dataStore.data.map { prefs ->
            SesionGuardada(
                activa = prefs[SESION_ACTIVA] ?: false,
                usuarioId = prefs[USUARIO_ID],
                nombre = prefs[USUARIO_NOMBRE] ?: "",
                correo = prefs[USUARIO_CORREO] ?: "",
                perfil = prefs[USUARIO_PERFIL] ?: "Técnico",
                telefono = prefs[USUARIO_TELEFONO] ?: "",
                cargo = prefs[USUARIO_CARGO] ?: "",
                fotoPerfilUri = prefs[USUARIO_FOTO_PERFIL] ?: "",
                token = prefs[USUARIO_TOKEN] ?: ""
            )
        }
    }

    suspend fun guardarIndicadores(ind: IndicadoresEconomicos) {
        context.dataStore.edit {
            it[UF_VALOR] = ind.ufValor
            it[DOLAR_VALOR] = ind.dolarValor
            it[UTM_VALOR] = ind.utmValor
            it[INDICADORES_FECHA] = ind.fechaConsulta
        }
    }

    fun obtenerIndicadoresCache(): Flow<IndicadoresEconomicos> {
        return context.dataStore.data.map { prefs ->
            IndicadoresEconomicos(
                ufValor = prefs[UF_VALOR] ?: 38500.0,
                dolarValor = prefs[DOLAR_VALOR] ?: 950.0,
                utmValor = prefs[UTM_VALOR] ?: 67294.0,
                fechaConsulta = prefs[INDICADORES_FECHA] ?: "Referencia local",
                fuente = if (prefs[INDICADORES_FECHA] != null) "mindicador.cl (Caché)" else "Valor referencial",
                esEnVivo = false
            )
        }
    }
}
