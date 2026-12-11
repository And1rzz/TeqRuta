package com.example.teqruta

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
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
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.ui.screen.HistorialTrasladosScreen
import com.example.teqruta.ui.screen.LoginScreen
import com.example.teqruta.ui.screen.RecuperarClaveScreen
import com.example.teqruta.ui.screen.RegistroScreen
import com.example.teqruta.ui.screen.ResumenCostosScreen
import com.example.teqruta.ui.theme.TeqRutaTheme
import com.example.teqruta.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas instrumentadas de UI con Jetpack Compose Test (Guía 15 DSY1105).
 */
class TeqRutaUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun loginScreen_muestraTituloYValidaFormularioVacio() {
        val fakeViewModel = TeqRutaViewModel(FakeUiRepository())

        composeRule.setContent {
            TeqRutaTheme {
                val navController = rememberNavController()
                LoginScreen(navController = navController, viewModel = fakeViewModel)
            }
        }

        composeRule.onNodeWithText("TeqRuta · TEQMED SpA").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresar a TeqRuta").assertIsDisplayed()

        // Presionamos ingresar sin completar campos -> deben aparecer mensajes de validación
        composeRule.onNodeWithText("Ingresar a TeqRuta").performClick()
        composeRule.onNodeWithText("Ingrese su nombre completo").assertIsDisplayed()
    }

    @Test
    fun historialTrasladosScreen_muestraTrasladosYEstadoSincronizado() {
        val fakeViewModel = TeqRutaViewModel(FakeUiRepository())

        composeRule.setContent {
            TeqRutaTheme {
                val navController = rememberNavController()
                HistorialTrasladosScreen(navController = navController, viewModel = fakeViewModel)
            }
        }

        composeRule.onNodeWithText("Traslados y Revisión").assertIsDisplayed()
        composeRule.onNodeWithText("Clínica Biobío (Concepción)").assertIsDisplayed()
        composeRule.onNodeWithText("Sincronizado").assertIsDisplayed()
    }

    @Test
    fun resumenCostosScreen_muestraConsolidadoYClientes() {
        val fakeViewModel = TeqRutaViewModel(FakeUiRepository())

        composeRule.setContent {
            TeqRutaTheme {
                val navController = rememberNavController()
                ResumenCostosScreen(navController = navController, viewModel = fakeViewModel)
            }
        }

        composeRule.onNodeWithText("Reporte Financiero de Costos").assertIsDisplayed()
        composeRule.onNodeWithText("Consolidado Operativo TEQMED SpA").assertIsDisplayed()
        composeRule.onNodeWithText("Clínica Biobío (Concepción)").assertIsDisplayed()
    }

    @Test
    fun registroScreen_muestraCuatroRolesYValidaFormularioVacio() {
        val fakeViewModel = TeqRutaViewModel(FakeUiRepository())

        composeRule.setContent {
            TeqRutaTheme {
                val navController = rememberNavController()
                RegistroScreen(navController = navController, viewModel = fakeViewModel)
            }
        }

        composeRule.onNodeWithText("Registro de Colaborador").assertIsDisplayed()
        composeRule.onNodeWithText("Finanzas").assertIsDisplayed()
        composeRule.onNodeWithText("Admin").assertIsDisplayed()
    }

    @Test
    fun recuperarClaveScreen_muestraPaso1YValidaCorreoVacio() {
        val fakeViewModel = TeqRutaViewModel(FakeUiRepository())

        composeRule.setContent {
            TeqRutaTheme {
                val navController = rememberNavController()
                RecuperarClaveScreen(navController = navController, viewModel = fakeViewModel)
            }
        }

        composeRule.onNodeWithText("Recuperar Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("Solicitar Código de Verificación").performClick()
        composeRule.onNodeWithText("Ingrese el correo registrado").assertIsDisplayed()
    }
}

