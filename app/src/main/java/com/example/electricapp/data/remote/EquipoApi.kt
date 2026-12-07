package com.example.electricapp.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface EquipoApi {

    @GET("api/equipos")
    suspend fun listarEquipos(
        @Query("clienteId") clienteId : Long?
    ): List<EquipoResponse>

    @POST("api/equipos")
    suspend fun crearEquipo(@Body datos: CrearEquipoRequest): EquipoResponse
}
