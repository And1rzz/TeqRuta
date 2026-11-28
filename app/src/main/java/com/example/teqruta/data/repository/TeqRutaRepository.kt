package com.example.teqruta.data.repository

import com.example.teqruta.data.SesionGuardada
import com.example.teqruta.data.TeqRutaDataStore
import com.example.teqruta.data.local.DestinoDao
import com.example.teqruta.data.local.TrasladoDao
import com.example.teqruta.data.local.VehiculoDao
import com.example.teqruta.data.local.toDomain
import com.example.teqruta.data.local.toEntity
import com.example.teqruta.data.remote.DestinoDto
import com.example.teqruta.data.remote.LoginRequestDto
import com.example.teqruta.data.remote.MindicadorApiService
import com.example.teqruta.data.remote.OpenMeteoApiService
import com.example.teqruta.data.remote.RetrofitProvider
import com.example.teqruta.data.remote.TarifaUpdateRequestDto
import com.example.teqruta.data.remote.TrasladoRequestDto
import com.example.teqruta.data.remote.TrasladoResponseDto
import com.example.teqruta.data.remote.ValidacionRequestDto
import com.example.teqruta.model.ClimaRuta
import com.example.teqruta.model.Destino
import com.example.teqruta.model.EstadoMicroservicios
import com.example.teqruta.model.IndicadoresEconomicos
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Validadores
import com.example.teqruta.model.Vehiculo
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AuthOperationResult(
    val exitoso: Boolean,
    val remoto: Boolean,
    val mensaje: String
)

data class SyncOperationResult(
    val sincronizados: Int,
    val mensaje: String,
    val exitoRemoto: Boolean
)

data class IndicadoresResult(
    val indicadores: IndicadoresEconomicos,
    val mensaje: String
)

interface TeqRutaRepository {
    fun observarTraslados(): Flow<List<Traslado>>
    fun observarDestinos(): Flow<List<Destino>>
    fun observarVehiculos(): Flow<List<Vehiculo>>
    fun observarModoOnline(): Flow<Boolean>
    fun observarTarifa(): Flow<Int>
    fun observarFuenteTarifa(): Flow<String>
    fun observarBackendHost(): Flow<String>
    fun observarSesion(): Flow<SesionGuardada>
    fun observarIndicadoresCache(): Flow<IndicadoresEconomicos>

    suspend fun inicializarDatos()
    suspend fun autenticar(nombre: String, correo: String, clave: String, perfil: String): AuthOperationResult
    suspend fun actualizarPerfilSesion(nuevoPerfil: String)
    suspend fun cerrarSesion()
    suspend fun guardarModoOnline(online: Boolean)
    suspend fun guardarBackendHost(host: String)
    suspend fun verificarMicroservicios(): EstadoMicroservicios
    suspend fun registrarTraslado(traslado: Traslado, modoOnline: Boolean): Pair<Traslado, String>
    suspend fun sincronizarPendientes(): SyncOperationResult
    suspend fun actualizarValidacion(idLocal: Long, nuevoEstado: String, observacion: String): String
    suspend fun eliminarTraslado(idLocal: Long): String
    suspend fun agregarDestino(destino: Destino): String
    suspend fun eliminarDestino(destino: Destino): String
    suspend fun actualizarTarifa(precio: Int, fuente: String): String
    suspend fun consultarIndicadoresExternos(): IndicadoresResult
    suspend fun consultarClimaDestino(lat: Double, lon: Double, ubicacion: String): ClimaRuta
}