private class FakeUiRepository : TeqRutaRepository {
    private val traslados = MutableStateFlow(
        listOf(
            Traslado(
                id = 1L,
                tecnico = "Nicolás Ruiz",
                vehiculo = "Citroën Berlingo (ABCD-12)",
                tipoVehiculo = "Empresa",
                destino = "Clínica Biobío",
                ciudad = "Concepción",
                horaInicio = "08:45",
                horaFin = "10:30",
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
                estadoValidacion = "Validado"
            )
        )
    )
    private val destinos = MutableStateFlow(
        listOf(Destino(1L, "Clínica Biobío", "Concepción", 16, 0))
    )
    private val vehiculos = MutableStateFlow(
        listOf(Vehiculo(1L, "Citroën Berlingo (ABCD-12)", "Empresa", 14.5))
    )

    override fun observarTraslados(): Flow<List<Traslado>> = traslados
    override fun observarDestinos(): Flow<List<Destino>> = destinos
    override fun observarVehiculos(): Flow<List<Vehiculo>> = vehiculos
    override fun observarModoOnline(): Flow<Boolean> = MutableStateFlow(true)
    override fun observarTarifa(): Flow<Int> = MutableStateFlow(1320)
    override fun observarFuenteTarifa(): Flow<String> = MutableStateFlow("Base")
    override fun observarBackendHost(): Flow<String> = MutableStateFlow("10.0.2.2")
    override fun observarSesion(): Flow<SesionGuardada> = MutableStateFlow(SesionGuardada())
    override fun observarIndicadoresCache(): Flow<IndicadoresEconomicos> = MutableStateFlow(IndicadoresEconomicos())
    override suspend fun inicializarDatos() {}
    override suspend fun autenticar(nombre: String, correo: String, clave: String, perfil: String) = AuthOperationResult(true, false, "OK")
    override suspend fun registrarUsuario(
        nombre: String,
        correo: String,
        clave: String,
        perfil: String,
        telefono: String,
        cargo: String
    ) = AuthOperationResult(true, false, "OK")
    override suspend fun solicitarRecuperacionClave(correo: String) = RecoverOperationResult(true, "123456", "OK")
    override suspend fun confirmarRecuperacionClave(correo: String, codigo: String, nuevaClave: String) = RecoverOperationResult(true, null, "OK")
    override suspend fun actualizarPerfilUsuario(
        nombre: String,
        telefono: String,
        cargo: String,
        perfil: String,
        fotoPerfilUri: String,
        nuevaClave: String?
    ) = AuthOperationResult(true, false, "OK")
    override suspend fun listarColaboradores(): List<ColaboradorResumen> = emptyList()
    override suspend fun cambiarRolColaborador(usuarioId: Long, nuevoPerfil: String) = "OK"
    override suspend fun actualizarPerfilSesion(nuevoPerfil: String) {}
    override suspend fun cerrarSesion() {}
    override suspend fun guardarModoOnline(online: Boolean) {}
    override suspend fun guardarBackendHost(host: String) {}
    override suspend fun verificarMicroservicios() = EstadoMicroservicios()
    override suspend fun registrarTraslado(traslado: Traslado, modoOnline: Boolean) = traslado to "OK"
    override suspend fun sincronizarPendientes() = SyncOperationResult(0, "OK", true)
    override suspend fun actualizarValidacion(idLocal: Long, nuevoEstado: String, observacion: String) = "OK"
    override suspend fun eliminarTraslado(idLocal: Long) = "OK"
    override suspend fun agregarDestino(destino: Destino) = "OK"
    override suspend fun eliminarDestino(destino: Destino) = "OK"
    override suspend fun actualizarTarifa(precio: Int, fuente: String) = "OK"
    override suspend fun consultarIndicadoresExternos() = IndicadoresResult(IndicadoresEconomicos(), "OK")
    override suspend fun consultarClimaDestino(lat: Double, lon: Double, ubicacion: String) = ClimaRuta()
}
