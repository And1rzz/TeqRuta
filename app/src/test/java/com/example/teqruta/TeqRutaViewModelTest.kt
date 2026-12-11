package com.example.teqruta

import com.example.teqruta.data.SesionGuardada
import com.example.teqruta.data.repository.AuthOperationResult
import com.example.teqruta.data.repository.IndicadoresResult
import com.example.teqruta.data.repository.RecoverOperationResult
import com.example.teqruta.data.repository.SyncOperationResult
import com.example.teqruta.data.repository.TeqRutaRepository
import com.example.teqruta.model.ClimaRuta
import com.example.teqruta.model.ColaboradorResumen
import com.example.teqruta.model.Destino
import com.example.teqruta.model.EstadoMicroservicios
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.navigation.Screen
import com.example.teqruta.viewmodel.TeqRutaViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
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
 * Pruebas unitarias completas de TeqRutaViewModel con Kotest + MockK + Coroutines Test (Guía 15 + IE 3.2.1 EFT).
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
            Vehiculo(1L, "Citroën Berlingo (ABCD-12)", "Empresa", 14.5),
            Vehiculo(2L, "Chevrolet Sail (JKLM-56)", "Particular", 12.5)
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
        every { repo.observarSesion() } returns MutableStateFlow(
            SesionGuardada(activa = true, usuarioId = 1L, nombre = "Nicolás Ruiz", correo = "n.ruiz@teqmed.cl", perfil = "Técnico")
        )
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

    "inicialización carga catálogos, sesión previa, microservicios activos y traslados simulados" {
        runTest(dispatcher) {
            val (repo, trasladosFlow) = crearMockRepo()
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.cargando.value shouldBe false
            vm.estadoMicroservicios.value.todosActivos shouldBe true
            vm.traslados.value shouldContainExactly trasladosFlow.value
            vm.indicadores.value.esEnVivo shouldBe true
            vm.perfilState.value.correo shouldBe "n.ruiz@teqmed.cl"
        }
    }

    "iniciarSesion() con datos válidos autentica y con fallo muestra errorGeneral" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            val ses = SesionGuardada(true, 1L, "Nicolás Ruiz", "n.ruiz@teqmed.cl", "Técnico")
            coEvery { repo.autenticar(any(), any(), any(), any()) } returns AuthOperationResult(true, true, "OK", ses)
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.autocompletarDemoPorRol(RolTeqmed.Tecnico)
            var navego = false
            vm.iniciarSesion { navego = true }
            advanceUntilIdle()

            navego shouldBe true
            coVerify(exactly = 1) { repo.autenticar("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Técnico") }

            // Fallo de contraseña
            coEvery { repo.autenticar(any(), any(), any(), any()) } returns AuthOperationResult(false, true, "Clave mala")
            vm.iniciarSesion {}
            advanceUntilIdle()
            vm.errorLoginGeneral.value shouldBe "Clave mala"

            // Autocompletar de los 4 roles
            RolTeqmed.todos.forEach { rol ->
                vm.autocompletarDemoPorRol(rol)
                vm.obtenerRolActual() shouldBe rol
            }
        }
    }

    "registrarNuevoUsuario() valida campos y registra cuenta nueva en repositorio" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            val ses = SesionGuardada(true, 9L, "Sofía Vega", "s.vega@teqmed.cl", "Finanzas")
            coEvery { repo.registrarUsuario(any(), any(), any(), any(), any(), any()) } returns AuthOperationResult(true, true, "Creada", ses)
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            // Inválido primero
            vm.registrarNuevoUsuario {} shouldBe false

            vm.onNombreRegistroChange("Sofía Vega")
            vm.onCorreoRegistroChange("s.vega@teqmed.cl")
            vm.onTelefonoRegistroChange("+56 9 7777 6666")
            vm.onCargoRegistroChange("Analista Contable")
            vm.onPerfilRegistroChange(RolTeqmed.Finanzas)
            vm.onClaveRegistroChange("clave123")
            vm.onConfirmarClaveRegistroChange("clave123")
            vm.onTerminosRegistroChange(true)

            var exito = false
            vm.registrarNuevoUsuario { exito = true } shouldBe true
            advanceUntilIdle()

            exito shouldBe true
            vm.obtenerRolActual() shouldBe RolTeqmed.Finanzas
        }
    }

    "recuperación de contraseña en 2 pasos solicita código y confirma restablecimiento" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.solicitarRecuperacionClave("n.ruiz@teqmed.cl") } returns RecoverOperationResult(true, "654321", "Código emitido")
            coEvery { repo.confirmarRecuperacionClave("n.ruiz@teqmed.cl", "654321", "nueva123") } returns RecoverOperationResult(true, null, "Restablecida")

            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.solicitarCodigoRecuperacion() shouldBe false
            vm.onCorreoRecuperarChange("n.ruiz@teqmed.cl")
            vm.solicitarCodigoRecuperacion() shouldBe true
            advanceUntilIdle()

            vm.recuperarState.value.codigoSolicitado shouldBe true
            vm.recuperarState.value.codigo shouldBe "654321"

            vm.onCodigoRecuperarChange("654321")
            vm.onNuevaClaveRecuperarChange("nueva123")
            vm.onConfirmarClaveRecuperarChange("nueva123")

            var volvio = false
            vm.confirmarRecuperacion { volvio = true } shouldBe true
            advanceUntilIdle()

            volvio shouldBe true
            vm.recuperarState.value.codigoSolicitado shouldBe false
        }
    }

    "guardarCambiosPerfil() y gestión de colaboradores respetan privilegios del rol" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            val sesActualizada = SesionGuardada(true, 1L, "Nicolás Andrés", "n.ruiz@teqmed.cl", "Administrador", "+56912345678", "Admin", "content://foto")
            coEvery { repo.actualizarPerfilUsuario(any(), any(), any(), any(), any(), any()) } returns AuthOperationResult(true, true, "OK", sesActualizada)
            coEvery { repo.listarColaboradores() } returns listOf(
                ColaboradorResumen(1L, "Nicolás", "n.ruiz@teqmed.cl", "Administrador"),
                ColaboradorResumen(2L, "Camila", "c.soto@teqmed.cl", "Jefe Técnico")
            )
            coEvery { repo.cambiarRolColaborador(2L, "Finanzas") } returns "Actualizado"

            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            vm.onNombrePerfilChange("Nicolás Andrés")
            vm.onTelefonoPerfilChange("+56912345678")
            vm.onCargoPerfilChange("Admin")
            vm.onFotoPerfilCapturada("content://foto")
            vm.onNuevaClavePerfilChange("clave999")
            vm.onConfirmarNuevaClavePerfilChange("clave999")

            vm.guardarCambiosPerfil() shouldBe true
            advanceUntilIdle()
            vm.loginState.value.nombre shouldBe "Nicolás Andrés"

            // Rol Administrador lista y cambia rol de colaboradores
            vm.onPerfilChange(RolTeqmed.Administrador.nombreOficial)
            advanceUntilIdle()
            vm.colaboradores.value shouldHaveSize 2

            vm.cambiarRolColaborador(2L, RolTeqmed.Finanzas)
            advanceUntilIdle()
            coVerify(exactly = 1) { repo.cambiarRolColaborador(2L, "Finanzas") }
        }
    }

    "validarYGuardarTraslado() detecta desviación >20%, respeta rol Finanzas y aplica polimorfismo" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.registrarTraslado(any(), any()) } answers { firstArg<Traslado>() to "Guardado" }
            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            // Finanzas no puede registrar traslados
            vm.onPerfilChange(RolTeqmed.Finanzas.nombreOficial)
            vm.validarYGuardarTraslado() shouldBe false

            // Técnico sí puede
            vm.onPerfilChange(RolTeqmed.Tecnico.nombreOficial)
            vm.onDestinoSeleccionado(0)
            vm.onVehiculoSeleccionado(1) // Particular
            vm.onHoraInicioChange("08:30")
            vm.onHoraFinChange("10:00")
            vm.onKmDeclaradosChange("30") // 30 km vs 16 km oficial -> desviación
            vm.onPeajeChange("1000")
            vm.onUbicacionCapturada("Lat: -36.8, Lon: -73.0", -36.8, -73.0)
            vm.onFotoCapturada("file:///foto.jpg")

            val ok = vm.validarYGuardarTraslado()
            advanceUntilIdle()

            ok shouldBe true
            coVerify(exactly = 1) {
                repo.registrarTraslado(match { it.tieneDesviacion && it.kmDeclarados == 30 && it.tipoVehiculo == "Particular" }, any())
            }
        }
    }

    "acciones de jefatura, administrador, conectividad y navegación operan según privilegios" {
        runTest(dispatcher) {
            val (repo, _) = crearMockRepo()
            coEvery { repo.sincronizarPendientes() } returns SyncOperationResult(2, "Sincronizados 2", true)
            coEvery { repo.actualizarTarifa(any(), any()) } returns "Actualizada"
            coEvery { repo.agregarDestino(any()) } returns "Agregado"
            coEvery { repo.eliminarDestino(any()) } returns "Eliminado"
            coEvery { repo.actualizarValidacion(any(), any(), any()) } returns "Validado"
            coEvery { repo.eliminarTraslado(any()) } returns "Eliminado"

            val vm = TeqRutaViewModel(repo)
            advanceUntilIdle()

            // Técnico no puede cambiar tarifa ni validar ni eliminar
            vm.guardarTarifaManual("1400") shouldNotBe null
            vm.agregarDestino("Hospital", "Talcahuano", "20", "0") shouldBe false
            vm.actualizarValidacionTraslado(1001L, "Validado", "Obs")
            vm.eliminarTraslado(1001L)
            advanceUntilIdle()
            coVerify(exactly = 0) { repo.actualizarValidacion(any(), any(), any()) }
            coVerify(exactly = 0) { repo.eliminarTraslado(any()) }

            // Administrador tiene todos los permisos
            vm.onPerfilChange(RolTeqmed.Administrador.nombreOficial)
            vm.guardarTarifaManual("1400") shouldBe null
            vm.agregarDestino("Hospital Higueras", "Talcahuano", "28", "0") shouldBe true
            vm.eliminarDestino(Destino(1L, "Clínica Biobío", "Concepción", 16, 0))
            vm.actualizarValidacionTraslado(1001L, "Validado", "Aprobado")
            vm.eliminarTraslado(1001L)
            vm.alternarModoConexion()
            vm.sincronizarAhora()
            vm.actualizarBackendHost("192.168.1.50")
            vm.consultarIndicadoresExternos(ajustarTarifaSugerida = true)
            vm.navigateTo(Screen.Perfil)
            vm.navigateBack()
            vm.navigateUp()
            vm.cerrarSesion {}
            advanceUntilIdle()

            coVerify(atLeast = 1) { repo.sincronizarPendientes() }
            coVerify(atLeast = 1) { repo.actualizarTarifa(1400, any()) }
            coVerify(exactly = 1) { repo.agregarDestino(any()) }
            coVerify(exactly = 1) { repo.actualizarValidacion(1001L, "Validado", "Aprobado") }
            coVerify(exactly = 1) { repo.eliminarTraslado(1001L) }
            coVerify(exactly = 1) { repo.cerrarSesion() }
        }
    }
})
