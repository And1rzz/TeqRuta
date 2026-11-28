package com.example.teqruta

import com.example.teqruta.data.SesionGuardada
import com.example.teqruta.data.repository.AuthOperationResult
import com.example.teqruta.data.repository.IndicadoresResult
import com.example.teqruta.data.repository.SyncOperationResult
import com.example.teqruta.data.repository.TeqRutaRepository
import com.example.teqruta.model.ClimaRuta
import com.example.teqruta.model.Destino
import com.example.teqruta.model.EstadoMicroservicios
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TeqRutaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeTeqRutaRepository
    private lateinit var viewModel: TeqRutaViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeTeqRutaRepository()
        viewModel = TeqRutaViewModel(fakeRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun inicializacionCargaCatalogosYVerificaMicroservicios() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.cargando.value)
        assertTrue(viewModel.estadoMicroservicios.value.todosActivos)
        assertEquals(2, fakeRepo.destinosFlow.value.size)
        assertTrue(viewModel.indicadores.value.esEnVivo)
    }

    @Test
    fun iniciarSesionConDatosValidosAutenticaEnRepositorio() = runTest {
        advanceUntilIdle()
        viewModel.onNombreLoginChange("Nicolás Ruiz")
        viewModel.onCorreoLoginChange("n.ruiz@teqmed.cl")
        viewModel.onClaveLoginChange("123456")
        viewModel.onAceptarTerminosChange(true)

        var navego = false
        viewModel.iniciarSesion { navego = true }
        advanceUntilIdle()

        assertTrue(navego)
        assertEquals("n.ruiz@teqmed.cl", fakeRepo.sesionFlow.value.correo)
    }

    @Test
    fun registrarTrasladoOfflineYReconexionSincronizaConBackend() = runTest {
        advanceUntilIdle()
        // Cambiar a offline
        fakeRepo.modoOnlineFlow.value = false
        advanceUntilIdle()

        viewModel.onNombreLoginChange("Nicolás Ruiz")
        viewModel.onHoraInicioChange("08:30")
        viewModel.onHoraFinChange("10:00")
        viewModel.onKmDeclaradosChange("30")
        viewModel.onPeajeChange("1000")

        // Forzar subscripción activa a los StateFlows para reflejar valores del repositorio
        val guardado = viewModel.validarYGuardarTraslado()
        advanceUntilIdle()

        assertTrue(guardado)
        val recienGuardado = fakeRepo.trasladosFlow.value.first()
        assertFalse(recienGuardado.sincronizado)
        assertTrue(recienGuardado.tieneDesviacion) // 30 km vs 16 km oficial (>20%)

        // Simular reconexión -> sincroniza pendientes
        viewModel.sincronizarAhora()
        advanceUntilIdle()

        assertTrue(fakeRepo.trasladosFlow.value.all { it.sincronizado })
    }

    @Test
    fun consultarApiExternaActualizaIndicadoresYTarifaIndexada() = runTest {
        advanceUntilIdle()
        viewModel.consultarIndicadoresExternos(ajustarTarifaSugerida = true)
        advanceUntilIdle()

        assertEquals(41000.0, viewModel.indicadores.value.ufValor, 0.1)
        assertEquals(1320, fakeRepo.tarifaFlow.value) // 1000 * 1.32 = 1320
    }

    @Test
    fun jefaturaPuedeValidarTrasladoConObservacion() = runTest {
        advanceUntilIdle()
        val idExistente = fakeRepo.trasladosFlow.value.first().id
        viewModel.actualizarValidacionTraslado(idExistente, "Validado", "Aprobado por jefatura")
        advanceUntilIdle()

        val actualizado = fakeRepo.trasladosFlow.value.first { it.id == idExistente }
        assertEquals("Validado", actualizado.estadoValidacion)
        assertEquals("Aprobado por jefatura", actualizado.observacionJefatura)
    }
}

private class FakeTeqRutaRepository : TeqRutaRepository {
    val trasladosFlow = MutableStateFlow(
        listOf(
            Traslado(
                id = 1001L,
                tecnico = "Nicolás Ruiz",
                vehiculo = "Citroën Berlingo",
                tipoVehiculo = "Empresa",
                destino = "Clínica Biobío",
                ciudad = "Concepción",
                horaInicio = "08:45",
                horaFin = "10:00",
                kmOficiales = 16,
                kmDeclarados = 17,
                peaje = 0,
                tarifaCombustible = 1320,
                costoCombustible = 1548,
                costoTotal = 1548,
                tieneDesviacion = false,
                ubicacionGps = "Lat: -36.79, Lon: -73.06",
                fotoUri = "",
                sincronizado = true,
                estadoValidacion = "Pendiente"
            )
        )
    )
    val destinosFlow = MutableStateFlow(
        listOf(
            Destino(1L, "Clínica Biobío", "Concepción", 16, 0, -36.7953, -73.0614),
            Destino(2L, "Centro de Diálisis Chillán", "Chillán", 204, 5600, -36.6063, -72.1023)
        )
    )
    val vehiculosFlow = MutableStateFlow(
        listOf(Vehiculo(1L, "Citroën Berlingo (ABCD-12)", "Empresa", 14.5))
    )
    val modoOnlineFlow = MutableStateFlow(true)
    val tarifaFlow = MutableStateFlow(1320)
    val fuenteTarifaFlow = MutableStateFlow("Base")
    val hostFlow = MutableStateFlow("10.0.2.2")
    val sesionFlow = MutableStateFlow(SesionGuardada())
    val indicadoresFlow = MutableStateFlow(IndicadoresEconomicos())

