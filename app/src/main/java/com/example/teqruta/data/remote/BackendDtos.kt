package com.example.teqruta.data.remote

import com.google.gson.annotations.SerializedName

data class HealthResponseDto(
    @SerializedName("service") val service: String = "",
    @SerializedName("status") val status: String = ""
)

// ms-usuarios (:8081)
data class LoginRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("clave") val clave: String,
    @SerializedName("perfil") val perfil: String
)

data class RegisterRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("clave") val clave: String,
    @SerializedName("perfil") val perfil: String,
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("cargo") val cargo: String = ""
)

data class RecoverSolicitarRequestDto(
    @SerializedName("correo") val correo: String
)

data class RecoverConfirmRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nuevaClave") val nuevaClave: String
)

data class RecoverResponseDto(
    @SerializedName("exitoso") val exitoso: Boolean = false,
    @SerializedName("codigoDemo") val codigoDemo: String? = null,
    @SerializedName("mensaje") val mensaje: String = ""
)

data class UpdatePerfilRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("cargo") val cargo: String = "",
    @SerializedName("perfil") val perfil: String? = null,
    @SerializedName("fotoPerfil") val fotoPerfil: String = "",
    @SerializedName("nuevaClave") val nuevaClave: String? = null
)

data class UsuarioResumenDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("perfil") val perfil: String = "Técnico",
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("cargo") val cargo: String = "",
    @SerializedName("fotoPerfil") val fotoPerfil: String = "",
    @SerializedName("activo") val activo: Boolean = true
)

data class AuthResponseDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("perfil") val perfil: String = "Técnico",
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("cargo") val cargo: String = "",
    @SerializedName("fotoPerfil") val fotoPerfil: String = "",
    @SerializedName("token") val token: String = "",
    @SerializedName("autenticado") val autenticado: Boolean = false,
    @SerializedName("mensaje") val mensaje: String = ""
)

// ms-catalogo (:8082)
data class DestinoDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("ciudad") val ciudad: String,
    @SerializedName("distanciaOficialKm") val distanciaOficialKm: Int,
    @SerializedName("peajeReferencial") val peajeReferencial: Int,
    @SerializedName("latitud") val latitud: Double? = -36.8270,
    @SerializedName("longitud") val longitud: Double? = -73.0503
)

data class VehiculoDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("rendimientoKmLitro") val rendimientoKmLitro: Double
)

data class TarifaDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("precioLitro") val precioLitro: Int,
    @SerializedName("fuente") val fuente: String = "",
    @SerializedName("actualizadoEn") val actualizadoEn: String = ""
)

data class TarifaUpdateRequestDto(
    @SerializedName("precioLitro") val precioLitro: Int,
    @SerializedName("fuente") val fuente: String
)

// ms-traslados (:8083)
data class TrasladoRequestDto(
    @SerializedName("clienteLocalId") val clienteLocalId: Long,
    @SerializedName("tecnico") val tecnico: String,
    @SerializedName("vehiculo") val vehiculo: String,
    @SerializedName("tipoVehiculo") val tipoVehiculo: String,
    @SerializedName("destino") val destino: String,
    @SerializedName("ciudad") val ciudad: String,
    @SerializedName("horaInicio") val horaInicio: String,
    @SerializedName("horaFin") val horaFin: String,
    @SerializedName("kmOficiales") val kmOficiales: Int,
    @SerializedName("kmDeclarados") val kmDeclarados: Int,
    @SerializedName("peaje") val peaje: Int,
    @SerializedName("tarifaCombustible") val tarifaCombustible: Int,
    @SerializedName("rendimientoKmLitro") val rendimientoKmLitro: Double,
    @SerializedName("costoCombustible") val costoCombustible: Int,
    @SerializedName("ubicacionGps") val ubicacionGps: String,
    @SerializedName("fotoUri") val fotoUri: String,
    @SerializedName("estadoValidacion") val estadoValidacion: String,
    @SerializedName("observacionJefatura") val observacionJefatura: String
)

data class TrasladoResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("clienteLocalId") val clienteLocalId: Long? = null,
    @SerializedName("tecnico") val tecnico: String,
    @SerializedName("vehiculo") val vehiculo: String,
    @SerializedName("tipoVehiculo") val tipoVehiculo: String,
    @SerializedName("destino") val destino: String,
    @SerializedName("ciudad") val ciudad: String,
    @SerializedName("horaInicio") val horaInicio: String,
    @SerializedName("horaFin") val horaFin: String,
    @SerializedName("kmOficiales") val kmOficiales: Int,
    @SerializedName("kmDeclarados") val kmDeclarados: Int,
    @SerializedName("peaje") val peaje: Int,
    @SerializedName("tarifaCombustible") val tarifaCombustible: Int,
    @SerializedName("rendimientoKmLitro") val rendimientoKmLitro: Double = 14.5,
    @SerializedName("costoCombustible") val costoCombustible: Int,
    @SerializedName("costoTotal") val costoTotal: Int,
    @SerializedName("tieneDesviacion") val tieneDesviacion: Boolean,
    @SerializedName("ubicacionGps") val ubicacionGps: String? = "",
    @SerializedName("fotoUri") val fotoUri: String? = "",
    @SerializedName("estadoValidacion") val estadoValidacion: String = "Pendiente",
    @SerializedName("observacionJefatura") val observacionJefatura: String? = "",
    @SerializedName("fechaRegistro") val fechaRegistro: String? = ""
)

data class ValidacionRequestDto(
    @SerializedName("estadoValidacion") val estadoValidacion: String,
    @SerializedName("observacionJefatura") val observacionJefatura: String = ""
)
