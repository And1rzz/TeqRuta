package com.example.teqruta

import com.example.teqruta.data.SesionGuardada
import com.example.teqruta.data.TeqRutaDataStore
import com.example.teqruta.data.local.DestinoDao
import com.example.teqruta.data.local.TrasladoDao
import com.example.teqruta.data.local.VehiculoDao
import com.example.teqruta.data.local.toEntity
import com.example.teqruta.data.remote.AuthResponseDto
import com.example.teqruta.data.remote.CatalogoApiService
import com.example.teqruta.data.remote.DestinoDto
import com.example.teqruta.data.remote.HealthResponseDto
import com.example.teqruta.data.remote.MindicadorApiService
import com.example.teqruta.data.remote.MindicadorItemDto
import com.example.teqruta.data.remote.MindicadorResponseDto
import com.example.teqruta.data.remote.OpenMeteoApiService
import com.example.teqruta.data.remote.OpenMeteoCurrentDto
import com.example.teqruta.data.remote.OpenMeteoResponseDto
import com.example.teqruta.data.remote.RecoverResponseDto
import com.example.teqruta.data.remote.TarifaDto
import com.example.teqruta.data.remote.TrasladoResponseDto
import com.example.teqruta.data.remote.TrasladosApiService
import com.example.teqruta.data.remote.UsuarioResumenDto
import com.example.teqruta.data.remote.UsuariosApiService
import com.example.teqruta.data.remote.VehiculoDto
import com.example.teqruta.data.repository.TeqRutaRepositoryImpl
import com.example.teqruta.model.Destino
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.Traslado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Pruebas unitarias exhaustivas de TeqRutaRepositoryImpl con Kotest + MockK (Guía 15 + IE 3.2.1 EFT).
 */