    override fun observarTraslados(): Flow<List<Traslado>> = trasladosFlow
    override fun observarDestinos(): Flow<List<Destino>> = destinosFlow
    override fun observarVehiculos(): Flow<List<Vehiculo>> = vehiculosFlow
    override fun observarModoOnline(): Flow<Boolean> = modoOnlineFlow
    override fun observarTarifa(): Flow<Int> = tarifaFlow
    override fun observarFuenteTarifa(): Flow<String> = fuenteTarifaFlow
    override fun observarBackendHost(): Flow<String> = hostFlow
    override fun observarSesion(): Flow<SesionGuardada> = sesionFlow
    override fun observarIndicadoresCache(): Flow<IndicadoresEconomicos> = indicadoresFlow

    override suspend fun inicializarDatos() {}

    override suspend fun autenticar(nombre: String, correo: String, clave: String, perfil: String): AuthOperationResult {
        sesionFlow.value = SesionGuardada(true, nombre, correo, perfil, "token-test")
        return AuthOperationResult(true, true, "OK")
    }

    override suspend fun actualizarPerfilSesion(nuevoPerfil: String) {
        sesionFlow.update { it.copy(perfil = nuevoPerfil) }
    }

    override suspend fun cerrarSesion() {
        sesionFlow.value = SesionGuardada()
    }

    override suspend fun guardarModoOnline(online: Boolean) {
        modoOnlineFlow.value = online
    }

    override suspend fun guardarBackendHost(host: String) {
        hostFlow.value = host
    }

    override suspend fun verificarMicroservicios(): EstadoMicroservicios =
        EstadoMicroservicios(usuariosUp = true, catalogoUp = true, trasladosUp = true, hostActual = hostFlow.value)

    override suspend fun registrarTraslado(traslado: Traslado, modoOnline: Boolean): Pair<Traslado, String> {
        val guardado = traslado.copy(sincronizado = modoOnline, remoteId = if (modoOnline) 55L else null)
        trasladosFlow.update { listOf(guardado) + it }
        return guardado to "OK"
    }

    override suspend fun sincronizarPendientes(): SyncOperationResult {
        val pendientes = trasladosFlow.value.count { !it.sincronizado }
        trasladosFlow.update { lista -> lista.map { it.copy(sincronizado = true, remoteId = it.remoteId ?: 99L) } }
        return SyncOperationResult(pendientes, "Sincronizados $pendientes", true)
    }

    override suspend fun actualizarValidacion(idLocal: Long, nuevoEstado: String, observacion: String): String {
        trasladosFlow.update { lista ->
            lista.map { if (it.id == idLocal) it.copy(estadoValidacion = nuevoEstado, observacionJefatura = observacion) else it }
        }
        return "Validado"
    }

    override suspend fun eliminarTraslado(idLocal: Long): String {
        trasladosFlow.update { lista -> lista.filterNot { it.id == idLocal } }
        return "Eliminado"
    }

    override suspend fun agregarDestino(destino: Destino): String {
        destinosFlow.update { it + destino.copy(id = (it.size + 1).toLong()) }
        return "Agregado"
    }

    override suspend fun eliminarDestino(destino: Destino): String {
        if (destinosFlow.value.size <= 1) return "Mínimo 1"
        destinosFlow.update { lista -> lista.filterNot { it.id == destino.id } }
        return "Eliminado"
    }

    override suspend fun actualizarTarifa(precio: Int, fuente: String): String {
        tarifaFlow.value = precio
        fuenteTarifaFlow.value = fuente
        return "Tarifa actualizada"
    }

    override suspend fun consultarIndicadoresExternos(): IndicadoresResult {
        val ind = IndicadoresEconomicos(ufValor = 41000.0, dolarValor = 1000.0, utmValor = 68000.0, fechaConsulta = "28/11/2026", fuente = "mindicador.cl", esEnVivo = true)
        indicadoresFlow.value = ind
        return IndicadoresResult(ind, "OK")
    }

    override suspend fun consultarClimaDestino(lat: Double, lon: Double, ubicacion: String): ClimaRuta {
        return ClimaRuta(22.5, 11.0, 0, "Despejado", ubicacion, true)
    }
}
