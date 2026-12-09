package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.data.remote.dto.ClimaRespuestaDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Contrato de la API REST de clima de Open-Meteo. */
interface ClimaService {

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current")
        variables: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaRespuestaDto
}