class TeqRutaRepositoryTest : StringSpec({

    fun crearViajeDemo(id: Long = 777L, remoteId: Long? = null) = Traslado(
        id = id,
        remoteId = remoteId,
        tecnico = "Nicolás Ruiz",
        vehiculo = "Citroën Berlingo",
        tipoVehiculo = "Empresa",
        destino = "Clínica Biobío",
        ciudad = "Concepción",
        horaInicio = "09:00",
        horaFin = "10:30",
        kmOficiales = 16,
        kmDeclarados = 18,
        peaje = 0,
        tarifaCombustible = 1320,
        costoCombustible = 1639,
        costoTotal = 1639,
        tieneDesviacion = false,
        ubicacionGps = "Lat: -36.79, Lon: -73.06",
        fotoUri = "",
        sincronizado = false,
        estadoValidacion = "Pendiente"
    )

    fun crearRepo(
        trasladoDao: TrasladoDao = mockk(relaxed = true),
        destinoDao: DestinoDao = mockk(relaxed = true),
        vehiculoDao: VehiculoDao = mockk(relaxed = true),
        dataStore: TeqRutaDataStore = mockk(relaxed = true),
        mindicadorApi: MindicadorApiService = mockk(relaxed = true),
        openMeteoApi: OpenMeteoApiService = mockk(relaxed = true),
        usuariosApi: UsuariosApiService = mockk(relaxed = true),
        catalogoApi: CatalogoApiService = mockk(relaxed = true),
        trasladosApi: TrasladosApiService = mockk(relaxed = true)
    ): TeqRutaRepositoryImpl {
        every { dataStore.obtenerModoOnline() } returns flowOf(true)
        every { dataStore.obtenerBackendHost() } returns flowOf("10.0.2.2")
        every { dataStore.obtenerTarifaCombustible() } returns flowOf(1320)
        every { dataStore.obtenerFuenteTarifa() } returns flowOf("Base")
        every { dataStore.obtenerSesion() } returns flowOf(
            SesionGuardada(activa = true, usuarioId = 1L, nombre = "Nicolás Ruiz", correo = "n.ruiz@teqmed.cl", perfil = "Técnico")
        )
        every { dataStore.obtenerIndicadoresCache() } returns flowOf(
            IndicadoresEconomicos(ufValor = 39000.0, dolarValor = 960.0, esEnVivo = false)
        )
        return TeqRutaRepositoryImpl(
            trasladoDao = trasladoDao,
            destinoDao = destinoDao,
            vehiculoDao = vehiculoDao,
            dataStore = dataStore,
            mindicadorApi = mindicadorApi,
            openMeteoApi = openMeteoApi,
            usuariosApiFactory = { usuariosApi },
            catalogoApiFactory = { catalogoApi },
            trasladosApiFactory = { trasladosApi }
        )
    }

    "inicializarDatos() siembra Room vacío y refresca desde microservicios si está online" {
        val trasladoDao = mockk<TrasladoDao>(relaxed = true)
        val destinoDao = mockk<DestinoDao>(relaxed = true)
        val vehiculoDao = mockk<VehiculoDao>(relaxed = true)
        val catalogoApi = mockk<CatalogoApiService>()
        val trasladosApi = mockk<TrasladosApiService>()

        coEvery { destinoDao.contar() } returns 0
        coEvery { vehiculoDao.contar() } returns 0
        coEvery { trasladoDao.contar() } returns 0
        coEvery { trasladoDao.obtenerTodos() } returns emptyList()
        coEvery { catalogoApi.listarDestinos() } returns listOf(DestinoDto(1L, "Clínica Biobío", "Concepción", 16, 0))
        coEvery { catalogoApi.listarVehiculos() } returns listOf(VehiculoDto(1L, "Berlingo", "Empresa", 14.5))
        coEvery { catalogoApi.obtenerTarifa() } returns TarifaDto(1L, 1340, "ms-catalogo")
        coEvery { trasladosApi.listarTraslados() } returns listOf(
            TrasladoResponseDto(10L, 1001L, "Nicolás", "Berlingo", "Empresa", "Clínica", "Concepción", "08:00", "09:00", 16, 17, 0, 1340, 14.5, 1571, 1571, false)
        )

        val repo = crearRepo(
            trasladoDao = trasladoDao,
            destinoDao = destinoDao,
            vehiculoDao = vehiculoDao,
            catalogoApi = catalogoApi,
            trasladosApi = trasladosApi
        )

        runTest {
            repo.inicializarDatos()
            coVerify(atLeast = 1) { destinoDao.insertarTodos(any()) }
            coVerify(atLeast = 1) { vehiculoDao.insertarTodos(any()) }
            coVerify(atLeast = 1) { trasladoDao.insertarTodos(any()) }
        }
    }

    "autenticar() online exitoso guarda sesión remota y rechaza HTTP 401 con CredencialesInvalidas" {
        val usuariosApi = mockk<UsuariosApiService>()
        val dataStore = mockk<TeqRutaDataStore>(relaxed = true)
        val repo = crearRepo(dataStore = dataStore, usuariosApi = usuariosApi)

        coEvery { usuariosApi.login(any()) } returns Response.success(
            AuthResponseDto(1L, "Nicolás Ruiz", "n.ruiz@teqmed.cl", "Finanzas", "+569", "Analista", "", "tok", true, "Autenticado")
        )

        runTest {
            val ok = repo.autenticar("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Finanzas")
            ok.exitoso shouldBe true
            ok.remoto shouldBe true
            ok.sesion?.perfil shouldBe "Finanzas"
            coVerify(atLeast = 1) { dataStore.guardarSesion(any()) }

            coEvery { usuariosApi.login(any()) } returns Response.error(
                401, "Unauthorized".toResponseBody("text/plain".toMediaType())
            )
            val err401 = repo.autenticar("Nicolás Ruiz", "n.ruiz@teqmed.cl", "mala", "Técnico")
            err401.exitoso shouldBe false
            err401.mensaje shouldContain "Contraseña incorrecta"

            coEvery { usuariosApi.login(any()) } throws SocketTimeoutException("Timeout")
            val fallback = repo.autenticar("Nicolás Ruiz", "n.ruiz@teqmed.cl", "123456", "Técnico")
            fallback.exitoso shouldBe true
            fallback.remoto shouldBe false
        }
    }

    "registrarUsuario() maneja éxito 201, conflicto 409 y fallback offline por IOException" {
        val usuariosApi = mockk<UsuariosApiService>()
        val repo = crearRepo(usuariosApi = usuariosApi)

        runTest {
            coEvery { usuariosApi.register(any()) } returns Response.success(
                AuthResponseDto(5L, "Ana", "ana@teqmed.cl", "Administrador", "+569", "Admin", "", "tok", true, "Creada")
            )
            val ok = repo.registrarUsuario("Ana", "ana@teqmed.cl", "123456", "Administrador", "+569", "Admin")
            ok.exitoso shouldBe true
            ok.remoto shouldBe true

            coEvery { usuariosApi.register(any()) } returns Response.error(
                409, "Conflict".toResponseBody("text/plain".toMediaType())
            )
            val dup = repo.registrarUsuario("Ana", "ana@teqmed.cl", "123456", "Administrador", "", "")
            dup.exitoso shouldBe false
            dup.mensaje shouldContain "Ya existe"

            coEvery { usuariosApi.register(any()) } throws IOException("Sin red")
            val off = repo.registrarUsuario("Ana", "ana@teqmed.cl", "123456", "Técnico", "", "")
            off.exitoso shouldBe true
            off.remoto shouldBe false
        }
    }

    "recuperación de contraseña solicita código, maneja 404/400/IOException y confirma cambio" {
        val usuariosApi = mockk<UsuariosApiService>()
        val repo = crearRepo(usuariosApi = usuariosApi)

        runTest {
            coEvery { usuariosApi.solicitarRecuperacion(any()) } returns Response.success(
                RecoverResponseDto(true, "654321", "Código enviado")
            )
            val sol = repo.solicitarRecuperacionClave("n.ruiz@teqmed.cl")
            sol.exitoso shouldBe true
            sol.codigoDemo shouldBe "654321"

            coEvery { usuariosApi.solicitarRecuperacion(any()) } returns Response.error(
                404, "Not found".toResponseBody("text/plain".toMediaType())
            )
            repo.solicitarRecuperacionClave("noexiste@teqmed.cl").exitoso shouldBe false

            coEvery { usuariosApi.solicitarRecuperacion(any()) } throws IOException("Sin red")
            repo.solicitarRecuperacionClave("n.ruiz@teqmed.cl").exitoso shouldBe false

            coEvery { usuariosApi.confirmarRecuperacion(any()) } returns Response.success(
                RecoverResponseDto(true, null, "Restablecida")
            )
            repo.confirmarRecuperacionClave("n.ruiz@teqmed.cl", "654321", "nueva123").exitoso shouldBe true

            coEvery { usuariosApi.confirmarRecuperacion(any()) } returns Response.error(
                400, "Bad code".toResponseBody("text/plain".toMediaType())
            )
            val bad = repo.confirmarRecuperacionClave("n.ruiz@teqmed.cl", "000000", "nueva123")
            bad.exitoso shouldBe false
            bad.mensaje shouldContain "incorrecto"
        }
    }

    "actualizarPerfilUsuario(), listarColaboradores() y cambiarRolColaborador() operan con ms-usuarios" {
        val usuariosApi = mockk<UsuariosApiService>()
        val repo = crearRepo(usuariosApi = usuariosApi)

        runTest {
            coEvery { usuariosApi.actualizarUsuario(1L, any()) } returns Response.success(
                UsuarioResumenDto(1L, "Nicolás Editado", "n.ruiz@teqmed.cl", "Jefe Técnico", "+5698888", "Jefe", "", true)
            )
            val upd = repo.actualizarPerfilUsuario("Nicolás Editado", "+5698888", "Jefe", "Jefe Técnico", "", null)
            upd.exitoso shouldBe true
            upd.remoto shouldBe true

            coEvery { usuariosApi.listarUsuarios() } returns listOf(
                UsuarioResumenDto(1L, "Nicolás", "n.ruiz@teqmed.cl", "Técnico"),
                UsuarioResumenDto(2L, "Camila", "c.soto@teqmed.cl", "Jefe Técnico")
            )
            repo.listarColaboradores() shouldHaveSize 2

            coEvery { usuariosApi.cambiarPerfil(2L, any()) } returns Response.success(
                UsuarioResumenDto(2L, "Camila", "c.soto@teqmed.cl", "Administrador")
            )
            repo.cambiarRolColaborador(2L, "Administrador") shouldContain "Administrador"
        }
    }

    "verificarMicroservicios() reporta estado real de los 3 servicios" {
        val usuariosApi = mockk<UsuariosApiService>()
        val catalogoApi = mockk<CatalogoApiService>()
        val trasladosApi = mockk<TrasladosApiService>()
        coEvery { usuariosApi.health() } returns HealthResponseDto("ms-usuarios", "UP")
        coEvery { catalogoApi.health() } returns HealthResponseDto("ms-catalogo", "UP")
        coEvery { trasladosApi.health() } throws IOException("Down")

        val repo = crearRepo(usuariosApi = usuariosApi, catalogoApi = catalogoApi, trasladosApi = trasladosApi)
        runTest {
            val estado = repo.verificarMicroservicios()
            estado.usuariosUp shouldBe true
            estado.catalogoUp shouldBe true
            estado.trasladosUp shouldBe false
            estado.activosCount shouldBe 2
        }
    }

    "registrarTraslado(), sincronizarPendientes(), actualizarValidacion() y eliminarTraslado()" {
        val trasladoDao = mockk<TrasladoDao>(relaxed = true)
        val trasladosApi = mockk<TrasladosApiService>()
        val catalogoApi = mockk<CatalogoApiService>(relaxed = true)
        val viaje = crearViajeDemo(id = 777L)
        val repo = crearRepo(trasladoDao = trasladoDao, catalogoApi = catalogoApi, trasladosApi = trasladosApi)

        runTest {
            // Offline
            val (off, _) = repo.registrarTraslado(viaje, modoOnline = false)
            off.sincronizado shouldBe false

            // Online exitoso
            coEvery { trasladosApi.registrarTraslado(any()) } returns TrasladoResponseDto(
                55L, 777L, viaje.tecnico, viaje.vehiculo, viaje.tipoVehiculo, viaje.destino, viaje.ciudad,
                viaje.horaInicio, viaje.horaFin, viaje.kmOficiales, viaje.kmDeclarados, viaje.peaje,
                viaje.tarifaCombustible, 14.5, viaje.costoCombustible, viaje.costoTotal, false
            )
            val (on, msgOn) = repo.registrarTraslado(viaje, modoOnline = true)
            on.sincronizado shouldBe true
            on.remoteId shouldBe 55L
            msgOn shouldContain "Spring Boot"

            // Online con timeout -> queda en Room
            coEvery { trasladosApi.registrarTraslado(any()) } throws SocketTimeoutException("Timeout")
            val (pend, msgPend) = repo.registrarTraslado(viaje, modoOnline = true)
            pend.sincronizado shouldBe false
            msgPend shouldContain "tiempo agotado"

            // Sincronización batch
            coEvery { trasladoDao.obtenerNoSincronizados() } returns listOf(viaje.toEntity())
            coEvery { trasladosApi.sincronizarLote(any()) } returns listOf(
                TrasladoResponseDto(88L, 777L, viaje.tecnico, viaje.vehiculo, viaje.tipoVehiculo, viaje.destino, viaje.ciudad,
                    viaje.horaInicio, viaje.horaFin, 16, 18, 0, 1320, 14.5, 1639, 1639, false)
            )
            coEvery { trasladosApi.listarTraslados() } returns emptyList()
            coEvery { catalogoApi.listarDestinos() } returns emptyList()
            coEvery { catalogoApi.listarVehiculos() } returns emptyList()
            coEvery { catalogoApi.obtenerTarifa() } returns TarifaDto(1L, 1320, "Base")

            val syncOk = repo.sincronizarPendientes()
            syncOk.exitoRemoto shouldBe true
            syncOk.sincronizados shouldBe 1

            // Validación y eliminación remotas
            coEvery { trasladoDao.obtenerPorId(777L) } returns viaje.copy(remoteId = 88L).toEntity()
            coEvery { trasladosApi.actualizarValidacion(88L, any()) } returns TrasladoResponseDto(
                88L, 777L, viaje.tecnico, viaje.vehiculo, viaje.tipoVehiculo, viaje.destino, viaje.ciudad,
                viaje.horaInicio, viaje.horaFin, 16, 18, 0, 1320, 14.5, 1639, 1639, false, estadoValidacion = "Validado"
            )
            repo.actualizarValidacion(777L, "Validado", "Aprobado") shouldContain "Spring Boot"

            coEvery { trasladosApi.eliminarTraslado(88L) } returns Response.success(Unit)
            repo.eliminarTraslado(777L) shouldContain "remotamente"
        }
    }

    "agregarDestino(), eliminarDestino() con regla de negocio y actualizarTarifa()" {
        val destinoDao = mockk<DestinoDao>(relaxed = true)
        val catalogoApi = mockk<CatalogoApiService>()
        val repo = crearRepo(destinoDao = destinoDao, catalogoApi = catalogoApi)
        val d = Destino(10L, "Hospital Higueras", "Talcahuano", 28, 0)

        runTest {
            coEvery { catalogoApi.crearDestino(any()) } returns DestinoDto(10L, d.nombre, d.ciudad, 28, 0)
            repo.agregarDestino(d) shouldContain "ms-catalogo"

            // Protege último destino lanzando ReglaNegocioException internamente
            coEvery { destinoDao.contar() } returns 1
            repo.eliminarDestino(d) shouldContain "al menos 1"

            coEvery { destinoDao.contar() } returns 3
            coEvery { catalogoApi.eliminarDestino(10L) } returns Response.success(Unit)
            repo.eliminarDestino(d) shouldContain "eliminado"

            coEvery { catalogoApi.actualizarTarifa(any()) } returns TarifaDto(1L, 1380, "Manual")
            repo.actualizarTarifa(1380, "Manual") shouldContain "ms-catalogo"
        }
    }

    "consultarIndicadoresExternos() y consultarClimaDestino() manejan éxito en vivo y fallback por fallo de red" {
        val dataStore = mockk<TeqRutaDataStore>(relaxed = true)
        val mockMindicador = mockk<MindicadorApiService>()
        val mockOpenMeteo = mockk<OpenMeteoApiService>()
        val repo = crearRepo(dataStore = dataStore, mindicadorApi = mockMindicador, openMeteoApi = mockOpenMeteo)

        runTest {
            coEvery { mockMindicador.obtenerIndicadores() } returns MindicadorResponseDto(
                fecha = "2026-12-11",
                uf = MindicadorItemDto("uf", "UF", 41426.11),
                dolar = MindicadorItemDto("dolar", "Dólar", 1037.91),
                utm = MindicadorItemDto("utm", "UTM", 69000.0)
            )
            val vivo = repo.consultarIndicadoresExternos()
            vivo.indicadores.esEnVivo shouldBe true
            vivo.indicadores.ufValor shouldBe 41426.11

            coEvery { mockMindicador.obtenerIndicadores() } throws IOException("Sin red")
            val cache = repo.consultarIndicadoresExternos()
            cache.indicadores.esEnVivo shouldBe false
            cache.indicadores.ufValor shouldBe 39000.0

            coEvery { mockOpenMeteo.obtenerClimaActual(any(), any(), any(), any()) } returns OpenMeteoResponseDto(
                latitude = -36.82, longitude = -73.05,
                current = OpenMeteoCurrentDto(temperature2m = 23.5, windSpeed10m = 11.2, weatherCode = 0)
            )
            val climaOk = repo.consultarClimaDestino(-36.82, -73.05, "Concepción")
            climaOk.esEnVivo shouldBe true
            climaOk.descripcion shouldBe "Despejado"

            coEvery { mockOpenMeteo.obtenerClimaActual(any(), any(), any(), any()) } throws IOException("Sin red")
            val climaErr = repo.consultarClimaDestino(-36.82, -73.05, "Concepción")
            climaErr.esEnVivo shouldBe false

            // Flujos observables y utilidades locales
            repo.observarTarifa().first() shouldBe 1320
            repo.observarFuenteTarifa().first() shouldBe "Base"
            repo.observarBackendHost().first() shouldBe "10.0.2.2"
            repo.observarModoOnline().first() shouldBe true
            repo.observarSesion().first().nombre shouldBe "Nicolás Ruiz"
            repo.observarIndicadoresCache().first().ufValor shouldBe 39000.0
            repo.actualizarPerfilSesion("Finanzas")
            repo.cerrarSesion()
            repo.guardarModoOnline(false)
            repo.guardarBackendHost("192.168.1.20")
        }
    }

    "flujos observables de Room y fallbacks IOException en sincronización y CRUD" {
        val trasladoDao = mockk<TrasladoDao>(relaxed = true)
        val destinoDao = mockk<DestinoDao>(relaxed = true)
        val vehiculoDao = mockk<VehiculoDao>(relaxed = true)
        val trasladosApi = mockk<TrasladosApiService>()
        val usuariosApi = mockk<UsuariosApiService>()
        val catalogoApi = mockk<CatalogoApiService>()

        every { trasladoDao.observarTodos() } returns flowOf(listOf(crearViajeDemo().toEntity()))
        every { destinoDao.observarTodos() } returns flowOf(listOf(Destino(1L, "Clínica", "Concepción", 16, 0).toEntity()))
        every { vehiculoDao.observarTodos() } returns flowOf(emptyList())
        coEvery { trasladoDao.obtenerNoSincronizados() } returns listOf(crearViajeDemo().toEntity())
        coEvery { trasladosApi.sincronizarLote(any()) } throws IOException("Sin conexión")
        coEvery { usuariosApi.listarUsuarios() } throws IOException("Sin conexión")
        coEvery { usuariosApi.cambiarPerfil(any(), any()) } throws IOException("Sin conexión")
        coEvery { usuariosApi.actualizarUsuario(any(), any()) } throws IOException("Sin conexión")
        coEvery { catalogoApi.crearDestino(any()) } throws IOException("Sin conexión")
        coEvery { catalogoApi.actualizarTarifa(any()) } throws IOException("Sin conexión")

        val repo = crearRepo(
            trasladoDao = trasladoDao,
            destinoDao = destinoDao,
            vehiculoDao = vehiculoDao,
            usuariosApi = usuariosApi,
            catalogoApi = catalogoApi,
            trasladosApi = trasladosApi
        )

        runTest {
            repo.observarTraslados().first() shouldHaveSize 1
            repo.observarDestinos().first() shouldHaveSize 1
            repo.observarVehiculos().first() shouldHaveSize 0
            repo.sincronizarPendientes().exitoRemoto shouldBe false
            repo.listarColaboradores() shouldHaveSize 0
            repo.cambiarRolColaborador(1L, "Admin") shouldContain "Sin conexión"
            repo.actualizarPerfilUsuario("Nicolás", "", "", "Técnico", "", null).remoto shouldBe false
            repo.agregarDestino(Destino(0L, "Hospital", "Lota", 38, 0)) shouldContain "Room"
            repo.actualizarTarifa(1350, "Manual") shouldContain "localmente"
        }
    }
})
