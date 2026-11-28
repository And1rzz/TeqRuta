package com.example.teqruta.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teqruta.data.TeqRutaDataStore
import com.example.teqruta.model.Destino
import com.example.teqruta.model.LoginErrores
import com.example.teqruta.model.LoginUiState
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.TrasladoErrores
import com.example.teqruta.model.TrasladoUiState
import com.example.teqruta.model.Vehiculo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TeqRutaViewModel(application: Application) : AndroidViewModel(application) {

    // 🗃️ DataStore creado con contexto de aplicación para almacenamiento local sin conexión
    private val dataStore = TeqRutaDataStore(context = application)

    // 🔄 Estado de carga inicial para mostrar CircularProgressIndicator
    private val _cargando = MutableStateFlow(value = true)
    val cargando: StateFlow<Boolean> = _cargando

    // 🌐 Estado que representa si el celular tiene señal o está en Modo Terreno (Offline)
    private val _modoOnline = MutableStateFlow(value = true)
    val modoOnline: StateFlow<Boolean> = _modoOnline

    // ⛽ Tarifa vigente centralizada por litro de combustible ($)
    private val _tarifaCombustible = MutableStateFlow(value = 1320)
    val tarifaCombustible: StateFlow<Int> = _tarifaCombustible

    private val _consultandoFuente = MutableStateFlow(value = false)
    val consultandoFuente: StateFlow<Boolean> = _consultandoFuente

    // ✉️ Mensaje animado para confirmaciones visuales (AnimatedVisibility)
    private val _mostrarMensaje = MutableStateFlow(value = false)
    val mostrarMensaje: StateFlow<Boolean> = _mostrarMensaje

    private val _textoMensaje = MutableStateFlow(value = "")
    val textoMensaje: StateFlow<String> = _textoMensaje

    // 👤 Estado del formulario de Inicio de Sesión y Perfil activo
    private val _loginState = MutableStateFlow(value = LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState

    // 📝 Estado del formulario de Registro de Traslado
    private val _trasladoForm = MutableStateFlow(value = TrasladoUiState())
    val trasladoForm: StateFlow<TrasladoUiState> = _trasladoForm

    // 🏥 Catastro inicial de clínicas, hospitales y centros de diálisis (Biobío y Araucanía)
    private val _destinos = MutableStateFlow(
        value = listOf(
            Destino("Clínica Biobío", "Concepción", distanciaOficialKm = 16, peajeReferencial = 0),
            Destino("Hospital G. Grant Benavente", "Concepción", distanciaOficialKm = 10, peajeReferencial = 0),
            Destino("Centro de Diálisis Chillán", "Chillán", distanciaOficialKm = 204, peajeReferencial = 5600),
            Destino("Clínica Los Ángeles", "Los Ángeles", distanciaOficialKm = 252, peajeReferencial = 6400),
            Destino("Hospital H. Henríquez Aravena", "Temuco", distanciaOficialKm = 580, peajeReferencial = 12800)
        )
    )
    val destinos: StateFlow<List<Destino>> = _destinos

    // 🚐 Vehículos disponibles (de la empresa y particulares de técnicos)
    private val _vehiculos = MutableStateFlow(
        value = listOf(
            Vehiculo("Citroën Berlingo (ABCD-12)", tipo = "Empresa", rendimientoKmLitro = 14.5),
            Vehiculo("Peugeot Partner (FGHI-34)", tipo = "Empresa", rendimientoKmLitro = 15.0),
            Vehiculo("Chevrolet Sail (JKLM-56)", tipo = "Particular", rendimientoKmLitro = 12.5)
        )
    )
    val vehiculos: StateFlow<List<Vehiculo>> = _vehiculos

    // 📋 Lista de traslados registrados
    private val _traslados = MutableStateFlow<List<Traslado>>(value = emptyList())
    val traslados: StateFlow<List<Traslado>> = _traslados

    init {
        // 🔹 Al iniciar el ViewModel, cargamos los datos locales desde DataStore
        cargarDatosLocales()
    }

    fun cargarDatosLocales() {
        viewModelScope.launch {
            delay(timeMillis = 800) // Simula carga inicial limpia
            _modoOnline.value = dataStore.obtenerModoOnline().first() ?: true
            _tarifaCombustible.value = dataStore.obtenerTarifaCombustible().first() ?: 1320

            val guardados = dataStore.obtenerTraslados().first()
            if (guardados != null) {
                _traslados.value = guardados
            } else {
                // Datos iniciales demostrativos del caso TEQMED SpA en el primer uso
                val ejemplosIniciales = crearTrasladosEjemplo(_tarifaCombustible.value)
                _traslados.value = ejemplosIniciales
                dataStore.guardarTraslados(ejemplosIniciales)
            }

            // Pre-cargar peaje sugerido del primer destino
            val primerDestino = _destinos.value.firstOrNull()
            if (primerDestino != null) {
                _trasladoForm.update {
                    it.copy(peaje = primerDestino.peajeReferencial.toString())
                }
            }

            _cargando.value = false
        }
    }

    // =========================================================================
    // 1. FUNCIONES DEL FORMULARIO DE INGRESO / LOGIN (Estilo FormulariosKotlinDuoc)
    // =========================================================================

    fun onNombreLoginChange(valor: String) {
        _loginState.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoLoginChange(valor: String) {
        _loginState.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onClaveLoginChange(valor: String) {
        _loginState.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onPerfilChange(nuevoPerfil: String) {
        _loginState.update { it.copy(perfil = nuevoPerfil) }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _loginState.update { it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null)) }
    }

    fun validarLogin(): Boolean {
        val actual = _loginState.value
        val errores = LoginErrores(
            nombre = if (actual.nombre.isBlank()) "Ingrese su nombre" else null,
            correo = if (!actual.correo.contains("@")) "Ingrese un correo válido (con @)" else null,
            clave = if (actual.clave.length < 6) "La clave debe tener al menos 6 caracteres" else null,
            terminos = if (!actual.aceptaTerminos) "Debe aceptar la política de protección de datos" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.terminos
        ).isNotEmpty()

        _loginState.update { it.copy(errores = errores) }
        return !hayErrores
    }

    // =========================================================================
    // 2. CONECTIVIDAD EN TERRENO Y SINCRONIZACIÓN AUTOMÁTICA (Estilo AnimacionesEstados)
    // =========================================================================

    fun alternarModoConexion() {
        viewModelScope.launch {
            val nuevoEstadoOnline = !_modoOnline.value
            dataStore.guardarModoOnline(nuevoEstadoOnline)
            _modoOnline.value = nuevoEstadoOnline

            if (nuevoEstadoOnline) {
                // Si recupera señal en terreno, sincroniza automáticamente los viajes pendientes
                val pendientes = _traslados.value.count { !it.sincronizado }
                if (pendientes > 0) {
                    val listaSincronizada = _traslados.value.map { it.copy(sincronizado = true) }
                    _traslados.value = listaSincronizada
                    dataStore.guardarTraslados(listaSincronizada)
                    mostrarAvisoTemporal("¡Conexión recuperada! $pendientes traslado(s) sincronizado(s).")
                } else {
                    mostrarAvisoTemporal("Modo En Línea activado.")
                }
            } else {
                mostrarAvisoTemporal("Modo Sin Conexión (Terreno): los viajes se guardarán en el celular.")
            }
        }
    }

    private fun mostrarAvisoTemporal(mensaje: String) {
        viewModelScope.launch {
            _textoMensaje.value = mensaje
            _mostrarMensaje.value = true
            delay(timeMillis = 2800)
            _mostrarMensaje.value = false
        }
    }

    // =========================================================================
    // 3. REGISTRO DE TRASLADO, CÁLCULO DE COSTOS Y DETECCIÓN DE DESVIACIONES
    // =========================================================================

    fun onDestinoSeleccionado(index: Int) {
        val destino = _destinos.value.getOrNull(index) ?: return
        _trasladoForm.update {
            it.copy(
                destinoIndex = index,
                peaje = destino.peajeReferencial.toString(),
                errores = it.errores.copy(peaje = null)
            )
        }
    }

    fun onVehiculoSeleccionado(index: Int) {
        _trasladoForm.update { it.copy(vehiculoIndex = index) }
    }

    fun onHoraInicioChange(valor: String) {
        _trasladoForm.update { it.copy(horaInicio = valor, errores = it.errores.copy(horaInicio = null)) }
    }

    fun onHoraFinChange(valor: String) {
        _trasladoForm.update { it.copy(horaFin = valor, errores = it.errores.copy(horaFin = null)) }
    }

    fun onKmDeclaradosChange(valor: String) {
        // Solo permitimos dígitos para evitar errores de formato
        val filtrado = valor.filter { it.isDigit() }
        _trasladoForm.update { it.copy(kmDeclarados = filtrado, errores = it.errores.copy(kmDeclarados = null)) }
    }

    fun onPeajeChange(valor: String) {
        val filtrado = valor.filter { it.isDigit() }
        _trasladoForm.update { it.copy(peaje = filtrado, errores = it.errores.copy(peaje = null)) }
    }

    fun onUbicacionCapturada(coordenadas: String) {
        _trasladoForm.update { it.copy(ubicacionGps = coordenadas) }
    }

    fun onFotoCapturada(uriString: String) {
        _trasladoForm.update { it.copy(fotoUri = uriString) }
    }

    fun validarYGuardarTraslado(): Boolean {
        val form = _trasladoForm.value
        val kmNum = form.kmDeclarados.toIntOrNull()
        val peajeNum = form.peaje.toIntOrNull()

        val errores = TrasladoErrores(
            horaInicio = if (form.horaInicio.isBlank()) "Ingrese hora de inicio" else null,
            horaFin = if (form.horaFin.isBlank()) "Ingrese hora de término" else null,
            kmDeclarados = if (kmNum == null || kmNum <= 0) "Ingrese un kilometraje mayor a 0" else null,
            peaje = if (peajeNum == null || peajeNum < 0) "Ingrese monto de peaje válido (0 o más)" else null
        )

        val hayErrores = listOfNotNull(
            errores.horaInicio,
            errores.horaFin,
            errores.kmDeclarados,
            errores.peaje
        ).isNotEmpty()

        _trasladoForm.update { it.copy(errores = errores) }
        if (hayErrores) return false

        val destino = _destinos.value[form.destinoIndex]
        val vehiculo = _vehiculos.value[form.vehiculoIndex]
        val tarifaActual = _tarifaCombustible.value
        val kmFinal = kmNum!!
        val peajeFinal = peajeNum!!

        val costoComb = Traslado.calcularCostoCombustible(
            kmDeclarados = kmFinal,
            rendimientoKmLitro = vehiculo.rendimientoKmLitro,
            tarifaPorLitro = tarifaActual
        )
        val costoTotal = costoComb + peajeFinal
        val desviacion = Traslado.detectarDesviacion(
            kmDeclarados = kmFinal,
            kmOficiales = destino.distanciaOficialKm
        )

        val nombreTecnico = _loginState.value.nombre.ifBlank { "Técnico Terreno" }

        val nuevoTraslado = Traslado(
            id = System.currentTimeMillis(),
            tecnico = nombreTecnico,
            vehiculo = vehiculo.nombre,
            tipoVehiculo = vehiculo.tipo,
            destino = destino.nombre,
            ciudad = destino.ciudad,
            horaInicio = form.horaInicio,
            horaFin = form.horaFin,
            kmOficiales = destino.distanciaOficialKm,
            kmDeclarados = kmFinal,
            peaje = peajeFinal,
            tarifaCombustible = tarifaActual,
            costoCombustible = costoComb,
            costoTotal = costoTotal,
            tieneDesviacion = desviacion,
            ubicacionGps = form.ubicacionGps,
            fotoUri = form.fotoUri,
            sincronizado = _modoOnline.value,
            estadoValidacion = "Pendiente"
        )

        viewModelScope.launch {
            val nuevaLista = listOf(nuevoTraslado) + _traslados.value
            _traslados.value = nuevaLista
            dataStore.guardarTraslados(nuevaLista)

            // Limpiamos campos del viaje dejando listo para la siguiente visita
            _trasladoForm.value = TrasladoUiState(
                destinoIndex = 0,
                vehiculoIndex = form.vehiculoIndex,
                peaje = _destinos.value.first().peajeReferencial.toString()
            )

            val textoEstado = if (_modoOnline.value) {
                "¡Traslado registrado y sincronizado exitosamente!"
            } else {
                "¡Traslado guardado en el teléfono (Modo Sin Conexión)!"
            }
            mostrarAvisoTemporal(textoEstado)
        }

        return true
    }

    // =========================================================================
    // 4. VALIDACIÓN POR JEFE DE SERVICIO TÉCNICO
    // =========================================================================

    fun actualizarValidacionTraslado(idTraslado: Long, nuevoEstado: String) {
        viewModelScope.launch {
            val actualizada = _traslados.value.map { traslado ->
                if (traslado.id == idTraslado) traslado.copy(estadoValidacion = nuevoEstado)
                else traslado
            }
            _traslados.value = actualizada
            dataStore.guardarTraslados(actualizada)
            mostrarAvisoTemporal("Traslado marcado como: $nuevoEstado")
        }
    }

    // =========================================================================
    // 5. ADMINISTRACIÓN DE TARIFAS (FUENTE PÚBLICA ENAP) Y DESTINOS
    // =========================================================================

    fun consultarTarifaFuentePublica() {
        viewModelScope.launch {
            _consultandoFuente.value = true
            delay(timeMillis = 1200) // Simula consulta a API pública de precios de combustible (CNE/ENAP Biobío)
            val precioPublicoVigente = 1345 // $/Litro referencial Gasolina 93 / Diésel promedio Región del Biobío
            _tarifaCombustible.value = precioPublicoVigente
            dataStore.guardarTarifaCombustible(precioPublicoVigente)
            _consultandoFuente.value = false
            mostrarAvisoTemporal("Tarifa actualizada desde fuente pública CNE/ENAP: $$precioPublicoVigente / L")
        }
    }

    fun guardarTarifaManual(nuevoPrecioTexto: String): Boolean {
        val precio = nuevoPrecioTexto.toIntOrNull()
        if (precio == null || precio < 500 || precio > 3000) return false
        viewModelScope.launch {
            _tarifaCombustible.value = precio
            dataStore.guardarTarifaCombustible(precio)
            mostrarAvisoTemporal("Tarifa centralizada actualizada a $$precio / L")
        }
        return true
    }

    fun agregarDestino(nombre: String, ciudad: String, kmTexto: String, peajeTexto: String): Boolean {
        val km = kmTexto.toIntOrNull()
        val peaje = peajeTexto.toIntOrNull()
        if (nombre.isBlank() || ciudad.isBlank() || km == null || km <= 0 || peaje == null || peaje < 0) {
            return false
        }
        val nuevo = Destino(
            nombre = nombre.trim(),
            ciudad = ciudad.trim(),
            distanciaOficialKm = km,
            peajeReferencial = peaje
        )
        _destinos.update { it + nuevo }
        mostrarAvisoTemporal("Cliente '${nuevo.nombre}' agregado al catastro.")
        return true
    }

    fun eliminarDestino(index: Int) {
        val listaActual = _destinos.value
        if (listaActual.size <= 1) {
            mostrarAvisoTemporal("Debe mantenerse al menos 1 destino en el catastro.")
            return
        }
        val eliminado = listaActual.getOrNull(index) ?: return
        val nuevaLista = listaActual.filterIndexed { i, _ -> i != index }
        _destinos.value = nuevaLista

        // Ajustamos el índice seleccionado en el formulario para evitar errores de rango
        if (_trasladoForm.value.destinoIndex >= nuevaLista.size) {
            _trasladoForm.update {
                it.copy(
                    destinoIndex = 0,
                    peaje = nuevaLista.first().peajeReferencial.toString()
                )
            }
        }
        mostrarAvisoTemporal("Destino '${eliminado.nombre}' eliminado.")
    }

    // Datos iniciales para evidenciar el funcionamiento inmediato ante el docente
    private fun crearTrasladosEjemplo(tarifa: Int): List<Traslado> {
        val costo1 = Traslado.calcularCostoCombustible(16, 14.5, tarifa)
        val viaje1 = Traslado(
            id = 1001L,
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
            tarifaCombustible = tarifa,
            costoCombustible = costo1,
            costoTotal = costo1,
            tieneDesviacion = Traslado.detectarDesviacion(17, 16),
            ubicacionGps = "Lat: -36.7953, Lon: -73.0614",
            fotoUri = "",
            sincronizado = true,
            estadoValidacion = "Validado"
        )

        val costo2 = Traslado.calcularCostoCombustible(260, 12.5, tarifa)
        val viaje2 = Traslado(
            id = 1002L,
            tecnico = "Camila Soto",
            vehiculo = "Chevrolet Sail (JKLM-56)",
            tipoVehiculo = "Particular",
            destino = "Centro de Diálisis Chillán",
            ciudad = "Chillán",
            horaInicio = "11:00",
            horaFin = "15:20",
            kmOficiales = 204,
            kmDeclarados = 260, // Supera >20% la distancia oficial -> Detecta desviación
            peaje = 5600,
            tarifaCombustible = tarifa,
            costoCombustible = costo2,
            costoTotal = costo2 + 5600,
            tieneDesviacion = Traslado.detectarDesviacion(260, 204),
            ubicacionGps = "Lat: -36.6063, Lon: -72.1023",
            fotoUri = "",
            sincronizado = true,
            estadoValidacion = "Pendiente"
        )
        return listOf(viaje2, viaje1)
    }
}
