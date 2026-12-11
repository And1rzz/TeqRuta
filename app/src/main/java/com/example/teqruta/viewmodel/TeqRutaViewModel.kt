package com.example.teqruta.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.teqruta.data.SesionGuardada
import com.example.teqruta.data.TeqRutaDataStore
import com.example.teqruta.data.local.TeqRutaDatabase
import com.example.teqruta.data.repository.TeqRutaRepository
import com.example.teqruta.data.repository.TeqRutaRepositoryImpl
import com.example.teqruta.model.ClimaRuta
import com.example.teqruta.model.ColaboradorResumen
import com.example.teqruta.model.Destino
import com.example.teqruta.model.DestinoFormErrores
import com.example.teqruta.model.EstadoMicroservicios
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.LoginUiState
import com.example.teqruta.model.PerfilUiState
import com.example.teqruta.model.RecuperarClaveUiState
import com.example.teqruta.model.RegistroUiState
import com.example.teqruta.model.RolTeqmed
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.TrasladoUiState
import com.example.teqruta.model.Validadores
import com.example.teqruta.model.Vehiculo
import com.example.teqruta.model.aVehiculoFlota
import com.example.teqruta.navigation.NavigationEvent
import com.example.teqruta.navigation.Screen
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class TeqRutaViewModel(
    private val repository: TeqRutaRepository
) : ViewModel() {

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _autenticando = MutableStateFlow(false)
    val autenticando: StateFlow<Boolean> = _autenticando.asStateFlow()

    private val _procesandoAuthSecundaria = MutableStateFlow(false)
    val procesandoAuthSecundaria: StateFlow<Boolean> = _procesandoAuthSecundaria.asStateFlow()

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _consultandoApis = MutableStateFlow(false)
    val consultandoApis: StateFlow<Boolean> = _consultandoApis.asStateFlow()

    private val _errorLoginGeneral = MutableStateFlow<String?>(null)
    val errorLoginGeneral: StateFlow<String?> = _errorLoginGeneral.asStateFlow()

    private val _errorRegistroGeneral = MutableStateFlow<String?>(null)
    val errorRegistroGeneral: StateFlow<String?> = _errorRegistroGeneral.asStateFlow()

    private val _errorRecuperarGeneral = MutableStateFlow<String?>(null)
    val errorRecuperarGeneral: StateFlow<String?> = _errorRecuperarGeneral.asStateFlow()

    private val _mensajeRecuperarExito = MutableStateFlow<String?>(null)
    val mensajeRecuperarExito: StateFlow<String?> = _mensajeRecuperarExito.asStateFlow()

    private val _errorPerfilGeneral = MutableStateFlow<String?>(null)
    val errorPerfilGeneral: StateFlow<String?> = _errorPerfilGeneral.asStateFlow()

    // Eventos efímeros para SnackbarHost (evita solapamiento de mensajes)
    private val _eventosSnackbar = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val eventosSnackbar: SharedFlow<String> = _eventosSnackbar.asSharedFlow()

    // Eventos centralizados de navegación (Guía 10 DSY1105)
    private val _navigationEvents = MutableSharedFlow<NavigationEvent>(extraBufferCapacity = 5)
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    fun navigateTo(
        screen: Screen,
        popUpToRoute: Screen? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = true,
        restoreState: Boolean = false
    ) {
        viewModelScope.launch {
            _navigationEvents.emit(
                NavigationEvent.NavigateTo(
                    route = screen,
                    popUpToRoute = popUpToRoute,
                    inclusive = inclusive,
                    singleTop = singleTop,
                    restoreState = restoreState
                )
            )
        }
    }

    fun navigateBack() {
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.PopBackStack)
        }
    }

    fun navigateUp() {
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateUp)
        }
    }

    // Flujos reactivos desde Room y DataStore
    val traslados: StateFlow<List<Traslado>> = repository.observarTraslados()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val destinos: StateFlow<List<Destino>> = repository.observarDestinos()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val vehiculos: StateFlow<List<Vehiculo>> = repository.observarVehiculos()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val modoOnline: StateFlow<Boolean> = repository.observarModoOnline()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val tarifaCombustible: StateFlow<Int> = repository.observarTarifa()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 1320)

    val fuenteTarifa: StateFlow<String> = repository.observarFuenteTarifa()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "Tarifa Base TEQMED Biobío")

    val backendHost: StateFlow<String> = repository.observarBackendHost()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "10.0.2.2")

    // Estados de formularios y servicios externos
    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState: StateFlow<RegistroUiState> = _registroState.asStateFlow()

    private val _recuperarState = MutableStateFlow(RecuperarClaveUiState())
    val recuperarState: StateFlow<RecuperarClaveUiState> = _recuperarState.asStateFlow()

    private val _perfilState = MutableStateFlow(PerfilUiState())
    val perfilState: StateFlow<PerfilUiState> = _perfilState.asStateFlow()

    private val _colaboradores = MutableStateFlow<List<ColaboradorResumen>>(emptyList())
    val colaboradores: StateFlow<List<ColaboradorResumen>> = _colaboradores.asStateFlow()

    private val _trasladoForm = MutableStateFlow(TrasladoUiState())
    val trasladoForm: StateFlow<TrasladoUiState> = _trasladoForm.asStateFlow()

    private val _destinoErrores = MutableStateFlow(DestinoFormErrores())
    val destinoErrores: StateFlow<DestinoFormErrores> = _destinoErrores.asStateFlow()

    private val _indicadores = MutableStateFlow(IndicadoresEconomicos())
    val indicadores: StateFlow<IndicadoresEconomicos> = _indicadores.asStateFlow()

    private val _climaRuta = MutableStateFlow(ClimaRuta())
    val climaRuta: StateFlow<ClimaRuta> = _climaRuta.asStateFlow()

    private val _estadoMicroservicios = MutableStateFlow(EstadoMicroservicios())
    val estadoMicroservicios: StateFlow<EstadoMicroservicios> = _estadoMicroservicios.asStateFlow()

    /** Rol activo resuelto mediante polimorfismo POO (4 roles diferenciados). */
    fun obtenerRolActual(): RolTeqmed = RolTeqmed.desdeNombre(_loginState.value.perfil)

    init {
        inicializar()
    }

    private fun inicializar() {
        viewModelScope.launch {
            repository.inicializarDatos()

            val sesion = repository.observarSesion().first()
            if (sesion.nombre.isNotBlank() || sesion.correo.isNotBlank()) {
                val rolNormalizado = RolTeqmed.desdeNombre(sesion.perfil).nombreOficial
                _loginState.update {
                    it.copy(
                        nombre = sesion.nombre,
                        correo = sesion.correo,
                        perfil = rolNormalizado
                    )
                }
                sincronizarEstadoPerfilDesdeSesion(sesion.copy(perfil = rolNormalizado))
            }
            _indicadores.value = repository.observarIndicadoresCache().first()

            val primerDestino = repository.observarDestinos().first().firstOrNull()
            if (primerDestino != null) {
                _trasladoForm.update { it.copy(peaje = primerDestino.peajeReferencial.toString()) }
            }

            _cargando.value = false

            verificarMicroservicios()
            consultarIndicadoresExternos(silencioso = true)
            if (primerDestino != null) {
                consultarClimaParaDestino(primerDestino)
            }
        }
    }

    private fun sincronizarEstadoPerfilDesdeSesion(sesion: SesionGuardada) {
        _perfilState.value = PerfilUiState(
            usuarioId = sesion.usuarioId,
            nombre = sesion.nombre,
            correo = sesion.correo,
            telefono = sesion.telefono,
            cargo = sesion.cargo,
            perfil = RolTeqmed.desdeNombre(sesion.perfil).nombreOficial,
            fotoPerfilUri = sesion.fotoPerfilUri
        )
    }

    private fun emitirAviso(mensaje: String) {
        _eventosSnackbar.tryEmit(mensaje)
    }

    // =========================================================================
    // 1. AUTENTICACIÓN, REGISTRO, RECUPERACIÓN Y PERFIL (4 ROLES)
    // =========================================================================

    fun onNombreLoginChange(valor: String) {
        _errorLoginGeneral.value = null
        _loginState.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoLoginChange(valor: String) {
        _errorLoginGeneral.value = null
        _loginState.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onClaveLoginChange(valor: String) {
        _errorLoginGeneral.value = null
        _loginState.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onPerfilChange(nuevoPerfil: String) {
        val rolNormalizado = RolTeqmed.desdeNombre(nuevoPerfil).nombreOficial
        _loginState.update { it.copy(perfil = rolNormalizado) }
        _perfilState.update { it.copy(perfil = rolNormalizado) }
        viewModelScope.launch {
            repository.actualizarPerfilSesion(rolNormalizado)
            if (RolTeqmed.desdeNombre(rolNormalizado).puedeGestionarUsuarios()) {
                cargarColaboradores()
            }
        }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _loginState.update { it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null)) }
    }

    fun autocompletarDemoPorRol(rol: RolTeqmed) {
        val (nombre, correo) = when (rol) {
            RolTeqmed.Tecnico -> "Nicolás Ruiz" to "n.ruiz@teqmed.cl"
            RolTeqmed.JefeTecnico -> "Camila Soto" to "c.soto@teqmed.cl"
            RolTeqmed.Finanzas -> "Rodrigo Paredes" to "finanzas@teqmed.cl"
            RolTeqmed.Administrador -> "Dirección TEQMED" to "admin@teqmed.cl"
        }
        _errorLoginGeneral.value = null
        _loginState.update {
            it.copy(
                nombre = nombre,
                correo = correo,
                clave = "123456",
                perfil = rol.nombreOficial,
                aceptaTerminos = true,
                errores = com.example.teqruta.model.LoginErrores()
            )
        }
    }

    fun validarLoginLocal(): Boolean {
        val errores = Validadores.validarLogin(_loginState.value)
        _loginState.update { it.copy(errores = errores) }
        return !Validadores.tieneErrores(errores)
    }

    fun iniciarSesion(onExito: () -> Unit) {
        if (!validarLoginLocal()) return
        val actual = _loginState.value
        viewModelScope.launch {
            _autenticando.value = true
            _errorLoginGeneral.value = null
            val resultado = repository.autenticar(
                nombre = actual.nombre,
                correo = actual.correo,
                clave = actual.clave,
                perfil = actual.perfil
            )
            _autenticando.value = false
            if (resultado.exitoso) {
                resultado.sesion?.let { ses ->
                    _loginState.update {
                        it.copy(nombre = ses.nombre, correo = ses.correo, perfil = ses.perfil)
                    }
                    sincronizarEstadoPerfilDesdeSesion(ses)
                }
                if (obtenerRolActual().puedeGestionarUsuarios()) {
                    cargarColaboradores()
                }
                emitirAviso(resultado.mensaje)
                onExito()
            } else {
                _errorLoginGeneral.value = resultado.mensaje
            }
        }
    }

    fun cerrarSesion(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.cerrarSesion()
            _loginState.update { it.copy(clave = "", aceptaTerminos = false) }
            _colaboradores.value = emptyList()
            onDone()
        }
    }

    // --- Registro de usuarios ---

    fun onNombreRegistroChange(v: String) {
        _errorRegistroGeneral.value = null
        _registroState.update { it.copy(nombre = v, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoRegistroChange(v: String) {
        _errorRegistroGeneral.value = null
        _registroState.update { it.copy(correo = v, errores = it.errores.copy(correo = null)) }
    }

    fun onTelefonoRegistroChange(v: String) {
        _registroState.update { it.copy(telefono = v, errores = it.errores.copy(telefono = null)) }
    }

    fun onCargoRegistroChange(v: String) {
        _registroState.update { it.copy(cargo = v) }
    }

    fun onPerfilRegistroChange(rol: RolTeqmed) {
        _registroState.update { it.copy(perfil = rol.nombreOficial) }
    }

    fun onClaveRegistroChange(v: String) {
        _registroState.update { it.copy(clave = v, errores = it.errores.copy(clave = null, confirmarClave = null)) }
    }

    fun onConfirmarClaveRegistroChange(v: String) {
        _registroState.update { it.copy(confirmarClave = v, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun onTerminosRegistroChange(v: Boolean) {
        _registroState.update { it.copy(aceptaTerminos = v, errores = it.errores.copy(terminos = null)) }
    }

    fun registrarNuevoUsuario(onExito: () -> Unit): Boolean {
        val state = _registroState.value
        val errores = Validadores.validarRegistro(state)
        _registroState.update { it.copy(errores = errores) }
        if (Validadores.tieneErrores(errores)) return false

        viewModelScope.launch {
            _procesandoAuthSecundaria.value = true
            _errorRegistroGeneral.value = null
            val res = repository.registrarUsuario(
                nombre = state.nombre,
                correo = state.correo,
                clave = state.clave,
                perfil = state.perfil,
                telefono = state.telefono,
                cargo = state.cargo
            )
            _procesandoAuthSecundaria.value = false
            if (res.exitoso) {
                val ses = res.sesion ?: SesionGuardada(
                    activa = true,
                    nombre = state.nombre.trim(),
                    correo = state.correo.trim().lowercase(),
                    perfil = state.perfil,
                    telefono = state.telefono.trim(),
                    cargo = state.cargo.trim()
                )
                _loginState.update {
                    it.copy(
                        nombre = ses.nombre,
                        correo = ses.correo,
                        clave = "",
                        perfil = ses.perfil,
                        aceptaTerminos = true
                    )
                }
                sincronizarEstadoPerfilDesdeSesion(ses)
                _registroState.value = RegistroUiState()
                emitirAviso(res.mensaje)
                onExito()
            } else {
                _errorRegistroGeneral.value = res.mensaje
            }
        }
        return true
    }

    // --- Recuperación de contraseña ---

    fun onCorreoRecuperarChange(v: String) {
        _errorRecuperarGeneral.value = null
        _mensajeRecuperarExito.value = null
        _recuperarState.update { it.copy(correo = v, errores = it.errores.copy(correo = null)) }
    }

    fun onCodigoRecuperarChange(v: String) {
        val limpio = v.filter { it.isDigit() }.take(6)
        _errorRecuperarGeneral.value = null
        _recuperarState.update { it.copy(codigo = limpio, errores = it.errores.copy(codigo = null)) }
    }

    fun onNuevaClaveRecuperarChange(v: String) {
        _errorRecuperarGeneral.value = null
        _recuperarState.update {
            it.copy(nuevaClave = v, errores = it.errores.copy(nuevaClave = null, confirmarClave = null))
        }
    }

    fun onConfirmarClaveRecuperarChange(v: String) {
        _errorRecuperarGeneral.value = null
        _recuperarState.update { it.copy(confirmarClave = v, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun reiniciarFlujoRecuperacion() {
        _recuperarState.value = RecuperarClaveUiState()
        _errorRecuperarGeneral.value = null
        _mensajeRecuperarExito.value = null
    }

    fun solicitarCodigoRecuperacion(): Boolean {
        val correo = _recuperarState.value.correo
        val errores = Validadores.validarSolicitudRecuperacion(correo)
        _recuperarState.update { it.copy(errores = errores) }
        if (errores.correo != null) return false

        viewModelScope.launch {
            _procesandoAuthSecundaria.value = true
            _errorRecuperarGeneral.value = null
            _mensajeRecuperarExito.value = null
            val res = repository.solicitarRecuperacionClave(correo)
            _procesandoAuthSecundaria.value = false
            if (res.exitoso) {
                _recuperarState.update {
                    it.copy(
                        codigoSolicitado = true,
                        codigoDemoRecibido = res.codigoDemo,
                        codigo = res.codigoDemo ?: it.codigo
                    )
                }
                _mensajeRecuperarExito.value = res.mensaje
                emitirAviso(res.mensaje)
            } else {
                _errorRecuperarGeneral.value = res.mensaje
            }
        }
        return true
    }

    fun confirmarRecuperacion(onExito: () -> Unit): Boolean {
        val state = _recuperarState.value
        val errores = Validadores.validarRestablecerClave(state)
        _recuperarState.update { it.copy(errores = errores) }
        if (Validadores.tieneErrores(errores)) return false

        viewModelScope.launch {
            _procesandoAuthSecundaria.value = true
            _errorRecuperarGeneral.value = null
            val res = repository.confirmarRecuperacionClave(
                correo = state.correo,
                codigo = state.codigo,
                nuevaClave = state.nuevaClave
            )
            _procesandoAuthSecundaria.value = false
            if (res.exitoso) {
                _loginState.update { it.copy(correo = state.correo.trim(), clave = "") }
                emitirAviso(res.mensaje)
                reiniciarFlujoRecuperacion()
                onExito()
            } else {
                _errorRecuperarGeneral.value = res.mensaje
            }
        }
        return true
    }

    // --- Modificación de perfil y gestión de usuarios (Admin) ---

    fun onNombrePerfilChange(v: String) {
        _errorPerfilGeneral.value = null
        _perfilState.update { it.copy(nombre = v, errores = it.errores.copy(nombre = null)) }
    }

    fun onTelefonoPerfilChange(v: String) {
        _errorPerfilGeneral.value = null
        _perfilState.update { it.copy(telefono = v, errores = it.errores.copy(telefono = null)) }
    }

    fun onCargoPerfilChange(v: String) {
        _errorPerfilGeneral.value = null
        _perfilState.update { it.copy(cargo = v, errores = it.errores.copy(cargo = null)) }
    }

    fun onNuevaClavePerfilChange(v: String) {
        _errorPerfilGeneral.value = null
        _perfilState.update {
            it.copy(nuevaClave = v, errores = it.errores.copy(nuevaClave = null, confirmarNuevaClave = null))
        }
    }

    fun onConfirmarNuevaClavePerfilChange(v: String) {
        _errorPerfilGeneral.value = null
        _perfilState.update { it.copy(confirmarNuevaClave = v, errores = it.errores.copy(confirmarNuevaClave = null)) }
    }

    fun onFotoPerfilCapturada(uri: String) {
        _perfilState.update { it.copy(fotoPerfilUri = uri) }
    }

    fun guardarCambiosPerfil(): Boolean {
        val state = _perfilState.value
        val errores = Validadores.validarPerfil(state)
        _perfilState.update { it.copy(errores = errores) }
        if (Validadores.tieneErrores(errores)) return false

        viewModelScope.launch {
            _procesandoAuthSecundaria.value = true
            _errorPerfilGeneral.value = null
            val res = repository.actualizarPerfilUsuario(
                nombre = state.nombre,
                telefono = state.telefono,
                cargo = state.cargo,
                perfil = state.perfil,
                fotoPerfilUri = state.fotoPerfilUri,
                nuevaClave = state.nuevaClave.takeIf { it.isNotBlank() }
            )
            _procesandoAuthSecundaria.value = false
            if (res.exitoso) {
                res.sesion?.let { ses ->
                    _loginState.update { it.copy(nombre = ses.nombre, perfil = ses.perfil) }
                    sincronizarEstadoPerfilDesdeSesion(ses)
                }
                emitirAviso(res.mensaje)
            } else {
                _errorPerfilGeneral.value = res.mensaje
            }
        }
        return true
    }

    fun cargarColaboradores() {
        viewModelScope.launch {
            _colaboradores.value = repository.listarColaboradores()
        }
    }

    fun cambiarRolColaborador(usuarioId: Long, nuevoRol: RolTeqmed) {
        if (!obtenerRolActual().puedeGestionarUsuarios()) {
            emitirAviso("Solo el rol Administrador puede cambiar roles de colaboradores.")
            return
        }
        viewModelScope.launch {
            val msg = repository.cambiarRolColaborador(usuarioId, nuevoRol.nombreOficial)
            emitirAviso(msg)
            cargarColaboradores()
        }
    }

    // =========================================================================
    // 2. CONECTIVIDAD, MICROSERVICIOS SPRING BOOT Y SINCRONIZACIÓN OFFLINE
    // =========================================================================

    fun alternarModoConexion() {
        viewModelScope.launch {
            val nuevoEstadoOnline = !modoOnline.value
            repository.guardarModoOnline(nuevoEstadoOnline)
            if (nuevoEstadoOnline) {
                sincronizarAhora()
            } else {
                emitirAviso("Modo Terreno (Sin Conexión): los viajes se guardan en Room SQLite.")
            }
        }
    }

    fun sincronizarAhora() {
        viewModelScope.launch {
            _sincronizando.value = true
            val res = repository.sincronizarPendientes()
            _estadoMicroservicios.value = repository.verificarMicroservicios()
            _sincronizando.value = false
            emitirAviso(res.mensaje)
        }
    }

    fun verificarMicroservicios() {
        viewModelScope.launch {
            _estadoMicroservicios.update { it.copy(verificando = true) }
            _estadoMicroservicios.value = repository.verificarMicroservicios()
        }
    }

    fun actualizarBackendHost(nuevoHost: String) {
        if (nuevoHost.isBlank()) return
        viewModelScope.launch {
            repository.guardarBackendHost(nuevoHost.trim())
            val estado = repository.verificarMicroservicios()
            _estadoMicroservicios.value = estado
            emitirAviso("Servidor backend actualizado a ${estado.hostActual} (${estado.activosCount}/3 activos)")
        }
    }

    // =========================================================================
    // 3. FORMULARIO Y REGISTRO DE TRASLADO (CON POLIMORFISMO VEHICULO FLOTA)
    // =========================================================================

    fun onDestinoSeleccionado(index: Int) {
        val destino = destinos.value.getOrNull(index) ?: return
        _trasladoForm.update {
            it.copy(
                destinoIndex = index,
                peaje = destino.peajeReferencial.toString(),
                errores = it.errores.copy(peaje = null)
            )
        }
        consultarClimaParaDestino(destino)
    }

    fun onVehiculoSeleccionado(index: Int) {
        _trasladoForm.update { it.copy(vehiculoIndex = index) }
    }

    fun onHoraInicioChange(valor: String) {
        _trasladoForm.update { it.copy(horaInicio = valor, errores = it.errores.copy(horaInicio = null, horaFin = null)) }
    }

    fun onHoraFinChange(valor: String) {
        _trasladoForm.update { it.copy(horaFin = valor, errores = it.errores.copy(horaFin = null)) }
    }

    fun onKmDeclaradosChange(valor: String) {
        val filtrado = valor.filter { it.isDigit() }
        _trasladoForm.update { it.copy(kmDeclarados = filtrado, errores = it.errores.copy(kmDeclarados = null)) }
    }

    fun onPeajeChange(valor: String) {
        val filtrado = valor.filter { it.isDigit() }
        _trasladoForm.update { it.copy(peaje = filtrado, errores = it.errores.copy(peaje = null)) }
    }

    fun onUbicacionCapturada(coordenadas: String, lat: Double? = null, lon: Double? = null) {
        _trasladoForm.update { it.copy(ubicacionGps = coordenadas) }
        if (lat != null && lon != null) {
            viewModelScope.launch {
                _climaRuta.value = repository.consultarClimaDestino(lat, lon, "Posición GPS actual")
            }
        }
    }

    fun onFotoCapturada(uriString: String) {
        _trasladoForm.update { it.copy(fotoUri = uriString) }
    }

    fun validarYGuardarTraslado(onGuardado: () -> Unit = {}): Boolean {
        if (!obtenerRolActual().puedeRegistrarTraslados()) {
            emitirAviso("Tu rol (${obtenerRolActual().nombreOficial}) es solo de consulta financiera; no registra traslados.")
            return false
        }
        val form = _trasladoForm.value
        val errores = Validadores.validarTraslado(form)
        _trasladoForm.update { it.copy(errores = errores) }
        if (Validadores.tieneErrores(errores)) return false

        val listaDestinos = destinos.value
        val listaVehiculos = vehiculos.value
        if (listaDestinos.isEmpty() || listaVehiculos.isEmpty()) return false

        val destino = listaDestinos.getOrElse(form.destinoIndex) { listaDestinos.first() }
        val vehiculo = listaVehiculos.getOrElse(form.vehiculoIndex) { listaVehiculos.first() }
        val vehiculoFlota = vehiculo.aVehiculoFlota() // Polimorfismo POO
        val tarifaActual = tarifaCombustible.value
        val kmFinal = form.kmDeclarados.toInt()
        val peajeFinal = form.peaje.toInt()

        val costoComb = vehiculoFlota.calcularCostoCombustible(kmFinal, tarifaActual)
        val costoTotal = costoComb + peajeFinal
        val desviacion = Traslado.detectarDesviacion(kmFinal, destino.distanciaOficialKm)
        val nombreTecnico = _loginState.value.nombre.ifBlank { "Técnico Terreno" }
        val fechaAhora = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        val nuevoTraslado = Traslado(
            id = System.currentTimeMillis(),
            tecnico = nombreTecnico,
            vehiculo = vehiculoFlota.nombre,
            tipoVehiculo = vehiculoFlota.tipo,
            destino = destino.nombre,
            ciudad = destino.ciudad,
            horaInicio = form.horaInicio.trim(),
            horaFin = form.horaFin.trim(),
            kmOficiales = destino.distanciaOficialKm,
            kmDeclarados = kmFinal,
            peaje = peajeFinal,
            tarifaCombustible = tarifaActual,
            rendimientoKmLitro = vehiculoFlota.rendimientoKmLitro,
            costoCombustible = costoComb,
            costoTotal = costoTotal,
            tieneDesviacion = desviacion,
            ubicacionGps = form.ubicacionGps,
            fotoUri = form.fotoUri,
            sincronizado = false,
            estadoValidacion = "Pendiente",
            observacionJefatura = "",
            fechaRegistro = fechaAhora
        )

        viewModelScope.launch {
            val (_, msg) = repository.registrarTraslado(nuevoTraslado, modoOnline.value)
            _trasladoForm.value = TrasladoUiState(
                destinoIndex = 0,
                vehiculoIndex = form.vehiculoIndex,
                peaje = listaDestinos.first().peajeReferencial.toString()
            )
            emitirAviso(msg)
            onGuardado()
        }
        return true
    }

    // =========================================================================
    // 4. VALIDACIÓN DE JEFATURA Y DETALLE
    // =========================================================================

    fun actualizarValidacionTraslado(
        idTraslado: Long,
        nuevoEstado: String,
        observacion: String = ""
    ) {
        if (!obtenerRolActual().puedeValidarTraslados()) {
            emitirAviso("Solo Jefe Técnico o Administrador pueden validar u observar traslados.")
            return
        }
        viewModelScope.launch {
            val msg = repository.actualizarValidacion(idTraslado, nuevoEstado, observacion)
            emitirAviso(msg)
        }
    }

    fun eliminarTraslado(idTraslado: Long, onEliminado: () -> Unit = {}) {
        if (!obtenerRolActual().puedeEliminarTraslados()) {
            emitirAviso("Tu rol (${obtenerRolActual().nombreOficial}) no tiene permiso para eliminar traslados.")
            return
        }
        viewModelScope.launch {
            val msg = repository.eliminarTraslado(idTraslado)
            emitirAviso(msg)
            onEliminado()
        }
    }

    // =========================================================================
    // 5. APIS EXTERNAS (MINDICADOR.CL + OPEN-METEO) Y CATÁLOGO
    // =========================================================================

    fun consultarIndicadoresExternos(
        silencioso: Boolean = false,
        ajustarTarifaSugerida: Boolean = false
    ) {
        viewModelScope.launch {
            _consultandoApis.value = true
            val res = repository.consultarIndicadoresExternos()
            _indicadores.value = res.indicadores

            if (ajustarTarifaSugerida && res.indicadores.esEnVivo) {
                val precioReferencial = (res.indicadores.dolarValor * 1.32)
                    .roundToInt()
                    .coerceIn(1150, 1650)
                val msgTarifa = repository.actualizarTarifa(
                    precio = precioReferencial,
                    fuente = "Indexado API mindicador.cl (USD ${Validadores.formatearClp(res.indicadores.dolarValor.toInt())})"
                )
                if (!silencioso) emitirAviso(msgTarifa)
            } else if (!silencioso) {
                emitirAviso(res.mensaje)
            }
            _consultandoApis.value = false
        }
    }

    fun consultarClimaParaDestino(destino: Destino) {
        viewModelScope.launch {
            _climaRuta.value = repository.consultarClimaDestino(
                lat = destino.latitud,
                lon = destino.longitud,
                ubicacion = "${destino.nombre} (${destino.ciudad})"
            )
        }
    }

    fun guardarTarifaManual(nuevoPrecioTexto: String): String? {
        if (!obtenerRolActual().puedeAdministrarCatalogo()) {
            return "Solo el rol Administrador puede modificar la tarifa centralizada."
        }
        val error = Validadores.validarTarifa(nuevoPrecioTexto)
        if (error != null) return error
        val precio = nuevoPrecioTexto.toInt()
        viewModelScope.launch {
            val msg = repository.actualizarTarifa(precio, "Ajuste Manual Administrador")
            emitirAviso(msg)
        }
        return null
    }

    fun limpiarErrorDestino() {
        _destinoErrores.value = DestinoFormErrores()
    }

    fun agregarDestino(
        nombre: String,
        ciudad: String,
        kmTexto: String,
        peajeTexto: String
    ): Boolean {
        if (!obtenerRolActual().puedeAdministrarCatalogo()) {
            emitirAviso("Solo el rol Administrador puede modificar el catastro de clientes.")
            return false
        }
        val errores = Validadores.validarDestino(nombre, ciudad, kmTexto, peajeTexto)
        _destinoErrores.value = errores
        if (Validadores.tieneErrores(errores)) return false

        val nuevo = Destino(
            nombre = nombre.trim(),
            ciudad = ciudad.trim(),
            distanciaOficialKm = kmTexto.toInt(),
            peajeReferencial = peajeTexto.toInt()
        )
        viewModelScope.launch {
            val msg = repository.agregarDestino(nuevo)
            emitirAviso(msg)
        }
        return true
    }

    fun eliminarDestino(destino: Destino) {
        if (!obtenerRolActual().puedeAdministrarCatalogo()) {
            emitirAviso("Solo el rol Administrador puede eliminar destinos del catastro.")
            return
        }
        viewModelScope.launch {
            val msg = repository.eliminarDestino(destino)
            emitirAviso(msg)
            val restantes = destinos.value
            if (_trasladoForm.value.destinoIndex >= restantes.size && restantes.isNotEmpty()) {
                _trasladoForm.update {
                    it.copy(destinoIndex = 0, peaje = restantes.first().peajeReferencial.toString())
                }
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = TeqRutaDatabase.getInstance(appContext)
                    val dataStore = TeqRutaDataStore(appContext)
                    val repo = TeqRutaRepositoryImpl(
                        trasladoDao = db.trasladoDao(),
                        destinoDao = db.destinoDao(),
                        vehiculoDao = db.vehiculoDao(),
                        dataStore = dataStore
                    )
                    return TeqRutaViewModel(repo) as T
                }
            }
        }
    }
}
