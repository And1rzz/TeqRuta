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
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * Pruebas unitarias de TeqRutaViewModel con Kotest StringSpec + MockK + Coroutines Test (Guía 15 DSY1105).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TeqRutaViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(dispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun crearMockRepo(): Pair<TeqRutaRepository, MutableStateFlow<List<Traslado>>> {
        val destinosIniciales = listOf(
            Destino(1L, "Clínica Biobío", "Concepción", 16, 0, -36.7953, -73.0614),
            Destino(2L, "Centro de Diálisis Chillán", "Chillán", 204, 5600, -36.6063, -72.1023)
        )
        val vehiculosIniciales = listOf(
            Vehiculo(1L, "Citroën Berlingo (ABCD-12)", "Empresa", 14.5)
        )
        val viajeBase = Traslado(
            id = 1001L,
            tecnico = "Nicolás Ruiz",
            vehiculo = "Citroën Berlingo (ABCD-12)",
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
        val trasladosFlow = MutableStateFlow(listOf(viajeBase))
        val modoOnlineFlow = MutableStateFlow(true)

        val repo = mockk<TeqRutaRepository>(relaxed = true)
        every { repo.observarTraslados() } returns trasladosFlow
        every { repo.observarDestinos() } returns MutableStateFlow(destinosIniciales)
        every { repo.observarVehiculos() } returns MutableStateFlow(vehiculosIniciales)
        every { repo.observarModoOnline() } returns modoOnlineFlow
        every { repo.observarTarifa() } returns MutableStateFlow(1320)
        every { repo.observarFuenteTarifa() } returns MutableStateFlow("Base")
        every { repo.observarBackendHost() } returns MutableStateFlow("10.0.2.2")
        every { repo.observarSesion() } returns MutableStateFlow(SesionGuardada())
        every { repo.observarIndicadoresCache() } returns MutableStateFlow(IndicadoresEconomicos())

        coEvery { repo.verificarMicroservicios() } returns EstadoMicroservicios(
            usuariosUp = true,
            catalogoUp = true,
            trasladosUp = true,
            hostActual = "10.0.2.2"
        )
        coEvery { repo.consultarIndicadoresExternos() } returns IndicadoresResult(
            indicadores = IndicadoresEconomicos(ufValor = 41000.0, dolarValor = 1000.0, utmValor = 68000.0, esEnVivo = true),
            mensaje = "OK"
        )
        coEvery { repo.consultarClimaDestino(any(), any(), any()) } returns ClimaRuta(
            temperaturaC = 22.0,
            velocidadVientoKmh = 10.0,
            codigoClima = 0,
            descripcion = "Despejado",
            ubicacion = "Concepción",
            esEnVivo = true
        )
        return repo to trasladosFlow
    }

    "inicialización carga catálogos, microservicios activos y traslados simulados" {
        runTest(dispatcher) {
            val (repo, trasladosFlow) = crearMockRepo()
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.cargando.value shouldBe false
            vm.estadoMicroservicios.value.todosActivos shouldBe true
            vm.traslados.value shouldContainExactly trasladosFlow.value
            vm.indicadores.value.esEnVivo shouldBe true
        }
    }

    "iniciarSesion() con datos válidos llama a repository.autenticar y ejecuta callback" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.autenticar(any(), any(), any(), any()) } returns AuthOperationResult(true, true, "OK")
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.onNombreLoginChange("Nicolás Ruiz")
            vm.onCorreoLoginChange("n.ruiz@teqmed.cl")
            vm.onClaveLoginChange("123456")
            vm.onAceptarTerminosChange(true)

            var navego = false
            vm.iniciarSesion { navego = true }
            advanceUntilIdle()

            navego shouldBe true
            coVerify(exactly = 1) { repo.autenticar("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Técnico") }
        }
    }

    "validarYGuardarTraslado() detecta desviación >20% y registra en repositorio" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.registrarTraslado(any(), any()) } answers {
                firstArg<Traslado>() to "Guardado"
            }
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.onNombreLoginChange("Nicolás Ruiz")
            vm.onHoraInicioChange("08:30")
            vm.onHoraFinChange("10:00")
            vm.onKmDeclaradosChange("30") // 30 km vs 16 km oficial -> desviación
            vm.onPeajeChange("1000")

            val ok = vm.validarYGuardarTraslado()
            advanceUntilIdle()

            ok shouldBe true
            coVerify(exactly = 1) {
                repo.registrarTraslado(match { it.tieneDesviacion && it.kmDeclarados == 30 }, any())
            }
        }
    }

    "sincronizarAhora() invoca sincronizarPendientes y verifica salud de microservicios" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.sincronizarPendientes() } returns SyncOperationResult(2, "Sincronizados 2", true)
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.sincronizarAhora()
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.sincronizarPendientes() }
        }
    }

    "consultarIndicadoresExternos() con ajuste actualiza tarifa indexada al dólar" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.actualizarTarifa(any(), any()) } returns "Actualizada"
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.consultarIndicadoresExternos(ajustarTarifaSugerida = true)
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.actualizarTarifa(1320, any()) }
        }
    }
})
