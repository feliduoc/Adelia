package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.data.remote.dto.ConfiguracionDto
import com.example.grupo_5_biosur.data.remote.dto.ObraDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

/** Contrato REST del servicio de obras (a través del API Gateway). */
interface ObrasService {

    @GET("api/obras")
    suspend fun listar(): List<ObraDto>

    @POST("api/obras")
    suspend fun guardar(@Body obra: ObraDto): ObraDto

    @GET("api/configuracion")
    suspend fun obtenerConfiguracion(): ConfiguracionDto

    @PUT("api/configuracion")
    suspend fun guardarConfiguracion(@Body configuracion: ConfiguracionDto): ConfiguracionDto
}
