package com.example.teqruta.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.teqruta.model.Destino
import com.example.teqruta.model.Traslado
import com.example.teqruta.model.Vehiculo

@Entity(tableName = "traslados")
data class TrasladoEntity(
    @PrimaryKey val id: Long,
    val remoteId: Long? = null,
    val tecnico: String,
    val vehiculo: String,
    val tipoVehiculo: String,
    val destino: String,
    val ciudad: String,
    val horaInicio: String,
    val horaFin: String,
    val kmOficiales: Int,
    val kmDeclarados: Int,
    val peaje: Int,
    val tarifaCombustible: Int,
    val rendimientoKmLitro: Double,
    val costoCombustible: Int,
    val costoTotal: Int,
    val tieneDesviacion: Boolean,
    val ubicacionGps: String,
    val fotoUri: String,
    val sincronizado: Boolean,
    val estadoValidacion: String,
    val observacionJefatura: String,
    val fechaRegistro: String
)

@Entity(tableName = "destinos")
data class DestinoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nombre: String,
    val ciudad: String,
    val distanciaOficialKm: Int,
    val peajeReferencial: Int,
    val latitud: Double,
    val longitud: Double
)

@Entity(tableName = "vehiculos")
data class VehiculoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nombre: String,
    val tipo: String,
    val rendimientoKmLitro: Double
)

fun TrasladoEntity.toDomain(): Traslado = Traslado(
    id = id,
    remoteId = remoteId,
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
    costoTotal = costoTotal,
    tieneDesviacion = tieneDesviacion,
    ubicacionGps = ubicacionGps,
    fotoUri = fotoUri,
    sincronizado = sincronizado,
    estadoValidacion = estadoValidacion,
    observacionJefatura = observacionJefatura,
    fechaRegistro = fechaRegistro
)

fun Traslado.toEntity(): TrasladoEntity = TrasladoEntity(
    id = id,
    remoteId = remoteId,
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
    costoTotal = costoTotal,
    tieneDesviacion = tieneDesviacion,
    ubicacionGps = ubicacionGps,
    fotoUri = fotoUri,
    sincronizado = sincronizado,
    estadoValidacion = estadoValidacion,
    observacionJefatura = observacionJefatura,
    fechaRegistro = fechaRegistro
)

fun DestinoEntity.toDomain(): Destino = Destino(
    id = id,
    nombre = nombre,
    ciudad = ciudad,
    distanciaOficialKm = distanciaOficialKm,
    peajeReferencial = peajeReferencial,
    latitud = latitud,
    longitud = longitud
)

fun Destino.toEntity(): DestinoEntity = DestinoEntity(
    id = id,
    nombre = nombre,
    ciudad = ciudad,
    distanciaOficialKm = distanciaOficialKm,
    peajeReferencial = peajeReferencial,
    latitud = latitud,
    longitud = longitud
)

fun VehiculoEntity.toDomain(): Vehiculo = Vehiculo(
    id = id,
    nombre = nombre,
    tipo = tipo,
    rendimientoKmLitro = rendimientoKmLitro
)

fun Vehiculo.toEntity(): VehiculoEntity = VehiculoEntity(
    id = id,
    nombre = nombre,
    tipo = tipo,
    rendimientoKmLitro = rendimientoKmLitro
)
