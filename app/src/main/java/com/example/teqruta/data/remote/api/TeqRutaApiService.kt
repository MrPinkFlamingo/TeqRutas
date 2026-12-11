package com.example.teqruta.data.remote.api

import com.example.teqruta.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface TeqRutaApiService {

    // Autenticación
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<LoginResponseDto>

    @GET("auth/usuarios")
    suspend fun getUsuarios(): Response<List<UsuarioDto>>

    // Catálogos
    @GET("vehiculos")
    suspend fun getTodosLosVehiculos(): Response<List<VehiculoDto>>

    @GET("vehiculos/disponibles")
    suspend fun getVehiculosDisponibles(): Response<List<VehiculoDto>>

    @GET("destinos")
    suspend fun getTodosLosDestinos(): Response<List<DestinoDto>>

    @GET("destinos/activos")
    suspend fun getDestinosActivos(): Response<List<DestinoDto>>

    // Traslados
    @GET("traslados")
    suspend fun getTodosLosTraslados(): Response<List<TrasladoResponseDto>>

    @GET("traslados/tecnico/{tecnicoId}")
    suspend fun getTrasladosTecnico(
        @Path("tecnicoId") tecnicoId: Int
    ): Response<List<TrasladoResponseDto>>

    @GET("traslados/tecnico/{tecnicoId}/activo")
    suspend fun getTrasladoActivo(
        @Path("tecnicoId") tecnicoId: Int
    ): Response<TrasladoResponseDto>

    @GET("traslados/pendientes")
    suspend fun getPendientesValidacion(): Response<List<TrasladoResponseDto>>

    @GET("traslados/desviaciones")
    suspend fun getPendientesConDesviacion(): Response<List<TrasladoResponseDto>>

    @POST("traslados")
    suspend fun iniciarTraslado(
        @Body request: IniciarTrasladoDto
    ): Response<TrasladoResponseDto>

    @PUT("traslados/{id}/finalizar")
    suspend fun finalizarTraslado(
        @Path("id") id: Int,
        @Body request: FinalizarTrasladoDto
    ): Response<TrasladoResponseDto>

    @PUT("traslados/{id}/aprobar")
    suspend fun aprobarTraslado(
        @Path("id") id: Int,
        @Body request: AprobarTrasladoDto
    ): Response<TrasladoResponseDto>

    @PUT("traslados/{id}/ajustar")
    suspend fun ajustarTraslado(
        @Path("id") id: Int,
        @Body request: AjustarTrasladoDto
    ): Response<TrasladoResponseDto>

    @POST("traslados/sync")
    suspend fun sincronizarLote(
        @Body request: SyncBatchDto
    ): Response<SyncBatchResponseDto>
}
