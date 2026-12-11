package com.example.teqruta.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuariosApiService {
    @GET("api/health")
    suspend fun health(): HealthResponseDto

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("api/auth/recover/solicitar")
    suspend fun solicitarRecuperacion(@Body request: RecoverSolicitarRequestDto): Response<RecoverResponseDto>

    @POST("api/auth/recover")
    suspend fun confirmarRecuperacion(@Body request: RecoverConfirmRequestDto): Response<RecoverResponseDto>

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioResumenDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body request: UpdatePerfilRequestDto
    ): Response<UsuarioResumenDto>

    @PATCH("api/usuarios/{id}/perfil")
    suspend fun cambiarPerfil(
        @Path("id") id: Long,
        @Body body: Map<String, String>
    ): Response<UsuarioResumenDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
}

interface CatalogoApiService {
    @GET("api/health")
    suspend fun health(): HealthResponseDto

    @GET("api/destinos")
    suspend fun listarDestinos(): List<DestinoDto>

    @POST("api/destinos")
    suspend fun crearDestino(@Body request: DestinoDto): DestinoDto

    @DELETE("api/destinos/{id}")
    suspend fun eliminarDestino(@Path("id") id: Long): Response<Unit>

    @GET("api/vehiculos")
    suspend fun listarVehiculos(): List<VehiculoDto>

    @GET("api/tarifa")
    suspend fun obtenerTarifa(): TarifaDto

    @PUT("api/tarifa")
    suspend fun actualizarTarifa(@Body request: TarifaUpdateRequestDto): TarifaDto
}

interface TrasladosApiService {
    @GET("api/health")
    suspend fun health(): HealthResponseDto

    @GET("api/traslados")
    suspend fun listarTraslados(): List<TrasladoResponseDto>

    @POST("api/traslados")
    suspend fun registrarTraslado(@Body request: TrasladoRequestDto): TrasladoResponseDto

    @POST("api/traslados/sync")
    suspend fun sincronizarLote(@Body lote: List<TrasladoRequestDto>): List<TrasladoResponseDto>

    @PATCH("api/traslados/{id}/validacion")
    suspend fun actualizarValidacion(
        @Path("id") id: Long,
        @Body request: ValidacionRequestDto
    ): TrasladoResponseDto

    @DELETE("api/traslados/{id}")
    suspend fun eliminarTraslado(@Path("id") id: Long): Response<Unit>
}