class TeqRutaRepositoryImpl(
    private val trasladoDao: TrasladoDao,
    private val destinoDao: DestinoDao,
    private val vehiculoDao: VehiculoDao,
    private val dataStore: TeqRutaDataStore,
    private val mindicadorApi: MindicadorApiService = RetrofitProvider.mindicadorApi,
    private val openMeteoApi: OpenMeteoApiService = RetrofitProvider.openMeteoApi
) : TeqRutaRepository {

    override fun observarTraslados(): Flow<List<Traslado>> =
        trasladoDao.observarTodos().map { list -> list.map { it.toDomain() } }

    override fun observarDestinos(): Flow<List<Destino>> =
        destinoDao.observarTodos().map { list -> list.map { it.toDomain() } }

    override fun observarVehiculos(): Flow<List<Vehiculo>> =
        vehiculoDao.observarTodos().map { list -> list.map { it.toDomain() } }

    override fun observarModoOnline(): Flow<Boolean> = dataStore.obtenerModoOnline()
    override fun observarTarifa(): Flow<Int> = dataStore.obtenerTarifaCombustible()
    override fun observarFuenteTarifa(): Flow<String> = dataStore.obtenerFuenteTarifa()
    override fun observarBackendHost(): Flow<String> = dataStore.obtenerBackendHost()
    override fun observarSesion(): Flow<SesionGuardada> = dataStore.obtenerSesion()
    override fun observarIndicadoresCache(): Flow<IndicadoresEconomicos> = dataStore.obtenerIndicadoresCache()

    override suspend fun inicializarDatos() {
        if (destinoDao.contar() == 0) {
            destinoDao.insertarTodos(destinosIniciales().map { it.toEntity() })
        }
        if (vehiculoDao.contar() == 0) {
            vehiculoDao.insertarTodos(vehiculosIniciales().map { it.toEntity() })
        }
        val tarifaActual = dataStore.obtenerTarifaCombustible().first()
        if (trasladoDao.contar() == 0) {
            trasladoDao.insertarTodos(trasladosEjemplo(tarifaActual).map { it.toEntity() })
        }

        // Intento silencioso de traer catálogo y traslados frescos desde Spring Boot si estamos online
        if (dataStore.obtenerModoOnline().first()) {
            refrescarDesdeMicroservicios()
        }
    }

    private suspend fun refrescarDesdeMicroservicios() {
        val host = dataStore.obtenerBackendHost().first()
        runCatching {
            val catalogo = RetrofitProvider.catalogoApi(host)
            val destinosRemotos = catalogo.listarDestinos()
            if (destinosRemotos.isNotEmpty()) {
                destinoDao.eliminarTodos()
                destinoDao.insertarTodos(
                    destinosRemotos.map {
                        Destino(
                            id = it.id ?: 0L,
                            nombre = it.nombre,
                            ciudad = it.ciudad,
                            distanciaOficialKm = it.distanciaOficialKm,
                            peajeReferencial = it.peajeReferencial,
                            latitud = it.latitud ?: -36.8270,
                            longitud = it.longitud ?: -73.0503
                        ).toEntity()
                    }
                )
            }
            val vehiculosRemotos = catalogo.listarVehiculos()
            if (vehiculosRemotos.isNotEmpty()) {
                vehiculoDao.eliminarTodos()
                vehiculoDao.insertarTodos(
                    vehiculosRemotos.map {
                        Vehiculo(
                            id = it.id ?: 0L,
                            nombre = it.nombre,
                            tipo = it.tipo,
                            rendimientoKmLitro = it.rendimientoKmLitro
                        ).toEntity()
                    }
                )
            }
            val tarifaRemota = catalogo.obtenerTarifa()
            dataStore.guardarTarifaCombustible(tarifaRemota.precioLitro, tarifaRemota.fuente)
        }

        runCatching {
            val remotos = RetrofitProvider.trasladosApi(host).listarTraslados()
            fusionarTrasladosRemotos(remotos)
        }
    }

    private suspend fun fusionarTrasladosRemotos(remotos: List<TrasladoResponseDto>) {
        if (remotos.isEmpty()) return
        val locales = trasladoDao.obtenerTodos()
        val porLocalId = locales.associateBy { it.id }

        val aGuardar = remotos.map { dto ->
            val localId = dto.clienteLocalId ?: dto.id
            val existente = porLocalId[localId]
            Traslado(
                id = localId,
                remoteId = dto.id,
                tecnico = dto.tecnico,
                vehiculo = dto.vehiculo,
                tipoVehiculo = dto.tipoVehiculo,
                destino = dto.destino,
                ciudad = dto.ciudad,
                horaInicio = dto.horaInicio,
                horaFin = dto.horaFin,
                kmOficiales = dto.kmOficiales,
                kmDeclarados = dto.kmDeclarados,
                peaje = dto.peaje,
                tarifaCombustible = dto.tarifaCombustible,
                rendimientoKmLitro = dto.rendimientoKmLitro,
                costoCombustible = dto.costoCombustible,
                costoTotal = dto.costoTotal,
                tieneDesviacion = dto.tieneDesviacion,
                ubicacionGps = dto.ubicacionGps ?: "Sin ubicación capturada",
                fotoUri = if (!existente?.fotoUri.isNullOrBlank()) existente!!.fotoUri else (dto.fotoUri ?: ""),
                sincronizado = true,
                estadoValidacion = dto.estadoValidacion,
                observacionJefatura = dto.observacionJefatura ?: "",
                fechaRegistro = dto.fechaRegistro ?: ""
            ).toEntity()
        }
        trasladoDao.insertarTodos(aGuardar)
    }

    override suspend fun autenticar(
        nombre: String,
        correo: String,
        clave: String,
        perfil: String
    ): AuthOperationResult {
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()

        if (online) {
            try {
                val resp = RetrofitProvider.usuariosApi(host).login(
                    LoginRequestDto(
                        nombre = nombre.trim(),
                        correo = correo.trim(),
                        clave = clave,
                        perfil = perfil
                    )
                )
                if (resp.isSuccessful && resp.body()?.autenticado == true) {
                    val body = resp.body()!!
                    dataStore.guardarSesion(
                        SesionGuardada(
                            activa = true,
                            nombre = body.nombre,
                            correo = body.correo,
                            perfil = body.perfil,
                            token = body.token
                        )
                    )
                    return AuthOperationResult(
                        exitoso = true,
                        remoto = true,
                        mensaje = body.mensaje.ifBlank { "Autenticado con ms-usuarios" }
                    )
                } else if (resp.code() == 401) {
                    return AuthOperationResult(
                        exitoso = false,
                        remoto = true,
                        mensaje = "Contraseña incorrecta en servidor para ${correo.trim()}"
                    )
                }
            } catch (_: Exception) {
                // Fallback offline controlado si el backend no está levantado
            }
        }

        dataStore.guardarSesion(
            SesionGuardada(
                activa = true,
                nombre = nombre.trim(),
                correo = correo.trim(),
                perfil = perfil,
                token = "offline-session"
            )
        )
        return AuthOperationResult(
            exitoso = true,
            remoto = false,
            mensaje = "Sesión iniciada en modo local (offline-first)"
        )
    }

    override suspend fun actualizarPerfilSesion(nuevoPerfil: String) {
        val actual = dataStore.obtenerSesion().first()
        dataStore.guardarSesion(actual.copy(perfil = nuevoPerfil))
    }

    override suspend fun cerrarSesion() {
        dataStore.limpiarSesion()
    }

    override suspend fun guardarModoOnline(online: Boolean) {
        dataStore.guardarModoOnline(online)
    }

    override suspend fun guardarBackendHost(host: String) {
        dataStore.guardarBackendHost(host)
    }

    override suspend fun verificarMicroservicios(): EstadoMicroservicios = coroutineScope {
        val host = dataStore.obtenerBackendHost().first()
        val u = async { runCatching { RetrofitProvider.usuariosApi(host).health().status == "UP" }.getOrDefault(false) }
        val c = async { runCatching { RetrofitProvider.catalogoApi(host).health().status == "UP" }.getOrDefault(false) }
        val t = async { runCatching { RetrofitProvider.trasladosApi(host).health().status == "UP" }.getOrDefault(false) }
        EstadoMicroservicios(
            usuariosUp = u.await(),
            catalogoUp = c.await(),
            trasladosUp = t.await(),
            hostActual = host,
            verificando = false
        )
    }

    override suspend fun registrarTraslado(
        traslado: Traslado,
        modoOnline: Boolean
    ): Pair<Traslado, String> {
        // 1. Siempre guardamos primero en Room (garantía offline-first, cero pérdida de datos)
        val localInicial = traslado.copy(sincronizado = false)
        trasladoDao.insertar(localInicial.toEntity())

        if (!modoOnline) {
            return localInicial to "Traslado guardado en Room (Modo Sin Conexión)."
        }

        // 2. Intentar sincronizar inmediatamente con ms-traslados (:8083)
        val host = dataStore.obtenerBackendHost().first()
        return try {
            val respuesta = RetrofitProvider.trasladosApi(host).registrarTraslado(localInicial.toRequestDto())
            val sincronizado = localInicial.copy(
                remoteId = respuesta.id,
                costoCombustible = respuesta.costoCombustible,
                costoTotal = respuesta.costoTotal,
                tieneDesviacion = respuesta.tieneDesviacion,
                sincronizado = true
            )
            trasladoDao.insertar(sincronizado.toEntity())
            sincronizado to "Traslado registrado en Room y sincronizado con Spring Boot (ID #${respuesta.id})."
        } catch (_: Exception) {
            localInicial to "Guardado en Room (pendiente de sincronizar: backend no disponible)."
        }
    }

    override suspend fun sincronizarPendientes(): SyncOperationResult {
        val host = dataStore.obtenerBackendHost().first()
        val pendientes = trasladoDao.obtenerNoSincronizados().map { it.toDomain() }

        return try {
            val api = RetrofitProvider.trasladosApi(host)
            var count = 0
            if (pendientes.isNotEmpty()) {
                val lote = pendientes.map { it.toRequestDto() }
                val respuestas = api.sincronizarLote(lote)
                respuestas.forEach { dto ->
                    val localId = dto.clienteLocalId ?: dto.id
                    trasladoDao.marcarSincronizado(localId, dto.id)
                }
                count = respuestas.size
            }
            // Refrescar catálogo y traslados del servidor
            refrescarDesdeMicroservicios()
            val msg = if (count > 0) {
                "¡Sincronización exitosa! $count traslado(s) enviados a Spring Boot."
            } else {
                "Conectado a Spring Boot. Todos los datos están al día."
            }
            SyncOperationResult(sincronizados = count, mensaje = msg, exitoRemoto = true)
        } catch (_: Exception) {
            SyncOperationResult(
                sincronizados = 0,
                mensaje = "No se pudo conectar con Spring Boot ($host:8083). Tus ${pendientes.size} viaje(s) siguen respaldados en Room.",
                exitoRemoto = false
            )
        }
    }

    override suspend fun actualizarValidacion(
        idLocal: Long,
        nuevoEstado: String,
        observacion: String
    ): String {
        trasladoDao.actualizarValidacion(idLocal, nuevoEstado, observacion)
        val entidad = trasladoDao.obtenerPorId(idLocal)
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()

        if (online && entidad?.remoteId != null) {
            runCatching {
                RetrofitProvider.trasladosApi(host).actualizarValidacion(
                    id = entidad.remoteId,
                    request = ValidacionRequestDto(nuevoEstado, observacion)
                )
                return "Traslado marcado como '$nuevoEstado' (actualizado en Spring Boot)."
            }
        }
        return "Traslado marcado como '$nuevoEstado' en base local Room."
    }

    override suspend fun eliminarTraslado(idLocal: Long): String {
        val entidad = trasladoDao.obtenerPorId(idLocal)
        trasladoDao.eliminarPorId(idLocal)
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()

        if (online && entidad?.remoteId != null) {
            runCatching {
                RetrofitProvider.trasladosApi(host).eliminarTraslado(entidad.remoteId)
                return "Traslado eliminado local y remotamente."
            }
        }
        return "Traslado eliminado del registro local."
    }

    override suspend fun agregarDestino(destino: Destino): String {
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()

        if (online) {
            runCatching {
                val creado = RetrofitProvider.catalogoApi(host).crearDestino(
                    DestinoDto(
                        nombre = destino.nombre,
                        ciudad = destino.ciudad,
                        distanciaOficialKm = destino.distanciaOficialKm,
                        peajeReferencial = destino.peajeReferencial,
                        latitud = destino.latitud,
                        longitud = destino.longitud
                    )
                )
                destinoDao.insertar(destino.copy(id = creado.id ?: 0L).toEntity())
                return "Cliente '${destino.nombre}' guardado en Room y ms-catalogo."
            }
        }
        destinoDao.insertar(destino.toEntity())
        return "Cliente '${destino.nombre}' guardado en base local Room."
    }

    override suspend fun eliminarDestino(destino: Destino): String {
        if (destinoDao.contar() <= 1) {
            return "Debe mantenerse al menos 1 destino en el catastro."
        }
        destinoDao.eliminarPorId(destino.id)
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()
        if (online && destino.id > 0L) {
            runCatching { RetrofitProvider.catalogoApi(host).eliminarDestino(destino.id) }
        }
        return "Destino '${destino.nombre}' eliminado."
    }

    override suspend fun actualizarTarifa(precio: Int, fuente: String): String {
        dataStore.guardarTarifaCombustible(precio, fuente)
        val online = dataStore.obtenerModoOnline().first()
        val host = dataStore.obtenerBackendHost().first()
        if (online) {
            runCatching {
                RetrofitProvider.catalogoApi(host).actualizarTarifa(TarifaUpdateRequestDto(precio, fuente))
                return "Tarifa actualizada a ${Validadores.formatearClp(precio)}/L (sincronizada con ms-catalogo)."
            }
        }
        return "Tarifa actualizada localmente a ${Validadores.formatearClp(precio)}/L."
    }

    override suspend fun consultarIndicadoresExternos(): IndicadoresResult {
        return try {
            val resp = mindicadorApi.obtenerIndicadores()
            val uf = resp.uf?.valor ?: 38500.0
            val dolar = resp.dolar?.valor ?: 950.0
            val utm = resp.utm?.valor ?: 67294.0
            val fechaCorta = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

            val indicadores = IndicadoresEconomicos(
                ufValor = uf,
                dolarValor = dolar,
                utmValor = utm,
                fechaConsulta = fechaCorta,
                fuente = "API Pública mindicador.cl (En vivo)",
                esEnVivo = true
            )
            dataStore.guardarIndicadores(indicadores)
            IndicadoresResult(
                indicadores = indicadores,
                mensaje = "Indicadores actualizados desde mindicador.cl (UF: ${Validadores.formatearClp(uf.toInt())} · USD: ${Validadores.formatearClp(dolar.toInt())})"
            )
        } catch (_: Exception) {
            val cache = dataStore.obtenerIndicadoresCache().first()
            IndicadoresResult(
                indicadores = cache,
                mensaje = "Sin acceso a mindicador.cl. Mostrando últimos valores en caché."
            )
        }
    }

    override suspend fun consultarClimaDestino(lat: Double, lon: Double, ubicacion: String): ClimaRuta {
        return try {
            val resp = openMeteoApi.obtenerClimaActual(latitude = lat, longitude = lon)
            val current = resp.current
            val code = current?.weatherCode ?: 0
            ClimaRuta(
                temperaturaC = current?.temperature2m ?: 16.0,
                velocidadVientoKmh = current?.windSpeed10m ?: 10.0,
                codigoClima = code,
                descripcion = Validadores.describirCodigoClima(code),
                ubicacion = ubicacion,
                esEnVivo = true
            )
        } catch (_: Exception) {
            ClimaRuta(
                temperaturaC = 0.0,
                velocidadVientoKmh = 0.0,
                codigoClima = -1,
                descripcion = "Clima no disponible sin conexión",
                ubicacion = ubicacion,
                esEnVivo = false
            )
        }
    }

    private fun Traslado.toRequestDto(): TrasladoRequestDto = TrasladoRequestDto(
        clienteLocalId = id,
        tecnico = tecnico,
        vehiculo = vehiculo,
        tipoVehiculo = tipoVehiculo,
        destino = destino,
        ciudad = ciudad,
        horaInicio = horaInicio,
        horaFin = horaFin,
        kmOficiales = kmOficiales,
        kmDeclarados = kmDeclarados,
        peaje = peaje,
        tarifaCombustible = tarifaCombustible,
        rendimientoKmLitro = rendimientoKmLitro,
        costoCombustible = costoCombustible,
        ubicacionGps = ubicacionGps,
        fotoUri = fotoUri,
        estadoValidacion = estadoValidacion,
        observacionJefatura = observacionJefatura
    )

    companion object {
        fun destinosIniciales(): List<Destino> = listOf(
            Destino(1, "Clínica Biobío", "Concepción", 16, 0, -36.7953, -73.0614),
            Destino(2, "Hospital G. Grant Benavente", "Concepción", 10, 0, -36.8277, -73.0439),
            Destino(3, "Centro de Diálisis Chillán", "Chillán", 204, 5600, -36.6063, -72.1023),
            Destino(4, "Clínica Los Ángeles", "Los Ángeles", 252, 6400, -37.4697, -72.3537),
            Destino(5, "Hospital H. Henríquez Aravena", "Temuco", 580, 12800, -38.7397, -72.5984)
        )

        fun vehiculosIniciales(): List<Vehiculo> = listOf(
            Vehiculo(1, "Citroën Berlingo (ABCD-12)", "Empresa", 14.5),
            Vehiculo(2, "Peugeot Partner (FGHI-34)", "Empresa", 15.0),
            Vehiculo(3, "Chevrolet Sail (JKLM-56)", "Particular", 12.5)
        )

        fun trasladosEjemplo(tarifa: Int): List<Traslado> {
            val costo1 = Traslado.calcularCostoCombustible(17, 14.5, tarifa)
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
                rendimientoKmLitro = 14.5,
                costoCombustible = costo1,
                costoTotal = costo1,
                tieneDesviacion = Traslado.detectarDesviacion(17, 16),
                ubicacionGps = "Lat: -36.7953, Lon: -73.0614",
                fotoUri = "",
                sincronizado = true,
                estadoValidacion = "Validado",
                observacionJefatura = "Mantenimiento preventivo monitor multiparámetro.",
                fechaRegistro = "2026-11-28 10:35"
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
                kmDeclarados = 260,
                peaje = 5600,
                tarifaCombustible = tarifa,
                rendimientoKmLitro = 12.5,
                costoCombustible = costo2,
                costoTotal = costo2 + 5600,
                tieneDesviacion = Traslado.detectarDesviacion(260, 204),
                ubicacionGps = "Lat: -36.6063, Lon: -72.1023",
                fotoUri = "",
                sincronizado = true,
                estadoValidacion = "Pendiente",
                observacionJefatura = "",
                fechaRegistro = "2026-11-28 15:25"
            )
            return listOf(viaje2, viaje1)
        }
    }
}
