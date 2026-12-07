package com.example.electricapp.data.remote

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ProtocoloApi {

    @GET("api/aislacion/filtro")
    suspend fun filtrarAislaciones(
        @Query("tag") tag: String?,
        @Query("instalacion") instalacion: String?
    ): List<AislacionResponse>

    @GET("api/aislacion/protocolo/{idProtocolo}")
    suspend fun aislacionesDeProtocolo(@Path("idProtocolo") idProtocolo: Long): List<AislacionResponse>

    @GET("api/protocolos/{id}")
    suspend fun obtenerProtocolo(@Path("id") id: Long): ProtocoloResponse

    @PUT("api/protocolos/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Body request: CambiarEstadoProtocoloRequest
    ): ProtocoloResponse

    @GET("api/protocolos")
    suspend fun listarProtocolos(): List<ProtocoloResponse>

    @GET("api/protocolos/tecnico/{idTecnico}")
    suspend fun protocolosDelTecnico(@Path("idTecnico") idTecnico: Long): List<ProtocoloResponse>

    @POST("api/protocolos")
    suspend fun crearProtocolo(@Body datos: CrearProtocoloRequest): ProtocoloResponse

    @POST("api/aislacion")
    suspend fun crearAislacion(@Body datos: CrearAislacionRequest): AislacionResponse

    @GET("api/aislacion/devanados")
    suspend fun listarDevanados(): List<String>


    @GET("api/protocolos/estado/PENDIENTE")
    suspend fun listarAnulables(): List<ProtocoloResponse>


    @PUT("api/protocolos/{id}/anular")
    suspend fun anularProtocolo(@Path("id") id: Long, @Body request: AnularProtocolosRequest): ProtocoloResponse

    @Multipart
    @POST("api/protocolos/{id}/foto")
    suspend fun subirFoto(@Path("id") id: Long, @Part archivo: MultipartBody.Part): ProtocoloResponse

    @GET("api/protocolos/{id}/foto")
    suspend fun obtenerFoto(@Path("id") id: Long): ResponseBody
}
